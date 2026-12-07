package com.reloop.api.controller;

import java.util.List;

import com.reloop.api.common.ApiErrors;
import com.reloop.api.common.ErrorCode;
import com.reloop.api.common.RateLimit;
import com.reloop.api.common.Result;
import com.reloop.api.config.OpenApiConfig;
import com.reloop.api.form.request.ItemApplicationRequest;
import com.reloop.api.form.response.ItemApplicationOfferResponse;
import com.reloop.api.form.response.ItemApplicationResponse;
import com.reloop.api.service.ItemApplicationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "取引申請")
@SecurityRequirement(name = OpenApiConfig.FIREBASE_BEARER)
@RestController
@RequestMapping("/api/item-applications")
@RequiredArgsConstructor
public class ItemApplicationController {

    /** アイテムの取引申請サービス */
    private final ItemApplicationService itemApplicationService;

    @Operation(summary = "交換品候補取得", description = "ログイン中のユーザーの公開中の出品を返す。")
    @ApiErrors({
            ErrorCode.AUTHENTICATION_FAILED,
            ErrorCode.AUTH_SERVICE_UNAVAILABLE,
            ErrorCode.ACCOUNT_NOT_REGISTERED,
            ErrorCode.ACCOUNT_UNAVAILABLE,
            ErrorCode.INTERNAL_ERROR
    })
    @GetMapping("/offers")
    public Result<List<ItemApplicationOfferResponse>> listOffers() {

        List<ItemApplicationOfferResponse> response = itemApplicationService.listOffers();

        return Result.success(response);
    }

    @Operation(summary = "取引申請登録", description = "無償譲渡または物々交換を申し込み、承認待ちの取引を登録する。")
    @ApiErrors({
            ErrorCode.RATE_LIMITED,
            ErrorCode.VALIDATION_FAILED,
            ErrorCode.AUTHENTICATION_FAILED,
            ErrorCode.AUTH_SERVICE_UNAVAILABLE,
            ErrorCode.ACCOUNT_NOT_REGISTERED,
            ErrorCode.ACCOUNT_UNAVAILABLE,
            ErrorCode.RESOURCE_NOT_FOUND,
            ErrorCode.ITEM_APPLICATION_OWN_LISTING,
            ErrorCode.ITEM_APPLICATION_INVALID_OFFER,
            ErrorCode.ITEM_APPLICATION_SHIPPING_ADDRESS_REQUIRED,
            ErrorCode.ITEM_APPLICATION_ALREADY_EXISTS,
            ErrorCode.INTERNAL_ERROR
    })
    @RateLimit(perMinute = 5, perDay = 30)
    @PostMapping("/{listingUid}")
    public Result<ItemApplicationResponse> apply(
            @Parameter(description = "取引を申し込む出品のUID")
            @PathVariable("listingUid") String listingUid,
            @Valid @RequestBody ItemApplicationRequest request) {

        ItemApplicationResponse response = itemApplicationService.apply(listingUid, request);

        return Result.success(response);
    }
}
