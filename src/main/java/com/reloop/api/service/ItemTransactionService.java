package com.reloop.api.service;

import java.util.Arrays;

import com.reloop.api.common.ApiException;
import com.reloop.api.common.ErrorCode;
import com.reloop.api.common.enums.ItemTransactionSection;
import com.reloop.api.entity.UserEntity;
import com.reloop.api.form.response.ItemTransactionPageResponse;
import com.reloop.api.form.response.ItemTransactionResponse;
import com.reloop.api.repository.ItemTransactionRepository;
import com.reloop.api.repository.UserRepository;
import com.reloop.api.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 取引管理サービス
 */
@Service
@RequiredArgsConstructor
public class ItemTransactionService {

    /** 取引情報リポジトリ */
    private final ItemTransactionRepository transactionRepository;

    /** ユーザーリポジトリ */
    private final UserRepository userRepository;

    /** 認証済みユーザー情報 */
    private final CurrentUser currentUser;

    /** 一覧のページサイズ */
    private static final int PAGE_SIZE = 10;

    /**
     * 自分の取引の一覧取得
     * 指定された区分の取引をページ単位で返す。
     *
     * @param section 一覧区分
     * @param page ページ番号（1 始まり）
     * @return 参加取引の一覧
     */
    @Transactional(readOnly = true)
    public ItemTransactionPageResponse list(String section, int page) {

        boolean knownSection = Arrays.stream(ItemTransactionSection.values())
                .anyMatch(option -> option.getCode().equals(section));
        if (!knownSection || page < 1 || page - 1 > Integer.MAX_VALUE / PAGE_SIZE) {
            throw new ApiException(ErrorCode.VALIDATION_FAILED);
        }

        var result = transactionRepository.findParticipating(requireAccountId(), section,
                PageRequest.of(page - 1, PAGE_SIZE));

        return new ItemTransactionPageResponse(result.getContent(), page, result.getTotalPages(),
                result.getTotalElements());
    }

    /**
     * 自分の取引の詳細取得
     * ログイン中の当事者に取引情報を返す。
     *
     * @param uid 取引の公開 UID
     * @return 取引詳細
     */
    @Transactional(readOnly = true)
    public ItemTransactionResponse getDetail(String uid) {

        return transactionRepository.findParticipatingByUid(requireAccountId(), uid)
                .orElseThrow(() -> new ApiException(ErrorCode.RESOURCE_NOT_FOUND));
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
