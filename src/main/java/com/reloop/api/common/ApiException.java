package com.reloop.api.common;

import lombok.Getter;

/**
 * 公開エラーコードを持つ業務例外。
 */
@Getter
public class ApiException extends RuntimeException {

    /**
     * 公開エラーコード
     */
    private final ErrorCode code;

    /**
     * 業務例外の作成
     * 公開エラーコードから例外を作成する。
     *
     * @param code 公開エラーコード
     */
    public ApiException(ErrorCode code) {

        this(code, null);
    }

    /**
     * 原因付き業務例外の作成
     * 公開エラーコードと元の例外を保持する。
     *
     * @param code 公開エラーコード
     * @param cause 元の例外
     */
    public ApiException(ErrorCode code, Throwable cause) {

        super(code.getMessage(), cause);
        this.code = code;
    }
}
