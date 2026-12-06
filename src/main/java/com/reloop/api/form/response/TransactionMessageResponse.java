package com.reloop.api.form.response;

import java.time.OffsetDateTime;

/**
 * 会話内の取引メッセージ
 *
 * @param uid メッセージの公開 UID
 * @param text メッセージ本文
 * @param sentAt 送信日時
 * @param outgoing 本人が送信したかどうか
 */
public record TransactionMessageResponse(String uid, String text, OffsetDateTime sentAt, boolean outgoing) {
}
