package com.reloop.api.controller;

import java.util.List;

import com.reloop.api.common.ApiErrors;
import com.reloop.api.common.ErrorCode;
import com.reloop.api.common.RateLimit;
import com.reloop.api.common.Result;
import com.reloop.api.config.OpenApiConfig;
import com.reloop.api.form.response.NotificationResponse;
import com.reloop.api.service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "お知らせ")
@SecurityRequirement(name = OpenApiConfig.FIREBASE_BEARER)
@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    /** 受信者のお知らせサービス */
    private final NotificationService notificationService;

    @Operation(summary = "お知らせ一覧取得", description = "受信したお知らせを新着順で返す。")
    @ApiErrors({
            ErrorCode.AUTHENTICATION_FAILED,
            ErrorCode.AUTH_SERVICE_UNAVAILABLE,
            ErrorCode.ACCOUNT_NOT_REGISTERED,
            ErrorCode.ACCOUNT_UNAVAILABLE,
            ErrorCode.INTERNAL_ERROR
    })
    @GetMapping
    public Result<List<NotificationResponse>> list() {

        List<NotificationResponse> response = notificationService.list();

        return Result.success(response);
    }

    @Operation(summary = "お知らせ既読更新", description = "指定したお知らせを既読にする。")
    @ApiErrors({
            ErrorCode.RATE_LIMITED,
            ErrorCode.AUTHENTICATION_FAILED,
            ErrorCode.AUTH_SERVICE_UNAVAILABLE,
            ErrorCode.ACCOUNT_NOT_REGISTERED,
            ErrorCode.ACCOUNT_UNAVAILABLE,
            ErrorCode.INTERNAL_ERROR
    })
    @RateLimit(perMinute = 60, perDay = 1000)
    @PutMapping("/{uid}/read")
    public Result<Boolean> markRead(
            @Parameter(description = "お知らせのUID")
            @PathVariable("uid") String uid) {

        Boolean response = notificationService.markRead(uid);

        return Result.success(response);
    }

    @Operation(summary = "お知らせ一括既読更新", description = "受信済みのお知らせをすべて既読にする。")
    @ApiErrors({
            ErrorCode.RATE_LIMITED,
            ErrorCode.AUTHENTICATION_FAILED,
            ErrorCode.AUTH_SERVICE_UNAVAILABLE,
            ErrorCode.ACCOUNT_NOT_REGISTERED,
            ErrorCode.ACCOUNT_UNAVAILABLE,
            ErrorCode.INTERNAL_ERROR
    })
    @RateLimit(perMinute = 15, perDay = 200)
    @PutMapping("/read-all")
    public Result<Boolean> markAllRead() {

        Boolean response = notificationService.markRead(null);

        return Result.success(response);
    }
}
