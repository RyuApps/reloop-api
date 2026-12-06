package com.reloop.api.repository;

import java.util.Optional;

import com.reloop.api.entity.TransactionMeeting;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * 待ち合わせ情報リポジトリ
 */
public interface TransactionMeetingRepository extends JpaRepository<TransactionMeeting, Long> {

    /**
     * 待ち合わせ情報の取得
     * 対象取引に登録された日時と場所を取得する。
     *
     * @param transactionId 取引の内部 ID
     * @return 登録済みの待ち合わせ情報
     */
    Optional<TransactionMeeting> findByTransactionId(Long transactionId);

    /**
     * 待ち合わせ情報の確認
     * 取引に予定が登録されているか確認する。
     *
     * @param transactionId 取引の内部 ID
     * @return 予定がある場合は true
     */
    boolean existsByTransactionId(Long transactionId);
}
