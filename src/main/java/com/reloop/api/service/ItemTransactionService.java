package com.reloop.api.service;

import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.List;

import com.reloop.api.common.ApiException;
import com.reloop.api.common.ErrorCode;
import com.reloop.api.common.enums.ItemListingStatus;
import com.reloop.api.common.enums.ItemTransactionSection;
import com.reloop.api.entity.ItemListing;
import com.reloop.api.entity.ItemTransaction;
import com.reloop.api.entity.TransactionMeeting;
import com.reloop.api.entity.UserEntity;
import com.reloop.api.form.request.ItemTransactionMeetingRequest;
import com.reloop.api.form.response.ItemTransactionPageResponse;
import com.reloop.api.form.response.ItemTransactionResponse;
import com.reloop.api.repository.ItemListingRepository;
import com.reloop.api.repository.ItemTransactionRepository;
import com.reloop.api.repository.TransactionMeetingRepository;
import com.reloop.api.repository.UserRepository;
import com.reloop.api.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 取引管理サービス
 */
@Service
@RequiredArgsConstructor
public class ItemTransactionService {

    /** 取引情報リポジトリ */
    private final ItemTransactionRepository transactionRepository;

    /** 出品情報リポジトリ */
    private final ItemListingRepository listingRepository;

    /** 待ち合わせ情報リポジトリ */
    private final TransactionMeetingRepository meetingRepository;

    /** ユーザーリポジトリ */
    private final UserRepository userRepository;

    /** 認証済みユーザー情報 */
    private final CurrentUser currentUser;

    /** 一覧のページサイズ */
    private static final int PAGE_SIZE = 10;

    /**
     * 自分の取引の一覧取得
     * 指定された区分の取引をページ単位で返す。
     *
     * @param section 一覧区分
     * @param page ページ番号（1 始まり）
     * @return 参加取引の一覧
     */
    @Transactional(readOnly = true)
    public ItemTransactionPageResponse list(String section, int page) {

        boolean knownSection = Arrays.stream(ItemTransactionSection.values())
                .anyMatch(option -> option.getCode().equals(section));
        if (!knownSection || page < 1 || page - 1 > Integer.MAX_VALUE / PAGE_SIZE) {
            throw new ApiException(ErrorCode.VALIDATION_FAILED);
        }

        var result = transactionRepository.findParticipating(requireAccountId(), section,
                PageRequest.of(page - 1, PAGE_SIZE));

        return new ItemTransactionPageResponse(result.getContent(), page, result.getTotalPages(),
                result.getTotalElements());
    }

    /**
     * 自分の取引の詳細取得
     * ログイン中の当事者に取引情報を返す。
     *
     * @param uid 取引の公開 UID
     * @return 取引詳細
     */
    @Transactional(readOnly = true)
    public ItemTransactionResponse getDetail(String uid) {

        return transactionRepository.findParticipatingByUid(requireAccountId(), uid)
                .orElseThrow(() -> new ApiException(ErrorCode.RESOURCE_NOT_FOUND));
    }

    /**
     * 申請状態の更新
     * 操作者と現在の状態を確認し、承認時には対象の出品を確保する。
     *
     * @param uid 取引の公開 UID
     * @param nextStatus 更新後の申請状態
     * @return 更新後の取引詳細
     */
    @Transactional
    public ItemTransactionResponse updateStatus(String uid, String nextStatus) {

        Long accountId = requireAccountId();
        ItemTransaction transaction = lockTransaction(accountId, uid);

        Long actorId = switch (nextStatus) {
            case "approved", "declined" -> transaction.getSellerId();
            case "withdrawn" -> transaction.getApplicantId();
            default -> throw new ApiException(ErrorCode.VALIDATION_FAILED);
        };
        if (!accountId.equals(actorId)) {
            throw new ApiException(ErrorCode.ITEM_TRANSACTION_ACTION_FORBIDDEN);
        }
        if (!"pending".equals(transaction.getStatus())) {
            throw new ApiException(ErrorCode.ITEM_TRANSACTION_STATUS_CONFLICT);
        }

        OffsetDateTime changedAt = OffsetDateTime.now();
        if ("approved".equals(nextStatus)) {
            reserveListings(transaction, changedAt);
        }
        transaction.resolveApplication(nextStatus, changedAt);

        return transactionRepository.findParticipatingByUid(accountId, uid)
                .orElseThrow(() -> new ApiException(ErrorCode.RESOURCE_NOT_FOUND));
    }

