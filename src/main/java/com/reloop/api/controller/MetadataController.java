package com.reloop.api.controller;

import java.util.Arrays;
import java.util.List;

import com.reloop.api.common.Result;
import com.reloop.api.common.enums.ItemCategory;
import com.reloop.api.common.enums.ItemListingStatus;
import com.reloop.api.common.enums.ItemReportReason;
import com.reloop.api.common.enums.ItemTransactionSection;
import com.reloop.api.form.response.ItemCategoryResponse;
import com.reloop.api.form.response.ItemListingStatusFilterResponse;
import com.reloop.api.form.response.ItemReportReasonResponse;
import com.reloop.api.form.response.ItemTransactionSectionResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "メタデータ")
@RestController
@RequestMapping("/api/metadata")
public class MetadataController {

    @Operation(summary = "アイテムカテゴリー一覧", description = "アイテムの検索・出品に使うカテゴリーを表示順で返す。")
    @GetMapping("/item-categories")
    public Result<List<ItemCategoryResponse>> listCategories() {

        List<ItemCategoryResponse> categories = Arrays.stream(ItemCategory.values())
                .map(category -> new ItemCategoryResponse(category.getCode(), category.getLabel()))
                .toList();

        return Result.success(categories);
    }

    @Operation(summary = "出品状態一覧", description = "出品一覧で使う状態の絞り込み選択肢を表示順で返す。")
    @GetMapping("/listing-statuses")
    public Result<List<ItemListingStatusFilterResponse>> listListingStatuses() {

        List<ItemListingStatusFilterResponse> statuses = Arrays.stream(ItemListingStatus.values())
                .map(status -> new ItemListingStatusFilterResponse(status.getCode(), status.getLabel()))
                .toList();

        return Result.success(statuses);
    }

    @Operation(summary = "取引一覧区分取得", description = "取引一覧で使う絞り込み選択肢を表示順で返す。")
    @GetMapping("/transaction-sections")
    public Result<List<ItemTransactionSectionResponse>> listTransactionSections() {

        List<ItemTransactionSectionResponse> sections = Arrays.stream(ItemTransactionSection.values())
                .map(section -> new ItemTransactionSectionResponse(section.getCode(), section.getLabel()))
                .toList();

        return Result.success(sections);
    }

    @Operation(summary = "出品通報理由一覧", description = "出品通報の理由を表示順で返す。")
    @GetMapping("/item-report-reasons")
    public Result<List<ItemReportReasonResponse>> listItemReportReasons() {

        List<ItemReportReasonResponse> reasons = Arrays.stream(ItemReportReason.values())
                .map(reason -> new ItemReportReasonResponse(reason.getCode(), reason.getLabel()))
                .toList();

        return Result.success(reasons);
    }
}
