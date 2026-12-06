package com.reloop.api.repository;

import java.util.List;
import java.util.Optional;

import com.reloop.api.entity.TransactionShipment;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * 取引の配送リポジトリ
 */
public interface TransactionShipmentRepository extends JpaRepository<TransactionShipment, Long> {

    /**
     * 取引の配送一覧
     * 対象取引に登録された各方向の配送を返す。
     *
     * @param transactionId 取引の内部 ID
     * @return 取引の配送記録
     */
    List<TransactionShipment> findByTransactionId(Long transactionId);

    /**
     * 発送者の配送取得
     * 対象取引の発送者に対応する配送を返す。
     *
     * @param transactionId 取引の内部 ID
     * @param senderId 発送者の内部 ID
     * @return 発送者の配送記録
     */
    Optional<TransactionShipment> findByTransactionIdAndSenderId(Long transactionId, Long senderId);

    /**
     * 受取の完了件数取得
     * 受取確認済みの配送数を返す。
     *
     * @param transactionId 取引の内部 ID
     * @return 受取確認済み件数
     */
    long countByTransactionIdAndReceivedAtIsNotNull(Long transactionId);
}
