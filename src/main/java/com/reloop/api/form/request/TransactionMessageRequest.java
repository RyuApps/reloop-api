package com.reloop.api.form.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 取引メッセージの送信内容
 *
 * @param text メッセージ本文
 */
public record TransactionMessageRequest(
        @Schema(description = "メッセージ本文")
        @NotBlank @Size(max = 1000) String text) {
}
