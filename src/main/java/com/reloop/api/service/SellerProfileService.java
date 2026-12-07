package com.reloop.api.service;

import com.reloop.api.common.ApiException;
import com.reloop.api.common.ErrorCode;
import com.reloop.api.common.enums.ItemListingStatus;
import com.reloop.api.entity.UserEntity;
import com.reloop.api.form.response.SellerListingsResponse;
import com.reloop.api.form.response.SellerProfileResponse;
import com.reloop.api.repository.ItemListingRepository;
import com.reloop.api.repository.ItemTransactionRepository;
import com.reloop.api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 出品者プロフィールの参照サービス
 */
@Service
@RequiredArgsConstructor
public class SellerProfileService {

    /** ユーザーリポジトリ */
    private final UserRepository userRepository;

    /** 出品情報リポジトリ */
    private final ItemListingRepository listingRepository;

    /** 取引情報リポジトリ */
    private final ItemTransactionRepository transactionRepository;

    /** 一覧のページサイズ */
    private static final int PAGE_SIZE = 12;

    /** JPA のオフセットで指定できる最大ページ番号 */
    private static final int MAX_PAGE = Integer.MAX_VALUE / PAGE_SIZE + 1;

    /**
     * 出品者プロフィールの取得
     * 有効な出品者の公開情報と取引実績を返す。
     *
     * @param uid 出品者の公開 UID
     * @return 出品者の公開プロフィール
     */
    @Transactional(readOnly = true)
    public SellerProfileResponse getProfile(String uid) {

        UserEntity seller = findActiveSeller(uid);
        long activeCount = listingRepository.countBySellerIdAndStatus(
                seller.getId(), ItemListingStatus.PUBLISHED.getCode());
        long completedTradeCount = transactionRepository.countCompletedTransactions(seller.getId());

        return new SellerProfileResponse(seller.getUid(), seller.getUsername(), seller.getArea(), seller.getAvatarUrl(),
                seller.getBio(), activeCount, completedTradeCount);
    }

    /**
     * 出品者の出品一覧取得
     * 指定された公開状態の出品をページ単位で返す。
     *
     * @param uid 出品者の公開 UID
     * @param status 対象の出品状態
     * @param page ページ番号（1 始まり）
     * @return 出品一覧とページ情報
     */
    @Transactional(readOnly = true)
    public SellerListingsResponse getListings(String uid, String status, int page) {

        if (page < 1 || page > MAX_PAGE || (!ItemListingStatus.PUBLISHED.getCode().equals(status)
                && !ItemListingStatus.COMPLETED.getCode().equals(status))) {
            throw new ApiException(ErrorCode.VALIDATION_FAILED);
        }

        UserEntity seller = findActiveSeller(uid);
        var listings = listingRepository.findOwnedListings(seller.getId(), status, PageRequest.of(page - 1, PAGE_SIZE));
        return new SellerListingsResponse(listings.getContent(), listings.getTotalElements(), listings.getTotalPages());
    }

    /**
     * 公開対象の出品者の取得
     * 有効なアカウントに参照を限定する。
     *
     * @param uid 出品者の公開 UID
     * @return 有効な出品者
     */
    private UserEntity findActiveSeller(String uid) {

        return userRepository.findByUid(uid)
                .filter(user -> "ACTIVE".equals(user.getStatus()))
                .orElseThrow(() -> new ApiException(ErrorCode.RESOURCE_NOT_FOUND));
    }
}
