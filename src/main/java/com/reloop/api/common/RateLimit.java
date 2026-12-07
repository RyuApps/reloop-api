package com.reloop.api.common;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 認証済みユーザー単位の API 利用制限
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface RateLimit {

    /**
     * 分単位の利用上限
     *
     * @return 1 分あたりの回数
     */
    int perMinute();

    /**
     * 日単位の利用上限
     *
     * @return 24 時間あたりの回数
     */
    int perDay();
}
