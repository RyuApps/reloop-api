package com.reloop.api.service;

import java.time.OffsetDateTime;
import java.util.List;

import com.reloop.api.common.ApiException;
import com.reloop.api.common.ErrorCode;
import com.reloop.api.entity.TransactionMessage;
import com.reloop.api.entity.UserEntity;
import com.reloop.api.form.response.TransactionConversationResponse;
import com.reloop.api.form.response.TransactionMessageResponse;
import com.reloop.api.repository.ItemTransactionRepository;
import com.reloop.api.repository.TransactionMessageRepository;
import com.reloop.api.repository.UserRepository;
import com.reloop.api.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 取引当事者間のメッセージサービス
 */
@Service
@RequiredArgsConstructor
public class TransactionMessageService {

    /** 取引メッセージリポジトリ */
    private final TransactionMessageRepository messageRepository;

    /** 取引情報リポジトリ */
    private final ItemTransactionRepository transactionRepository;

    /** ユーザーリポジトリ */
    private final UserRepository userRepository;

    /** 受信者のお知らせサービス */
    private final NotificationService notificationService;

    /** 認証済みユーザー情報 */
    private final CurrentUser currentUser;

    /**
     * 会話一覧の取得
     * ログイン中の当事者に会話の概要を返す。
     *
     * @return 取引の会話一覧
     */
    @Transactional(readOnly = true)
    public List<TransactionConversationResponse> listConversations() {

        return messageRepository.findConversations(requireAccountId());
    }

    /**
     * 会話のメッセージ取得
     * 閲覧可能な取引のメッセージを送信順で返す。
     *
     * @param uid 会話相手の公開 UID
     * @return 会話内のメッセージ
     */
    @Transactional(readOnly = true)
    public List<TransactionMessageResponse> listMessages(String uid) {

        Long accountId = requireAccountId();
        UserEntity partner = findPartner(uid);
        requireMessageTransaction(accountId, partner.getId());

        return messageRepository.findMessages(accountId, partner.getId()).stream()
                .map(message -> toResponse(message, accountId))
                .toList();
    }

    /**
     * メッセージの送信
     * 会話相手が利用可能な場合にメッセージを追加する。
     *
     * @param uid 会話相手の公開 UID
     * @param text メッセージ本文
     * @return 送信後のメッセージ
     */
    @Transactional
    public TransactionMessageResponse send(String uid, String text) {

        Long accountId = requireAccountId();
        UserEntity partner = findPartner(uid);
        Long transactionId = requireMessageTransaction(accountId, partner.getId());
        if (!"ACTIVE".equals(partner.getStatus())) {
            throw new ApiException(ErrorCode.TRANSACTION_MESSAGE_SEND_UNAVAILABLE);
        }

        TransactionMessage message = messageRepository.save(new TransactionMessage(transactionId, accountId, text.strip()));

        notificationService.notifyMessage(partner.getId(), message.getId());

        return toResponse(message, accountId);
    }

    /**
     * 受信メッセージの既読確認
     * 閲覧済みの範囲の相手のメッセージを既読に更新する。
     *
     * @param uid 会話相手の公開 UID
     * @param throughUid 閲覧した最後のメッセージの公開 UID
     * @return 既読操作の結果
     */
    @Transactional
    public boolean markRead(String uid, String throughUid) {

        Long accountId = requireAccountId();
        UserEntity partner = findPartner(uid);
        requireMessageTransaction(accountId, partner.getId());
        messageRepository.markRead(accountId, partner.getId(), throughUid, OffsetDateTime.now());

        return true;
    }

    /**
     * 会話相手の取得
     * 公開 UID から会話相手のユーザーを取得する。
     *
     * @param uid 会話相手の公開 UID
     * @return 会話相手
     */
    private UserEntity findPartner(String uid) {

        return userRepository.findByUid(uid).orElseThrow(() -> new ApiException(ErrorCode.RESOURCE_NOT_FOUND));
    }

    /**
     * メッセージを利用できる関係の確認
     * 成立した取引の履歴がある相手に会話を限定する。
     *
     * @param accountId 閲覧者の内部 ID
     * @param partnerId 会話相手の内部 ID
     * @return 新規メッセージの保存に使用する取引の内部 ID
     */
    private Long requireMessageTransaction(Long accountId, Long partnerId) {

        return transactionRepository.findMessageTransactionId(accountId, partnerId)
                .orElseThrow(() -> new ApiException(ErrorCode.RESOURCE_NOT_FOUND));
    }

    /**
     * メッセージの表示情報への変換
     * 閲覧者が送信したメッセージかどうかを判定する。
     *
     * @param message メッセージ
     * @param accountId 閲覧者の内部 ID
     * @return メッセージの表示情報
     */
    private TransactionMessageResponse toResponse(TransactionMessage message, Long accountId) {

        return new TransactionMessageResponse(message.getUid(), message.getBody(), message.getCreatedAt(),
                accountId.equals(message.getSenderId()));
    }

    /**
     * 利用可能なアカウントの取得
     * 認証情報に対応する有効なアカウントの内部 ID を返す。
     *
     * @return 閲覧者の内部 ID
     */
    private Long requireAccountId() {

        UserEntity account = userRepository.findByFirebaseUid(currentUser.requireIdentity().uid())
                .orElseThrow(() -> new ApiException(ErrorCode.ACCOUNT_NOT_REGISTERED));
        if (!"ACTIVE".equals(account.getStatus())) {
            throw new ApiException(ErrorCode.ACCOUNT_UNAVAILABLE);
        }

        return account.getId();
    }
}
