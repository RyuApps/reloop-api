package com.reloop.api.security;

import java.util.EnumSet;
import java.util.Set;

import com.google.firebase.auth.AuthErrorCode;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.FirebaseToken;
import com.reloop.api.common.ApiException;
import com.reloop.api.common.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Firebase ID トークン検証
 */
@Component
@RequiredArgsConstructor
public class FirebaseTokenVerifier {

    /**
     * Firebase 認証クライアント
     */
    private final FirebaseAuth firebaseAuth;

    /**
     * Bearer 認証スキーム
     */
    private static final String BEARER_PREFIX = "Bearer ";

    /**
     * 認証失敗として扱う Firebase エラー
     */
    private static final Set<AuthErrorCode> INVALID_CREDENTIAL_ERRORS = EnumSet.of(
            AuthErrorCode.INVALID_ID_TOKEN,
            AuthErrorCode.EXPIRED_ID_TOKEN,
            AuthErrorCode.REVOKED_ID_TOKEN,
            AuthErrorCode.USER_DISABLED,
            AuthErrorCode.USER_NOT_FOUND);

    /**
     * ID トークン検証
     * 署名・有効期限に加え、無効化や失効の状態を確認する。
     *
     * @param authorization Authorization ヘッダー
     * @return 検証済みの Firebase ID トークン
     */
    public FirebaseToken verify(String authorization) {

        String idToken = extractBearerToken(authorization);
        try {
            return firebaseAuth.verifyIdToken(idToken, true);
        } catch (FirebaseAuthException exception) {
            if (INVALID_CREDENTIAL_ERRORS.contains(exception.getAuthErrorCode())) {
                throw new ApiException(ErrorCode.AUTHENTICATION_FAILED);
            }
            throw new ApiException(ErrorCode.AUTH_SERVICE_UNAVAILABLE, exception);
        } catch (IllegalArgumentException exception) {
            throw new ApiException(ErrorCode.AUTHENTICATION_FAILED);
        }
    }

    /**
     * Bearer トークンの抽出
     * Authorization ヘッダーからトークン本体を取り出す。
     *
     * @param authorization Authorization ヘッダー
     * @return Firebase ID トークンの文字列
     */
    private String extractBearerToken(String authorization) {

        if (authorization == null
                || !authorization.regionMatches(true, 0, BEARER_PREFIX, 0, BEARER_PREFIX.length())) {
            throw new ApiException(ErrorCode.AUTHENTICATION_FAILED);
        }

        String idToken = authorization.substring(BEARER_PREFIX.length()).strip();
        if (idToken.isEmpty()) {
            throw new ApiException(ErrorCode.AUTHENTICATION_FAILED);
        }

        return idToken;
    }
}
