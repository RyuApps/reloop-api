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
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.StringJoiner;
import org.springdoc.core.customizers.GlobalOperationCustomizer;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;

/**
 * API エラーのドキュメント生成
 */
@Component
public class ApiErrorsOperationCustomizer implements GlobalOperationCustomizer {

    /**
     * エラー応答の説明と例の追加
     * ハンドラーに宣言されたエラーコードを HTTP ステータスごとに集約し、説明と応答例に反映する。
     *
     * @param operation API 操作の定義
     * @param handlerMethod 対象のハンドラーメソッド
     * @return エラー応答を反映した API 操作の定義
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
        Map<String, StringJoiner> descriptions = new LinkedHashMap<>();
        for (ErrorCode error : errors.value()) {
            String status = Integer.toString(error.getStatus().value());
            descriptions.computeIfAbsent(status, key -> new StringJoiner("<br/>"))
                    .add(error.name() + "（" + error.getMessage() + "）");
            ApiResponse response = operation.getResponses().computeIfAbsent(status, key -> new ApiResponse());
            if (response.getContent() == null) {
                response.setContent(new Content());
            }
            response.getContent().computeIfAbsent("application/json", key -> new MediaType())
                    .addExamples(error.name(), new Example().summary(error.getMessage()).value(Result.error(error)));
        }
        descriptions.forEach((status, description) ->
                operation.getResponses().get(status).setDescription(description.toString()));

        return operation;
    }
}
