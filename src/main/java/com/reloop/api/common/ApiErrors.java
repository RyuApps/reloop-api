package com.reloop.api.common;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * API エラーの宣言
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface ApiErrors {

    /**
     * エラーコードの取得
     * OpenAPI のレスポンス例に使用するエラーコードを返す。
     *
     * @return 公開するエラーコード
     */
    ErrorCode[] value();
}
