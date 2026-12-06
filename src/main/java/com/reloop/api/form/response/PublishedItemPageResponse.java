package com.reloop.api.form.response;

import java.util.List;

/**
 * 公開アイテムの検索結果
 *
 * @param items 現在のページのアイテム
 * @param areas 選択可能な公開エリア
 * @param page 現在のページ番号（1 始まり）
 * @param totalPages ページ総数
 * @param totalElements 検索条件に一致するアイテム数
 */
public record PublishedItemPageResponse(
        List<PublishedItemResponse> items,
        List<String> areas,
        int page,
        int totalPages,
        long totalElements) {
}
