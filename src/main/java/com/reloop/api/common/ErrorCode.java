package com.reloop.api.common;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

/**
 * 業務 API が公開するエラー種別と既定のメッセージ。
 */
@Getter
@RequiredArgsConstructor
public enum ErrorCode {
    VALIDATION_FAILED(HttpStatus.BAD_REQUEST, "入力内容をご確認ください。"),
    EMAIL_REQUIRED(HttpStatus.BAD_REQUEST, "メールアドレスを取得できませんでした。"),
    AUTHENTICATION_FAILED(HttpStatus.UNAUTHORIZED, "認証情報が無効です。"),
    ACCOUNT_UNAVAILABLE(HttpStatus.FORBIDDEN, "このアカウントは利用できません。"),
    ACCOUNT_NOT_REGISTERED(HttpStatus.NOT_FOUND, "ReLoop のアカウントが登録されていません。"),
    RESOURCE_NOT_FOUND(HttpStatus.NOT_FOUND, "リクエスト先が存在しません。"),
    /** API の利用上限超過 */
    RATE_LIMITED(HttpStatus.TOO_MANY_REQUESTS, "操作の回数が上限に達しました。時間をおいてから再度お試しください。"),
    METHOD_NOT_ALLOWED(HttpStatus.METHOD_NOT_ALLOWED, "対応していない HTTP メソッドです。"),
    AUTH_SERVICE_UNAVAILABLE(HttpStatus.SERVICE_UNAVAILABLE, "認証サービスに接続できません。"),
    REGISTRATION_UNAVAILABLE(HttpStatus.SERVICE_UNAVAILABLE, "ユーザーを登録できませんでした。"),
    /** 不正なプロフィール画像 */
    AVATAR_INVALID(HttpStatus.BAD_REQUEST, "プロフィール画像を確認してください。"),
    /** プロフィール画像の保管障害 */
    AVATAR_STORAGE_UNAVAILABLE(HttpStatus.SERVICE_UNAVAILABLE, "プロフィール画像を保存できませんでした。"),
    /** 不正な出品画像 */
    ITEM_IMAGE_INVALID(HttpStatus.BAD_REQUEST, "出品画像を確認してください。"),
    /** 出品画像の保管障害 */
    ITEM_IMAGE_STORAGE_UNAVAILABLE(HttpStatus.SERVICE_UNAVAILABLE, "出品画像を保存できませんでした。"),
    /** 出品が編集できない状態 */
    ITEM_LISTING_NOT_EDITABLE(HttpStatus.CONFLICT, "この出品は現在編集できません。"),
    /** 出品の同時更新 */
    ITEM_LISTING_EDIT_CONFLICT(HttpStatus.CONFLICT, "出品内容が更新されています。再読み込みしてから編集してください。"),
    /** 出品を取り消せない状態 */
    ITEM_LISTING_NOT_WITHDRAWABLE(HttpStatus.CONFLICT, "この出品は現在取り消せません。"),
    /** 再出品できない状態 */
    ITEM_LISTING_NOT_RELISTABLE(HttpStatus.CONFLICT, "この出品は現在再出品できません。"),
    /** 重複した取引申請 */
    ITEM_APPLICATION_ALREADY_EXISTS(HttpStatus.CONFLICT, "このアイテムには申し込み済みです。"),
    /** 本人の出品への申請 */
    ITEM_APPLICATION_OWN_LISTING(HttpStatus.FORBIDDEN, "自分の出品には申し込めません。"),
    /** 申請に使用できない交換品 */
    ITEM_APPLICATION_INVALID_OFFER(HttpStatus.BAD_REQUEST, "公開中の自分の出品から交換品を選択してください。"),
    /** 申請操作の権限不足 */
    ITEM_TRANSACTION_ACTION_FORBIDDEN(HttpStatus.FORBIDDEN, "この操作を行う権限がありません。"),
    /** 更新済みの申請 */
    ITEM_TRANSACTION_STATUS_CONFLICT(HttpStatus.CONFLICT, "申請状況が更新されています。"),
    /** 取引に使用できない出品 */
    ITEM_TRANSACTION_LISTING_UNAVAILABLE(HttpStatus.CONFLICT, "対象のアイテムまたは交換品が公開されていないため、承認できません。"),
    /** 直接手渡しの操作対象外 */
    ITEM_TRANSACTION_HANDOVER_UNAVAILABLE(HttpStatus.CONFLICT, "この取引では直接手渡しの操作ができません。"),
    /** 手渡しの予定が未登録 */
    ITEM_TRANSACTION_MEETING_REQUIRED(HttpStatus.CONFLICT, "受け渡しの予定を登録してください。"),
    /** 完了時に確保されていない出品 */
    ITEM_TRANSACTION_COMPLETION_UNAVAILABLE(HttpStatus.CONFLICT, "対象アイテムの状態が変わったため、取引を完了できません。"),
    /** 待ち合わせ候補の入力不備 */
    ITEM_TRANSACTION_CANDIDATES_INVALID(HttpStatus.BAD_REQUEST, "これからの候補日時を重複なく1〜3件と、待ち合わせ場所を入力してください。"),
    /** 選択された候補日時が無効 */
    ITEM_TRANSACTION_CANDIDATE_UNAVAILABLE(HttpStatus.CONFLICT, "選択した日時は確定できません。候補日時を確認してください。"),
    /** 待ち合わせ日時の確定済み */
    ITEM_TRANSACTION_MEETING_CONFIRMED(HttpStatus.CONFLICT, "受け渡し予定はすでに確定しています。"),
    /** 配送申請の受取先が未入力 */
    ITEM_APPLICATION_SHIPPING_ADDRESS_REQUIRED(HttpStatus.BAD_REQUEST, "配送先の住所を入力してください。"),
    /** 配送操作の対象外 */
    ITEM_TRANSACTION_SHIPMENT_UNAVAILABLE(HttpStatus.CONFLICT, "この取引では配送状況を更新できません。"),
    /** 未発送の荷物 */
    ITEM_TRANSACTION_NOT_SHIPPED(HttpStatus.CONFLICT, "発送が確認されてから受取を確認してください。"),
    /** 会話相手へメッセージを送信できない状態 */
    TRANSACTION_MESSAGE_SEND_UNAVAILABLE(HttpStatus.CONFLICT, "この相手にはメッセージを送信できません。"),
    /** 自分の出品への通報 */
    ITEM_REPORT_OWN_LISTING(HttpStatus.FORBIDDEN, "自分の出品は通報できません。"),
    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "処理中にエラーが発生しました。");

    /**
     * HTTP ステータス
     */
    private final HttpStatus status;

    /**
     * 既定の公開メッセージ
     */
    private final String message;
}
