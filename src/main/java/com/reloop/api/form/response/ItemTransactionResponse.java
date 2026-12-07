package com.reloop.api.form.response;

import java.time.OffsetDateTime;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.reloop.api.common.TransactionItemAccess;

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
        String uid, String status, OffsetDateTime createdAt, String direction,
        String partnerUid, String partnerName, String partnerAvatarUrl, String itemUid, String itemTitle,
        String itemCategory, String itemArea, String itemStatus, String tradeType,
        String coverUrl, String offeredItemTitle, String handoverMethod, String shippingFee,
        String applicationMessage, OffsetDateTime meetingAt, String meetingPlace,
        String applicantShippingAddress, String sellerShippingAddress, String offeredItemUid, String offeredItemCategory,
        String offeredItemCondition, String offeredItemStatus, String offeredItemCoverUrl) {

    /**
     * 対象出品詳細の公開判定
     * 取引当事者が対象出品の詳細を閲覧できるか返す。
     *
     * @return 詳細を閲覧できる場合は true
     */
    @JsonProperty("itemCanViewDetail")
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
    public boolean offeredItemCanViewDetail() {

        return offeredItemUid != null && TransactionItemAccess.canViewDetail(status, offeredItemStatus);
    }
}
