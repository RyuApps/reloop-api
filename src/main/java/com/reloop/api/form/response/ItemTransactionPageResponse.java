package com.reloop.api.form.response;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 取引一覧ページ
 *
 * @param items 現在のページの取引
 * @param page ページ番号（1 始まり）
 * @param totalPages ページ総数
 * @param totalElements 対象となる取引の総数
 */
public record ItemTransactionPageResponse(
        @Schema(description = "現在のページの取引")
        List<ItemTransactionResponse> items,
        @Schema(description = "ページ番号（1 始まり）")
        int page,
        @Schema(description = "ページ総数")
        int totalPages,
        @Schema(description = "対象となる取引の総数")
        long totalElements) {
}
