package com.reloop.api.common.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * アイテムカテゴリー
 */
@Getter
@RequiredArgsConstructor
public enum ItemCategory {

    FURNITURE("furniture", "家具"),
    APPLIANCES("appliances", "家電"),
    HOUSEHOLD("household", "生活雑貨"),
    OTHER("other", "その他");

    /**
     * API とデータベースで使用するコード
     */
    private final String code;

    /**
     * カテゴリー表示名
     */
    private final String label;
}
