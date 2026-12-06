package com.reloop.api.form.request;

import java.time.OffsetDateTime;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * 直接手渡しの待ち合わせ予定
 *
 * @param meetingAt 待ち合わせ日時
 * @param meetingPlace 待ち合わせ場所
 */
public record ItemTransactionMeetingRequest(
        @NotNull @Future OffsetDateTime meetingAt,
        @NotBlank @Size(max = 256) String meetingPlace) {
}
