package com.reloop.api.form.request;

import java.time.OffsetDateTime;
import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * 取引申請の状態更新内容
 *
 * @param status 承認、拒否または撤回後の状態
 * @param meetingCandidates 直接手渡しの候補日時
 * @param meetingPlace 候補日時に共通する待ち合わせ場所
 * @param sellerShippingAddress 配送による物々交換の承認時に登録する出品者の受取先
 */
public record ItemTransactionStatusRequest(
        @Schema(description = "承認、拒否または撤回後の状態")
        @NotNull @Pattern(regexp = "approved|declined|withdrawn") String status,
        @Schema(description = "直接手渡しの候補日時")
        @Size(max = 3) List<@NotNull OffsetDateTime> meetingCandidates,
        @Schema(description = "候補日時に共通する待ち合わせ場所")
        @Size(max = 256) String meetingPlace,
        @Schema(description = "配送による物々交換の承認時に登録する出品者の受取先")
        @Size(max = 512) String sellerShippingAddress) {
}
