package com.reloop.api.form.response;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 公開アイテムの検索結果
 *
 * @param items 現在のページのアイテム
 * @param page 現在のページ番号（1 始まり）
 * @param totalPages ページ総数
 * @param totalElements 検索条件に一致するアイテム数
 */
public record PublishedItemPageResponse(
        @Schema(description = "現在のページのアイテム")
        List<PublishedItemResponse> items,
        @Schema(description = "現在のページ番号（1 始まり）")
        int page,
        @Schema(description = "ページ総数")
        int totalPages,
        @Schema(description = "検索条件に一致するアイテム数")
        long totalElements) {
}
