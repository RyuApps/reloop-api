package com.reloop.api.form.response;

import java.util.List;

/**
 * 出品者の公開出品一覧
 *
 * @param items 選択した状態の出品
 * @param totalElements 選択した状態の出品総数
 * @param totalPages 選択した状態の総ページ数
 */
public record SellerListingsResponse(
        List<OwnedItemListingResponse> items,
        long totalElements,
        int totalPages) {
}
