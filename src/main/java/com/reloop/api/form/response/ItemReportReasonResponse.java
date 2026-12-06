package com.reloop.api.form.response;

/**
 * 出品通報の理由選択肢
 *
 * @param id 理由コード
 * @param label 理由の表示名
 */
public record ItemReportReasonResponse(String id, String label) {
}
