package com.reloop.api.repository;

import java.util.Optional;

import com.reloop.api.entity.UserEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

/**
 * ユーザーリポジトリ
 */
public interface UserRepository extends JpaRepository<UserEntity, Long> {

    /**
     * ユーザー検索
     * Firebase UID に対応するユーザーを検索する。
     *
     * @param firebaseUid Firebase Authentication のユーザー識別子
     * @return 該当するユーザー。未登録の場合は空。
     */
    Optional<UserEntity> findByFirebaseUid(String firebaseUid);

    /**
     * 公開 UID によるユーザー取得
     * 会話相手を公開 UID で照会する。
     *
     * @param uid ユーザーの公開 UID
     * @return 指定されたユーザー
     */
    Optional<UserEntity> findByUid(String uid);

    /**
     * 画像更新用のユーザー検索
     * 同じアカウントの画像更新を直列化するために行をロックする。
     *
     * @param firebaseUid Firebase Authentication のユーザー識別子
     * @return 該当するユーザー。未登録の場合は空。
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<UserEntity> findLockedByFirebaseUid(String firebaseUid);

    /**
     * ユーザー登録
     * 公開 UID または Firebase UID が重複した場合は既存の行を維持する。
     *
     * @param uid ReLoop の公開ユーザー UID
     * @param firebaseUid Firebase Authentication のユーザー識別子
     * @param email Firebase ID トークンから取得したメールアドレス
     * @param username プロフィールに表示する名前
     * @return 挿入件数。登録時は 1、重複時は 0。
     */
    @Modifying
    @Transactional
    @Query(value = """
            INSERT INTO users (uid, firebase_uid, email, username)
            VALUES (:uid, :firebaseUid, :email, :username)
            ON CONFLICT DO NOTHING
            """, nativeQuery = true)
    int insertIfAbsent(
            @Param("uid") String uid,
            @Param("firebaseUid") String firebaseUid,
            @Param("email") String email,
            @Param("username") String username);
}
