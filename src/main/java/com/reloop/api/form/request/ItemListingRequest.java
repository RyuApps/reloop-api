package com.reloop.api.form.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * アイテム出品リクエスト
 *
 * @param title アイテム名
 * @param category カテゴリーコード
 * @param condition アイテムの状態
 * @param description アイテムの説明
 * @param tradeType 取引種別
 * @param exchangePreference 交換希望
 * @param handoverMethod 受け渡し方法
 * @param prefecture 手渡し先の都道府県
 * @param municipality 手渡し先の市区町村
 * @param handoverDetails 受け渡しの補足
 * @param shippingFee 送料負担
 */
public record ItemListingRequest(
        @Schema(description = "アイテム名")
        @NotBlank @Size(max = 60) String title,
        @Schema(description = "カテゴリーコード")
        @NotBlank @Size(max = 32) String category,
        @Schema(description = "アイテムの状態")
        @NotBlank @Size(max = 32) String condition,
        @Schema(description = "アイテムの説明")
        @NotBlank @Size(max = 1000) String description,
        @Schema(description = "取引種別")
        @NotBlank @Size(max = 32) String tradeType,
        @Schema(description = "交換希望")
        @Size(max = 300) String exchangePreference,
        @Schema(description = "受け渡し方法")
        @NotBlank @Size(max = 32) String handoverMethod,
        @Schema(description = "手渡し先の都道府県")
        @Size(max = 32) String prefecture,
        @Schema(description = "手渡し先の市区町村")
        @Size(max = 64) String municipality,
        @Schema(description = "受け渡しの補足")
        @Size(max = 300) String handoverDetails,
        @Schema(description = "送料負担")
        @Size(max = 32) String shippingFee) {
}
