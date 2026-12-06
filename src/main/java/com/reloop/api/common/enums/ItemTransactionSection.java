package com.reloop.api.common.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 取引一覧の絞り込み区分
 */
@Getter
@RequiredArgsConstructor
public enum ItemTransactionSection {

    ALL("all", "すべて"),
    INCOMING("incoming", "届いた申請"),
    OUTGOING("outgoing", "送った申請"),
    HISTORY("history", "取引履歴");

    /** API で使用する区分コード */
    private final String code;

    /** 一覧に表示する区分名 */
    private final String label;
}
