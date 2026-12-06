package com.reloop.api.entity;

import java.time.OffsetDateTime;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 直接手渡しの候補日時
 */
@Entity
@Table(name = "transaction_meeting_candidate")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TransactionMeetingCandidate {

    /** 内部主キー */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 候補の公開 UID */
    @Getter
    @Column(length = 16, nullable = false)
    private String uid;

    /** 対象取引の内部 ID */
    @Column(name = "transaction_id")
    private Long transactionId;

    /** 提示した待ち合わせ日時 */
    @Getter
    @Column(name = "meeting_at")
    private OffsetDateTime meetingAt;

    /** 待ち合わせ場所 */
    @Getter
    @Column(name = "meeting_place")
    private String meetingPlace;

    /** 公開 UID の長さ */
    private static final int UID_LENGTH = 16;

    /**
     * 待ち合わせ候補の作成
     * 取引に対して候補日時と共通の待ち合わせ場所を記録する。
     *
     * @param transactionId 取引の内部 ID
     * @param meetingAt 候補日時
     * @param meetingPlace 待ち合わせ場所
     */
    public TransactionMeetingCandidate(Long transactionId, OffsetDateTime meetingAt, String meetingPlace) {

        this.uid = UUID.randomUUID().toString().replace("-", "").substring(0, UID_LENGTH);
        this.transactionId = transactionId;
        this.meetingAt = meetingAt;
        this.meetingPlace = meetingPlace;
    }
}
