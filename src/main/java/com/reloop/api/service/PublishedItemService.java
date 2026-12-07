package com.reloop.api.service;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import com.reloop.api.common.ApiException;
import com.reloop.api.common.ErrorCode;
import com.reloop.api.common.enums.ItemCategory;
import com.reloop.api.common.enums.ItemListingStatus;
import com.reloop.api.entity.ItemListing;
import com.reloop.api.entity.ItemTransaction;
import com.reloop.api.entity.UserEntity;
import com.reloop.api.form.response.ItemListingImageResponse;
import com.reloop.api.form.response.PublishedItemDetailResponse;
import com.reloop.api.form.response.PublishedItemPageResponse;
import com.reloop.api.repository.ItemFavoriteRepository;
import com.reloop.api.repository.ItemImageRepository;
import com.reloop.api.repository.ItemListingRepository;
import com.reloop.api.repository.ItemTransactionRepository;
import com.reloop.api.repository.UserRepository;
import com.reloop.api.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 公開アイテムサービス
 */
@Service
@RequiredArgsConstructor
public class PublishedItemService {

    /** 出品情報リポジトリ */
    private final ItemListingRepository listingRepository;

    /** 出品画像リポジトリ */
    private final ItemImageRepository imageRepository;

    /** お気に入りリポジトリ */
    private final ItemFavoriteRepository favoriteRepository;

    /** 取引情報リポジトリ */
    private final ItemTransactionRepository transactionRepository;

    /** ユーザーリポジトリ */
    private final UserRepository userRepository;

    /** 認証済みユーザー情報 */
    private final CurrentUser currentUser;

    /** 検索結果のページサイズ */
    private static final int PAGE_SIZE = 12;

    /** 取引種別コード */
    private static final Set<String> TRADE_TYPES = Set.of("gift", "exchange");

    /**
     * 公開アイテムの検索
     * 検索条件と並び順を検証し、公開中のアイテムをページ単位で取得する。
     *
     * @param keyword アイテム名またはエリアの検索語
     * @param category カテゴリーコード
     * @param area 公開エリアまたは受け渡し先の都道府県
     * @param tradeType 取引種別
     * @param order 並び順
     * @param page ページ番号（1 始まり）
     * @return 公開中のアイテムの検索結果
     */
    @Transactional(readOnly = true)
    public PublishedItemPageResponse search(String keyword, String category, String area, String tradeType,
            String order, int page) {

        if (keyword.length() > 100 || area.length() > 64 || page < 1 || page - 1 > Integer.MAX_VALUE / PAGE_SIZE
                || (!category.isEmpty() && Arrays.stream(ItemCategory.values())
                        .noneMatch(option -> option.getCode().equals(category)))
                || (!tradeType.isEmpty() && !TRADE_TYPES.contains(tradeType))
                || (!"newest".equals(order) && !"oldest".equals(order))) {
            throw new ApiException(ErrorCode.VALIDATION_FAILED);
        }

        Sort.Direction direction = "oldest".equals(order) ? Sort.Direction.ASC : Sort.Direction.DESC;
        var result = listingRepository.searchPublished(keyword.strip().toLowerCase(Locale.ROOT), category, area,
                tradeType, PageRequest.of(page - 1, PAGE_SIZE, Sort.by(direction, "publishedAt", "id")));

        return new PublishedItemPageResponse(result.getContent(), page, result.getTotalPages(), result.getTotalElements());
    }

    /**
     * 公開アイテム詳細の取得
     * 公開中のアイテムと、有効な出品者の公開プロフィールを取得し、本人以外の閲覧を記録する。
     *
     * @param uid 出品の公開 UID
     * @return 公開アイテムの詳細
     */
    @Transactional
    public PublishedItemDetailResponse getDetail(String uid) {

        ItemListing listing = listingRepository.findByUidAndStatus(uid, ItemListingStatus.PUBLISHED.getCode())
                .orElseThrow(() -> new ApiException(ErrorCode.RESOURCE_NOT_FOUND));
        UserEntity seller = userRepository.findById(listing.getSellerId())
                .filter(user -> "ACTIVE".equals(user.getStatus()))
                .orElseThrow(() -> new ApiException(ErrorCode.RESOURCE_NOT_FOUND));
        boolean ownListing = currentUser.requireIdentity().uid().equals(seller.getFirebaseUid());
        if (!ownListing && listingRepository.incrementViewCount(listing.getId()) == 0) {
            throw new ApiException(ErrorCode.RESOURCE_NOT_FOUND);
        }

        return toDetail(listing, seller, ownListing, true, !ownListing);
    }

