package com.reloop.api.form.request;

import jakarta.validation.constraints.Size;

/**
 * アイテムの取引申請内容
 *
 * @param offeredItemUid 交換品の公開 UID
 * @param message 出品者へのメッセージ
 * @param shippingAddress 配送申請時の申請者の受取先
 */
public record ItemApplicationRequest(
        @Size(max = 16) String offeredItemUid,
        @Size(max = 500) String message,
        @Size(max = 512) String shippingAddress) {
}
