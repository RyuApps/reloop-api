package com.reloop.api.form.response;

import java.util.List;

/**
 * 再出品レスポンス
 *
 * @param uid 出品の公開 UID
 * @param title アイテム名
 * @param images 完了画面に表示する画像
 */
public record ItemListingRelistResponse(String uid, String title, List<ItemListingImageResponse> images) {
}
