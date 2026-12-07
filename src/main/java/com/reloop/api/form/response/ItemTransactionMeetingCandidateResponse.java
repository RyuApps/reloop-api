package com.reloop.api.form.response;

import java.time.OffsetDateTime;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 待ち合わせ候補の表示情報
 *
 * @param uid 候補の公開 UID
 * @param meetingAt 候補日時
 * @param meetingPlace 待ち合わせ場所
 */
public record ItemTransactionMeetingCandidateResponse(
        @Schema(description = "候補のUID")
        String uid,
        @Schema(description = "候補日時")
        OffsetDateTime meetingAt,
        @Schema(description = "待ち合わせ場所")
        String meetingPlace) {
}
