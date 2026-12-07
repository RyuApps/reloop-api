package com.reloop.api.service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.reloop.api.common.ApiException;
import com.reloop.api.common.ErrorCode;
import com.reloop.api.common.enums.ItemCategory;
import com.reloop.api.common.enums.ItemListingStatus;
import com.reloop.api.entity.ItemImage;
import com.reloop.api.entity.ItemListing;
import com.reloop.api.entity.UserEntity;
import com.reloop.api.form.request.ItemListingRequest;
import com.reloop.api.form.request.ItemListingUpdateRequest;
import com.reloop.api.form.response.ItemListingEditResponse;
import com.reloop.api.form.response.ItemListingImageResponse;
import com.reloop.api.form.response.ItemListingRelistResponse;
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

    /** 新規画像を表す更新用識別子 */
    private static final String NEW_IMAGE = "new";

    /** アイテムの状態コード */
    private static final Set<String> CONDITIONS = Set.of("new", "like-new", "good", "fair", "poor");

    /** 取引種別コード */
    private static final Set<String> TRADE_TYPES = Set.of("gift", "exchange");

    /** 送料負担コード */
    private static final Set<String> SHIPPING_FEES = Set.of("prepaid", "collect");

    /** 物々交換でのみ選択できる送料負担コード */
    private static final Set<String> EXCHANGE_SHIPPING_FEES = Set.of("both-prepaid", "both-collect");

    /**
     * 送料負担の確認
     * 取引種別に応じて設定できる送料負担かを確認する。
     *
     * @param fee 送料負担コード
     * @param exchange 物々交換の場合は true
     * @return 設定可能な場合は true
     */
    static boolean supportsShippingFee(String fee, boolean exchange) {

        return fee != null && (SHIPPING_FEES.contains(fee) || (exchange && EXCHANGE_SHIPPING_FEES.contains(fee)));
    }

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
     * 編集内容の取得
     * ログイン中の出品者が編集できるアイテムと画像を取得する。
     *
     * @param uid 出品の公開 UID
     * @return 編集画面の初期値
     */
    @Transactional(readOnly = true)
    public ItemListingEditResponse getEditable(String uid) {

        ItemListing listing = listingRepository.findByUidAndSellerId(uid, requireSeller().getId())
                .orElseThrow(() -> new ApiException(ErrorCode.RESOURCE_NOT_FOUND));
        requireEditable(listing);
        List<ItemListingImageResponse> images = imageRepository.findByListingIdOrderBySortOrder(listing.getId())
                .stream().map(image -> new ItemListingImageResponse(image.getUid(), image.getImageUrl())).toList();

        return new ItemListingEditResponse(listing.getTitle(), listing.getCategory(), listing.getCondition(),
                listing.getDescription(), listing.getTradeType(), listing.getExchangePreference(),
                listing.getHandoverMethod(), listing.getHandoverPrefecture(), listing.getHandoverMunicipality(),
                listing.getHandoverDetails(), listing.getShippingFee(), listing.getUpdatedAt(), images);
    }

    /**
     * 出品内容の更新
     * 出品者と公開状態を確認し、入力内容と画像を更新する。
     *
     * @param uid 出品の公開 UID
     * @param request 更新する出品内容
     * @param newImages 追加する画像
     * @return 更新結果
     */
    @Transactional
    public ItemListingResponse update(String uid, ItemListingUpdateRequest request, List<MultipartFile> newImages) {

        UserEntity seller = requireSeller();
        ItemListing listing = listingRepository.findLockedByUidAndSellerId(uid, seller.getId())
                .orElseThrow(() -> new ApiException(ErrorCode.RESOURCE_NOT_FOUND));
        requireEditable(listing);
        if (!listing.getUpdatedAt().isEqual(request.updatedAt())) {
            throw new ApiException(ErrorCode.ITEM_LISTING_EDIT_CONFLICT);
        }
        ItemListing validated = createListing(uid, seller, request.listing());
        List<MultipartFile> files = newImages == null ? List.of() : newImages;
        updateImages(listing, request.imageOrder(), files);
        listing.updateDetails(validated);

        return new ItemListingResponse(uid);
    }

    /**
     * 出品の取り消し
     * ログイン中の出品者が公開中の出品を取り消す。
     *
     * @param uid 出品の公開 UID
     * @return 取り消した出品
     */
    @Transactional
    public ItemListingResponse withdraw(String uid) {

        ItemListing listing = listingRepository.findLockedByUidAndSellerId(uid, requireSeller().getId())
                .orElseThrow(() -> new ApiException(ErrorCode.RESOURCE_NOT_FOUND));
        String status = listing.getStatus();
        if (ItemListingStatus.PUBLISHED.getCode().equals(status)) {
            listing.withdraw();
        } else if (!ItemListingStatus.WITHDRAWN.getCode().equals(status)) {
            throw new ApiException(ErrorCode.ITEM_LISTING_NOT_WITHDRAWABLE);
        }

        return new ItemListingResponse(uid);
    }

    /**
     * アイテムの再出品
     * ログイン中の出品者が取り消し済みのアイテムを再公開する。
     *
     * @param uid 出品の公開 UID
     * @return 再出品したアイテム
     */
    @Transactional
    public ItemListingRelistResponse relist(String uid) {

        ItemListing listing = listingRepository.findLockedByUidAndSellerId(uid, requireSeller().getId())
                .orElseThrow(() -> new ApiException(ErrorCode.RESOURCE_NOT_FOUND));
        String status = listing.getStatus();
        boolean withdrawn = ItemListingStatus.WITHDRAWN.getCode().equals(status);
        if (!withdrawn && !ItemListingStatus.PUBLISHED.getCode().equals(status)) {
            throw new ApiException(ErrorCode.ITEM_LISTING_NOT_RELISTABLE);
        }

        List<ItemListingImageResponse> images = imageRepository.findTop2ByListingIdOrderBySortOrder(listing.getId())
                .stream().map(image -> new ItemListingImageResponse(image.getUid(), image.getImageUrl())).toList();
        if (withdrawn) {
            if (images.isEmpty()) {
                throw new ApiException(ErrorCode.ITEM_LISTING_NOT_RELISTABLE);
            }
            listing.relist();
        }

        return new ItemListingRelistResponse(uid, listing.getTitle(), images);
    }

    /**
     * 編集可能状態の確認
     * 公開中の出品のみ編集を許可する。
     *
     * @param listing 対象の出品
     */
    private void requireEditable(ItemListing listing) {

        if (!ItemListingStatus.PUBLISHED.getCode().equals(listing.getStatus())) {
            throw new ApiException(ErrorCode.ITEM_LISTING_NOT_EDITABLE);
        }
    }

    /**
     * 出品画像の更新
     * 既存画像の所有を確認し、画像の追加・削除・並べ替えを反映する。
     *
     * @param listing 対象の出品
     * @param imageOrder 更新後の画像順
     * @param newImages 追加する画像
     */
    private void updateImages(ItemListing listing, List<String> imageOrder, List<MultipartFile> newImages) {

        List<ItemImage> current = imageRepository.findByListingIdOrderBySortOrder(listing.getId());
        Map<String, ItemImage> imagesByUid = current.stream()
                .collect(Collectors.toMap(ItemImage::getUid, Function.identity()));
        Set<String> retained = new HashSet<>();
        int newCount = 0;
        for (String uid : imageOrder) {
            if (NEW_IMAGE.equals(uid)) {
                newCount++;
            } else if (!imagesByUid.containsKey(uid) || !retained.add(uid)) {
                throw new ApiException(ErrorCode.ITEM_IMAGE_INVALID);
            }
        }
        if (imageOrder.isEmpty() || imageOrder.size() > MAX_IMAGES || newCount != newImages.size()) {
            throw new ApiException(ErrorCode.ITEM_IMAGE_INVALID);
        }
        if (imageOrder.equals(current.stream().map(ItemImage::getUid).toList())) {
            return;
        }

        List<byte[]> contents = newImages.stream()
                .map(image -> JpegImages.normalize(image, MAX_IMAGE_EDGE, false, ErrorCode.ITEM_IMAGE_INVALID))
                .toList();
        List<ItemImage> removed = current.stream().filter(image -> !retained.contains(image.getUid())).toList();
        imageRepository.deleteAll(removed);
        int temporaryOrder = current.stream().mapToInt(ItemImage::getSortOrder).max().orElse(0) + MAX_IMAGES;
        for (ItemImage image : current) {
            if (retained.contains(image.getUid())) {
                image.moveTo(temporaryOrder++);
            }
        }
        // 一意制約に抵触しないよう、既存の表示順を空けてから新しい順序を設定する。
        imageRepository.flush();

        String prefix = "items/" + listing.getUid() + "/";
        List<String> removedKeys = removed.stream()
                .flatMap(image -> {
                    String key = prefix + image.getUid() + ".jpg";
                    return Stream.of(key, "reloop/" + key)
                            .filter(candidate -> storage.url(candidate).equals(image.getImageUrl()));
                })
                .toList();
        List<String> attemptedKeys = new ArrayList<>();
        registerImageCleanup(attemptedKeys, removedKeys);
        int contentIndex = 0;
        for (int order = 0; order < imageOrder.size(); order++) {
            String uid = imageOrder.get(order);
            if (NEW_IMAGE.equals(uid)) {
                uploadImage(listing.getUid(), listing.getId(), order, contents.get(contentIndex++), attemptedKeys);
            } else {
                imagesByUid.get(uid).moveTo(order);
            }
        }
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
        } else if (!supportsShippingFee(fee, exchange)) {
            throw new ApiException(ErrorCode.VALIDATION_FAILED);
        }

        return new ItemListing(uid, seller.getId(), title, request.category(), request.condition(), description,
                area == null ? "配送" : area, type, exchange ? text(request.exchangePreference()) : null,
                method, prefecture, municipality, text(request.handoverDetails()), fee);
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
        registerImageCleanup(attemptedKeys, List.of());
        for (int order = 0; order < contents.size(); order++) {
            uploadImage(uid, listingId, order, contents.get(order), attemptedKeys);
        }
    }

    /**
     * 出品画像のアップロード
     * 新しい画像を保存し、表示順とともに出品へ紐付ける。
     *
     * @param uid 出品の公開 UID
     * @param listingId 出品の内部 ID
     * @param order 画像の表示順
     * @param content JPEG 画像
     * @param attemptedKeys 書き込みを試みたオブジェクトキー
     */
    private void uploadImage(String uid, Long listingId, int order, byte[] content, List<String> attemptedKeys) {

        String imageUid = newUid();
        String key = "items/" + uid + "/" + imageUid + ".jpg";
        attemptedKeys.add(key);
        try {
            storage.putJpeg(key, content);
        } catch (SdkException exception) {
            log.warn("出品画像の保存に失敗した。", exception);
            throw new ApiException(ErrorCode.ITEM_IMAGE_STORAGE_UNAVAILABLE);
        }
        imageRepository.save(new ItemImage(imageUid, listingId, storage.url(key), order));
    }

    /**
     * 画像の後処理の登録
     * データベースの保存結果が確定した時点で不要な画像を削除する。
     *
     * @param attemptedKeys 新規に書き込んだ画像
     * @param removedKeys 更新前の不要な画像
     */
    private void registerImageCleanup(List<String> attemptedKeys, List<String> removedKeys) {

        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            /**
             * 不要な出品画像の削除
             * コミット時は旧画像、ロールバック時は新規画像を削除する。
             *
             * @param status トランザクションの完了状態
             */
            @Override
            public void afterCompletion(int status) {

                if (status == STATUS_COMMITTED) {
                    removedKeys.forEach(storage::delete);
                } else if (status == STATUS_ROLLED_BACK) {
                    attemptedKeys.forEach(storage::delete);
                }
            }
        });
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
