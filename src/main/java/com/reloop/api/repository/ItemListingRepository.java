package com.reloop.api.repository;

import java.util.List;
import java.util.Optional;

import com.reloop.api.entity.ItemListing;
import com.reloop.api.form.response.ItemApplicationOfferResponse;
import com.reloop.api.form.response.OwnedItemListingResponse;
import com.reloop.api.form.response.PublishedItemResponse;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * 出品情報リポジトリ
 */
public interface ItemListingRepository extends JpaRepository<ItemListing, Long> {

    /**
     * 閲覧数の加算
     * 公開中の出品の閲覧数を一件加算する。
     *
     * @param listingId 出品の内部 ID
     * @return 更新した出品数
     */
    @Modifying
    @Query(value = """
            UPDATE item_listing SET view_count = view_count + 1
            WHERE id = :listingId AND status = 'published'
            """, nativeQuery = true)
    int incrementViewCount(@Param("listingId") Long listingId);

    /**
     * 閲覧数の取得
     * 出品に記録された現在の閲覧数を返す。
     *
     * @param listingId 出品の内部 ID
     * @return アイテムの閲覧数
     */
    @Query(value = "SELECT view_count FROM item_listing WHERE id = :listingId", nativeQuery = true)
    long findViewCount(@Param("listingId") Long listingId);

    /**
     * 出品数の取得
     * 指定した出品者と状態に一致する出品数を返す。
     *
     * @param sellerId 出品者の内部 ID
     * @param status 出品状態
     * @return 出品数
     */
    long countBySellerIdAndStatus(Long sellerId, String status);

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
     * 公開アイテムの検索
     * 有効な出品者の公開中の出品を検索する。
     *
     * @param keyword アイテム名またはエリアの検索語
     * @param category カテゴリーコード
     * @param area 公開エリア
     * @param tradeType 取引種別
     * @param pageable ページと並び順
     * @return 公開アイテムの検索結果
     */
    @Query(value = """
            SELECT new com.reloop.api.form.response.PublishedItemResponse(
                listing.uid, listing.title, listing.category, listing.area, listing.tradeType, image.imageUrl,
                seller.username, seller.avatarUrl, listing.publishedAt)
            FROM ItemListing listing
            JOIN UserEntity seller ON seller.id = listing.sellerId AND seller.status = 'ACTIVE'
            LEFT JOIN ItemImage image ON image.listingId = listing.id AND image.sortOrder = 0
            WHERE listing.status = 'published'
                AND (:keyword = '' OR LOCATE(:keyword, LOWER(listing.title)) > 0 OR LOCATE(:keyword, LOWER(listing.area)) > 0)
                AND (:category = '' OR listing.category = :category)
                AND (:area = '' OR listing.area = :area)
                AND (:tradeType = '' OR listing.tradeType = :tradeType)
            """, countQuery = """
            SELECT COUNT(listing)
            FROM ItemListing listing
            JOIN UserEntity seller ON seller.id = listing.sellerId AND seller.status = 'ACTIVE'
            WHERE listing.status = 'published'
                AND (:keyword = '' OR LOCATE(:keyword, LOWER(listing.title)) > 0 OR LOCATE(:keyword, LOWER(listing.area)) > 0)
                AND (:category = '' OR listing.category = :category)
                AND (:area = '' OR listing.area = :area)
                AND (:tradeType = '' OR listing.tradeType = :tradeType)
            """)
    Page<PublishedItemResponse> searchPublished(
            @Param("keyword") String keyword,
            @Param("category") String category,
            @Param("area") String area,
            @Param("tradeType") String tradeType,
            Pageable pageable);

    /**
     * 公開エリアの取得
     * 有効な出品者の公開中の出品に設定されたエリアを取得する。
     *
     * @return 重複のない公開エリア
     */
    @Query("""
            SELECT DISTINCT listing.area
            FROM ItemListing listing
            JOIN UserEntity seller ON seller.id = listing.sellerId AND seller.status = 'ACTIVE'
            WHERE listing.status = 'published'
            ORDER BY listing.area
            """)
    List<String> findPublishedAreas();

    /**
     * 公開アイテムの取得
     * 公開 UID と公開状態で出品を取得する。
     *
     * @param uid 出品の公開 UID
     * @param status 出品の公開状態
     * @return 該当する出品
     */
    Optional<ItemListing> findByUidAndStatus(String uid, String status);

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

    /**
     * 交換品候補の取得
     * 申請者の公開中の出品を新着順に返す。
     *
     * @param sellerId 申請者の内部 ID
     * @param status 公開状態
     * @return 選択できる交換品
     */
    @Query("""
            SELECT new com.reloop.api.form.response.ItemApplicationOfferResponse(listing.uid, listing.title)
            FROM ItemListing listing
            WHERE listing.sellerId = :sellerId AND listing.status = :status
            ORDER BY listing.publishedAt DESC, listing.id DESC
            """)
    List<ItemApplicationOfferResponse> findApplicationOffers(@Param("sellerId") Long sellerId,
            @Param("status") String status);

    /**
     * 公開 UID による出品のロック
     * 出品編集や取り消しとの競合を防ぐため内部 ID 順でロックする。
     *
     * @param uids 対象出品の公開 UID
     * @return ロックした出品
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT listing FROM ItemListing listing WHERE listing.uid IN :uids ORDER BY listing.id")
    List<ItemListing> findLockedByUids(@Param("uids") List<String> uids);

    /**
     * 取引対象の出品のロック
     * 申請時と同じ内部 ID 順で更新対象をロックする。
     *
     * @param ids 申請対象と交換品の内部 ID
     * @return ロックした出品
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT listing FROM ItemListing listing WHERE listing.id IN :ids ORDER BY listing.id")
    List<ItemListing> findLockedForTransaction(@Param("ids") List<Long> ids);
}
