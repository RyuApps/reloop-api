package com.reloop.api.service;

import java.time.OffsetDateTime;
import java.util.List;

import com.reloop.api.common.ApiException;
import com.reloop.api.common.ErrorCode;
import com.reloop.api.entity.Notification;
import com.reloop.api.entity.UserEntity;
import com.reloop.api.form.response.NotificationResponse;
import com.reloop.api.repository.NotificationRepository;
import com.reloop.api.repository.UserRepository;
import com.reloop.api.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 受信者のお知らせサービス
 */
@Service
@RequiredArgsConstructor
public class NotificationService {

    /** お知らせリポジトリ */
    private final NotificationRepository notificationRepository;

    /** ユーザーリポジトリ */
    private final UserRepository userRepository;

    /** 認証済みユーザー情報 */
    private final CurrentUser currentUser;

    /**
     * お知らせ一覧の取得
     * ログイン中のユーザーが受け取ったお知らせを返す。
     *
     * @return 受信したお知らせ
     */
    @Transactional(readOnly = true)
    public List<NotificationResponse> list() {

        return notificationRepository.findInbox(requireAccountId());
    }

    /**
     * お知らせの既読更新
     * ログイン中のユーザーのお知らせだけを既読にする。
     *
     * @param uid お知らせの公開 UID。全件の場合は null。
     * @return 既読操作が完了した場合は true
     */
    @Transactional
    public boolean markRead(String uid) {

        notificationRepository.markRead(requireAccountId(), uid, OffsetDateTime.now());

        return true;
    }

    /**
     * 取引のお知らせ作成
     * 取引の状態変化を当事者に通知する。
     *
     * @param recipientId 受信者の内部 ID
     * @param transactionId 対象取引の内部 ID
     * @param title お知らせの件名
     * @param body お知らせの補足
     */
    @Transactional
    public void notifyTransaction(Long recipientId, Long transactionId, String title, String body) {

        notificationRepository.save(new Notification(recipientId, "transaction", transactionId, null, title, body));
    }

    /**
     * メッセージのお知らせ作成
     * 本文を含めず、新着メッセージを受信者に通知する。
     *
     * @param recipientId 受信者の内部 ID
     * @param messageId メッセージの内部 ID
     */
    @Transactional
    public void notifyMessage(Long recipientId, Long messageId) {

        notificationRepository.save(new Notification(recipientId, "message", null, messageId,
                "新しいメッセージが届きました", "メッセージ画面で内容を確認できます。"));
    }

    /**
     * 利用可能なアカウントの取得
     * 認証情報に対応する有効なアカウントの内部 ID を返す。
     *
     * @return 受信者の内部 ID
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
