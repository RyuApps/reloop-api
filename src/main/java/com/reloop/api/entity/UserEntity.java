package com.reloop.api.entity;

import java.time.OffsetDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.DynamicUpdate;

/**
 * ユーザーアカウント
 */
@Entity
@DynamicUpdate
@Table(name = "users")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class UserEntity {

    /**
     * 内部主キー
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 公開 UID
     */
    @Column(nullable = false, unique = true, length = 8)
    private String uid;

    /**
     * Firebase UID
     */
    @Column(name = "firebase_uid", nullable = false, unique = true, length = 256)
    private String firebaseUid;

    /**
     * メールアドレス
     */
    @Column(length = 256)
    private String email;

    /**
     * プロフィールの表示名
     */
    @Column(nullable = false, length = 32)
    private String username;

    /**
     * アカウントの利用状態
     */
    @Column(nullable = false, length = 32)
    private String status;

    /**
     * 公開する地域
     */
    @Column(length = 64)
    private String area;

    /**
     * 自己紹介
     */
    @Column(length = 512)
    private String bio;

    /**
     * プロフィール画像の URL
     */
    @Column(name = "avatar_url", length = 512)
    private String avatarUrl;

    /**
     * プロフィール画像の更新日時
     */
    @Column(name = "avatar_updated_at")
    private OffsetDateTime avatarUpdatedAt;

    /**
     * 最終更新日時
     */
    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    /**
     * プロフィールの更新
     * 公開プロフィールの基本情報と更新日時を反映する。
     *
     * @param name 表示名
     * @param area 公開する地域
     * @param bio 自己紹介
     */
    public void updateProfile(String name, String area, String bio) {

        this.username = name;
        this.area = area;
        this.bio = bio;
        this.updatedAt = OffsetDateTime.now();
    }

    /**
     * プロフィール画像の更新
     * 画像の公開 URL と更新日時を反映する。
     *
     * @param url プロフィール画像の URL
     */
    public void updateAvatar(String url) {

        this.avatarUrl = url;
        this.avatarUpdatedAt = OffsetDateTime.now();
        this.updatedAt = this.avatarUpdatedAt;
    }
}
