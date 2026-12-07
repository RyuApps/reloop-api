package com.reloop.api.controller;

import java.util.List;

import com.reloop.api.common.ApiErrors;
import com.reloop.api.common.ErrorCode;
import com.reloop.api.common.RateLimit;
import com.reloop.api.common.Result;
import com.reloop.api.config.OpenApiConfig;
import com.reloop.api.form.response.PublishedItemResponse;
import com.reloop.api.service.ItemFavoriteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "お気に入り")
@SecurityRequirement(name = OpenApiConfig.FIREBASE_BEARER)
@RestController
@RequestMapping("/api/favorites")
@RequiredArgsConstructor
public class ItemFavoriteController {

    /** お気に入りサービス */
    private final ItemFavoriteService itemFavoriteService;

    @Operation(summary = "お気に入り一覧取得", description = "ログイン中のアカウントが登録した公開アイテムを返す。")
    @ApiErrors({
            ErrorCode.AUTHENTICATION_FAILED,
            ErrorCode.AUTH_SERVICE_UNAVAILABLE,
            ErrorCode.ACCOUNT_NOT_REGISTERED,
            ErrorCode.ACCOUNT_UNAVAILABLE,
            ErrorCode.INTERNAL_ERROR
    })
    @GetMapping
    public Result<List<PublishedItemResponse>> list() {

        List<PublishedItemResponse> response = itemFavoriteService.list();

        return Result.success(response);
    }

    @Operation(summary = "お気に入り登録", description = "公開アイテムをお気に入りに登録する。")
    @ApiErrors({
            ErrorCode.RATE_LIMITED,
            ErrorCode.AUTHENTICATION_FAILED,
            ErrorCode.AUTH_SERVICE_UNAVAILABLE,
            ErrorCode.ACCOUNT_NOT_REGISTERED,
            ErrorCode.ACCOUNT_UNAVAILABLE,
            ErrorCode.RESOURCE_NOT_FOUND,
            ErrorCode.INTERNAL_ERROR
    })
    @RateLimit(perMinute = 30, perDay = 300)
    @PutMapping("/{uid}")
    public Result<Boolean> add(
            @Parameter(description = "出品のUID")
            @PathVariable("uid") String uid) {

        Boolean response = itemFavoriteService.add(uid);

        return Result.success(response);
    }

    @Operation(summary = "お気に入り解除", description = "ログイン中のアカウントのお気に入りを解除する。")
    @ApiErrors({
            ErrorCode.RATE_LIMITED,
            ErrorCode.AUTHENTICATION_FAILED,
            ErrorCode.AUTH_SERVICE_UNAVAILABLE,
            ErrorCode.ACCOUNT_NOT_REGISTERED,
            ErrorCode.ACCOUNT_UNAVAILABLE,
            ErrorCode.INTERNAL_ERROR
    })
    @RateLimit(perMinute = 30, perDay = 300)
    @DeleteMapping("/{uid}")
    public Result<Boolean> remove(
            @Parameter(description = "出品のUID")
            @PathVariable("uid") String uid) {

        Boolean response = itemFavoriteService.remove(uid);

        return Result.success(response);
    }
}
