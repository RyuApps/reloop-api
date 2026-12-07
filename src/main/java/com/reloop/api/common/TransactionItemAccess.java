package com.reloop.api.common;

import com.reloop.api.common.enums.ItemListingStatus;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/** 取引当事者に対する出品詳細の公開条件 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class TransactionItemAccess {

    /**
     * 出品詳細の公開判定
     * 取引に含まれる出品を現在の状態で閲覧できるか判定する。
     *
     * @param transactionStatus 取引状態
     * @param listingStatus 出品状態
     * @return 詳細を閲覧できる場合は true
     */
    public static boolean canViewDetail(String transactionStatus, String listingStatus) {

        return ItemListingStatus.PUBLISHED.getCode().equals(listingStatus)
                || (("approved".equals(transactionStatus) || "completed".equals(transactionStatus))
                    && (ItemListingStatus.RESERVED.getCode().equals(listingStatus)
                        || ItemListingStatus.COMPLETED.getCode().equals(listingStatus)));
    }
}
