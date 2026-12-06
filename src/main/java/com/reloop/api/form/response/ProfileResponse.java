package com.reloop.api.form.response;

/**
 * プロフィールレスポンス
 *
 * @param name 表示名
 * @param area 公開する地域
 * @param bio 自己紹介
 * @param avatar プロフィール画像の URL
 */
public record ProfileResponse(String name, String area, String bio, String avatar) {
}
