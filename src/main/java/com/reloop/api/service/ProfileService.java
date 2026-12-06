package com.reloop.api.service;

import java.util.Optional;

import com.reloop.api.common.ApiException;
import com.reloop.api.common.ErrorCode;
import com.reloop.api.entity.UserEntity;
import com.reloop.api.form.request.ProfileRequest;
import com.reloop.api.form.response.ProfileResponse;
import com.reloop.api.repository.UserRepository;
import com.reloop.api.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

/**
 * プロフィールサービス
 */
@Service
@RequiredArgsConstructor
public class ProfileService {

    /**
     * 認証済みユーザー情報
     */
    private final CurrentUser currentUser;

    /**
     * ユーザーリポジトリ
     */
    private final UserRepository userRepository;

    /**
     * プロフィール画像の保管
     */
    private final AvatarStorage avatarStorage;

    /**
     * プロフィールの取得
     * ログイン中のアカウントの公開プロフィールを返す。
     *
     * @return 現在のプロフィール
     */
    @Transactional(readOnly = true)
    public ProfileResponse getProfile() {

        return toResponse(requireAccount());
    }

    /**
     * プロフィールの更新
     * ログイン中のアカウントの基本情報を保存する。
     *
     * @param request 更新する基本情報
     * @return 更新後のプロフィール
     */
    @Transactional
    public ProfileResponse updateProfile(ProfileRequest request) {

        String name = request.name().strip();
        String area = request.area().strip();
        if (name.isEmpty() || area.isEmpty()) {
            throw new ApiException(ErrorCode.VALIDATION_FAILED);
        }

        UserEntity account = requireAccount();
        String bio = request.bio() == null ? null : request.bio().strip();
        account.updateProfile(name, area, bio);

        return toResponse(account);
    }

    /**
     * プロフィール画像の更新
     * 認証済みアカウントの画像を保存し、公開プロフィールを返す。
     *
     * @param image 切り抜き済みの画像
     * @return 更新後のプロフィール
     */
    @Transactional
    public ProfileResponse updateAvatar(MultipartFile image) {

        String firebaseUid = currentUser.requireIdentity().uid();
        UserEntity account = requireActiveAccount(userRepository.findLockedByFirebaseUid(firebaseUid));
        account.updateAvatar(avatarStorage.replace(account.getUid(), account.getAvatarUrl(), image));

        return toResponse(account);
    }

    /**
     * 利用可能なアカウントの取得
     * 認証情報に対応する登録済みアカウントの利用状態を確認する。
     *
     * @return ログイン中の利用可能なアカウント
     */
    private UserEntity requireAccount() {

        String firebaseUid = currentUser.requireIdentity().uid();
        return requireActiveAccount(userRepository.findByFirebaseUid(firebaseUid));
    }

    /**
     * アカウント状態の確認
     * 未登録または利用停止中のアカウントを除外する。
     *
     * @param found 照会結果
     * @return 利用可能なアカウント
     */
    private UserEntity requireActiveAccount(Optional<UserEntity> found) {

        UserEntity account = found.orElseThrow(() -> new ApiException(ErrorCode.ACCOUNT_NOT_REGISTERED));

        if (!"ACTIVE".equals(account.getStatus())) {
            throw new ApiException(ErrorCode.ACCOUNT_UNAVAILABLE);
        }

        return account;
    }

    /**
     * プロフィールの変換
     * アカウントの公開項目をレスポンスにまとめる。
     *
     * @param account 対象のアカウント
     * @return 公開プロフィール
     */
    private ProfileResponse toResponse(UserEntity account) {

        return new ProfileResponse(account.getUsername(), account.getArea(), account.getBio(), account.getAvatarUrl());
    }
}
