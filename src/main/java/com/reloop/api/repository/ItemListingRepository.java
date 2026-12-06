package com.reloop.api.repository;

import com.reloop.api.entity.ItemListing;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * 出品情報リポジトリ
 */
public interface ItemListingRepository extends JpaRepository<ItemListing, Long> {
}
