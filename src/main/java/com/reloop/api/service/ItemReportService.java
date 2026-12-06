package com.reloop.api.service;

import java.util.Arrays;
import java.util.List;

import com.reloop.api.common.ApiException;
import com.reloop.api.common.ErrorCode;
import com.reloop.api.common.enums.ItemListingStatus;
import com.reloop.api.common.enums.ItemReportReason;
import com.reloop.api.entity.ItemListing;
import com.reloop.api.entity.ItemReport;
import com.reloop.api.entity.UserEntity;
import com.reloop.api.form.request.ItemReportRequest;
import com.reloop.api.form.response.ItemReportResponse;
import com.reloop.api.repository.ItemListingRepository;
import com.reloop.api.repository.ItemReportRepository;
import com.reloop.api.repository.UserRepository;
import com.reloop.api.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 出品通報の受付サービス
 */
@Service
@RequiredArgsConstructor
public class ItemReportService {

    /** 出品通報リポジトリ */
    private final ItemReportRepository reportRepository;

    /** 出品情報リポジトリ */
    private final ItemListingRepository listingRepository;

    /** ユーザーリポジトリ */
    private final UserRepository userRepository;

    /** 認証済みユーザー情報 */
    private final CurrentUser currentUser;

    /**
     * 出品通報の登録
     * 対象出品をロックして同じユーザーからの未処理通報の重複を防ぐ。
     *
     * @param listingUid 対象出品の公開 UID
     * @param request 通報内容
     * @return 受け付けた通報
     */
    @Transactional
    public ItemReportResponse submit(String listingUid, ItemReportRequest request) {

        ItemReportReason reason = Arrays.stream(ItemReportReason.values())
                .filter(option -> option.getCode().equals(request.reason()))
                .findFirst()
                .orElseThrow(() -> new ApiException(ErrorCode.VALIDATION_FAILED));
        String details = request.details() == null || request.details().isBlank() ? null : request.details().strip();
        if (reason == ItemReportReason.OTHER && details == null) {
            throw new ApiException(ErrorCode.VALIDATION_FAILED);
        }

        Long reporterId = requireAccountId();
        ItemListing listing = listingRepository.findLockedByUids(List.of(listingUid)).stream()
                .filter(item -> ItemListingStatus.PUBLISHED.getCode().equals(item.getStatus()))
                .findFirst()
                .orElseThrow(() -> new ApiException(ErrorCode.RESOURCE_NOT_FOUND));
        if (reporterId.equals(listing.getSellerId())) {
            throw new ApiException(ErrorCode.ITEM_REPORT_OWN_LISTING);
        }

        userRepository.findById(listing.getSellerId())
                .filter(seller -> "ACTIVE".equals(seller.getStatus()))
                .orElseThrow(() -> new ApiException(ErrorCode.RESOURCE_NOT_FOUND));

        ItemReport report = reportRepository.findFirstByReporterIdAndReportedListingIdAndStatusOrderByIdDesc(
                        reporterId, listing.getId(), "pending")
                .orElseGet(() -> reportRepository.save(new ItemReport(reporterId, listing.getId(), reason.getCode(), details)));

        return new ItemReportResponse(report.getUid());
    }

    /**
     * 利用可能なアカウントの取得
     * 認証情報に対応する有効なアカウントの内部 ID を返す。
     *
     * @return 通報者の内部 ID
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