    /**
     * 手渡しの予定の保存
     * 成立した直接手渡し取引の日時と場所を更新する。
     *
     * @param uid 取引の公開 UID
     * @param request 待ち合わせ予定
     * @return 更新後の取引詳細
     */
    @Transactional
    public ItemTransactionResponse saveMeeting(String uid, ItemTransactionMeetingRequest request) {

        Long accountId = requireAccountId();
        ItemTransaction transaction = lockTransaction(accountId, uid);
        requireApprovedInPerson(transaction);

        Long transactionId = transaction.getId();
        TransactionMeeting meeting = meetingRepository.findByTransactionId(transactionId)
                .orElseGet(() -> new TransactionMeeting(transactionId));
        meeting.schedule(request.meetingAt(), request.meetingPlace().strip());
        meetingRepository.save(meeting);

        return transactionRepository.findParticipatingByUid(accountId, uid)
                .orElseThrow(() -> new ApiException(ErrorCode.RESOURCE_NOT_FOUND));
    }

    /**
     * 直接手渡し取引の完了
     * 申請者の完了確認を受け、確保済みの全出品と取引を同時に完了する。
     *
     * @param uid 取引の公開 UID
     * @return 完了後の取引詳細
     */
    @Transactional
    public ItemTransactionResponse completeHandover(String uid) {

        Long accountId = requireAccountId();
        ItemTransaction transaction = lockTransaction(accountId, uid);
        if (!accountId.equals(transaction.getApplicantId())) {
            throw new ApiException(ErrorCode.ITEM_TRANSACTION_ACTION_FORBIDDEN);
        }
        if (!"completed".equals(transaction.getStatus()) || !"in-person".equals(transaction.getHandoverMethod())) {
            requireApprovedInPerson(transaction);
            if (!meetingRepository.existsByTransactionId(transaction.getId())) {
                throw new ApiException(ErrorCode.ITEM_TRANSACTION_MEETING_REQUIRED);
            }

            OffsetDateTime completedAt = OffsetDateTime.now();
            lockListings(transaction, ItemListingStatus.RESERVED, ErrorCode.ITEM_TRANSACTION_COMPLETION_UNAVAILABLE)
                    .forEach(listing -> listing.complete(completedAt));
            transaction.complete(completedAt);
        }

        return transactionRepository.findParticipatingByUid(accountId, uid)
                .orElseThrow(() -> new ApiException(ErrorCode.RESOURCE_NOT_FOUND));
    }

    /**
     * 参加取引のロック
     * 状態や予定を同じ取引に対して順番に更新する。
     *
     * @param accountId 操作者の内部 ID
     * @param uid 取引の公開 UID
     * @return 更新対象の取引
     */
    private ItemTransaction lockTransaction(Long accountId, String uid) {

        return transactionRepository.findLockedParticipatingByUid(accountId, uid)
                .orElseThrow(() -> new ApiException(ErrorCode.RESOURCE_NOT_FOUND));
    }

    /**
     * 直接手渡しの操作条件の確認
     * 承認済みで直接手渡しを選んだ取引に限定する。
     *
     * @param transaction 操作対象の取引
     */
    private void requireApprovedInPerson(ItemTransaction transaction) {

        if (!"approved".equals(transaction.getStatus()) || !"in-person".equals(transaction.getHandoverMethod())) {
            throw new ApiException(ErrorCode.ITEM_TRANSACTION_HANDOVER_UNAVAILABLE);
        }
    }

    /**
     * 取引対象の出品の確保
     * 関係する全出品の公開状態を確認し、取引中に更新する。
     *
     * @param transaction 承認対象の取引
     * @param changedAt 更新日時
     */
    private void reserveListings(ItemTransaction transaction, OffsetDateTime changedAt) {

        lockListings(transaction, ItemListingStatus.PUBLISHED, ErrorCode.ITEM_TRANSACTION_LISTING_UNAVAILABLE)
                .forEach(listing -> listing.reserve(changedAt));
    }

    /**
     * 取引対象の出品のロック
     * 関係する全出品が操作に必要な状態であることを確認する。
     *
     * @param transaction 操作対象の取引
     * @param expectedStatus 出品に必要な状態
     * @param errorCode 状態が一致しない場合のエラー
     * @return 更新対象の出品
     */
    private List<ItemListing> lockListings(ItemTransaction transaction, ItemListingStatus expectedStatus,
            ErrorCode errorCode) {

        Long offeredListingId = transaction.getOfferedListingId();
        List<Long> ids = offeredListingId == null ? List.of(transaction.getListingId())
                : List.of(transaction.getListingId(), offeredListingId);
        List<ItemListing> listings = listingRepository.findLockedForTransaction(ids);
        if (listings.size() != ids.size() || listings.stream().anyMatch(
                listing -> !expectedStatus.getCode().equals(listing.getStatus()))) {
            throw new ApiException(errorCode);
        }

        return listings;
    }

    /**
     * 利用可能なアカウントの取得
     * 認証情報に対応する有効なアカウントの内部 ID を返す。
     *
     * @return 閲覧者の内部 ID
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
