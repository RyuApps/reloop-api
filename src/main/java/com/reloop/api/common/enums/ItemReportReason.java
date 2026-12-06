package com.reloop.api.common.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 出品を通報する理由
 */
@Getter
@RequiredArgsConstructor
public enum ItemReportReason {

    PROHIBITED_ITEM("prohibited-item", "禁止されているアイテム"),
    MISLEADING_LISTING("misleading-listing", "説明や画像が実際と異なる"),
    SPAM_OR_SCAM("spam-or-scam", "迷惑行為や詐欺の疑い"),
    INAPPROPRIATE_CONTENT("inappropriate-content", "不適切な内容"),
    OTHER("other", "その他");

    /** API と保存時に使用する理由コード */
    private final String code;

    /** 選択肢の表示名 */
    private final String label;
}
