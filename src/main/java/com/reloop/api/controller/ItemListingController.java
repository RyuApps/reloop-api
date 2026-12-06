package com.reloop.api.controller;

import java.util.List;

import com.reloop.api.common.ApiErrors;
import com.reloop.api.common.ErrorCode;
import com.reloop.api.common.Result;
import com.reloop.api.config.OpenApiConfig;
import com.reloop.api.form.request.ItemListingRequest;
import com.reloop.api.form.response.ItemListingResponse;
import com.reloop.api.service.ItemListingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@Tag(name = "アイテム")
@RestController
@RequiredArgsConstructor
public class ItemListingController {

    /**
     * 出品サービス
     */
    private final ItemListingService itemListingService;

    @Operation(summary = "アイテム出品", description = "ログイン中のユーザーのアイテムを画像とともに公開する。")
    @SecurityRequirement(name = OpenApiConfig.FIREBASE_BEARER)
    @ApiErrors({
            ErrorCode.VALIDATION_FAILED,
            ErrorCode.AUTHENTICATION_FAILED,
            ErrorCode.ACCOUNT_NOT_REGISTERED,
            ErrorCode.ACCOUNT_UNAVAILABLE,
            ErrorCode.AUTH_SERVICE_UNAVAILABLE,
            ErrorCode.ITEM_IMAGE_INVALID,
            ErrorCode.ITEM_IMAGE_STORAGE_UNAVAILABLE,
            ErrorCode.INTERNAL_ERROR
    })
    @PostMapping(path = "/api/items", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Result<ItemListingResponse> publish(
            @Valid @RequestPart("listing") ItemListingRequest request,
            @RequestPart("images") List<MultipartFile> images) {

        ItemListingResponse response = itemListingService.publish(request, images);

        return Result.success(response);
    }
}
