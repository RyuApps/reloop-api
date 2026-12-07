package com.reloop.api.form.request;

import java.time.OffsetDateTime;
import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * 出品内容の更新リクエスト
 *
 * @param listing 更新する出品内容
 * @param updatedAt 編集開始時の更新日時
 * @param imageOrder 画像 UID または新しい画像を示す new の並び
 */
public record ItemListingUpdateRequest(
        @Schema(description = "更新する出品内容")
        @Valid @NotNull ItemListingRequest listing,
        @Schema(description = "編集開始時の更新日時")
        @NotNull OffsetDateTime updatedAt,
        @Schema(description = "画像 UID または新しい画像を示す new の並び")
        @NotNull @Size(min = 1, max = 6) List<@NotBlank String> imageOrder) {
}
