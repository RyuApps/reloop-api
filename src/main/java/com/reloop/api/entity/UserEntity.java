package com.reloop.api.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * ユーザーアカウント
 */
@Entity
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
}
