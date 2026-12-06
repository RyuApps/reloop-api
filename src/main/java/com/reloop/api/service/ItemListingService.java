package com.reloop.api.service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import com.reloop.api.common.ApiException;
import com.reloop.api.common.ErrorCode;
import com.reloop.api.common.enums.ItemCategory;
import com.reloop.api.common.enums.ItemListingStatus;
import com.reloop.api.entity.ItemImage;
import com.reloop.api.entity.ItemListing;
import com.reloop.api.entity.UserEntity;
import com.reloop.api.form.request.ItemListingRequest;
import com.reloop.api.form.response.ItemListingResponse;
import com.reloop.api.form.response.OwnedItemListingPageResponse;
import com.reloop.api.repository.ItemImageRepository;
import com.reloop.api.repository.ItemListingRepository;
import com.reloop.api.repository.UserRepository;
import com.reloop.api.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.exception.SdkException;

/**
 * 出品サービス
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ItemListingService {

    /** 認証済みユーザー情報 */
    private final CurrentUser currentUser;

    /** ユーザーリポジトリ */
    private final UserRepository userRepository;

    /** 出品情報リポジトリ */
    private final ItemListingRepository listingRepository;

    /** 出品画像リポジトリ */
    private final ItemImageRepository imageRepository;

    /** R2 オブジェクト保管 */
    private final R2ObjectStorage storage;

    /** 自分の出品一覧のページサイズ */
    private static final int PAGE_SIZE = 10;

    /** 登録できる画像枚数の上限 */
    private static final int MAX_IMAGES = 6;

    /** 公開エリアの最大文字数 */
    private static final int MAX_AREA_LENGTH = 64;

    /** 出品画像の最大辺 */
    private static final int MAX_IMAGE_EDGE = 1600;

    /** 公開 UID の長さ */
    private static final int UID_LENGTH = 16;

    /** アイテムの状態コード */
    private static final Set<String> CONDITIONS = Set.of("new", "like-new", "good", "fair", "poor");

    /** 取引種別コード */
    private static final Set<String> TRADE_TYPES = Set.of("gift", "exchange");

    /** 送料負担コード */
    private static final Set<String> SHIPPING_FEES = Set.of("prepaid", "collect", "discuss");

    /**
     * アイテムの公開
     * 出品者を確認し、画像の順序を保ったまま出品を登録する。
     *
     * @param request 出品内容
     * @param images 表示順の画像
     * @return 出品結果
     */
    @Transactional
    public ItemListingResponse publish(ItemListingRequest request, List<MultipartFile> images) {

        UserEntity seller = requireSeller();

        String uid = newUid();
        ItemListing listing = createListing(uid, seller, request);
        if (images.isEmpty() || images.size() > MAX_IMAGES) {
            throw new ApiException(ErrorCode.ITEM_IMAGE_INVALID);
        }
        List<byte[]> contents = images.stream()
                .map(image -> JpegImages.normalize(image, MAX_IMAGE_EDGE, false, ErrorCode.ITEM_IMAGE_INVALID))
                .toList();
        listingRepository.save(listing);
        storeImages(uid, listing.getId(), contents);

        return new ItemListingResponse(uid);
    }

    /**
     * 自分の出品一覧の取得
     * ログイン中の出品者のアイテムを状態で絞り込み、10 件ずつ取得する。
     *
     * @param status 出品状態の絞り込み条件
     * @param page ページ番号（1 始まり）
     * @return 自分の出品一覧ページ
     */
    @Transactional(readOnly = true)
    public OwnedItemListingPageResponse listMine(String status, int page) {

        if (page < 1 || page - 1 > Integer.MAX_VALUE / PAGE_SIZE) {
            throw new ApiException(ErrorCode.VALIDATION_FAILED);
        }

        ItemListingStatus filter = Arrays.stream(ItemListingStatus.values())
                .filter(option -> option.getCode().equals(status))
                .findFirst()
                .orElseThrow(() -> new ApiException(ErrorCode.VALIDATION_FAILED));
        String selectedStatus = filter == ItemListingStatus.ALL ? null : filter.getCode();
        var listings = listingRepository.findOwnedListings(
                requireSeller().getId(), selectedStatus, PageRequest.of(page - 1, PAGE_SIZE));

        return new OwnedItemListingPageResponse(listings.getContent(), page,
                listings.getTotalPages(), listings.getTotalElements());
    }

    /**
     * 出品者の確認
     * 認証済みの利用可能なアカウントを取得する。
     *
     * @return ログイン中の出品者
     */
    private UserEntity requireSeller() {

        UserEntity seller = userRepository.findByFirebaseUid(currentUser.requireIdentity().uid())
                .orElseThrow(() -> new ApiException(ErrorCode.ACCOUNT_NOT_REGISTERED));
        if (!"ACTIVE".equals(seller.getStatus())) {
            throw new ApiException(ErrorCode.ACCOUNT_UNAVAILABLE);
        }

        return seller;
    }

    /**
     * 出品項目の検証
     * 取引種別と受け渡し方法に応じて公開項目を組み立てる。
     *
     * @param uid 出品の公開 UID
     * @param seller 出品者
     * @param request 出品内容
     * @return 登録する出品
     */
    private ItemListing createListing(String uid, UserEntity seller, ItemListingRequest request) {

        String title = text(request.title());
        String description = text(request.description());
        String type = request.tradeType();
        String method = request.handoverMethod();
        boolean exchange = "exchange".equals(type);
        boolean inPerson = "in-person".equals(method);
        if (title == null || description == null || !TRADE_TYPES.contains(type)
                || !CONDITIONS.contains(request.condition())
                || Arrays.stream(ItemCategory.values()).noneMatch(category -> category.getCode().equals(request.category()))
                || (!inPerson && !"shipping".equals(method))) {
            throw new ApiException(ErrorCode.VALIDATION_FAILED);
        }

        String prefecture = inPerson ? text(request.prefecture()) : null;
        String municipality = inPerson ? text(request.municipality()) : null;
        String fee = inPerson ? null : text(request.shippingFee());
        String area = text(seller.getArea());
        if (inPerson) {
            if (prefecture == null || municipality == null) {
                throw new ApiException(ErrorCode.VALIDATION_FAILED);
            }
            area = prefecture + " " + municipality;
            if (area.length() > MAX_AREA_LENGTH) {
                throw new ApiException(ErrorCode.VALIDATION_FAILED);
            }
        } else if (fee == null || (!SHIPPING_FEES.contains(fee) && !(exchange && "both-prepaid".equals(fee)))) {
            throw new ApiException(ErrorCode.VALIDATION_FAILED);
        }

        return new ItemListing(uid, seller.getId(), title, request.category(), request.condition(), description,
                area == null ? "配送" : area, type, exchange ? text(request.exchangePreference()) : null,
                method, prefecture, municipality, inPerson ? text(request.handoverDetails()) : null, fee);
    }

    /**
     * 出品画像の保存
     * 画像を保存し、登録が取り消された場合に保管オブジェクトを削除する。
     *
     * @param uid 出品の公開 UID
     * @param listingId 出品の内部 ID
     * @param contents 表示順の JPEG 画像
     */
    private void storeImages(String uid, Long listingId, List<byte[]> contents) {

        List<String> attemptedKeys = new ArrayList<>();
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            /**
             * 取り消された出品画像の削除
             * ロールバック時に書き込みを試みた画像を削除する。
             *
             * @param status トランザクションの完了状態
             */
            @Override
            public void afterCompletion(int status) {

                if (status == STATUS_ROLLED_BACK) {
                    attemptedKeys.forEach(storage::delete);
                }
            }
        });

        for (int order = 0; order < contents.size(); order++) {
            String imageUid = newUid();
            String key = "reloop/items/" + uid + "/" + imageUid + ".jpg";
            attemptedKeys.add(key);
            try {
                storage.putJpeg(key, contents.get(order));
            } catch (SdkException exception) {
                log.warn("出品画像の保存に失敗した。", exception);
                throw new ApiException(ErrorCode.ITEM_IMAGE_STORAGE_UNAVAILABLE);
            }
            imageRepository.save(new ItemImage(imageUid, listingId, storage.url(key), order));
        }
    }

    /**
     * 公開 UID の生成
     * 出品または画像の公開用識別子を作成する。
     *
     * @return 公開 UID
     */
    private String newUid() {

        return UUID.randomUUID().toString().replace("-", "").substring(0, UID_LENGTH);
    }

    /**
     * 入力文字列の正規化
     * 前後の空白を除去し、空文字を未指定として扱う。
     *
     * @param value 入力文字列
     * @return 正規化した文字列
     */
    private String text(String value) {

        return value == null || value.isBlank() ? null : value.strip();
    }
}
