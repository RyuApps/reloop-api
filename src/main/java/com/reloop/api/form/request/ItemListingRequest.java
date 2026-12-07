package com.reloop.api.form.request;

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
        @NotBlank @Size(max = 60) String title,
        @NotBlank @Size(max = 32) String category,
        @NotBlank @Size(max = 32) String condition,
        @NotBlank @Size(max = 1000) String description,
        @NotBlank @Size(max = 32) String tradeType,
        @Size(max = 300) String exchangePreference,
        @NotBlank @Size(max = 32) String handoverMethod,
        @Size(max = 32) String prefecture,
        @Size(max = 64) String municipality,
        @Size(max = 300) String handoverDetails,
        @Size(max = 32) String shippingFee) {
}
