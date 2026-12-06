package com.reloop.api.form.response;

/**
 * 取引一覧の絞り込み選択肢
 *
 * @param id 区分コード
 * @param label 区分名
 */
public record ItemTransactionSectionResponse(String id, String label) {
}
