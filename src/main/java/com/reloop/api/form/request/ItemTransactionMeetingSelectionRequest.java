package com.reloop.api.form.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 待ち合わせ候補の選択内容
 *
 * @param candidateUid 選択した候補の公開 UID
 */
public record ItemTransactionMeetingSelectionRequest(@NotBlank @Size(max = 16) String candidateUid) {
}
