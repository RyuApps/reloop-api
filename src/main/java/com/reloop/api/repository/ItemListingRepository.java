package com.reloop.api.repository;

import java.util.Optional;

import com.reloop.api.entity.ItemListing;
import com.reloop.api.form.response.OwnedItemListingResponse;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * 出品情報リポジトリ
 */
public interface ItemListingRepository extends JpaRepository<ItemListing, Long> {

    /**
     * 自分の出品一覧の取得
     * 出品者のアイテムをメイン画像付きで新着順に返す。
     *
     * @param sellerId 出品者の内部 ID
     * @param status 絞り込む出品状態。すべての場合は null。
     * @param pageable ページ条件
     * @return 出品者の出品ページ
     */
    @Query(value = """
            SELECT new com.reloop.api.form.response.OwnedItemListingResponse(
                listing.uid, listing.title, listing.category, listing.tradeType,
                listing.area, listing.status, image.imageUrl, listing.publishedAt)
            FROM ItemListing listing
            LEFT JOIN ItemImage image ON image.listingId = listing.id AND image.sortOrder = 0
            WHERE listing.sellerId = :sellerId AND (:status IS NULL OR listing.status = :status)
            ORDER BY listing.publishedAt DESC, listing.id DESC
            """, countQuery = """
            SELECT COUNT(listing)
            FROM ItemListing listing
            WHERE listing.sellerId = :sellerId AND (:status IS NULL OR listing.status = :status)
            """)
    Page<OwnedItemListingResponse> findOwnedListings(
            @Param("sellerId") Long sellerId, @Param("status") String status, Pageable pageable);

    /**
     * 編集対象の取得
     * 公開 UID と出品者を指定して出品を取得する。
     *
     * @param uid 出品の公開 UID
     * @param sellerId 出品者の内部 ID
     * @return 該当する出品
     */
    Optional<ItemListing> findByUidAndSellerId(String uid, Long sellerId);

    /**
     * 編集対象のロック
     * 同じ出品の画像更新が重ならないように行をロックする。
     *
     * @param uid 出品の公開 UID
     * @param sellerId 出品者の内部 ID
     * @return 該当する出品
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<ItemListing> findLockedByUidAndSellerId(String uid, Long sellerId);
}
