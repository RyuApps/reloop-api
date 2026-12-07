package com.reloop.api.service;

import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.List;

import com.reloop.api.common.ApiException;
import com.reloop.api.common.ErrorCode;
import com.reloop.api.common.enums.ItemListingStatus;
import com.reloop.api.common.enums.ItemTransactionSection;
import com.reloop.api.entity.ItemListing;
import com.reloop.api.entity.ItemTransaction;
import com.reloop.api.entity.TransactionMeeting;
import com.reloop.api.entity.TransactionMeetingCandidate;
import com.reloop.api.entity.TransactionShipment;
import com.reloop.api.entity.UserEntity;
import com.reloop.api.form.request.ItemTransactionMeetingRequest;
import com.reloop.api.form.request.ItemTransactionStatusRequest;
import com.reloop.api.form.response.PublishedItemDetailResponse;
import com.reloop.api.form.response.ItemTransactionMeetingCandidateResponse;
import com.reloop.api.form.response.ItemTransactionPageResponse;
import com.reloop.api.form.response.ItemTransactionResponse;
import com.reloop.api.form.response.ItemTransactionShipmentResponse;
import com.reloop.api.repository.ItemListingRepository;
import com.reloop.api.repository.ItemTransactionRepository;
import com.reloop.api.repository.TransactionMeetingCandidateRepository;
import com.reloop.api.repository.TransactionMeetingRepository;
import com.reloop.api.repository.TransactionShipmentRepository;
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

    /** 公開アイテムサービス */
    private final PublishedItemService publishedItemService;

    /** 待ち合わせ候補リポジトリ */
    private final TransactionMeetingCandidateRepository candidateRepository;

    /** 待ち合わせ情報リポジトリ */
    private final TransactionMeetingRepository meetingRepository;

    /** 取引の配送リポジトリ */
    private final TransactionShipmentRepository shipmentRepository;

    /** ユーザーリポジトリ */
    private final UserRepository userRepository;

    /** 受信者のお知らせサービス */
    private final NotificationService notificationService;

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
     * 取引対象アイテムの詳細取得
     * 当事者確認後に取引に含まれる出品の詳細を返す。
     *
     * @param uid 取引の公開 UID
     * @param itemUid 出品の公開 UID
     * @return 取引対象アイテムの詳細
     */
    @Transactional(readOnly = true)
    public PublishedItemDetailResponse getItemDetail(String uid, String itemUid) {

        Long accountId = requireAccountId();
        ItemTransaction transaction = transactionRepository.findParticipatingEntityByUid(accountId, uid)
                .orElseThrow(() -> new ApiException(ErrorCode.RESOURCE_NOT_FOUND));

        return publishedItemService.getTransactionItemDetail(transaction, itemUid, accountId);
    }

    /**
     * 申請状態の更新
     * 操作者と現在の状態を確認し、承認時には対象の出品を確保する。
     *
     * @param uid 取引の公開 UID
     * @param request 更新後の申請状態と承認時に登録する受け渡し情報
     * @return 更新後の取引詳細
     */
    @Transactional
    public ItemTransactionResponse updateStatus(String uid, ItemTransactionStatusRequest request) {

        Long accountId = requireAccountId();
        ItemTransaction transaction = lockTransaction(accountId, uid);

        String nextStatus = request.status();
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
        String sellerShippingAddress = null;
        if ("approved".equals(nextStatus)) {
            if ("in-person".equals(transaction.getHandoverMethod())) {
                saveCandidates(transaction, request, changedAt);
            } else if ("shipping".equals(transaction.getHandoverMethod()) && "exchange".equals(transaction.getTradeType())) {
                String address = request.sellerShippingAddress();
                if (address == null || address.isBlank()) {
                    throw new ApiException(ErrorCode.VALIDATION_FAILED);
                }
                sellerShippingAddress = address.strip();
            }
            reserveListings(transaction, changedAt);
        }
        transaction.resolveApplication(nextStatus, changedAt, sellerShippingAddress);
        switch (nextStatus) {
            case "approved" -> notificationService.notifyTransaction(transaction.getApplicantId(), transaction.getId(),
                    "申請が承認されました", null);
            case "declined" -> notificationService.notifyTransaction(transaction.getApplicantId(), transaction.getId(),
                    "申請が承認されませんでした", null);
            case "withdrawn" -> notificationService.notifyTransaction(transaction.getSellerId(), transaction.getId(),
                    "申請が取り消されました", null);
        }

        return transactionRepository.findParticipatingByUid(accountId, uid)
                .orElseThrow(() -> new ApiException(ErrorCode.RESOURCE_NOT_FOUND));
    }

    /**
     * 待ち合わせ候補の取得
     * 直接手渡し取引の当事者に出品者が提示した日時を返す。
     *
     * @param uid 取引の公開 UID
     * @return 待ち合わせ候補
     */
    @Transactional(readOnly = true)
    public List<ItemTransactionMeetingCandidateResponse> listMeetingCandidates(String uid) {

        ItemTransaction transaction = transactionRepository.findParticipatingEntityByUid(requireAccountId(), uid)
                .orElseThrow(() -> new ApiException(ErrorCode.RESOURCE_NOT_FOUND));
        requireApprovedInPerson(transaction);

        return candidateRepository.findByTransactionIdOrderByMeetingAt(transaction.getId()).stream()
                .map(candidate -> new ItemTransactionMeetingCandidateResponse(
                        candidate.getUid(), candidate.getMeetingAt(), candidate.getMeetingPlace()))
                .toList();
    }

    /**
     * 待ち合わせ日時の確定
     * 申請者が有効な候補を選び、取引の予定として保存する。
     *
     * @param uid 取引の公開 UID
     * @param candidateUid 選択した候補の公開 UID
     * @return 確定後の取引詳細
     */
    @Transactional
    public ItemTransactionResponse selectMeeting(String uid, String candidateUid) {

        Long accountId = requireAccountId();
        ItemTransaction transaction = lockTransaction(accountId, uid);
        requireApprovedInPerson(transaction);
        if (!accountId.equals(transaction.getApplicantId())) {
            throw new ApiException(ErrorCode.ITEM_TRANSACTION_ACTION_FORBIDDEN);
        }
        if (meetingRepository.existsByTransactionId(transaction.getId())) {
            throw new ApiException(ErrorCode.ITEM_TRANSACTION_MEETING_CONFIRMED);
        }

        TransactionMeetingCandidate candidate = candidateRepository
                .findByTransactionIdAndUid(transaction.getId(), candidateUid)
                .filter(option -> option.getMeetingAt().isAfter(OffsetDateTime.now()))
                .orElseThrow(() -> new ApiException(ErrorCode.ITEM_TRANSACTION_CANDIDATE_UNAVAILABLE));
        TransactionMeeting meeting = new TransactionMeeting(transaction.getId());
        meeting.schedule(candidate.getMeetingAt(), candidate.getMeetingPlace());
        meetingRepository.save(meeting);
        notificationService.notifyTransaction(transaction.getSellerId(), transaction.getId(),
                "受け渡しの予定が確定しました", null);

        return transactionRepository.findParticipatingByUid(accountId, uid)
                .orElseThrow(() -> new ApiException(ErrorCode.RESOURCE_NOT_FOUND));
    }

    /**
     * 承認時の待ち合わせ候補の保存
     * 将来の候補日時を重複なく登録し、全候補の待ち合わせ場所を保持する。
     *
     * @param transaction 承認対象の取引
     * @param request 承認内容
     * @param approvedAt 承認日時
     */
    private void saveCandidates(ItemTransaction transaction, ItemTransactionStatusRequest request,
            OffsetDateTime approvedAt) {

        List<OffsetDateTime> candidates = request.meetingCandidates();
        String place = request.meetingPlace();
        if (candidates == null || candidates.isEmpty() || candidates.size() > 3 || place == null || place.isBlank()
                || candidates.stream().anyMatch(time -> time == null || !time.isAfter(approvedAt)
                        || !time.equals(time.truncatedTo(ChronoUnit.MINUTES)))
                || candidates.stream().map(OffsetDateTime::toInstant).distinct().count() != candidates.size()) {
            throw new ApiException(ErrorCode.ITEM_TRANSACTION_CANDIDATES_INVALID);
        }

        candidateRepository.saveAll(candidates.stream()
                .map(time -> new TransactionMeetingCandidate(transaction.getId(), time, place.strip()))
                .toList());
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
        if (candidateRepository.existsByTransactionId(transactionId)) {
            throw new ApiException(ErrorCode.ITEM_TRANSACTION_HANDOVER_UNAVAILABLE);
        }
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
            notificationService.notifyTransaction(transaction.getSellerId(), transaction.getId(),
                    "取引が完了しました", null);
        }

        return transactionRepository.findParticipatingByUid(accountId, uid)
                .orElseThrow(() -> new ApiException(ErrorCode.RESOURCE_NOT_FOUND));
    }

    /**
     * 配送状況の取得
     * 取引の当事者に発送と受取の日時を返す。
     *
     * @param uid 取引の公開 UID
     * @return 取引の配送状況
     */
    @Transactional(readOnly = true)
    public List<ItemTransactionShipmentResponse> listShipments(String uid) {

        Long accountId = requireAccountId();
        ItemTransaction transaction = transactionRepository.findParticipatingEntityByUid(accountId, uid)
                .orElseThrow(() -> new ApiException(ErrorCode.RESOURCE_NOT_FOUND));

        return shipmentRepository.findByTransactionId(transaction.getId()).stream()
                .map(shipment -> new ItemTransactionShipmentResponse(shipment.getUid(),
                        accountId.equals(shipment.getSenderId()), shipment.getShippedAt(), shipment.getReceivedAt()))
                .toList();
    }

    /**
     * 発送確認
     * 発送者が自分の荷物の発送日時を記録する。
     *
     * @param uid 取引の公開 UID
     * @return 更新後の取引詳細
     */
    @Transactional
    public ItemTransactionResponse markShipped(String uid) {

        Long accountId = requireAccountId();
        ItemTransaction transaction = lockTransaction(accountId, uid);
        boolean seller = accountId.equals(transaction.getSellerId());
        if (!seller && !"exchange".equals(transaction.getTradeType())) {
            throw new ApiException(ErrorCode.ITEM_TRANSACTION_ACTION_FORBIDDEN);
        }
        requireShippingUpdate(transaction);

        Long recipientId = seller ? transaction.getApplicantId() : transaction.getSellerId();
        OffsetDateTime now = OffsetDateTime.now();
        var found = shipmentRepository.findByTransactionIdAndSenderId(transaction.getId(), accountId);
        if (found.isEmpty() || found.get().getShippedAt() == null) {
            if (found.isEmpty()) {
                shipmentRepository.save(new TransactionShipment(transaction.getId(), accountId, recipientId, now));
            } else {
                found.get().markShipped(now);
            }
            notificationService.notifyTransaction(recipientId, transaction.getId(), "アイテムが発送されました",
                    null);
        }

        return transactionRepository.findParticipatingByUid(accountId, uid)
                .orElseThrow(() -> new ApiException(ErrorCode.RESOURCE_NOT_FOUND));
    }

    /**
     * 荷物の受取確認
     * 受取人が相手の荷物を確認し、必要な受取が揃った場合は取引を完了する。
     *
     * @param uid 取引の公開 UID
     * @return 更新後の取引詳細
     */
    @Transactional
    public ItemTransactionResponse markReceived(String uid) {

        Long accountId = requireAccountId();
        ItemTransaction transaction = lockTransaction(accountId, uid);
        boolean seller = accountId.equals(transaction.getSellerId());
        boolean exchange = "exchange".equals(transaction.getTradeType());
        if (seller && !exchange) {
            throw new ApiException(ErrorCode.ITEM_TRANSACTION_ACTION_FORBIDDEN);
        }
        requireShippingUpdate(transaction);

        Long senderId = seller ? transaction.getApplicantId() : transaction.getSellerId();
        TransactionShipment shipment = shipmentRepository
                .findByTransactionIdAndSenderId(transaction.getId(), senderId)
                .filter(record -> record.getShippedAt() != null)
                .orElseThrow(() -> new ApiException(ErrorCode.ITEM_TRANSACTION_NOT_SHIPPED));
        if (shipment.getReceivedAt() == null) {
            OffsetDateTime now = OffsetDateTime.now();
            shipment.receive(now);
            if (shipmentRepository.countByTransactionIdAndReceivedAtIsNotNull(transaction.getId())
                    == (exchange ? 2 : 1)) {
                lockListings(transaction, ItemListingStatus.RESERVED, ErrorCode.ITEM_TRANSACTION_COMPLETION_UNAVAILABLE)
                        .forEach(listing -> listing.complete(now));
                transaction.complete(now);
                notificationService.notifyTransaction(senderId, transaction.getId(), "取引が完了しました",
                        null);
            } else {
                notificationService.notifyTransaction(senderId, transaction.getId(), "アイテムの受け取りが確認されました",
                        null);
            }
        }

        return transactionRepository.findParticipatingByUid(accountId, uid)
                .orElseThrow(() -> new ApiException(ErrorCode.RESOURCE_NOT_FOUND));
    }

    /**
     * 配送操作の条件確認
     * 配送を選んだ成立済み取引であることを確認する。
     *
     * @param transaction 対象取引
     */
    private void requireShippingUpdate(ItemTransaction transaction) {

        if (!"shipping".equals(transaction.getHandoverMethod()) || !"approved".equals(transaction.getStatus())) {
            throw new ApiException(ErrorCode.ITEM_TRANSACTION_SHIPMENT_UNAVAILABLE);
        }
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
