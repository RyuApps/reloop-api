package com.reloop.api.repository;

import java.util.List;
import java.util.Optional;

import com.reloop.api.entity.TransactionMeetingCandidate;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * 待ち合わせ候補リポジトリ
 */
public interface TransactionMeetingCandidateRepository extends JpaRepository<TransactionMeetingCandidate, Long> {

    /**
     * 候補日時の取得
     * 取引の待ち合わせ候補を時刻順に取得する。
     *
     * @param transactionId 対象取引の内部 ID
     * @return 待ち合わせ候補
     */
    List<TransactionMeetingCandidate> findByTransactionIdOrderByMeetingAt(Long transactionId);

    /**
     * 選択された候補の取得
     * 対象取引に紐づく候補を公開 UID で検索する。
     *
     * @param transactionId 対象取引の内部 ID
     * @param uid 候補の公開 UID
     * @return 選択された候補
     */
    Optional<TransactionMeetingCandidate> findByTransactionIdAndUid(Long transactionId, String uid);

    /**
     * 候補の登録確認
     * 取引に対して出品者が日時を提示したか確認する。
     *
     * @param transactionId 対象取引の内部 ID
     * @return 候補がある場合は true
     */
    boolean existsByTransactionId(Long transactionId);
}
