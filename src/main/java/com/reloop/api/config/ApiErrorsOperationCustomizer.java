package com.reloop.api.config;

import com.reloop.api.common.ApiErrors;
import com.reloop.api.common.ErrorCode;
import com.reloop.api.common.Result;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.examples.Example;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.responses.ApiResponses;
import org.springdoc.core.customizers.GlobalOperationCustomizer;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;

/**
 * API エラーのドキュメント生成
 */
@Component
public class ApiErrorsOperationCustomizer implements GlobalOperationCustomizer {

    /**
     * エラー応答例の追加
     * ハンドラーに宣言されたエラーコードからレスポンス例を追加する。
     *
     * @param operation API 操作の定義
     * @param handlerMethod 対象のハンドラーメソッド
     * @return レスポンス例を反映した API 操作の定義
     */
    @Override
    public Operation customize(Operation operation, HandlerMethod handlerMethod) {

        ApiErrors errors = handlerMethod.getMethodAnnotation(ApiErrors.class);
        if (errors == null) {
            return operation;
        }

        if (operation.getResponses() == null) {
            operation.setResponses(new ApiResponses());
        }
        for (ErrorCode error : errors.value()) {
            String status = Integer.toString(error.getStatus().value());
            ApiResponse response = operation.getResponses().computeIfAbsent(
                    status, key -> new ApiResponse().description(error.getStatus().getReasonPhrase()));
            if (response.getContent() == null) {
                response.setContent(new Content());
            }
            response.getContent().computeIfAbsent("application/json", key -> new MediaType())
                    .addExamples(error.name(), new Example().summary(error.getMessage()).value(Result.error(error)));
        }
        return operation;
    }
}
