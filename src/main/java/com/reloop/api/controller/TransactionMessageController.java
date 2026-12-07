package com.reloop.api.controller;

import java.util.List;

import com.reloop.api.common.ApiErrors;
import com.reloop.api.common.ErrorCode;
import com.reloop.api.common.RateLimit;
import com.reloop.api.common.Result;
import com.reloop.api.config.OpenApiConfig;
import com.reloop.api.form.request.TransactionMessageRequest;
import com.reloop.api.form.response.TransactionConversationResponse;
import com.reloop.api.form.response.TransactionMessageResponse;
import com.reloop.api.service.TransactionMessageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "個別メッセージ")
@SecurityRequirement(name = OpenApiConfig.FIREBASE_BEARER)
@RestController
@RequestMapping("/api/transaction-messages")
@RequiredArgsConstructor
public class TransactionMessageController {

    /** ユーザー間のメッセージサービス */
    private final TransactionMessageService transactionMessageService;

    @Operation(summary = "会話一覧取得", description = "送受信済みの会話を新着順で返す。")
    @ApiErrors({
            ErrorCode.AUTHENTICATION_FAILED,
            ErrorCode.AUTH_SERVICE_UNAVAILABLE,
            ErrorCode.ACCOUNT_NOT_REGISTERED,
            ErrorCode.ACCOUNT_UNAVAILABLE,
            ErrorCode.INTERNAL_ERROR
    })
    @GetMapping
    public Result<List<TransactionConversationResponse>> listConversations() {

        List<TransactionConversationResponse> response = transactionMessageService.listConversations();

        return Result.success(response);
    }

    @Operation(summary = "会話相手取得", description = "初回のメッセージ送信に必要な会話相手の公開情報を返す。")
    @ApiErrors({
            ErrorCode.AUTHENTICATION_FAILED,
            ErrorCode.AUTH_SERVICE_UNAVAILABLE,
            ErrorCode.ACCOUNT_NOT_REGISTERED,
            ErrorCode.ACCOUNT_UNAVAILABLE,
            ErrorCode.RESOURCE_NOT_FOUND,
            ErrorCode.INTERNAL_ERROR
    })
    @GetMapping("/{partnerUid}/partner")
    public Result<TransactionConversationResponse> getPartner(
            @Parameter(description = "会話相手のUID")
            @PathVariable("partnerUid") String partnerUid) {

        TransactionConversationResponse response = transactionMessageService.getPartner(partnerUid);

        return Result.success(response);
    }

    @Operation(summary = "メッセージ一覧取得", description = "指定した相手との会話を返す。")
    @ApiErrors({
            ErrorCode.AUTHENTICATION_FAILED,
            ErrorCode.AUTH_SERVICE_UNAVAILABLE,
            ErrorCode.ACCOUNT_NOT_REGISTERED,
            ErrorCode.ACCOUNT_UNAVAILABLE,
            ErrorCode.RESOURCE_NOT_FOUND,
            ErrorCode.INTERNAL_ERROR
    })
    @GetMapping("/{partnerUid}")
    public Result<List<TransactionMessageResponse>> listMessages(
            @Parameter(description = "会話相手のUID")
            @PathVariable("partnerUid") String partnerUid) {

        List<TransactionMessageResponse> response = transactionMessageService.listMessages(partnerUid);

        return Result.success(response);
    }

    @Operation(summary = "メッセージ送信", description = "指定した相手との会話にメッセージを追加する。")
    @ApiErrors({
            ErrorCode.RATE_LIMITED,
            ErrorCode.AUTHENTICATION_FAILED,
            ErrorCode.AUTH_SERVICE_UNAVAILABLE,
            ErrorCode.ACCOUNT_NOT_REGISTERED,
            ErrorCode.ACCOUNT_UNAVAILABLE,
            ErrorCode.VALIDATION_FAILED,
            ErrorCode.RESOURCE_NOT_FOUND,
            ErrorCode.TRANSACTION_MESSAGE_SEND_UNAVAILABLE,
            ErrorCode.INTERNAL_ERROR
    })
    @RateLimit(perMinute = 30, perDay = 500)
    @PostMapping("/{partnerUid}")
    public Result<TransactionMessageResponse> send(
            @Parameter(description = "会話相手のUID")
            @PathVariable("partnerUid") String partnerUid,
            @Valid @RequestBody TransactionMessageRequest request) {

        TransactionMessageResponse response = transactionMessageService.send(partnerUid, request.text());

        return Result.success(response);
    }

    @Operation(summary = "メッセージ既読更新", description = "指定されたメッセージまでの受信メッセージを既読にする。")
    @ApiErrors({
            ErrorCode.RATE_LIMITED,
            ErrorCode.AUTHENTICATION_FAILED,
            ErrorCode.AUTH_SERVICE_UNAVAILABLE,
            ErrorCode.ACCOUNT_NOT_REGISTERED,
            ErrorCode.ACCOUNT_UNAVAILABLE,
            ErrorCode.RESOURCE_NOT_FOUND,
            ErrorCode.INTERNAL_ERROR
    })
    @RateLimit(perMinute = 120, perDay = 5000)
    @PutMapping("/{partnerUid}/read/{throughUid}")
    public Result<Boolean> markRead(
            @Parameter(description = "会話相手のUID")
            @PathVariable("partnerUid") String partnerUid,
            @Parameter(description = "既読にする範囲の最後のメッセージ UID")
            @PathVariable("throughUid") String throughUid) {

        Boolean response = transactionMessageService.markRead(partnerUid, throughUid);

        return Result.success(response);
    }
}
