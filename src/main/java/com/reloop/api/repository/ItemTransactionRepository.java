package com.reloop.api.repository;

import java.util.Collection;
import java.util.Optional;

import com.reloop.api.entity.ItemTransaction;
import com.reloop.api.form.response.ItemTransactionResponse;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * 取引情報リポジトリ
 */
public interface ItemTransactionRepository extends JpaRepository<ItemTransaction, Long> {

    /** 参加者に公開する取引情報の取得 */
    String PARTICIPANT_PROJECTION = """
            SELECT new com.reloop.api.form.response.ItemTransactionResponse(
                trade.uid, trade.status, trade.createdAt, CASE WHEN trade.sellerId = :viewer THEN 'incoming' ELSE 'outgoing' END,
                partner.uid, partner.username, partner.avatarUrl, listing.uid, listing.title, listing.category, listing.area,
                listing.status, trade.tradeType, image.imageUrl, offered.title, trade.handoverMethod, trade.shippingFee,
            """;

    /** 取引、出品および取引相手の結合 */
    String TRANSACTION_JOINS = """
            FROM ItemTransaction trade
            JOIN ItemListing listing ON listing.id = trade.listingId
            JOIN UserEntity partner ON partner.id = CASE WHEN trade.sellerId = :viewer THEN trade.applicantId ELSE trade.sellerId END
            LEFT JOIN ItemListing offered ON offered.id = trade.offeredListingId
            LEFT JOIN ItemImage image ON image.listingId = trade.listingId AND image.sortOrder = 0
            """;

    /** 取引の当事者に限る公開条件 */
    String PARTICIPANTS = """
            WHERE (trade.sellerId = :viewer OR trade.applicantId = :viewer)
            """;

    /** 一覧のフィルター条件 */
    String SECTION = """
            AND (:section = 'all'
                OR (:section = 'history' AND trade.status NOT IN ('pending', 'approved'))
                OR (trade.status IN ('pending', 'approved')
                    AND ((:section = 'incoming' AND trade.sellerId = :viewer)
                        OR (:section = 'outgoing' AND trade.applicantId = :viewer))))
            """;

    /**
     * 完了取引数の取得
     * ユーザーが当事者として完了した取引の件数を返す。
     *
     * @param viewer ユーザーの内部 ID
     * @return 完了した取引の件数
     */
    @Query("SELECT COUNT(trade) FROM ItemTransaction trade " + PARTICIPANTS + " AND trade.status = 'completed'")
    long countCompletedTransactions(@Param("viewer") Long viewer);

    /**
     * 参加取引の一覧取得
     * 閲覧者の取引を申請日時の降順で返す。
     *
     * @param viewer 閲覧者の内部 ID
     * @param section 一覧区分
     * @param pageable ページ条件
     * @return 参加取引のページ
     */
    @Query(value = PARTICIPANT_PROJECTION + """
                CAST(NULL AS string), CAST(NULL AS OffsetDateTime), CAST(NULL AS string),
                CAST(NULL AS string), CAST(NULL AS string),
                CAST(NULL AS string), CAST(NULL AS string), CAST(NULL AS string), CAST(NULL AS string), CAST(NULL AS string))
            """ + TRANSACTION_JOINS + PARTICIPANTS + SECTION
            + "ORDER BY trade.createdAt DESC, trade.id DESC",
            countQuery = "SELECT COUNT(trade) FROM ItemTransaction trade " + PARTICIPANTS + SECTION)
    Page<ItemTransactionResponse> findParticipating(
            @Param("viewer") Long viewer, @Param("section") String section,
            Pageable pageable);

    /**
     * 参加取引の詳細取得
     * 当事者に限り指定取引と申請メッセージを返す。
     *
     * @param viewer 閲覧者の内部 ID
     * @param uid 取引の公開 UID
     * @return 参加取引の詳細
     */
    @Query(PARTICIPANT_PROJECTION + """
                trade.applicationMessage, meeting.meetingAt, meeting.meetingPlace,
                CASE WHEN trade.handoverMethod = 'shipping'
                    AND (trade.applicantId = :viewer OR trade.status IN ('pending', 'approved', 'completed'))
                    THEN trade.applicantShippingAddress ELSE NULL END,
                CASE WHEN trade.applicantId = :viewer AND trade.handoverMethod = 'shipping'
                    AND trade.tradeType = 'exchange' AND trade.status IN ('approved', 'completed')
                    THEN trade.sellerShippingAddress ELSE NULL END,
                offered.uid, offered.category, offered.condition, offered.status, offeredImage.imageUrl)
            """ + TRANSACTION_JOINS + """
            LEFT JOIN ItemImage offeredImage ON offeredImage.listingId = offered.id AND offeredImage.sortOrder = 0
            LEFT JOIN TransactionMeeting meeting ON meeting.transactionId = trade.id
                AND trade.status IN ('approved', 'completed', 'cancelled') AND trade.handoverMethod = 'in-person'
            """ + PARTICIPANTS + "AND trade.uid = :uid")
    Optional<ItemTransactionResponse> findParticipatingByUid(
            @Param("viewer") Long viewer, @Param("uid") String uid);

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

    /**
     * 参加取引のロック
     * 同じ申請の状態を複数の操作が同時に更新することを防ぐ。
     *
     * @param viewer 閲覧者の内部 ID
     * @param uid 取引の公開 UID
     * @return 更新対象の参加取引
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT trade FROM ItemTransaction trade " + PARTICIPANTS + "AND trade.uid = :uid")
    Optional<ItemTransaction> findLockedParticipatingByUid(@Param("viewer") Long viewer, @Param("uid") String uid);

    /**
     * 参加取引の取得
     * 当事者の取引情報を候補日時の閲覧に使用する。
     *
     * @param viewer 閲覧者の内部 ID
     * @param uid 取引の公開 UID
     * @return 閲覧可能な取引
     */
    @Query("SELECT trade FROM ItemTransaction trade " + PARTICIPANTS + "AND trade.uid = :uid")
    Optional<ItemTransaction> findParticipatingEntityByUid(@Param("viewer") Long viewer, @Param("uid") String uid);
}
