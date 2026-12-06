package com.reloop.api.service;

import java.util.List;

import com.reloop.api.common.ApiException;
import com.reloop.api.common.ErrorCode;
import com.reloop.api.common.enums.ItemListingStatus;
import com.reloop.api.entity.ItemListing;
import com.reloop.api.entity.UserEntity;
import com.reloop.api.form.response.PublishedItemResponse;
import com.reloop.api.repository.ItemFavoriteRepository;
import com.reloop.api.repository.ItemListingRepository;
import com.reloop.api.repository.UserRepository;
import com.reloop.api.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * お気に入りサービス
 */
@Service
@RequiredArgsConstructor
public class ItemFavoriteService {

    /** お気に入りリポジトリ */
    private final ItemFavoriteRepository favoriteRepository;

    /** 出品情報リポジトリ */
    private final ItemListingRepository listingRepository;

    /** ユーザーリポジトリ */
    private final UserRepository userRepository;

    /** 認証済みユーザー情報 */
    private final CurrentUser currentUser;

    /**
     * お気に入り一覧の取得
     * ログイン中のアカウントが登録した公開アイテムを取得する。
     *
     * @return お気に入りの公開アイテム
     */
    @Transactional(readOnly = true)
    public List<PublishedItemResponse> list() {

        return favoriteRepository.findPublishedFavorites(requireAccountId());
    }

    /**
     * お気に入りの登録
     * 有効な出品者の公開アイテムを登録する。
     *
     * @param uid 出品の公開 UID
     * @return 登録済みの場合は true
     */
    @Transactional
    public boolean add(String uid) {

        Long accountId = requireAccountId();
        ItemListing listing = listingRepository.findByUidAndStatus(uid, ItemListingStatus.PUBLISHED.getCode())
                .orElseThrow(() -> new ApiException(ErrorCode.RESOURCE_NOT_FOUND));
        userRepository.findById(listing.getSellerId())
                .filter(seller -> "ACTIVE".equals(seller.getStatus()))
                .orElseThrow(() -> new ApiException(ErrorCode.RESOURCE_NOT_FOUND));

        favoriteRepository.add(accountId, listing.getId());

        return true;
    }

    /**
     * お気に入りの解除
     * 現在のアカウントの登録だけを解除する。
     *
     * @param uid 出品の公開 UID
     * @return 未登録の場合は false
     */
    @Transactional
    public boolean remove(String uid) {

        favoriteRepository.remove(requireAccountId(), uid);

        return false;
    }

    /**
     * 利用可能なアカウントの取得
     * 認証情報に対応する有効なアカウントの内部 ID を返す。
     *
     * @return アカウントの内部 ID
     */
    private Long requireAccountId() {

        UserEntity account = userRepository.findByFirebaseUid(currentUser.requireIdentity().uid())
                .orElseThrow(() -> new ApiException(ErrorCode.ACCOUNT_NOT_REGISTERED));
        if (!"ACTIVE".equals(account.getStatus())) {
            throw new ApiException(ErrorCode.ACCOUNT_UNAVAILABLE);
        }

        return account.getId();
    }
}
