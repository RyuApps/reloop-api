package com.reloop.api.form.response;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 出品通報の理由選択肢
 *
 * @param id 理由コード
 * @param label 理由の表示名
 */
public record ItemReportReasonResponse(
        @Schema(description = "理由コード")
        String id,
        @Schema(description = "理由の表示名")
        String label) {
}
