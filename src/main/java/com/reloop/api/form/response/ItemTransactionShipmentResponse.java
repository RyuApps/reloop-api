package com.reloop.api.form.response;

import java.time.OffsetDateTime;

/**
 * 取引当事者向けの配送状況
 *
 * @param uid 配送の公開 UID
 * @param outgoing 閲覧者が発送者かどうか
 * @param shippedAt 発送日時
 * @param receivedAt 受取確認日時
 */
public record ItemTransactionShipmentResponse(
        String uid, boolean outgoing, OffsetDateTime shippedAt, OffsetDateTime receivedAt) {
}
