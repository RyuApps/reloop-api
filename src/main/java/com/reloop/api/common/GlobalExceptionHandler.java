package com.reloop.api.common;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * グローバル例外処理
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    /**
     * 業務例外の処理
     * エラーコードに対応するレスポンスを返す。
     *
     * @param exception 業務処理で発生した例外
     * @return エラーコードに対応するレスポンス
     */
    @ExceptionHandler(ApiException.class)
    public ResponseEntity<Result<Void>> handleApiException(ApiException exception) {

        return errorResponse(exception.getCode(), exception);
    }

    /**
     * MVC 例外の処理
     * 元の HTTP ステータスとヘッダーを維持し、本文を統一形式に置き換える。
     *
     * @param exception MVC が処理した例外
     * @param body 元のレスポンス本文
     * @param headers 元のレスポンスヘッダー
     * @param status HTTP ステータス
     * @param request 現在のリクエスト
     * @return 統一形式のエラーレスポンス
     */
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(
            Exception exception, Object body, HttpHeaders headers, HttpStatusCode status, WebRequest request) {

        Result<Void> result = mvcError(exception, status);
        return super.handleExceptionInternal(exception, result, headers, status, request);
    }

    /**
     * 予期しない例外の処理
     * 未処理の例外を HTTP 500 に変換する。
     *
     * @param exception 個別の処理方法が定義されていない例外
     * @return システムエラーのレスポンス
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Result<Void>> handleUnexpectedException(Exception exception) {

        return errorResponse(ErrorCode.INTERNAL_ERROR, exception);
    }

    /**
     * エラーレスポンスの作成
     * エラーコードに対応する応答を組み立て、サーバーエラーを記録する。
     *
     * @param code クライアントに公開するエラーコード
     * @param exception サーバーログに記録する例外
     * @return HTTP ステータスとエラー情報を含むレスポンス
     */
    private ResponseEntity<Result<Void>> errorResponse(ErrorCode code, Exception exception) {

        if (code.getStatus().is5xxServerError()) {
            log.error("API の処理に失敗しました。種別: {}", code, exception);
        }
        return ResponseEntity.status(code.getStatus()).body(Result.error(code));
    }

    /**
     * MVC エラーの変換
     * 入力検証や HTTP ステータスに応じて公開エラーを選ぶ。
     *
     * @param exception Spring MVC が処理した例外
     * @param status Spring MVC が決定した HTTP ステータス
     * @return クライアントに返すエラー情報
     */
    private Result<Void> mvcError(Exception exception, HttpStatusCode status) {

        if (exception instanceof MethodArgumentNotValidException validation) {
            String message = validation.getBindingResult().getFieldErrors().stream()
                    .map(error -> error.getField() + ": " + error.getDefaultMessage())
                    .findFirst()
                    .orElse(ErrorCode.VALIDATION_FAILED.getMessage());
            return Result.error(ErrorCode.VALIDATION_FAILED, message);
        }
        if (exception instanceof HttpMessageNotReadableException) {
            return Result.error(ErrorCode.VALIDATION_FAILED, "リクエストの形式をご確認ください。");
        }
        HttpStatus knownStatus = HttpStatus.resolve(status.value());
        if (knownStatus == null) {
            return Result.error(status.value(), "HTTP_ERROR", "リクエストを処理できませんでした。");
        }

        return switch (knownStatus) {
            case NOT_FOUND -> Result.error(ErrorCode.RESOURCE_NOT_FOUND);
            case METHOD_NOT_ALLOWED -> Result.error(ErrorCode.METHOD_NOT_ALLOWED);
            case INTERNAL_SERVER_ERROR -> {
                log.error("MVC の処理に失敗しました。", exception);
                yield Result.error(ErrorCode.INTERNAL_ERROR);
            }
            default -> Result.error(status.value(), knownStatus.name(), "リクエストを処理できませんでした。");
        };
    }
}
