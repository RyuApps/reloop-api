package com.reloop.api.form.response;

import java.util.List;

/**
 * 自分の出品一覧ページ
 *
 * @param items 現在のページの出品
 * @param page 現在のページ番号（1 始まり）
 * @param totalPages ページ総数
 * @param totalElements 絞り込み条件に一致する出品総数
 */
public record OwnedItemListingPageResponse(
        List<OwnedItemListingResponse> items,
        int page,
        int totalPages,
        long totalElements) {
}
