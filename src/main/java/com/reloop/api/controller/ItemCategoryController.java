package com.reloop.api.controller;

import java.util.Arrays;
import java.util.List;

import com.reloop.api.common.Result;
import com.reloop.api.common.enums.ItemCategory;
import com.reloop.api.form.response.ItemCategoryResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "アイテム")
@RestController
public class ItemCategoryController {

    @Operation(summary = "アイテムカテゴリー一覧", description = "アイテムの検索・出品に使うカテゴリーを表示順で返す。")
    @GetMapping("/api/items/categories")
    public Result<List<ItemCategoryResponse>> listCategories() {

        List<ItemCategoryResponse> categories = Arrays.stream(ItemCategory.values())
                .map(category -> new ItemCategoryResponse(category.getCode(), category.getLabel()))
                .toList();

        return Result.success(categories);
    }
}
