package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface DealDao {

  @Query("SELECT * FROM products ORDER BY id ASC")
  fun observeProducts(): Flow<List<ProductEntity>>

  @Query("SELECT * FROM products WHERE id = :productId LIMIT 1")
  suspend fun getProductById(productId: Int): ProductEntity?

  @Query("SELECT COUNT(*) FROM products")
  suspend fun countProducts(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertProducts(products: List<ProductEntity>): List<Long>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertProduct(product: ProductEntity): Long

  @Query("UPDATE products SET inWishlist = :inWishlist WHERE id = :productId")
  suspend fun setWishlist(productId: Int, inWishlist: Boolean)

  @Query("SELECT * FROM discount_offers ORDER BY updatedAt DESC, id DESC")
  fun observeOffers(): Flow<List<DiscountOfferEntity>>

  @Query("SELECT * FROM discount_offers WHERE id = :offerId LIMIT 1")
  suspend fun getOfferById(offerId: Int): DiscountOfferEntity?

  @Query(
    """
    SELECT * FROM discount_offers
    WHERE productId = :productId
      AND status IN ('CLAIMED', 'PENDING', 'ACCEPTED', 'COUNTERED', 'CONFIRMED', 'DECLINED')
    ORDER BY
      CASE status
        WHEN 'ACCEPTED' THEN 0
        WHEN 'COUNTERED' THEN 1
        WHEN 'CLAIMED' THEN 2
        WHEN 'PENDING' THEN 2
        WHEN 'CONFIRMED' THEN 3
        WHEN 'DECLINED' THEN 4
        ELSE 5
      END,
      updatedAt DESC
    LIMIT 1
    """
  )
  suspend fun getActiveOfferForProduct(productId: Int): DiscountOfferEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertOffer(offer: DiscountOfferEntity): Long

  @Update
  suspend fun updateOffer(offer: DiscountOfferEntity)

  @Query("SELECT * FROM cart_items ORDER BY id DESC")
  fun observeCartItems(): Flow<List<CartItemEntity>>

  @Query("SELECT * FROM cart_items WHERE productId = :productId AND offerId IS :offerId LIMIT 1")
  suspend fun findCartItem(productId: Int, offerId: Int?): CartItemEntity?

  @Query("SELECT * FROM cart_items WHERE id = :id LIMIT 1")
  suspend fun getCartItemById(id: Int): CartItemEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertCartItem(item: CartItemEntity): Long

  @Update
  suspend fun updateCartItem(item: CartItemEntity)

  @Query("DELETE FROM cart_items WHERE id = :id")
  suspend fun deleteCartItemById(id: Int)

  @Query("DELETE FROM cart_items")
  suspend fun clearCart()

  @Query("SELECT * FROM orders ORDER BY createdAt DESC, id DESC")
  fun observeOrders(): Flow<List<OrderEntity>>

  @Query("SELECT * FROM orders WHERE id = :orderId LIMIT 1")
  suspend fun getOrderById(orderId: Int): OrderEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertOrder(order: OrderEntity): Long

  @Update
  suspend fun updateOrder(order: OrderEntity)
}
