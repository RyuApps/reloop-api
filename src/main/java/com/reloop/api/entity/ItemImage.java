package com.reloop.api.entity;

import java.time.OffsetDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 出品画像
 */
@Entity
@Table(name = "item_image")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ItemImage {

    /**
     * 内部主キー
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 画像の公開 UID
     */
    @Column(length = 16, nullable = false)
    private String uid;

    /**
     * 出品の内部 ID
     */
    @Column(name = "listing_id", nullable = false)
    private Long listingId;

    /**
     * 画像の公開 URL
     */
    @Column(name = "image_url", length = 512, nullable = false)
    private String imageUrl;

    /**
     * 画像の表示順
     */
    @Column(name = "sort_order", nullable = false)
    private Integer sortOrder;

    /**
     * 画像の最終更新日時
     */
    @Column(name = "updated_at", insertable = false)
    private OffsetDateTime updatedAt;

    /**
     * 出品画像の作成
     * 登録する項目を保持する。
     *
     * @param uid 画像の公開 UID
     * @param listingId 出品の内部 ID
     * @param imageUrl 画像の公開 URL
     * @param sortOrder 画像の表示順
     */
    public ItemImage(
            String uid,
            Long listingId,
            String imageUrl,
            Integer sortOrder) {

        this.uid = uid;
        this.listingId = listingId;
        this.imageUrl = imageUrl;
        this.sortOrder = sortOrder;
    }

    /**
     * 画像の並べ替え
     * 表示順と更新日時を反映する。
     *
     * @param order 画像の表示順
     */
    public void moveTo(int order) {

        this.sortOrder = order;
        this.updatedAt = OffsetDateTime.now();
    }
}
