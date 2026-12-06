package com.reloop.api.security;

import com.reloop.api.common.ApiException;
import com.reloop.api.common.ErrorCode;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.RequestScope;

/**
 * 認証済みユーザー情報
 */
@Component
@RequestScope
@RequiredArgsConstructor
public class CurrentUser {

    /**
     * 現在の HTTP リクエスト
     */
    private final HttpServletRequest request;

    /**
     * 現在のユーザー取得
     * 認証フィルターが検証したユーザー情報を取得する。
     *
     * @return Firebase ユーザー情報
     */
    public FirebaseIdentity requireIdentity() {

        Object identity = request.getAttribute(FirebaseAuthFilter.IDENTITY_ATTRIBUTE);
        if (identity instanceof FirebaseIdentity firebaseIdentity) {
            return firebaseIdentity;
        }

        throw new ApiException(ErrorCode.AUTHENTICATION_FAILED);
    }
}
