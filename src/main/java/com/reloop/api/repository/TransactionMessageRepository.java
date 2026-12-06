package com.reloop.api.repository;

import java.time.OffsetDateTime;
import java.util.List;

import com.reloop.api.entity.TransactionMessage;
import com.reloop.api.form.response.TransactionConversationResponse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * 取引を通じた個別メッセージのリポジトリ
 */
public interface TransactionMessageRepository extends JpaRepository<TransactionMessage, Long> {

    /** 閲覧者と指定相手の成立済み取引 */
    String PARTICIPANT_TRANSACTIONS = """
            SELECT trade.id FROM ItemTransaction trade
            WHERE ((trade.sellerId = :viewer AND trade.applicantId = :partner)
                OR (trade.applicantId = :viewer AND trade.sellerId = :partner))
                AND trade.status IN ('approved', 'completed', 'cancelled')
            """;

    /**
     * 連絡相手の一覧取得
     * 同じ相手との取引をまとめて最新メッセージと未読状態を取得する。
     *
     * @param viewer 閲覧者の内部 ID
     * @return 相手ごとの会話
     */
    @Query("""
            SELECT new com.reloop.api.form.response.TransactionConversationResponse(
                partner.uid, partner.username, partner.avatarUrl,
                latest.body, latest.createdAt,
                CASE WHEN EXISTS (
                    SELECT entry.id FROM TransactionMessage entry
                    WHERE entry.senderId = partner.id AND entry.readAt IS NULL AND entry.transactionId IN (
                        SELECT trade.id FROM ItemTransaction trade
                        WHERE ((trade.sellerId = :viewer AND trade.applicantId = partner.id)
                            OR (trade.applicantId = :viewer AND trade.sellerId = partner.id))
                            AND trade.status IN ('approved', 'completed', 'cancelled')
                    )
                ) THEN true ELSE false END,
                CASE WHEN partner.status = 'ACTIVE' THEN true ELSE false END)
            FROM UserEntity partner
            JOIN ItemTransaction relationship ON relationship.id = (
                SELECT MAX(trade.id) FROM ItemTransaction trade
                WHERE ((trade.sellerId = :viewer AND trade.applicantId = partner.id)
                    OR (trade.applicantId = :viewer AND trade.sellerId = partner.id))
                    AND trade.status IN ('approved', 'completed', 'cancelled'))
            LEFT JOIN TransactionMessage latest ON latest.id = (
                SELECT MAX(entry.id) FROM TransactionMessage entry WHERE entry.transactionId IN (
                    SELECT trade.id FROM ItemTransaction trade
                    WHERE ((trade.sellerId = :viewer AND trade.applicantId = partner.id)
                        OR (trade.applicantId = :viewer AND trade.sellerId = partner.id))
                        AND trade.status IN ('approved', 'completed', 'cancelled')))
            ORDER BY COALESCE(latest.createdAt, relationship.createdAt) DESC, partner.id DESC
            """)
    List<TransactionConversationResponse> findConversations(@Param("viewer") Long viewer);

    /**
     * 会話内のメッセージ取得
     * 同じ相手との全取引にあるメッセージを送信順で取得する。
     *
     * @param viewer 閲覧者の内部 ID
     * @param partner 相手の内部 ID
     * @return 会話内のメッセージ
     */
    @Query("SELECT message FROM TransactionMessage message WHERE message.transactionId IN ("
            + PARTICIPANT_TRANSACTIONS + ") ORDER BY message.id")
    List<TransactionMessage> findMessages(@Param("viewer") Long viewer, @Param("partner") Long partner);

    /**
     * 受信メッセージの既読更新
     * 表示したメッセージまでの同じ相手からのメッセージを既読にする。
     *
     * @param viewer 閲覧者の内部 ID
     * @param partner 相手の内部 ID
     * @param throughUid 表示した最後のメッセージの公開 UID
     * @param readAt 既読日時
     */
    @Modifying
    @Query("UPDATE TransactionMessage message SET message.readAt = :readAt, message.updatedAt = :readAt "
            + "WHERE message.senderId = :partner AND message.readAt IS NULL AND message.transactionId IN ("
            + PARTICIPANT_TRANSACTIONS + ") AND message.id <= "
            + "(SELECT entry.id FROM TransactionMessage entry WHERE entry.uid = :throughUid AND entry.transactionId IN ("
            + PARTICIPANT_TRANSACTIONS + "))")
    void markRead(@Param("viewer") Long viewer, @Param("partner") Long partner,
            @Param("throughUid") String throughUid, @Param("readAt") OffsetDateTime readAt);
}
