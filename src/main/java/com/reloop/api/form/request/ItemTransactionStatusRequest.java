package com.reloop.api.form.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/**
 * 取引申請の状態更新内容
 *
 * @param status 承認、拒否または撤回後の状態
 */
public record ItemTransactionStatusRequest(
        @NotNull @Pattern(regexp = "approved|declined|withdrawn") String status) {
}
