package com.reloop.api.form.response;

import java.time.OffsetDateTime;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 相手ごとの会話概要
 *
 * @param uid 会話相手の公開 UID
 * @param partnerName 相手の表示名
 * @param partnerAvatarUrl 相手のプロフィール画像
 * @param latestText 最後のメッセージ本文
 * @param latestSentAt 最後の送信日時
 * @param unread 未読メッセージの有無
 * @param canSend 相手に送信できるかどうか
 */
public record TransactionConversationResponse(
        @Schema(description = "会話相手のUID")
        String uid,
        @Schema(description = "相手の表示名")
        String partnerName,
        @Schema(description = "相手のプロフィール画像")
        String partnerAvatarUrl,
        @Schema(description = "最後のメッセージ本文")
        String latestText,
        @Schema(description = "最後の送信日時")
        OffsetDateTime latestSentAt,
        @Schema(description = "未読メッセージの有無")
        boolean unread,
        @Schema(description = "相手に送信できるかどうか")
        boolean canSend) {
}
