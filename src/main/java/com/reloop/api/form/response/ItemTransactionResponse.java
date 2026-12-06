package com.reloop.api.form.response;

import java.time.OffsetDateTime;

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
 */
public record ItemTransactionResponse(
        String uid, String status, OffsetDateTime createdAt, String direction,
        String partnerUid, String partnerName, String partnerAvatarUrl, String itemUid, String itemTitle,
        String itemCategory, String itemArea, String itemStatus, String tradeType,
        String coverUrl, String offeredItemTitle, String handoverMethod, String shippingFee,
        String applicationMessage, OffsetDateTime meetingAt, String meetingPlace,
        String applicantShippingAddress) {
}
