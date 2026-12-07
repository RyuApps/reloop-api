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

/**
 * アイテムの取引情報
 */
@Entity
@Table(name = "item_transaction")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ItemTransaction {

    /** 内部主キー */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Getter
    private Long id;

    /** 取引の公開 UID */
    @Getter
    private String uid;

    /** 申請対象の出品 ID */
    @Column(name = "listing_id")
    @Getter
    private Long listingId;

    /** 出品者の内部 ID */
    @Column(name = "seller_id")
    @Getter
    private Long sellerId;

    /** 申請者の内部 ID */
    @Column(name = "applicant_id")
    @Getter
    private Long applicantId;

    /** 交換品の出品 ID */
    @Column(name = "offered_listing_id")
    @Getter
    private Long offeredListingId;

    /** 申請時点の取引種別 */
    @Column(name = "trade_type")
    @Getter
    private String tradeType;

    /** 申請時点の受け渡し方法 */
    @Column(name = "handover_method")
    @Getter
    private String handoverMethod;

    /** 申請時点の送料負担 */
    @Column(name = "shipping_fee")
    private String shippingFee;

    /** 出品者へのメッセージ */
    @Column(name = "application_message")
    private String applicationMessage;

    /** 配送申請時の申請者の受取先 */
    @Column(name = "applicant_shipping_address", length = 512)
    private String applicantShippingAddress;

    /** 配送交換の承認時に登録する出品者の受取先 */
    @Column(name = "seller_shipping_address", length = 512)
    private String sellerShippingAddress;

    /** 申請日時 */
    @Column(name = "created_at", insertable = false, updatable = false)
    private OffsetDateTime createdAt;

    /** 申請の承認日時 */
    @Column(name = "approved_at")
    private OffsetDateTime approvedAt;

    /** 取引または申請の終了日時 */
    @Column(name = "closed_at")
    private OffsetDateTime closedAt;

    /** レコードの更新日時 */
    @Column(name = "updated_at", insertable = false)
    private OffsetDateTime updatedAt;

    /** 取引の進行状態 */
    @Getter
    private String status;

    /**
     * 取引申請の作成
     * 申請対象の取引条件を承認待ちの取引に保存する。
     *
     * @param uid 取引の公開 UID
     * @param listing 申請対象の出品
     * @param applicantId 申請者の内部 ID
     * @param offeredListingId 交換品の出品 ID
     * @param message 出品者へのメッセージ
     * @param applicantShippingAddress 申請者の受取先
     */
    public ItemTransaction(String uid, ItemListing listing, Long applicantId, Long offeredListingId,
            String message, String applicantShippingAddress) {

        this.uid = uid;
        this.listingId = listing.getId();
        this.sellerId = listing.getSellerId();
        this.applicantId = applicantId;
        this.offeredListingId = offeredListingId;
        this.tradeType = listing.getTradeType();
        this.handoverMethod = listing.getHandoverMethod();
        this.shippingFee = listing.getShippingFee();
        this.applicationMessage = message;
        this.applicantShippingAddress = applicantShippingAddress;
        this.status = "pending";
    }

    /**
     * 申請状態の更新
     * 承認または終了日時と、配送交換で必要な受取先を状態と一緒に記録する。
     *
     * @param nextStatus 更新後の申請状態
     * @param changedAt 更新日時
     * @param sellerShippingAddress 配送交換で出品者が受け取る住所
     */
    public void resolveApplication(String nextStatus, OffsetDateTime changedAt, String sellerShippingAddress) {

        this.status = nextStatus;
        this.updatedAt = changedAt;
        this.sellerShippingAddress = sellerShippingAddress;
        if ("approved".equals(nextStatus)) {
            this.approvedAt = changedAt;
        } else {
            this.closedAt = changedAt;
        }
    }

    /**
     * 取引の完了
     * 承認日時を保持したまま完了日時を記録する。
     *
     * @param completedAt 完了日時
     */
    public void complete(OffsetDateTime completedAt) {

        this.status = "completed";
        this.closedAt = completedAt;
        this.updatedAt = completedAt;
    }
}
