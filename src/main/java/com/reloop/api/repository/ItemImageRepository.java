package com.reloop.api.repository;

import com.reloop.api.entity.ItemImage;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * 出品画像リポジトリ
 */
public interface ItemImageRepository extends JpaRepository<ItemImage, Long> {
}
