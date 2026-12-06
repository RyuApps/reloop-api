package com.reloop.api.entity;

import java.time.OffsetDateTime;
import java.util.UUID;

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
 * 取引の発送と受取の記録
 */
@Entity
@Table(name = "transaction_shipment")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TransactionShipment {

    /** 内部主キー */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 配送の公開 UID */
    @Getter
    @Column(length = 16, nullable = false)
    private String uid;

    /** 対象取引の内部 ID */
    private Long transactionId;

    /** 発送者の内部 ID */
    @Getter
    private Long senderId;

    /** 受取人の内部 ID */
    private Long recipientId;

    /** 発送日時 */
    @Getter
    private OffsetDateTime shippedAt;

    /** 受取確認日時 */
    @Getter
    private OffsetDateTime receivedAt;

    /** 最終更新日時 */
    private OffsetDateTime updatedAt;

    /** 公開 UID の長さ */
    private static final int UID_LENGTH = 16;

    /**
     * 発送記録の作成
     * 発送者、受取人と発送日時を記録する。
     *
     * @param transactionId 取引の内部 ID
     * @param senderId 発送者の内部 ID
     * @param recipientId 受取人の内部 ID
     * @param shippedAt 発送日時
     */
    public TransactionShipment(Long transactionId, Long senderId, Long recipientId, OffsetDateTime shippedAt) {

        this.uid = UUID.randomUUID().toString().replace("-", "").substring(0, UID_LENGTH);
        this.transactionId = transactionId;
        this.senderId = senderId;
        this.recipientId = recipientId;
        this.shippedAt = shippedAt;
        this.updatedAt = shippedAt;
    }

    /**
     * 発送日時の設定
     * 発送準備中のレコードにも発送日時を記録する。
     *
     * @param shippedAt 発送日時
     */
    public void markShipped(OffsetDateTime shippedAt) {

        this.shippedAt = shippedAt;
        this.updatedAt = shippedAt;
    }

    /**
     * 荷物の受取確認
     * 発送済みの荷物に受取日時を記録する。
     *
     * @param receivedAt 受取日時
     */
    public void receive(OffsetDateTime receivedAt) {

        this.receivedAt = receivedAt;
        this.updatedAt = receivedAt;
    }
}
