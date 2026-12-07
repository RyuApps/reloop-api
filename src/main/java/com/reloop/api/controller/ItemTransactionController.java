package com.reloop.api.controller;

import java.util.List;

import com.reloop.api.common.ApiErrors;
import com.reloop.api.common.ErrorCode;
import com.reloop.api.common.RateLimit;
import com.reloop.api.common.Result;
import com.reloop.api.config.OpenApiConfig;
import com.reloop.api.form.request.ItemTransactionMeetingRequest;
import com.reloop.api.form.request.ItemTransactionStatusRequest;
import com.reloop.api.form.request.ItemTransactionMeetingSelectionRequest;
import com.reloop.api.form.response.ItemTransactionMeetingCandidateResponse;
import com.reloop.api.form.response.ItemTransactionPageResponse;
import com.reloop.api.form.response.ItemTransactionResponse;
import com.reloop.api.form.response.ItemTransactionShipmentResponse;
import com.reloop.api.form.response.PublishedItemDetailResponse;
import com.reloop.api.service.ItemTransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "取引管理")
@SecurityRequirement(name = OpenApiConfig.FIREBASE_BEARER)
@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class ItemTransactionController {

    /** 取引管理サービス */
    private final ItemTransactionService itemTransactionService;

    @Operation(summary = "取引一覧取得", description = "ログイン中のユーザーの取引を区分とページで絞り込む。")
    @ApiErrors({
            ErrorCode.AUTHENTICATION_FAILED,
            ErrorCode.AUTH_SERVICE_UNAVAILABLE,
            ErrorCode.ACCOUNT_NOT_REGISTERED,
            ErrorCode.ACCOUNT_UNAVAILABLE,
            ErrorCode.VALIDATION_FAILED,
            ErrorCode.INTERNAL_ERROR
    })
    @GetMapping
    public Result<ItemTransactionPageResponse> list(
            @Parameter(description = "取引一覧の表示区分")
            @RequestParam(name = "section", defaultValue = "all") String section,
            @Parameter(description = "ページ番号（1 始まり）")
            @RequestParam(name = "page", defaultValue = "1") int page) {

        ItemTransactionPageResponse response = itemTransactionService.list(section, page);

        return Result.success(response);
    }

    @Operation(summary = "取引詳細取得", description = "取引の詳細を当事者に返す。")
    @ApiErrors({
            ErrorCode.AUTHENTICATION_FAILED,
            ErrorCode.AUTH_SERVICE_UNAVAILABLE,
            ErrorCode.ACCOUNT_NOT_REGISTERED,
            ErrorCode.ACCOUNT_UNAVAILABLE,
            ErrorCode.RESOURCE_NOT_FOUND,
            ErrorCode.INTERNAL_ERROR
    })
    @GetMapping("/{uid}")
    public Result<ItemTransactionResponse> getDetail(
            @Parameter(description = "取引のUID")
            @PathVariable("uid") String uid) {

        ItemTransactionResponse response = itemTransactionService.getDetail(uid);

        return Result.success(response);
    }

    @Operation(summary = "取引対象アイテム詳細取得", description = "取引で扱う出品の詳細を当事者に返す。")
    @ApiErrors({
            ErrorCode.AUTHENTICATION_FAILED,
            ErrorCode.AUTH_SERVICE_UNAVAILABLE,
            ErrorCode.ACCOUNT_NOT_REGISTERED,
            ErrorCode.ACCOUNT_UNAVAILABLE,
            ErrorCode.RESOURCE_NOT_FOUND,
            ErrorCode.INTERNAL_ERROR
    })
    @GetMapping("/{uid}/items/{itemUid}")
    public Result<PublishedItemDetailResponse> getItemDetail(
            @Parameter(description = "取引のUID")
            @PathVariable("uid") String uid,
            @Parameter(description = "取引対象の出品のUID")
            @PathVariable("itemUid") String itemUid) {

        PublishedItemDetailResponse response = itemTransactionService.getItemDetail(uid, itemUid);

        return Result.success(response);
    }

    @Operation(summary = "取引申請状態更新", description = "取引申請を承認、拒否または撤回する。直接手渡しの承認時は待ち合わせ候補を、配送による物々交換の承認時は出品者の受取先を登録する。")
    @ApiErrors({
            ErrorCode.RATE_LIMITED,
            ErrorCode.AUTHENTICATION_FAILED,
            ErrorCode.AUTH_SERVICE_UNAVAILABLE,
            ErrorCode.ACCOUNT_NOT_REGISTERED,
            ErrorCode.ACCOUNT_UNAVAILABLE,
            ErrorCode.VALIDATION_FAILED,
            ErrorCode.RESOURCE_NOT_FOUND,
            ErrorCode.ITEM_TRANSACTION_ACTION_FORBIDDEN,
            ErrorCode.ITEM_TRANSACTION_STATUS_CONFLICT,
            ErrorCode.ITEM_TRANSACTION_LISTING_UNAVAILABLE,
            ErrorCode.ITEM_TRANSACTION_CANDIDATES_INVALID,
            ErrorCode.INTERNAL_ERROR
    })
    @RateLimit(perMinute = 10, perDay = 100)
    @PutMapping("/{uid}/status")
    public Result<ItemTransactionResponse> updateStatus(
            @Parameter(description = "取引のUID")
            @PathVariable("uid") String uid, @Valid @RequestBody ItemTransactionStatusRequest request) {

        ItemTransactionResponse response = itemTransactionService.updateStatus(uid, request);

        return Result.success(response);
    }

    @Operation(summary = "手渡し予定保存", description = "当事者が直接手渡しの日時と場所を登録または更新する。")
    @ApiErrors({
            ErrorCode.RATE_LIMITED,
            ErrorCode.AUTHENTICATION_FAILED,
            ErrorCode.AUTH_SERVICE_UNAVAILABLE,
            ErrorCode.ACCOUNT_NOT_REGISTERED,
            ErrorCode.ACCOUNT_UNAVAILABLE,
            ErrorCode.VALIDATION_FAILED,
            ErrorCode.RESOURCE_NOT_FOUND,
            ErrorCode.ITEM_TRANSACTION_HANDOVER_UNAVAILABLE,
            ErrorCode.INTERNAL_ERROR
    })
    @RateLimit(perMinute = 10, perDay = 100)
    @PutMapping("/{uid}/meeting")
    public Result<ItemTransactionResponse> saveMeeting(
            @Parameter(description = "取引のUID")
            @PathVariable("uid") String uid,
            @Valid @RequestBody ItemTransactionMeetingRequest request) {

        ItemTransactionResponse response = itemTransactionService.saveMeeting(uid, request);

        return Result.success(response);
    }

    @Operation(summary = "手渡し完了確認", description = "申請者が直接手渡しの完了を確認する。")
    @ApiErrors({
            ErrorCode.RATE_LIMITED,
            ErrorCode.AUTHENTICATION_FAILED,
            ErrorCode.AUTH_SERVICE_UNAVAILABLE,
            ErrorCode.ACCOUNT_NOT_REGISTERED,
            ErrorCode.ACCOUNT_UNAVAILABLE,
            ErrorCode.RESOURCE_NOT_FOUND,
            ErrorCode.ITEM_TRANSACTION_ACTION_FORBIDDEN,
            ErrorCode.ITEM_TRANSACTION_HANDOVER_UNAVAILABLE,
            ErrorCode.ITEM_TRANSACTION_MEETING_REQUIRED,
            ErrorCode.ITEM_TRANSACTION_COMPLETION_UNAVAILABLE,
            ErrorCode.INTERNAL_ERROR
    })
    @RateLimit(perMinute = 10, perDay = 100)
    @PutMapping("/{uid}/handover-completion")
    public Result<ItemTransactionResponse> completeHandover(
            @Parameter(description = "取引のUID")
            @PathVariable("uid") String uid) {

        ItemTransactionResponse response = itemTransactionService.completeHandover(uid);

        return Result.success(response);
    }

    @Operation(summary = "手渡し候補一覧取得", description = "直接手渡しの当事者に提示済みの候補日時を返す。")
    @ApiErrors({
            ErrorCode.AUTHENTICATION_FAILED,
            ErrorCode.AUTH_SERVICE_UNAVAILABLE,
            ErrorCode.ACCOUNT_NOT_REGISTERED,
            ErrorCode.ACCOUNT_UNAVAILABLE,
            ErrorCode.RESOURCE_NOT_FOUND,
            ErrorCode.ITEM_TRANSACTION_HANDOVER_UNAVAILABLE,
            ErrorCode.INTERNAL_ERROR
    })
    @GetMapping("/{uid}/meeting-candidates")
    public Result<List<ItemTransactionMeetingCandidateResponse>> listMeetingCandidates(
            @Parameter(description = "取引のUID")
            @PathVariable("uid") String uid) {

        List<ItemTransactionMeetingCandidateResponse> response = itemTransactionService.listMeetingCandidates(uid);

        return Result.success(response);
    }

    @Operation(summary = "手渡し候補確定", description = "申請者が出品者の提示した候補日時を一つ選び、予定を確定する。")
    @ApiErrors({
            ErrorCode.RATE_LIMITED,
            ErrorCode.AUTHENTICATION_FAILED,
            ErrorCode.AUTH_SERVICE_UNAVAILABLE,
            ErrorCode.ACCOUNT_NOT_REGISTERED,
            ErrorCode.ACCOUNT_UNAVAILABLE,
            ErrorCode.VALIDATION_FAILED,
            ErrorCode.RESOURCE_NOT_FOUND,
            ErrorCode.ITEM_TRANSACTION_ACTION_FORBIDDEN,
            ErrorCode.ITEM_TRANSACTION_HANDOVER_UNAVAILABLE,
            ErrorCode.ITEM_TRANSACTION_CANDIDATE_UNAVAILABLE,
            ErrorCode.ITEM_TRANSACTION_MEETING_CONFIRMED,
            ErrorCode.INTERNAL_ERROR
    })
    @RateLimit(perMinute = 10, perDay = 100)
    @PutMapping("/{uid}/meeting-selection")
    public Result<ItemTransactionResponse> selectMeeting(
            @Parameter(description = "取引のUID")
            @PathVariable("uid") String uid,
            @Valid @RequestBody ItemTransactionMeetingSelectionRequest request) {

        ItemTransactionResponse response = itemTransactionService.selectMeeting(uid, request.candidateUid());

        return Result.success(response);
    }

    @Operation(summary = "配送状況取得", description = "取引当事者に発送と受取の日時を返す。")
    @ApiErrors({
            ErrorCode.AUTHENTICATION_FAILED,
            ErrorCode.AUTH_SERVICE_UNAVAILABLE,
            ErrorCode.ACCOUNT_NOT_REGISTERED,
            ErrorCode.ACCOUNT_UNAVAILABLE,
            ErrorCode.RESOURCE_NOT_FOUND,
            ErrorCode.INTERNAL_ERROR
    })
    @GetMapping("/{uid}/shipments")
    public Result<List<ItemTransactionShipmentResponse>> listShipments(
            @Parameter(description = "取引のUID")
            @PathVariable("uid") String uid) {

        List<ItemTransactionShipmentResponse> response = itemTransactionService.listShipments(uid);

        return Result.success(response);
    }

    @Operation(summary = "発送確認", description = "発送者が荷物の発送を登録する。")
    @ApiErrors({
            ErrorCode.RATE_LIMITED,
            ErrorCode.AUTHENTICATION_FAILED,
            ErrorCode.AUTH_SERVICE_UNAVAILABLE,
            ErrorCode.ACCOUNT_NOT_REGISTERED,
            ErrorCode.ACCOUNT_UNAVAILABLE,
            ErrorCode.RESOURCE_NOT_FOUND,
            ErrorCode.ITEM_TRANSACTION_ACTION_FORBIDDEN,
            ErrorCode.ITEM_TRANSACTION_SHIPMENT_UNAVAILABLE,
            ErrorCode.INTERNAL_ERROR
    })
    @RateLimit(perMinute = 10, perDay = 100)
    @PutMapping("/{uid}/shipment-dispatch")
    public Result<ItemTransactionResponse> markShipped(
            @Parameter(description = "取引のUID")
            @PathVariable("uid") String uid) {

        ItemTransactionResponse response = itemTransactionService.markShipped(uid);

        return Result.success(response);
    }

    @Operation(summary = "受取確認", description = "受取人が相手の荷物の受取を確認する。")
    @ApiErrors({
            ErrorCode.RATE_LIMITED,
            ErrorCode.AUTHENTICATION_FAILED,
            ErrorCode.AUTH_SERVICE_UNAVAILABLE,
            ErrorCode.ACCOUNT_NOT_REGISTERED,
            ErrorCode.ACCOUNT_UNAVAILABLE,
            ErrorCode.RESOURCE_NOT_FOUND,
            ErrorCode.ITEM_TRANSACTION_ACTION_FORBIDDEN,
            ErrorCode.ITEM_TRANSACTION_SHIPMENT_UNAVAILABLE,
            ErrorCode.ITEM_TRANSACTION_NOT_SHIPPED,
            ErrorCode.ITEM_TRANSACTION_COMPLETION_UNAVAILABLE,
            ErrorCode.INTERNAL_ERROR
    })
    @RateLimit(perMinute = 10, perDay = 100)
    @PutMapping("/{uid}/shipment-receipt")
    public Result<ItemTransactionResponse> markReceived(
            @Parameter(description = "取引のUID")
            @PathVariable("uid") String uid) {

        ItemTransactionResponse response = itemTransactionService.markReceived(uid);

        return Result.success(response);
    }
}
