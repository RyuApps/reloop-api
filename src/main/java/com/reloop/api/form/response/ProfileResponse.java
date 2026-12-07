package com.reloop.api.form.response;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * プロフィールレスポンス
 *
 * @param name 表示名
 * @param area 公開する地域
 * @param bio 自己紹介
 * @param avatar プロフィール画像の URL
 */
public record ProfileResponse(
        @Schema(description = "表示名")
        String name,
        @Schema(description = "公開する地域")
        String area,
        @Schema(description = "自己紹介")
        String bio,
        @Schema(description = "プロフィール画像の URL")
        String avatar) {
}
