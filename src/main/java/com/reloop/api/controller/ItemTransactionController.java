package com.reloop.api.controller;

import com.reloop.api.common.ApiErrors;
import com.reloop.api.common.ErrorCode;
import com.reloop.api.common.Result;
import com.reloop.api.config.OpenApiConfig;
import com.reloop.api.form.response.ItemTransactionPageResponse;
import com.reloop.api.form.response.ItemTransactionResponse;
import com.reloop.api.service.ItemTransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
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
            @RequestParam(name = "section", defaultValue = "all") String section,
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
    public Result<ItemTransactionResponse> getDetail(@PathVariable("uid") String uid) {

        ItemTransactionResponse response = itemTransactionService.getDetail(uid);

        return Result.success(response);
    }
}
