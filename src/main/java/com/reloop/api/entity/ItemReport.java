package com.reloop.api.entity;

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
 * 出品に対する運営への通報
 */
@Entity
@Table(name = "report")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ItemReport {

    /** 内部主キー */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 通報の公開 UID */
    @Getter
    private String uid;

    /** 通報者の内部 ID */
    private Long reporterId;

    /** 対象出品の内部 ID */
    private Long reportedListingId;

    /** 通報理由コード */
    private String reason;

    /** 通報者による補足内容 */
    private String details;

    /** 運営の対応状態 */
    private String status;

    /** 公開 UID の長さ */
    private static final int UID_LENGTH = 16;

    /**
     * 出品通報の作成
     * 運営の確認待ちとして対象出品と通報理由を記録する。
     *
     * @param reporterId 通報者の内部 ID
     * @param listingId 対象出品の内部 ID
     * @param reason 通報理由コード
     * @param details 通報内容の補足
     */
    public ItemReport(Long reporterId, Long listingId, String reason, String details) {

        this.uid = UUID.randomUUID().toString().replace("-", "").substring(0, UID_LENGTH);
        this.reporterId = reporterId;
        this.reportedListingId = listingId;
        this.reason = reason;
        this.details = details;
        this.status = "pending";
    }
}