    /**
     * 取引対象アイテムの詳細取得
     * 当事者が取引に含まれるアイテムを確認できるようにする。
     *
     * @param transaction 参加を確認済みの取引
     * @param uid 出品の公開 UID
     * @param viewerId 閲覧者の内部 ID
     * @return 取引対象アイテムの詳細
     */
    public PublishedItemDetailResponse getTransactionItemDetail(ItemTransaction transaction, String uid, Long viewerId) {

        Long offeredId = transaction.getOfferedListingId();
        List<Long> listingIds = offeredId == null ? List.of(transaction.getListingId())
                : List.of(transaction.getListingId(), offeredId);
        ItemListing listing = listingRepository.findByUidAndIdIn(uid, listingIds)
                .orElseThrow(() -> new ApiException(ErrorCode.RESOURCE_NOT_FOUND));
        boolean published = ItemListingStatus.PUBLISHED.getCode().equals(listing.getStatus());
        if (!published && (!Set.of("approved", "completed").contains(transaction.getStatus())
                || !Set.of(ItemListingStatus.RESERVED.getCode(), ItemListingStatus.COMPLETED.getCode()).contains(listing.getStatus()))) {
            throw new ApiException(ErrorCode.RESOURCE_NOT_FOUND);
        }

        UserEntity seller = userRepository.findById(listing.getSellerId())
                .orElseThrow(() -> new ApiException(ErrorCode.RESOURCE_NOT_FOUND));

        boolean ownListing = viewerId.equals(seller.getId());
        boolean sellerActive = "ACTIVE".equals(seller.getStatus());
        boolean canContactSeller = !ownListing && sellerActive && !"completed".equals(transaction.getStatus());

        return toDetail(listing, seller, ownListing, published && sellerActive, canContactSeller);
    }

    /**
     * アイテム詳細の組み立て
     * 出品の画像と公開プロフィールの表示項目を詳細に含める。
     *
     * @param listing 出品情報
     * @param seller 出品者情報
     * @param ownListing 閲覧者自身の出品かどうか
     * @param published 公開中の出品として操作できるかどうか
     * @param canContactSeller 出品者に問い合わせできるかどうか
     * @return アイテム詳細
     */
    private PublishedItemDetailResponse toDetail(ItemListing listing, UserEntity seller, boolean ownListing,
            boolean published, boolean canContactSeller) {

        var images = imageRepository.findByListingIdOrderBySortOrder(listing.getId()).stream()
                .map(image -> new ItemListingImageResponse(image.getUid(), image.getImageUrl()))
                .toList();
        long viewCount = listingRepository.findViewCount(listing.getId());
        long favoriteCount = favoriteRepository.countByListingId(listing.getId());
        long activeListingCount = listingRepository.countBySellerIdAndStatus(
                seller.getId(), ItemListingStatus.PUBLISHED.getCode());
        long completedTradeCount = transactionRepository.countCompletedTransactions(seller.getId());

        return new PublishedItemDetailResponse(listing.getUid(), listing.getTitle(), listing.getArea(),
                listing.getCategory(), listing.getCondition(), listing.getDescription(), listing.getTradeType(),
                listing.getExchangePreference(), listing.getHandoverMethod(), listing.getHandoverDetails(),
                listing.getShippingFee(), seller.getUid(), seller.getUsername(), seller.getArea(),
                activeListingCount, completedTradeCount, seller.getAvatarUrl(), listing.getPublishedAt(),
                viewCount, favoriteCount, ownListing, published, canContactSeller, images);
    }
}
