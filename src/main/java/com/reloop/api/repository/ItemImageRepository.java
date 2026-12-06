package com.reloop.api.repository;

import java.util.List;

import com.reloop.api.entity.ItemImage;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * 出品画像リポジトリ
 */
public interface ItemImageRepository extends JpaRepository<ItemImage, Long> {

    /**
     * 出品画像の取得
     * 指定した出品の画像を表示順で取得する。
     *
     * @param listingId 出品の内部 ID
     * @return 表示順の画像
     */
    List<ItemImage> findByListingIdOrderBySortOrder(Long listingId);

    /**
     * 完了画面用の出品画像の取得
     * 指定した出品の先頭二枚を表示順で取得する。
     *
     * @param listingId 出品の内部 ID
     * @return 完了画面用の画像
     */
    List<ItemImage> findTop2ByListingIdOrderBySortOrder(Long listingId);
}
