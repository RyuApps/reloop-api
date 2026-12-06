package com.reloop.api.entity;

import java.time.OffsetDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * 直接手渡しの待ち合わせ情報
 */
@Entity
@Table(name = "transaction_meeting")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TransactionMeeting {

    /** 内部主キー */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 対象取引の内部 ID */
    @Column(name = "transaction_id")
    private Long transactionId;

    /** 待ち合わせ日時 */
    @Column(name = "meeting_at")
    private OffsetDateTime meetingAt;

    /** 待ち合わせ場所 */
    @Column(name = "meeting_place")
    private String meetingPlace;

    /** 最終更新日時 */
    @Column(name = "updated_at")
    private OffsetDateTime updatedAt;

    /**
     * 待ち合わせ情報の開始
     * 予定を紐づける取引を記録する。
     *
     * @param transactionId 対象取引の内部 ID
     */
    public TransactionMeeting(Long transactionId) {

        this.transactionId = transactionId;
    }

    /**
     * 待ち合わせの更新
     * 日時と場所を一緒に保存する。
     *
     * @param meetingAt 待ち合わせ日時
     * @param meetingPlace 待ち合わせ場所
     */
    public void schedule(OffsetDateTime meetingAt, String meetingPlace) {

        this.meetingAt = meetingAt;
        this.meetingPlace = meetingPlace;
        this.updatedAt = OffsetDateTime.now();
    }
}
