package com.reloop.api.service;

import java.util.List;
import java.util.UUID;

import com.reloop.api.common.ApiException;
import com.reloop.api.common.ErrorCode;
import com.reloop.api.common.enums.ItemListingStatus;
import com.reloop.api.entity.ItemListing;
import com.reloop.api.entity.ItemTransaction;
import com.reloop.api.entity.UserEntity;
import com.reloop.api.form.request.ItemApplicationRequest;
import com.reloop.api.form.response.ItemApplicationOfferResponse;
import com.reloop.api.form.response.ItemApplicationResponse;
import com.reloop.api.repository.ItemListingRepository;
import com.reloop.api.repository.ItemTransactionRepository;
import com.reloop.api.repository.UserRepository;
import com.reloop.api.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * アイテムの取引申請サービス
 */
@Service
@RequiredArgsConstructor
public class ItemApplicationService {

    /** 取引情報リポジトリ */
    private final ItemTransactionRepository transactionRepository;

    /** 出品情報リポジトリ */
    private final ItemListingRepository listingRepository;

    /** ユーザーリポジトリ */
    private final UserRepository userRepository;

    /** 受信者のお知らせサービス */
    private final NotificationService notificationService;

    /** 認証済みユーザー情報 */
    private final CurrentUser currentUser;

    /** 新規申請と重複できない状態 */
    private static final List<String> OPEN_STATUSES = List.of("pending", "approved");

    /** 取引の公開 UID の長さ */
    private static final int UID_LENGTH = 16;

    /**
     * 交換品候補の取得
     * ログイン中のユーザーの公開中の出品を返す。
     *
     * @return 選択できる交換品
     */
    @Transactional(readOnly = true)
    public List<ItemApplicationOfferResponse> listOffers() {

        return listingRepository.findApplicationOffers(requireAccount().getId(), ItemListingStatus.PUBLISHED.getCode());
    }

    /**
     * 取引申請の登録
     * 申請条件と交換品を確認し、承認待ちの取引を作成する。
     *
     * @param listingUid 申請対象の公開 UID
     * @param request 申請内容
     * @return 登録した申請
     */
    @Transactional
    public ItemApplicationResponse apply(String listingUid, ItemApplicationRequest request) {

        UserEntity applicant = requireAccount();
        Long applicantId = applicant.getId();
        String offeredUid = request.offeredItemUid();
        boolean hasOffer = offeredUid != null && !offeredUid.isBlank();
        List<ItemListing> lockedListings = listingRepository.findLockedByUids(
                hasOffer ? List.of(listingUid, offeredUid) : List.of(listingUid));

        ItemListing listing = lockedListings.stream()
                .filter(item -> listingUid.equals(item.getUid()))
                .filter(item -> ItemListingStatus.PUBLISHED.getCode().equals(item.getStatus()))
                .findFirst()
                .orElseThrow(() -> new ApiException(ErrorCode.RESOURCE_NOT_FOUND));
        if (listing.getSellerId().equals(applicantId)) {
            throw new ApiException(ErrorCode.ITEM_APPLICATION_OWN_LISTING);
        }

        userRepository.findById(listing.getSellerId())
                .filter(seller -> "ACTIVE".equals(seller.getStatus()))
                .orElseThrow(() -> new ApiException(ErrorCode.RESOURCE_NOT_FOUND));

        if (transactionRepository.existsByListingIdAndApplicantIdAndStatusIn(listing.getId(), applicantId, OPEN_STATUSES)) {
            throw new ApiException(ErrorCode.ITEM_APPLICATION_ALREADY_EXISTS);
        }

        boolean exchange = "exchange".equals(listing.getTradeType());
        if (exchange != hasOffer) {
            throw new ApiException(exchange ? ErrorCode.ITEM_APPLICATION_INVALID_OFFER : ErrorCode.VALIDATION_FAILED);
        }
        Long offeredListingId = null;
        if (exchange) {
            offeredListingId = lockedListings.stream()
                    .filter(item -> offeredUid.equals(item.getUid()))
                    .filter(item -> applicantId.equals(item.getSellerId()))
                    .filter(item -> ItemListingStatus.PUBLISHED.getCode().equals(item.getStatus()))
                    .map(ItemListing::getId)
                    .findFirst()
                    .orElseThrow(() -> new ApiException(ErrorCode.ITEM_APPLICATION_INVALID_OFFER));
        }

        String shippingAddress = null;
        if ("shipping".equals(listing.getHandoverMethod())) {
            if (!ItemListingService.supportsShippingFee(listing.getShippingFee(), exchange)) {
                throw new ApiException(ErrorCode.RESOURCE_NOT_FOUND);
            }
            if (request.shippingAddress() == null || request.shippingAddress().isBlank()) {
                throw new ApiException(ErrorCode.ITEM_APPLICATION_SHIPPING_ADDRESS_REQUIRED);
            }
            shippingAddress = request.shippingAddress().strip();
        }

        String message = request.message() == null || request.message().isBlank() ? null : request.message().strip();
        String uid = UUID.randomUUID().toString().replace("-", "").substring(0, UID_LENGTH);
        ItemTransaction transaction = transactionRepository.save(
                new ItemTransaction(uid, listing, applicantId, offeredListingId, message, shippingAddress));

        String tradeLabel = exchange ? "物々交換" : "無償譲渡";
        String description = "%sさんから %s の申し込みがありました。"
                .formatted(applicant.getUsername(), tradeLabel);
        notificationService.notifyTransaction(listing.getSellerId(), transaction.getId(),
                "取引の申請が届きました", description);

        return new ItemApplicationResponse(transaction.getUid(), transaction.getStatus());
    }

    /**
     * 利用可能なアカウントの取得
     * 認証情報に対応する有効な申請者の内部 ID を返す。
     *
     * @return 利用可能な申請者
     */
    private UserEntity requireAccount() {

        UserEntity account = userRepository.findByFirebaseUid(currentUser.requireIdentity().uid())
                .orElseThrow(() -> new ApiException(ErrorCode.ACCOUNT_NOT_REGISTERED));
        if (!"ACTIVE".equals(account.getStatus())) {
            throw new ApiException(ErrorCode.ACCOUNT_UNAVAILABLE);
        }

        return account;
    }
}
