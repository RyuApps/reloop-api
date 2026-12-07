package com.reloop.api.controller;

import java.util.List;

import com.reloop.api.common.ApiErrors;
import com.reloop.api.common.ErrorCode;
import com.reloop.api.common.RateLimit;
import com.reloop.api.common.Result;
import com.reloop.api.config.OpenApiConfig;
import com.reloop.api.form.request.ItemListingRequest;
import com.reloop.api.form.request.ItemListingUpdateRequest;
import com.reloop.api.form.response.ItemListingEditResponse;
import com.reloop.api.form.response.ItemListingRelistResponse;
import com.reloop.api.form.response.ItemListingResponse;
import com.reloop.api.form.response.OwnedItemListingPageResponse;
import com.reloop.api.form.response.PublishedItemDetailResponse;
import com.reloop.api.form.response.PublishedItemPageResponse;
import com.reloop.api.service.ItemListingService;
import com.reloop.api.service.PublishedItemService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@Tag(name = "アイテム")
@RestController
@RequestMapping("/api/items")
@RequiredArgsConstructor
public class ItemListingController {

    /**
     * 出品サービス
     */
    private final ItemListingService itemListingService;

    /**
     * 公開アイテムサービス
     */
    private final PublishedItemService publishedItemService;

    @Operation(summary = "公開アイテム検索", description = "公開中の出品を条件で絞り込み、ページ単位で返す。エリア条件は公開エリアまたは受け渡し先の都道府県に一致する。")
    @SecurityRequirement(name = OpenApiConfig.FIREBASE_BEARER)
    @ApiErrors({
            ErrorCode.VALIDATION_FAILED,
            ErrorCode.AUTHENTICATION_FAILED,
            ErrorCode.AUTH_SERVICE_UNAVAILABLE,
            ErrorCode.INTERNAL_ERROR
    })
    @GetMapping
    public Result<PublishedItemPageResponse> search(
            @Parameter(description = "検索キーワード")
            @RequestParam(name = "keyword", defaultValue = "") String keyword,
            @Parameter(description = "カテゴリーコード")
            @RequestParam(name = "category", defaultValue = "") String category,
            @Parameter(description = "受け渡しエリア")
            @RequestParam(name = "area", defaultValue = "") String area,
            @Parameter(description = "取引種別")
            @RequestParam(name = "tradeType", defaultValue = "") String tradeType,
            @Parameter(description = "出品の並び順")
            @RequestParam(name = "order", defaultValue = "newest") String order,
            @Parameter(description = "ページ番号（1 始まり）")
            @RequestParam(name = "page", defaultValue = "1") int page) {

        PublishedItemPageResponse response = publishedItemService.search(keyword, category, area, tradeType, order, page);

        return Result.success(response);
    }

    @Operation(summary = "公開アイテム詳細", description = "公開中の出品内容と画像を返す。")
    @SecurityRequirement(name = OpenApiConfig.FIREBASE_BEARER)
    @ApiErrors({
            ErrorCode.RATE_LIMITED,
            ErrorCode.AUTHENTICATION_FAILED,
            ErrorCode.AUTH_SERVICE_UNAVAILABLE,
            ErrorCode.RESOURCE_NOT_FOUND,
            ErrorCode.INTERNAL_ERROR
    })
    @RateLimit(perMinute = 120, perDay = 5000)
    @GetMapping("/{uid}")
    public Result<PublishedItemDetailResponse> getPublished(
            @Parameter(description = "出品のUID")
            @PathVariable("uid") String uid) {

        PublishedItemDetailResponse response = publishedItemService.getDetail(uid);

        return Result.success(response);
    }

    @Operation(summary = "自分の出品一覧", description = "ログイン中のユーザーの出品を状態で絞り込み、メイン画像付きで新着順に10件ずつ返す。")
    @SecurityRequirement(name = OpenApiConfig.FIREBASE_BEARER)
    @ApiErrors({
            ErrorCode.VALIDATION_FAILED,
            ErrorCode.AUTHENTICATION_FAILED,
            ErrorCode.ACCOUNT_NOT_REGISTERED,
            ErrorCode.ACCOUNT_UNAVAILABLE,
            ErrorCode.AUTH_SERVICE_UNAVAILABLE,
            ErrorCode.INTERNAL_ERROR
    })
    @GetMapping("/mine")
    public Result<OwnedItemListingPageResponse> listMine(
            @Parameter(description = "出品状態の絞り込み")
            @RequestParam(name = "status", defaultValue = "all") String status,
            @Parameter(description = "ページ番号（1 始まり）")
            @RequestParam(name = "page", defaultValue = "1") int page) {

        OwnedItemListingPageResponse response = itemListingService.listMine(status, page);

        return Result.success(response);
    }

    @Operation(summary = "アイテム出品", description = "ログイン中のユーザーのアイテムを画像とともに公開する。")
    @SecurityRequirement(name = OpenApiConfig.FIREBASE_BEARER)
    @ApiErrors({
            ErrorCode.RATE_LIMITED,
            ErrorCode.VALIDATION_FAILED,
            ErrorCode.AUTHENTICATION_FAILED,
            ErrorCode.ACCOUNT_NOT_REGISTERED,
            ErrorCode.ACCOUNT_UNAVAILABLE,
            ErrorCode.AUTH_SERVICE_UNAVAILABLE,
            ErrorCode.ITEM_IMAGE_INVALID,
            ErrorCode.ITEM_IMAGE_STORAGE_UNAVAILABLE,
            ErrorCode.INTERNAL_ERROR
    })
    @RateLimit(perMinute = 3, perDay = 30)
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Result<ItemListingResponse> publish(
            @Parameter(description = "出品内容の JSON")
            @Valid @RequestPart("listing") ItemListingRequest request,
            @Parameter(description = "アップロードする出品画像")
            @RequestPart("images") List<MultipartFile> images) {

        ItemListingResponse response = itemListingService.publish(request, images);

        return Result.success(response);
    }

