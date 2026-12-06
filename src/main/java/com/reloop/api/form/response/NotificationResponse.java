package com.reloop.api.form.response;

import java.time.OffsetDateTime;

/**
 * お知らせ一覧の表示情報
 *
 * @param uid お知らせの公開 UID
 * @param kind お知らせの種別
 * @param title 件名
 * @param description 補足
 * @param sentAt 作成日時
 * @param unread 未読かどうか
 * @param transactionUid 遷移先の取引の公開 UID
 * @param partnerUid 遷移先の会話相手の公開 UID
 */
public record NotificationResponse(
        String uid, String kind, String title, String description, OffsetDateTime sentAt,
        boolean unread, String transactionUid, String partnerUid) {
}
