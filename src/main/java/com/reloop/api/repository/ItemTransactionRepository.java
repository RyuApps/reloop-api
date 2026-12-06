package com.reloop.api.repository;

import java.util.Collection;

import com.reloop.api.entity.ItemTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * 取引情報リポジトリ
 */
public interface ItemTransactionRepository extends JpaRepository<ItemTransaction, Long> {

    /**
     * 取引申請の重複確認
     * 同じ出品と申請者に該当状態の取引があるか確認する。
     *
     * @param listingId 申請対象の出品 ID
     * @param applicantId 申請者の内部 ID
     * @param statuses 確認する取引状態
     * @return 取引が存在する場合は true
     */
    boolean existsByListingIdAndApplicantIdAndStatusIn(Long listingId, Long applicantId, Collection<String> statuses);
}
