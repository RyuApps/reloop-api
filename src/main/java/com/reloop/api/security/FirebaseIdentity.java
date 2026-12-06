package com.reloop.api.security;

/**
 * Firebase の認証済みユーザー情報
 *
 * @param uid Firebase Authentication のユーザー識別子
 * @param email トークンに含まれるメールアドレス
 */
public record FirebaseIdentity(String uid, String email) {
}
