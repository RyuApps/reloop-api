package com.reloop.api.form.response;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * アイテムカテゴリー情報
 *
 * @param id カテゴリーコード
 * @param label カテゴリー表示名
 */
public record ItemCategoryResponse(
        @Schema(description = "カテゴリーコード", example = "furniture")
        String id,
        @Schema(description = "カテゴリー表示名", example = "家具")
        String label) {
}
