package com.reloop.api.form.response;

/**
 * 出品状態の絞り込み選択肢
 *
 * @param id 出品状態のコード
 * @param label 出品状態の表示名
 */
public record ItemListingStatusFilterResponse(String id, String label) {
}
