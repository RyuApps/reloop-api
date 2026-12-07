package com.reloop.api.entity;

import java.time.OffsetDateTime;

import com.reloop.api.common.enums.ItemListingStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 出品情報
 */
@Entity
@Table(name = "item_listing")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ItemListing {

    /**
     * 内部主キー
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 公開 UID
     */
    @Column(length = 16, nullable = false)
    private String uid;

    /**
     * 出品者の内部 ID
     */
    @Column(name = "seller_id", nullable = false)
    private Long sellerId;

    /**
     * アイテム名
     */
    @Column(length = 256, nullable = false)
    private String title;

    /**
     * カテゴリーコード
     */
    @Column(length = 32, nullable = false)
    private String category;

    /**
     * アイテムの状態
     */
    @Column(length = 32, nullable = false)
    private String condition;

    /**
     * アイテムの説明
     */
    @Column(nullable = false)
    private String description;

    /**
     * 公開エリア
     */
    @Column(length = 64, nullable = false)
    private String area;

    /**
     * 取引種別
     */
    @Column(name = "trade_type", length = 32, nullable = false)
    private String tradeType;

    /**
     * 交換希望
     */
    @Column(name = "exchange_preference")
    private String exchangePreference;

    /**
     * 受け渡し方法
     */
    @Column(name = "handover_method", length = 32, nullable = false)
    private String handoverMethod;

    /**
     * 手渡し先の都道府県
     */
    @Column(name = "handover_prefecture", length = 32)
    private String handoverPrefecture;

    /**
     * 手渡し先の市区町村
     */
    @Column(name = "handover_municipality", length = 64)
    private String handoverMunicipality;

    /**
     * 受け渡しの補足
     */
    @Column(name = "handover_details")
    private String handoverDetails;

    /**
     * 送料負担
     */
    @Column(name = "shipping_fee", length = 32)
    private String shippingFee;

    /**
     * 出品の公開状態
     */
    @Column(nullable = false, length = 32, insertable = false)
    private String status;

    /**
     * 出品の公開日時
     */
    @Column(name = "published_at", nullable = false, insertable = false)
    private OffsetDateTime publishedAt;

    /**
     * 出品内容の最終更新日時
     */
    @Column(name = "updated_at", insertable = false)
    private OffsetDateTime updatedAt;

    /**
     * 出品情報の作成
     * 登録する項目を保持する。
     *
     * @param uid 公開 UID
     * @param sellerId 出品者の内部 ID
     * @param title アイテム名
     * @param category カテゴリーコード
     * @param condition アイテムの状態
     * @param description アイテムの説明
     * @param area 公開エリア
     * @param tradeType 取引種別
     * @param exchangePreference 交換希望
     * @param handoverMethod 受け渡し方法
     * @param handoverPrefecture 手渡し先の都道府県
     * @param handoverMunicipality 手渡し先の市区町村
     * @param handoverDetails 受け渡しの補足
     * @param shippingFee 送料負担
     */
    public ItemListing(
            String uid,
            Long sellerId,
            String title,
            String category,
            String condition,
            String description,
            String area,
            String tradeType,
            String exchangePreference,
            String handoverMethod,
            String handoverPrefecture,
            String handoverMunicipality,
            String handoverDetails,
            String shippingFee) {

        this.uid = uid;
        this.sellerId = sellerId;
        this.title = title;
        this.category = category;
        this.condition = condition;
        this.description = description;
        this.area = area;
        this.tradeType = tradeType;
        this.exchangePreference = exchangePreference;
        this.handoverMethod = handoverMethod;
        this.handoverPrefecture = handoverPrefecture;
        this.handoverMunicipality = handoverMunicipality;
        this.handoverDetails = handoverDetails;
        this.shippingFee = shippingFee;
    }

    /**
     * 出品内容の更新
     * 検証済みの公開項目と更新日時を反映する。
     *
     * @param validated 検証済みの出品内容
     */
    public void updateDetails(ItemListing validated) {

        this.title = validated.title;
        this.category = validated.category;
        this.condition = validated.condition;
        this.description = validated.description;
        this.area = validated.area;
        this.tradeType = validated.tradeType;
        this.exchangePreference = validated.exchangePreference;
        this.handoverMethod = validated.handoverMethod;
        this.handoverPrefecture = validated.handoverPrefecture;
        this.handoverMunicipality = validated.handoverMunicipality;
        this.handoverDetails = validated.handoverDetails;
        this.shippingFee = validated.shippingFee;
        this.updatedAt = OffsetDateTime.now();
    }

    /**
     * 出品の取り消し
     * 出品状態を取り消し済みに変更し、更新日時を記録する。
     */
    public void withdraw() {

        this.status = ItemListingStatus.WITHDRAWN.getCode();
        this.updatedAt = OffsetDateTime.now();
    }

    /**
     * アイテムの再出品
     * 出品を再公開し、公開日時と更新日時を更新する。
     */
    public void relist() {

        this.status = ItemListingStatus.PUBLISHED.getCode();
        this.publishedAt = OffsetDateTime.now();
        this.updatedAt = this.publishedAt;
    }

    /**
     * 成立した取引の出品確保
     * 取引中に変更し、更新日時を記録する。
     *
     * @param reservedAt 確保日時
     */
    public void reserve(OffsetDateTime reservedAt) {

        this.status = ItemListingStatus.RESERVED.getCode();
        this.updatedAt = reservedAt;
    }

    /**
     * 出品の取引完了
     * 取引完了に変更し、更新日時を記録する。
     *
     * @param completedAt 完了日時
     */
    public void complete(OffsetDateTime completedAt) {

        this.status = ItemListingStatus.COMPLETED.getCode();
        this.updatedAt = completedAt;
    }
}
