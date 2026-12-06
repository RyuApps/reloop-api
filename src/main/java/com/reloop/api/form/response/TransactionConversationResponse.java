package com.reloop.api.form.response;

import java.time.OffsetDateTime;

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
        String uid, String partnerName, String partnerAvatarUrl, String latestText,
        OffsetDateTime latestSentAt, boolean unread, boolean canSend) {
}
