package com.reloop.api.form.response;

import java.time.OffsetDateTime;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.reloop.api.common.TransactionItemAccess;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 取引当事者向けの取引情報
 *
 * @param uid 取引の公開 UID
 * @param status 取引状態
 * @param createdAt 申請日時
 * @param direction 閲覧者から見た申請の方向
 * @param partnerUid 取引相手の公開 UID
 * @param partnerName 取引相手の表示名
 * @param partnerAvatarUrl 取引相手のプロフィール画像
 * @param itemUid 対象出品の公開 UID
 * @param itemTitle アイテム名
 * @param itemCategory カテゴリーコード
 * @param itemArea 公開エリア
 * @param itemStatus 対象出品の公開状態
 * @param tradeType 申請時点の取引種別
 * @param coverUrl メイン画像 URL
 * @param offeredItemTitle 交換品のアイテム名
 * @param handoverMethod 申請時点の受け渡し方法
 * @param shippingFee 申請時点の送料負担
 * @param applicationMessage 申請メッセージ
 * @param meetingAt 待ち合わせ日時
 * @param meetingPlace 待ち合わせ場所
 * @param applicantShippingAddress 閲覧が認められた申請者の受取先
 * @param sellerShippingAddress 配送交換で申請者に共有する出品者の受取先
 * @param offeredItemUid 交換品の公開 UID
 * @param offeredItemCategory 交換品のカテゴリーコード
 * @param offeredItemCondition 交換品の状態コード
 * @param offeredItemStatus 交換品の公開状態
 * @param offeredItemCoverUrl 交換品のメイン画像 URL
 */
public record ItemTransactionResponse(
        @Schema(description = "取引のUID")
        String uid,
        @Schema(description = "取引状態")
        String status,
        @Schema(description = "申請日時")
        OffsetDateTime createdAt,
        @Schema(description = "閲覧者から見た申請の方向")
        String direction,
        @Schema(description = "取引相手のUID")
        String partnerUid,
        @Schema(description = "取引相手の表示名")
        String partnerName,
        @Schema(description = "取引相手のプロフィール画像")
        String partnerAvatarUrl,
        @Schema(description = "対象出品のUID")
        String itemUid,
        @Schema(description = "アイテム名")
        String itemTitle,
        @Schema(description = "カテゴリーコード")
        String itemCategory,
        @Schema(description = "公開エリア")
        String itemArea,
        @Schema(description = "対象出品の公開状態")
        String itemStatus,
        @Schema(description = "申請時点の取引種別")
        String tradeType,
        @Schema(description = "メイン画像 URL")
        String coverUrl,
        @Schema(description = "交換品のアイテム名")
        String offeredItemTitle,
        @Schema(description = "申請時点の受け渡し方法")
        String handoverMethod,
        @Schema(description = "申請時点の送料負担")
        String shippingFee,
        @Schema(description = "申請メッセージ")
        String applicationMessage,
        @Schema(description = "待ち合わせ日時")
        OffsetDateTime meetingAt,
        @Schema(description = "待ち合わせ場所")
        String meetingPlace,
        @Schema(description = "閲覧が認められた申請者の受取先")
        String applicantShippingAddress,
        @Schema(description = "配送交換で申請者に共有する出品者の受取先")
        String sellerShippingAddress,
        @Schema(description = "交換品のUID")
        String offeredItemUid,
        @Schema(description = "交換品のカテゴリーコード")
        String offeredItemCategory,
        @Schema(description = "交換品の状態コード")
        String offeredItemCondition,
        @Schema(description = "交換品の公開状態")
        String offeredItemStatus,
        @Schema(description = "交換品のメイン画像 URL")
        String offeredItemCoverUrl) {

    /**
     * 対象出品詳細の公開判定
     * 取引当事者が対象出品の詳細を閲覧できるか返す。
     *
     * @return 詳細を閲覧できる場合は true
     */
    @JsonProperty("itemCanViewDetail")
    @Schema(description = "取引当事者が対象出品の詳細を閲覧できるかどうか")
    public boolean itemCanViewDetail() {

        return itemUid != null && TransactionItemAccess.canViewDetail(status, itemStatus);
    }

    /**
     * 交換品詳細の公開判定
     * 取引当事者が交換品の詳細を閲覧できるか返す。
     *
     * @return 詳細を閲覧できる場合は true
     */
    @JsonProperty("offeredItemCanViewDetail")
    @Schema(description = "取引当事者が交換品の詳細を閲覧できるかどうか")
    public boolean offeredItemCanViewDetail() {

        return offeredItemUid != null && TransactionItemAccess.canViewDetail(status, offeredItemStatus);
    }
}
