package com.reloop.api.repository;

import java.time.OffsetDateTime;
import java.util.List;

import com.reloop.api.entity.Notification;
import com.reloop.api.form.response.NotificationResponse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * お知らせリポジトリ
 */
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    /**
     * 受信したお知らせの取得
     * 受信者のお知らせと画面遷移用の公開 UID を新着順に返す。
     *
     * @param recipientId 受信者の内部 ID
     * @return お知らせ一覧
     */
    @Query("""
            SELECT new com.reloop.api.form.response.NotificationResponse(
                notification.uid, notification.kind, notification.title,
                CASE WHEN notification.kind = 'transaction' AND notification.title = '取引の申請が届きました'
                    AND (notification.body = '取引詳細で申し込み内容を確認できます。'
                        OR notification.body LIKE '%さんから「%」の%の申し込みがありました。')
                    AND applicant.username IS NOT NULL
                    THEN CONCAT(applicant.username, 'さんから ',
                        CASE WHEN trade.tradeType = 'exchange' THEN '物々交換' ELSE '無償譲渡' END,
                        ' の申し込みがありました。')
                    WHEN notification.kind = 'transaction' AND notification.title = '申請が承認されました'
                        THEN CASE WHEN trade.handoverMethod = 'shipping'
                            THEN '配送の準備が始まります。発送のお知らせをお待ちください。'
                            ELSE '取引詳細で出品者が提示した候補から、都合のよい日時を選んでください。' END
                    WHEN notification.kind = 'transaction' AND notification.title = '申請が承認されませんでした'
                        THEN '今回は取引が成立しませんでした。'
                    WHEN notification.kind = 'transaction' AND notification.title = '申請が取り消されました'
                        THEN '申請者が申し込みを取り消しました。この申請への対応は不要です。'
                    WHEN notification.kind = 'transaction' AND notification.title = '受け渡しの予定が確定しました'
                        THEN '申請者が候補日時を選びました。取引詳細で確定した日時と場所を確認してください。'
                    WHEN notification.kind = 'transaction' AND notification.title = 'アイテムが発送されました'
                        THEN 'アイテムが届いたら、取引詳細で「受け取りました」を選んでください。'
                    WHEN notification.kind = 'transaction' AND notification.title = 'アイテムの受け取りが確認されました'
                        THEN '相手が荷物を受け取りました。交換は双方の受取確認が揃うと完了します。'
                    WHEN notification.kind = 'transaction' AND notification.title = '取引が完了しました'
                        THEN '取引履歴から、いつでも取引内容を確認できます。'
                    WHEN notification.kind = 'message' AND sender.username IS NOT NULL
                        THEN CONCAT(sender.username, 'さんからのメッセージを確認できます。')
                    ELSE notification.body END, notification.createdAt,
                CASE WHEN notification.readAt IS NULL THEN true ELSE false END, trade.uid, sender.uid)
            FROM Notification notification
            LEFT JOIN ItemTransaction trade ON trade.id = notification.transactionId
            LEFT JOIN UserEntity applicant ON applicant.id = trade.applicantId
            LEFT JOIN TransactionMessage message ON message.id = notification.messageId
            LEFT JOIN UserEntity sender ON sender.id = message.senderId
            WHERE notification.recipientId = :recipientId
            ORDER BY notification.createdAt DESC, notification.id DESC
            """)
    List<NotificationResponse> findInbox(@Param("recipientId") Long recipientId);

    /**
     * お知らせの既読更新
     * 指定されたお知らせ、または受信者の全未読を既読にする。
     *
     * @param recipientId 受信者の内部 ID
     * @param uid お知らせの公開 UID。全件の場合は null。
     * @param readAt 既読日時
     */
    @Modifying
    @Query("""
            UPDATE Notification notification SET notification.readAt = :readAt, notification.updatedAt = :readAt
            WHERE notification.recipientId = :recipientId AND notification.readAt IS NULL
                AND (:uid IS NULL OR notification.uid = :uid)
            """)
    void markRead(@Param("recipientId") Long recipientId, @Param("uid") String uid,
            @Param("readAt") OffsetDateTime readAt);
}
