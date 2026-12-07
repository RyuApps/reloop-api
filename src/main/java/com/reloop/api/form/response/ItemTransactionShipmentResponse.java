package com.reloop.api.form.response;

import java.time.OffsetDateTime;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 取引当事者向けの配送状況
 *
 * @param uid 配送の公開 UID
 * @param outgoing 閲覧者が発送者かどうか
 * @param shippedAt 発送日時
 * @param receivedAt 受取確認日時
 */
public record ItemTransactionShipmentResponse(
        @Schema(description = "配送のUID")
        String uid,
        @Schema(description = "閲覧者が発送者かどうか")
        boolean outgoing,
        @Schema(description = "発送日時")
        OffsetDateTime shippedAt,
        @Schema(description = "受取確認日時")
        OffsetDateTime receivedAt) {
}
