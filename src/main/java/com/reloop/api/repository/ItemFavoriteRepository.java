package com.reloop.api.repository;

import java.util.List;

import com.reloop.api.entity.ItemFavorite;
import com.reloop.api.form.response.PublishedItemResponse;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

/**
 * お気に入りリポジトリ
 */
public interface ItemFavoriteRepository extends Repository<ItemFavorite, Long> {

    /**
     * お気に入り数の取得
     * 出品に対する現在のお気に入り登録数を返す。
     *
     * @param listingId 出品の内部 ID
     * @return お気に入り登録数
     */
    long countByListingId(Long listingId);

    /**
     * お気に入り一覧の取得
     * 現在公開されている出品を登録日時の新しい順に取得する。
     *
     * @param userId 閲覧者の内部 ID
     * @return お気に入りの公開アイテム
     */
    @Query("""
            SELECT new com.reloop.api.form.response.PublishedItemResponse(
                listing.uid, listing.title, listing.category, listing.area, listing.tradeType, image.imageUrl,
                seller.username, seller.avatarUrl, listing.publishedAt)
            FROM ItemFavorite favorite
            JOIN ItemListing listing ON listing.id = favorite.listingId
            JOIN UserEntity seller ON seller.id = listing.sellerId AND seller.status = 'ACTIVE'
            LEFT JOIN ItemImage image ON image.listingId = listing.id AND image.sortOrder = 0
            WHERE favorite.userId = :userId AND listing.status = 'published'
            ORDER BY favorite.id DESC
            """)
    List<PublishedItemResponse> findPublishedFavorites(@Param("userId") Long userId);

    /**
     * お気に入りの登録
     * 同じ出品の再登録は既存の登録を維持する。
     *
     * @param userId 登録者の内部 ID
     * @param listingId 出品の内部 ID
     */
    @Modifying
    @Query(value = """
            INSERT INTO item_favorite (user_id, listing_id)
            VALUES (:userId, :listingId)
            ON CONFLICT (user_id, listing_id) DO NOTHING
            """, nativeQuery = true)
    void add(@Param("userId") Long userId, @Param("listingId") Long listingId);

    /**
     * お気に入りの解除
     * 出品の公開状態にかかわらず本人の登録を削除する。
     *
     * @param userId 登録者の内部 ID
     * @param uid 出品の公開 UID
     */
    @Modifying
    @Query(value = """
            DELETE FROM item_favorite
            WHERE user_id = :userId AND listing_id = (SELECT id FROM item_listing WHERE uid = :uid)
            """, nativeQuery = true)
    void remove(@Param("userId") Long userId, @Param("uid") String uid);
}
