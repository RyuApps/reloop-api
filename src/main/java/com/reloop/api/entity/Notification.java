package com.reloop.api.entity;

import java.time.OffsetDateTime;
import java.util.UUID;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * ユーザー宛てのお知らせ
 */
@Entity
@Table(name = "notification")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Notification {

    /** 内部主キー */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** お知らせの公開 UID */
    private String uid;

    /** 受信者の内部 ID */
    private Long recipientId;

    /** お知らせの種別 */
    private String kind;

    /** 対象取引の内部 ID */
    private Long transactionId;

    /** 対象メッセージの内部 ID */
    private Long messageId;

    /** 一覧に表示する件名 */
    private String title;

    /** 一覧に表示する補足 */
    private String body;

    /** 受信者の既読日時 */
    private OffsetDateTime readAt;

    /** お知らせの作成日時 */
    private OffsetDateTime createdAt;

    /** レコードの更新日時 */
    private OffsetDateTime updatedAt;

    /** 公開 UID の長さ */
    private static final int UID_LENGTH = 16;

    /**
     * お知らせの作成
     * 受信者、イベント種別と遷移先を記録する。
     *
     * @param recipientId 受信者の内部 ID
     * @param kind お知らせの種別
     * @param transactionId 対象取引の内部 ID
     * @param messageId 対象メッセージの内部 ID
     * @param title 件名
     * @param body 補足
     */
    public Notification(Long recipientId, String kind, Long transactionId, Long messageId, String title, String body) {

        this.uid = UUID.randomUUID().toString().replace("-", "").substring(0, UID_LENGTH);
        this.recipientId = recipientId;
        this.kind = kind;
        this.transactionId = transactionId;
        this.messageId = messageId;
        this.title = title;
        this.body = body;
        this.createdAt = OffsetDateTime.now();
        this.updatedAt = this.createdAt;
    }
}
