package com.reloop.api.service;

import java.util.Optional;
import java.util.UUID;

import com.reloop.api.common.ApiException;
import com.reloop.api.common.ErrorCode;
import com.reloop.api.entity.UserEntity;
import com.reloop.api.form.response.AuthResponse;
import com.reloop.api.repository.UserRepository;
import com.reloop.api.security.CurrentUser;
import com.reloop.api.security.FirebaseIdentity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 認証サービス
 */
@Service
@RequiredArgsConstructor
public class AuthService {

    /**
     * 認証済みユーザー情報
     */
    private final CurrentUser currentUser;

    /**
     * ユーザーリポジトリ
     */
    private final UserRepository userRepository;

    /**
     * 公開 UID の文字数
     */
    private static final int PUBLIC_UID_LENGTH = 8;

    /**
     * ユーザー登録の最大試行回数
     */
    private static final int REGISTRATION_ATTEMPTS = 5;

    /**
     * ユーザー登録
     * 認証済みのユーザーを登録し、登録済みの場合は既存のアカウントを返す。
     *
     * @param username プロフィールの表示名
     * @return 利用可能な ReLoop アカウント
     */
    public AuthResponse register(String username) {

        FirebaseIdentity identity = currentUser.requireIdentity();
        String email = identity.email();
        if (email == null || email.isBlank()) {
            throw new ApiException(ErrorCode.EMAIL_REQUIRED);
        }

        String firebaseUid = identity.uid();
        String displayName = username.strip();
        if (displayName.isEmpty()) {
            throw new ApiException(ErrorCode.VALIDATION_FAILED);
        }

        for (int attempt = 0; attempt < REGISTRATION_ATTEMPTS; attempt++) {
            String publicUid = UUID.randomUUID().toString().substring(0, PUBLIC_UID_LENGTH);
            userRepository.insertIfAbsent(publicUid, firebaseUid, email, displayName);

            // Firebase UID で見つからない場合は、公開 UID の衝突を想定して再試行する。
            Optional<UserEntity> account = userRepository.findByFirebaseUid(firebaseUid);
            if (account.isPresent()) {
                return toActiveAccountResponse(account.get());
            }
        }

        throw new ApiException(ErrorCode.REGISTRATION_UNAVAILABLE);
    }

    /**
     * 現在のアカウント取得
     * 認証済みのユーザーに対応する ReLoop アカウントを取得する。
     *
     * @return 利用可能な ReLoop アカウント
     */
    public AuthResponse currentAccount() {

        String firebaseUid = currentUser.requireIdentity().uid();
        UserEntity account = userRepository.findByFirebaseUid(firebaseUid)
                .orElseThrow(() -> new ApiException(ErrorCode.ACCOUNT_NOT_REGISTERED));

        return toActiveAccountResponse(account);
    }

    /**
     * アカウント情報の変換
     * 利用状態を確認し、利用可能なアカウントをレスポンスに変換する。
     *
     * @param account 登録または照会したアカウント
     * @return アカウントのレスポンス
     */
    private AuthResponse toActiveAccountResponse(UserEntity account) {

        if (!"ACTIVE".equals(account.getStatus())) {
            throw new ApiException(ErrorCode.ACCOUNT_UNAVAILABLE);
        }

        return new AuthResponse(account.getUid(), account.getUsername(), account.getStatus());
    }
}
