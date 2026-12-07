package com.reloop.api.form.response;

import java.time.OffsetDateTime;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 会話内の取引メッセージ
 *
 * @param uid メッセージの公開 UID
 * @param text メッセージ本文
 * @param sentAt 送信日時
 * @param outgoing 本人が送信したかどうか
 */
public record TransactionMessageResponse(
        @Schema(description = "メッセージのUID")
        String uid,
        @Schema(description = "メッセージ本文")
        String text,
        @Schema(description = "送信日時")
        OffsetDateTime sentAt,
        @Schema(description = "本人が送信したかどうか")
        boolean outgoing) {
}
