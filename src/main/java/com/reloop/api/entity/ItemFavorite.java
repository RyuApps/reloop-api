package com.reloop.api.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * アイテムのお気に入り
 */
@Entity
@Table(name = "item_favorite")
public class ItemFavorite {

    /** 内部主キー */
    @Id
    private Long id;

    /** 登録したユーザーの内部 ID */
    @Column(name = "user_id")
    private Long userId;

    /** 対象出品の内部 ID */
    @Column(name = "listing_id")
    private Long listingId;
}
