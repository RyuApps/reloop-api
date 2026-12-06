package com.reloop.api.form.response;

import java.time.OffsetDateTime;

/**
 * 待ち合わせ候補の表示情報
 *
 * @param uid 候補の公開 UID
 * @param meetingAt 候補日時
 * @param meetingPlace 待ち合わせ場所
 */
public record ItemTransactionMeetingCandidateResponse(String uid, OffsetDateTime meetingAt, String meetingPlace) {
}
