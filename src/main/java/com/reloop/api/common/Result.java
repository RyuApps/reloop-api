package com.reloop.api.common;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.http.HttpStatus;

/**
 * 業務 API の統一レスポンス。
 */
@Schema(description = "統一レスポンス")
public record Result<T>(
        @Schema(description = "HTTP ステータスコード", example = "200") int code,
        @JsonInclude(JsonInclude.Include.NON_NULL)
        @Schema(description = "エラー種別。エラー時のみ返す。") String type,
        @Schema(description = "処理結果のメッセージ") String message,
        @JsonInclude(JsonInclude.Include.ALWAYS)
        @Schema(description = "レスポンスデータ。エラー時は null。") T data) {

    /**
     * 成功レスポンスの作成
     * 処理結果を成功レスポンスに格納する。
     *
     * @param <T> データ型
     * @param data 処理結果
     * @return 成功レスポンス
     */
    public static <T> Result<T> success(T data) {

        return new Result<>(HttpStatus.OK.value(), null, "success", data);
    }

    /**
     * エラーレスポンスの作成
     * エラーコードの既定メッセージを返す。
     *
     * @param errorCode 公開エラーコード
     * @return エラーレスポンス
     */
    public static Result<Void> error(ErrorCode errorCode) {

        return error(errorCode, errorCode.getMessage());
    }

    /**
     * メッセージ付きエラーレスポンスの作成
     * エラーコードと指定された公開メッセージを返す。
     *
     * @param errorCode 公開エラーコード
     * @param message 公開メッセージ
     * @return エラーレスポンス
     */
    public static Result<Void> error(ErrorCode errorCode, String message) {

        return error(errorCode.getStatus().value(), errorCode.name(), message);
    }

    /**
     * HTTP エラーレスポンスの作成
     * HTTP ステータス、エラー種別、メッセージを格納する。
     *
     * @param code HTTP ステータスコード
     * @param type エラー種別
     * @param message 公開メッセージ
     * @return エラーレスポンス
     */
    static Result<Void> error(int code, String type, String message) {

        return new Result<>(code, type, message, null);
    }
}