    @Operation(summary = "出品編集内容の取得", description = "ログイン中の出品者に編集対象の出品内容と画像を返す。")
    @SecurityRequirement(name = OpenApiConfig.FIREBASE_BEARER)
    @ApiErrors({
            ErrorCode.AUTHENTICATION_FAILED,
            ErrorCode.ACCOUNT_NOT_REGISTERED,
            ErrorCode.ACCOUNT_UNAVAILABLE,
            ErrorCode.AUTH_SERVICE_UNAVAILABLE,
            ErrorCode.RESOURCE_NOT_FOUND,
            ErrorCode.ITEM_LISTING_NOT_EDITABLE,
            ErrorCode.INTERNAL_ERROR
    })
    @GetMapping("/mine/{uid}")
    public Result<ItemListingEditResponse> getEditable(
            @Parameter(description = "出品のUID")
            @PathVariable("uid") String uid) {

        ItemListingEditResponse response = itemListingService.getEditable(uid);

        return Result.success(response);
    }

    @Operation(summary = "出品内容更新", description = "出品内容と画像の追加・削除・表示順を反映する。")
    @SecurityRequirement(name = OpenApiConfig.FIREBASE_BEARER)
    @ApiErrors({
            ErrorCode.RATE_LIMITED,
            ErrorCode.VALIDATION_FAILED,
            ErrorCode.AUTHENTICATION_FAILED,
            ErrorCode.ACCOUNT_NOT_REGISTERED,
            ErrorCode.ACCOUNT_UNAVAILABLE,
            ErrorCode.AUTH_SERVICE_UNAVAILABLE,
            ErrorCode.RESOURCE_NOT_FOUND,
            ErrorCode.ITEM_LISTING_NOT_EDITABLE,
            ErrorCode.ITEM_LISTING_EDIT_CONFLICT,
            ErrorCode.ITEM_IMAGE_INVALID,
            ErrorCode.ITEM_IMAGE_STORAGE_UNAVAILABLE,
            ErrorCode.INTERNAL_ERROR
    })
    @RateLimit(perMinute = 6, perDay = 100)
    @PutMapping(path = "/mine/{uid}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Result<ItemListingResponse> update(
            @Parameter(description = "出品のUID")
            @PathVariable("uid") String uid,
            @Parameter(description = "更新内容の JSON")
            @Valid @RequestPart("update") ItemListingUpdateRequest request,
            @Parameter(description = "アップロードする出品画像")
            @RequestPart(name = "images", required = false) List<MultipartFile> images) {

        ItemListingResponse response = itemListingService.update(uid, request, images);

        return Result.success(response);
    }

    @Operation(summary = "出品取り消し", description = "ログイン中の出品者が公開中の出品を取り消し済みに変更する。")
    @SecurityRequirement(name = OpenApiConfig.FIREBASE_BEARER)
    @ApiErrors({
            ErrorCode.RATE_LIMITED,
            ErrorCode.AUTHENTICATION_FAILED,
            ErrorCode.ACCOUNT_NOT_REGISTERED,
            ErrorCode.ACCOUNT_UNAVAILABLE,
            ErrorCode.AUTH_SERVICE_UNAVAILABLE,
            ErrorCode.RESOURCE_NOT_FOUND,
            ErrorCode.ITEM_LISTING_NOT_WITHDRAWABLE,
            ErrorCode.INTERNAL_ERROR
    })
    @RateLimit(perMinute = 10, perDay = 100)
    @PostMapping("/mine/{uid}/withdraw")
    public Result<ItemListingResponse> withdraw(
            @Parameter(description = "出品のUID")
            @PathVariable("uid") String uid) {

        ItemListingResponse response = itemListingService.withdraw(uid);

        return Result.success(response);
    }

    @Operation(summary = "アイテム再出品", description = "ログイン中の出品者が取り消し済みの出品を再公開する。")
    @SecurityRequirement(name = OpenApiConfig.FIREBASE_BEARER)
    @ApiErrors({
            ErrorCode.RATE_LIMITED,
            ErrorCode.AUTHENTICATION_FAILED,
            ErrorCode.ACCOUNT_NOT_REGISTERED,
            ErrorCode.ACCOUNT_UNAVAILABLE,
            ErrorCode.AUTH_SERVICE_UNAVAILABLE,
            ErrorCode.RESOURCE_NOT_FOUND,
            ErrorCode.ITEM_LISTING_NOT_RELISTABLE,
            ErrorCode.INTERNAL_ERROR
    })
    @RateLimit(perMinute = 5, perDay = 50)
    @PostMapping("/mine/{uid}/relist")
    public Result<ItemListingRelistResponse> relist(
            @Parameter(description = "出品のUID")
            @PathVariable("uid") String uid) {

        ItemListingRelistResponse response = itemListingService.relist(uid);

        return Result.success(response);
    }
}
