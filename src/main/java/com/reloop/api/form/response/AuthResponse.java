package com.reloop.api.form.response;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 認証レスポンス
 *
 * @param uid ReLoop ユーザーの公開 UID
 * @param username プロフィールに表示する名前
 * @param status アカウントの利用状態
 */
public record AuthResponse(
        @Schema(description = "ReLoop ユーザーの公開 UID", example = "a1b2c3d4")
        String uid,
        @Schema(description = "プロフィールに表示する名前", example = "山田花子")
        String username,
        @Schema(description = "アカウントの利用状態", example = "ACTIVE")
        String status) {
}
