package com.reloop.api.form.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 認証リクエスト
 *
 * @param username プロフィールに表示する名前
 */
public record AuthRequest(
        @NotBlank
        @Size(max = 20)
        @Schema(description = "プロフィールに表示する名前", example = "山田花子")
        String username) {
}
