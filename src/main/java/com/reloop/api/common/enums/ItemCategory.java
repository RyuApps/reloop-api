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
    STORAGE("storage", "収納用品"),
    KITCHEN("kitchen", "キッチン用品・食器"),
    BATH_LAUNDRY("bath-laundry", "バス・洗濯用品"),
    BEDDING("bedding", "寝具"),
    INTERIOR("interior", "インテリア・照明"),
    OFFICE_SUPPLIES("office-supplies", "文房具・オフィス用品"),
    CLOTHING("clothing", "衣類"),
    SHOES("shoes", "靴"),
    BAGS_ACCESSORIES("bags-accessories", "バッグ・アクセサリー"),
    BABY_KIDS("baby-kids", "ベビー・キッズ用品"),
    TOYS("toys", "おもちゃ・ぬいぐるみ"),
    BOOKS("books", "本・雑誌"),
    GAMES_MEDIA("games-media", "ゲーム・CD・DVD"),
    COMPUTERS("computers", "パソコン・周辺機器"),
    PHONES_TABLETS("phones-tablets", "スマートフォン・タブレット"),
    CAMERAS_AUDIO("cameras-audio", "カメラ・オーディオ"),
    MUSICAL_INSTRUMENTS("musical-instruments", "楽器"),
    SPORTS_OUTDOORS("sports-outdoors", "スポーツ・アウトドア"),
    BICYCLES("bicycles", "自転車・自転車用品"),
    DIY_TOOLS("diy-tools", "工具・DIY用品"),
    GARDENING("gardening", "園芸用品・観葉植物"),
    PET_SUPPLIES("pet-supplies", "ペット用品"),
    CRAFTS("crafts", "手芸・画材"),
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
