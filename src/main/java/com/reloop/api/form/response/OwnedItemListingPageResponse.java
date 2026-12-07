package com.reloop.api.form.response;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 自分の出品一覧ページ
 *
 * @param items 現在のページの出品
 * @param page 現在のページ番号（1 始まり）
 * @param totalPages ページ総数
 * @param totalElements 絞り込み条件に一致する出品総数
 */
public record OwnedItemListingPageResponse(
        @Schema(description = "現在のページの出品")
        List<OwnedItemListingResponse> items,
        @Schema(description = "現在のページ番号（1 始まり）")
        int page,
        @Schema(description = "ページ総数")
        int totalPages,
        @Schema(description = "絞り込み条件に一致する出品総数")
        long totalElements) {
}
