package com.reloop.api.form.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;

/**
 * アイテムの取引申請内容
 *
 * @param offeredItemUid 交換品の公開 UID
 * @param message 出品者へのメッセージ
 * @param shippingAddress 配送申請時の申請者の受取先
 */
public record ItemApplicationRequest(
        @Schema(description = "交換品のUID")
        @Size(max = 16) String offeredItemUid,
        @Schema(description = "出品者へのメッセージ")
        @Size(max = 500) String message,
        @Schema(description = "配送申請時の申請者の受取先")
        @Size(max = 512) String shippingAddress) {
}
