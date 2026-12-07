package com.reloop.api.controller;

import com.reloop.api.common.ApiErrors;
import com.reloop.api.common.ErrorCode;
import com.reloop.api.common.RateLimit;
import com.reloop.api.common.Result;
import com.reloop.api.config.OpenApiConfig;
import com.reloop.api.form.request.ProfileRequest;
import com.reloop.api.form.response.ProfileResponse;
import com.reloop.api.service.ProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@Tag(name = "プロフィール")
@SecurityRequirement(name = OpenApiConfig.FIREBASE_BEARER)
@RestController
@RequestMapping("/api/profile")
@RequiredArgsConstructor
public class ProfileController {

    /**
     * プロフィールサービス
     */
    private final ProfileService profileService;

    @Operation(summary = "プロフィール取得", description = "ログイン中のユーザーの公開プロフィールを返す。")
    @ApiErrors({
            ErrorCode.AUTHENTICATION_FAILED,
            ErrorCode.ACCOUNT_UNAVAILABLE,
            ErrorCode.ACCOUNT_NOT_REGISTERED,
            ErrorCode.AUTH_SERVICE_UNAVAILABLE,
            ErrorCode.INTERNAL_ERROR
    })
    @GetMapping
    public Result<ProfileResponse> getProfile() {

        ProfileResponse response = profileService.getProfile();

        return Result.success(response);
    }

    @Operation(summary = "プロフィール更新", description = "ログイン中のユーザーの表示名、地域、自己紹介を更新する。")
    @ApiErrors({
            ErrorCode.RATE_LIMITED,
            ErrorCode.VALIDATION_FAILED,
            ErrorCode.AUTHENTICATION_FAILED,
            ErrorCode.ACCOUNT_UNAVAILABLE,
            ErrorCode.ACCOUNT_NOT_REGISTERED,
            ErrorCode.AUTH_SERVICE_UNAVAILABLE,
            ErrorCode.INTERNAL_ERROR
    })
    @RateLimit(perMinute = 10, perDay = 60)
    @PutMapping
    public Result<ProfileResponse> updateProfile(@Valid @RequestBody ProfileRequest request) {

        ProfileResponse response = profileService.updateProfile(request);

        return Result.success(response);
    }

    @Operation(summary = "プロフィール画像更新", description = "切り抜き済みの JPEG 画像を保存し、プロフィールを返す。")
    @ApiErrors({
            ErrorCode.RATE_LIMITED,
            ErrorCode.AVATAR_INVALID,
            ErrorCode.AUTHENTICATION_FAILED,
            ErrorCode.ACCOUNT_UNAVAILABLE,
            ErrorCode.ACCOUNT_NOT_REGISTERED,
            ErrorCode.AUTH_SERVICE_UNAVAILABLE,
            ErrorCode.AVATAR_STORAGE_UNAVAILABLE,
            ErrorCode.INTERNAL_ERROR
    })
    @RateLimit(perMinute = 3, perDay = 20)
    @PutMapping(path = "/avatar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Result<ProfileResponse> updateAvatar(
            @Parameter(description = "アップロードするプロフィール画像")
            @RequestPart("image") MultipartFile image) {

        ProfileResponse response = profileService.updateAvatar(image);

        return Result.success(response);
    }
}
