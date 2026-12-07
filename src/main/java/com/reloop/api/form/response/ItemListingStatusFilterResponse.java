package com.reloop.api.form.response;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 出品状態の絞り込み選択肢
 *
 * @param id 出品状態のコード
 * @param label 出品状態の表示名
 */
public record ItemListingStatusFilterResponse(
        @Schema(description = "出品状態のコード")
        String id,
        @Schema(description = "出品状態の表示名")
        String label) {
}
