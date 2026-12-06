package com.reloop.api.common.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 出品状態の絞り込み条件
 */
@Getter
@RequiredArgsConstructor
public enum ItemListingStatus {

    ALL("all", "すべて"),
    PUBLISHED("published", "出品中"),
    RESERVED("reserved", "取引中"),
    COMPLETED("completed", "取引完了"),
    WITHDRAWN("withdrawn", "取り消し済み");

    /**
     * API で使用するコード
     */
    private final String code;

    /**
     * 出品状態の表示名
     */
    private final String label;
}
