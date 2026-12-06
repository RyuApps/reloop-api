package com.reloop.api.entity;

import java.time.OffsetDateTime;
import java.util.UUID;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 取引当事者間のメッセージ
 */
@Entity
@Table(name = "transaction_message")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TransactionMessage {

    /** 内部主キー */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** メッセージの公開 UID */
    private String uid;

    /** 対象取引の内部 ID */
    private Long transactionId;

    /** 送信者の内部 ID */
    private Long senderId;

    /** メッセージ本文 */
    private String body;

    /** 送信日時 */
    private OffsetDateTime createdAt;

    /** 受取人の既読日時 */
    private OffsetDateTime readAt;

    /** 最終更新日時 */
    private OffsetDateTime updatedAt;

    /** 公開 UID の長さ */
    private static final int UID_LENGTH = 16;

    /**
     * 取引メッセージの作成
     * 本文と送信者を対象取引に紐づける。
     *
     * @param transactionId 対象取引の内部 ID
     * @param senderId 送信者の内部 ID
     * @param body メッセージ本文
     */
    public TransactionMessage(Long transactionId, Long senderId, String body) {

        this.uid = UUID.randomUUID().toString().replace("-", "").substring(0, UID_LENGTH);
        this.transactionId = transactionId;
        this.senderId = senderId;
        this.body = body;
        this.createdAt = OffsetDateTime.now();
        this.updatedAt = this.createdAt;
    }
}
