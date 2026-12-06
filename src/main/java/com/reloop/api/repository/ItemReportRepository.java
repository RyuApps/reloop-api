package com.reloop.api.repository;

import java.util.Optional;

import com.reloop.api.entity.ItemReport;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * 出品通報リポジトリ
 */
public interface ItemReportRepository extends JpaRepository<ItemReport, Long> {

    /**
     * 対応待ちの通報取得
     * 同じ通報者と出品に紐づく未処理の通報を取得する。
     *
     * @param reporterId 通報者の内部 ID
     * @param listingId 対象出品の内部 ID
     * @param status 検索する対応状態
     * @return 最も新しい該当通報
     */
    Optional<ItemReport> findFirstByReporterIdAndReportedListingIdAndStatusOrderByIdDesc(
            Long reporterId, Long listingId, String status);
}
