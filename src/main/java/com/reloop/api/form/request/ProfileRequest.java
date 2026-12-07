package com.reloop.api.form.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * プロフィール更新リクエスト
 *
 * @param name 表示名
 * @param area 公開する地域
 * @param bio 自己紹介
 */
public record ProfileRequest(
        @Schema(description = "表示名")
        @NotBlank @Size(max = 30) String name,
        @Schema(description = "公開する地域")
        @NotBlank @Size(max = 60) String area,
        @Schema(description = "自己紹介")
        @Size(max = 300) String bio) {
}
