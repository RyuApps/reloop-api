package com.reloop.api.form.response;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 取引一覧の絞り込み選択肢
 *
 * @param id 区分コード
 * @param label 区分名
 */
public record ItemTransactionSectionResponse(
        @Schema(description = "区分コード")
        String id,
        @Schema(description = "区分名")
        String label) {
}
