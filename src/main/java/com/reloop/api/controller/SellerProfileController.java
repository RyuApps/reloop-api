package com.reloop.api.controller;

import com.reloop.api.common.ApiErrors;
import com.reloop.api.common.ErrorCode;
import com.reloop.api.common.Result;
import com.reloop.api.config.OpenApiConfig;
import com.reloop.api.form.response.SellerListingsResponse;
import com.reloop.api.form.response.SellerProfileResponse;
import com.reloop.api.service.SellerProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "出品者")
@RestController
@RequestMapping("/api/sellers")
@RequiredArgsConstructor
public class SellerProfileController {

    /** 出品者プロフィールの参照サービス */
    private final SellerProfileService sellerProfileService;

    @Operation(summary = "出品者プロフィール取得", description = "公開プロフィールと出品・取引の統計を返す。")
    @SecurityRequirement(name = OpenApiConfig.FIREBASE_BEARER)
    @ApiErrors({
            ErrorCode.AUTHENTICATION_FAILED,
            ErrorCode.AUTH_SERVICE_UNAVAILABLE,
            ErrorCode.VALIDATION_FAILED,
            ErrorCode.RESOURCE_NOT_FOUND,
            ErrorCode.INTERNAL_ERROR
    })
    @GetMapping("/{uid}")
    public Result<SellerProfileResponse> getProfile(
            @Parameter(description = "出品者のUID")
            @PathVariable("uid") String uid) {

        SellerProfileResponse response = sellerProfileService.getProfile(uid);

        return Result.success(response);
    }

    @Operation(summary = "出品者の出品一覧取得", description = "公開中または取引完了の出品をページ単位で返す。")
    @SecurityRequirement(name = OpenApiConfig.FIREBASE_BEARER)
    @ApiErrors({
            ErrorCode.AUTHENTICATION_FAILED,
            ErrorCode.AUTH_SERVICE_UNAVAILABLE,
            ErrorCode.VALIDATION_FAILED,
            ErrorCode.RESOURCE_NOT_FOUND,
            ErrorCode.INTERNAL_ERROR
    })
    @GetMapping("/{uid}/items")
    public Result<SellerListingsResponse> getListings(
            @Parameter(description = "出品者のUID")
            @PathVariable("uid") String uid,
            @Parameter(description = "出品状態の絞り込み")
            @RequestParam(name = "status", defaultValue = "published") String status,
            @Parameter(description = "ページ番号（1 始まり）")
            @RequestParam(name = "page", defaultValue = "1") int page) {

        SellerListingsResponse response = sellerProfileService.getListings(uid, status, page);

        return Result.success(response);
    }
}
