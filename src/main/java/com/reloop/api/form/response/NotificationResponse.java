package com.reloop.api.form.response;

import java.time.OffsetDateTime;

import io.swagger.v3.oas.annotations.media.Schema;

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
        @Schema(description = "お知らせのUID")
        String uid,
        @Schema(description = "お知らせの種別")
        String kind,
        @Schema(description = "件名")
        String title,
        @Schema(description = "補足")
        String description,
        @Schema(description = "作成日時")
        OffsetDateTime sentAt,
        @Schema(description = "未読かどうか")
        boolean unread,
        @Schema(description = "遷移先の取引のUID")
        String transactionUid,
        @Schema(description = "遷移先の会話相手のUID")
        String partnerUid) {
}
