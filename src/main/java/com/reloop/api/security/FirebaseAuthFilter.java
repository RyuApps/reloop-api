package com.reloop.api.security;

import java.io.IOException;

import com.google.firebase.auth.FirebaseToken;
import com.reloop.api.common.ApiException;
import com.reloop.api.common.ErrorCode;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.server.PathContainer;
import org.springframework.http.server.RequestPath;
import org.springframework.lang.NonNull;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;
import org.springframework.web.util.pattern.PathPattern;
import org.springframework.web.util.pattern.PathPatternParser;

/**
 * API 認証フィルター
 */
@RequiredArgsConstructor
public class FirebaseAuthFilter extends OncePerRequestFilter {

    /**
     * Firebase ID トークン検証
     */
    private final FirebaseTokenVerifier tokenVerifier;

    /**
     * API 例外リゾルバー
     */
    private final HandlerExceptionResolver exceptionResolver;

    /**
     * 認証済みユーザー情報のリクエスト属性名
     */
    static final String IDENTITY_ATTRIBUTE = "firebaseIdentity";

    /**
     * 認証フィルターの対象パス
     */
    private static final PathPattern API_PATH = PathPatternParser.defaultInstance.parse("/api/**");

    /**
     * 公開カテゴリー一覧のパス
     */
    private static final PathPattern PUBLIC_CATEGORIES_PATH =
            PathPatternParser.defaultInstance.parse("/api/metadata/item-categories");

    /**
     * 公開出品状態一覧のパス
     */
    private static final PathPattern PUBLIC_LISTING_STATUSES_PATH =
            PathPatternParser.defaultInstance.parse("/api/metadata/listing-statuses");

    /** 公開取引一覧区分のパス */
    private static final PathPattern PUBLIC_TRANSACTION_SECTIONS_PATH =
            PathPatternParser.defaultInstance.parse("/api/metadata/transaction-sections");

    /** 公開出品通報理由一覧のパス */
    private static final PathPattern PUBLIC_ITEM_REPORT_REASONS_PATH =
            PathPatternParser.defaultInstance.parse("/api/metadata/item-report-reasons");

    /**
     * 認証の除外判定
     * 業務 API 以外、プリフライトおよび公開アイテム選択肢の読み取りを除外する。
     *
     * @param request 現在のリクエスト
     * @return 認証を省略する場合は true
     */
    @Override
    protected boolean shouldNotFilter(@NonNull HttpServletRequest request) {

        PathContainer path = RequestPath.parse(request.getRequestURI(), request.getContextPath())
                .pathWithinApplication();
        String method = request.getMethod();
        boolean publicMetadataRead = (PUBLIC_CATEGORIES_PATH.matches(path) || PUBLIC_LISTING_STATUSES_PATH.matches(path)
                || PUBLIC_TRANSACTION_SECTIONS_PATH.matches(path) || PUBLIC_ITEM_REPORT_REASONS_PATH.matches(path))
                && (HttpMethod.GET.matches(method) || HttpMethod.HEAD.matches(method));

        return !API_PATH.matches(path) || HttpMethod.OPTIONS.matches(method) || publicMetadataRead;
    }

    /**
     * Firebase 認証
     * 検証済みのユーザー情報をリクエストに保持する。
     *
     * @param request 現在のリクエスト
     * @param response 現在のレスポンス
     * @param filterChain 後続のフィルターチェーン
     * @throws ServletException 後続のサーブレット処理に失敗した場合
     * @throws IOException リクエストまたはレスポンスの入出力に失敗した場合
     */
    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain) throws ServletException, IOException {

        FirebaseToken token;
        try {
            token = tokenVerifier.verify(request.getHeader(HttpHeaders.AUTHORIZATION));
        } catch (ApiException exception) {
            if (exception.getCode() == ErrorCode.AUTHENTICATION_FAILED) {
                response.setHeader(HttpHeaders.WWW_AUTHENTICATE, "Bearer");
            }
            if (exceptionResolver.resolveException(request, response, null, exception) == null) {
                throw exception;
            }
            return;
        }

        request.setAttribute(IDENTITY_ATTRIBUTE, new FirebaseIdentity(token.getUid(), token.getEmail()));
        filterChain.doFilter(request, response);
    }
}
