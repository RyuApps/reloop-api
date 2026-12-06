package com.reloop.api.form.response;

import java.util.List;

/**
 * 取引一覧ページ
 *
 * @param items 現在のページの取引
 * @param page ページ番号（1 始まり）
 * @param totalPages ページ総数
 * @param totalElements 対象となる取引の総数
 */
public record ItemTransactionPageResponse(
        List<ItemTransactionResponse> items, int page, int totalPages, long totalElements) {
}
