package com.reloop.api.form.response;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 出品通報の受付結果
 *
 * @param uid 通報の公開 UID
 */
public record ItemReportResponse(
        @Schema(description = "通報のUID")
        String uid) {
}
