package com.reloop.api.controller;

import com.reloop.api.common.ApiErrors;
import com.reloop.api.common.ErrorCode;
import com.reloop.api.common.RateLimit;
import com.reloop.api.common.Result;
import com.reloop.api.config.OpenApiConfig;
import com.reloop.api.form.request.AuthRequest;
import com.reloop.api.form.response.AuthResponse;
import com.reloop.api.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "認証")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    /**
     * 認証サービス
     */
    private final AuthService authService;

    @Operation(summary = "ReLoop ユーザー登録",
            description = "Firebase 認証済みのユーザーを登録する。登録済みの場合は既存のプロフィールを返す。")
    @ApiErrors({
            ErrorCode.RATE_LIMITED,
            ErrorCode.VALIDATION_FAILED,
            ErrorCode.EMAIL_REQUIRED,
            ErrorCode.AUTHENTICATION_FAILED,
            ErrorCode.ACCOUNT_UNAVAILABLE,
            ErrorCode.AUTH_SERVICE_UNAVAILABLE,
            ErrorCode.REGISTRATION_UNAVAILABLE,
            ErrorCode.INTERNAL_ERROR
    })
    @SecurityRequirement(name = OpenApiConfig.FIREBASE_BEARER)
    @RateLimit(perMinute = 5, perDay = 10)
    @PostMapping("/register")
    public Result<AuthResponse> register(@Valid @RequestBody AuthRequest request) {

        AuthResponse response = authService.register(request.username());

        return Result.success(response);
    }

    @Operation(
            summary = "ログイン中のアカウント取得",
            description = "認証済みのユーザーに対応する ReLoop アカウントの公開 UID、表示名、利用状態を返す。")
    @ApiErrors({
            ErrorCode.AUTHENTICATION_FAILED,
            ErrorCode.ACCOUNT_UNAVAILABLE,
            ErrorCode.ACCOUNT_NOT_REGISTERED,
            ErrorCode.AUTH_SERVICE_UNAVAILABLE,
            ErrorCode.INTERNAL_ERROR
    })
    @SecurityRequirement(name = OpenApiConfig.FIREBASE_BEARER)
    @GetMapping("/me")
    public Result<AuthResponse> currentAccount() {

        AuthResponse response = authService.currentAccount();

        return Result.success(response);
    }
}
