package com.reloop.api.form.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 出品通報の入力内容
 *
 * @param reason 通報理由コード
 * @param details 通報内容の補足
 */
public record ItemReportRequest(@NotBlank @Size(max = 128) String reason, @Size(max = 500) String details) {
}
