package com.reloop.api.config;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.reloop.api.common.ApiException;
import com.reloop.api.common.ErrorCode;
import com.reloop.api.common.RateLimit;
import com.reloop.api.security.CurrentUser;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.ConsumptionProbe;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.lang.reflect.Method;
import java.time.Duration;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * API 利用頻度の制御
 */
@Component
@RequiredArgsConstructor
public class RateLimitInterceptor implements HandlerInterceptor {

    /** 認証済みユーザー情報 */
    private final CurrentUser currentUser;

    /** インスタンス内で保持する利用枠 */
    private final Cache<BucketKey, Bucket> buckets = Caffeine.newBuilder()
            .maximumSize(50_000)
            .expireAfterAccess(Duration.ofDays(1))
            .build();

    /**
     * 利用枠の確認
     * 認証済みユーザーと操作の組み合わせで利用枠を消費する。
     *
     * @param request 現在のリクエスト
     * @param response 現在のレスポンス
     * @param handler マッピング先のハンドラー
     * @return 操作を続行する場合は true
     */
    @Override
    public boolean preHandle(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull Object handler) {

        if (!(handler instanceof HandlerMethod method)) {
            return true;
        }

        RateLimit limit = method.getMethodAnnotation(RateLimit.class);
        if (limit == null) {
            return true;
        }

        BucketKey key = new BucketKey(method.getMethod(), currentUser.requireIdentity().uid());
        Bucket bucket = buckets.get(key, ignored -> Bucket.builder()
                .addLimit(bandwidth -> bandwidth.capacity(limit.perMinute())
                        .refillIntervally(limit.perMinute(), Duration.ofMinutes(1)))
                .addLimit(bandwidth -> bandwidth.capacity(limit.perDay())
                        .refillIntervally(limit.perDay(), Duration.ofDays(1)))
                .build());

        ConsumptionProbe probe = bucket.tryConsumeAndReturnRemaining(1);
        if (!probe.isConsumed()) {
            long retryAfter = Duration.ofNanos(probe.getNanosToWaitForRefill()).plusNanos(999_999_999).toSeconds();
            response.setHeader(HttpHeaders.RETRY_AFTER, Long.toString(Math.max(1, retryAfter)));
            throw new ApiException(ErrorCode.RATE_LIMITED);
        }

        return true;
    }

    /**
     * 操作別の利用枠識別子
     *
     * @param method コントローラーのメソッド
     * @param uid 認証済みユーザーの識別子
     */
    private record BucketKey(Method method, String uid) {
    }
}
