package com.reloop.api.form.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 出品通報の入力内容
 *
 * @param reason 通報理由コード
 * @param details 通報内容の補足
 */
public record ItemReportRequest(
        @Schema(description = "通報理由コード")
        @NotBlank @Size(max = 128) String reason,
        @Schema(description = "通報内容の補足")
        @Size(max = 500) String details) {
}
