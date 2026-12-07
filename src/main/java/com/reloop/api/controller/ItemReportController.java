package com.reloop.api.controller;

import com.reloop.api.common.ApiErrors;
import com.reloop.api.common.ErrorCode;
import com.reloop.api.common.RateLimit;
import com.reloop.api.common.Result;
import com.reloop.api.config.OpenApiConfig;
import com.reloop.api.form.request.ItemReportRequest;
import com.reloop.api.form.response.ItemReportResponse;
import com.reloop.api.service.ItemReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "出品通報")
@SecurityRequirement(name = OpenApiConfig.FIREBASE_BEARER)
@RestController
@RequestMapping("/api/item-reports")
@RequiredArgsConstructor
public class ItemReportController {

    /** 出品通報の受付サービス */
    private final ItemReportService itemReportService;

    @Operation(summary = "出品通報登録", description = "公開中の出品に対する通報を受け付ける。未処理の通報がある場合は既存の通報を返す。")
    @ApiErrors({
            ErrorCode.RATE_LIMITED,
            ErrorCode.AUTHENTICATION_FAILED,
            ErrorCode.AUTH_SERVICE_UNAVAILABLE,
            ErrorCode.ACCOUNT_NOT_REGISTERED,
            ErrorCode.ACCOUNT_UNAVAILABLE,
            ErrorCode.VALIDATION_FAILED,
            ErrorCode.RESOURCE_NOT_FOUND,
            ErrorCode.ITEM_REPORT_OWN_LISTING,
            ErrorCode.INTERNAL_ERROR
    })
    @RateLimit(perMinute = 5, perDay = 30)
    @PostMapping("/{listingUid}")
    public Result<ItemReportResponse> submit(
            @Parameter(description = "通報する出品のUID")
            @PathVariable("listingUid") String listingUid,
            @Valid @RequestBody ItemReportRequest request) {

        ItemReportResponse response = itemReportService.submit(listingUid, request);

        return Result.success(response);
    }
}
