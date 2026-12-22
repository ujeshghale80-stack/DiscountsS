package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlin.math.roundToInt

object OfferStatus {
  const val CLAIMED = "CLAIMED"
  const val PENDING = "PENDING"
  const val ACCEPTED = "ACCEPTED"
  const val COUNTERED = "COUNTERED"
  const val CONFIRMED = "CONFIRMED"
  const val DECLINED = "DECLINED"
  const val PURCHASED = "PURCHASED"
}

object DeliveryStatus {
  const val LOCATION_SENT = "LOCATION_SENT"
  const val OUT_FOR_DELIVERY = "OUT_FOR_DELIVERY"
  const val DELIVERED = "DELIVERED"
}

enum class DeliveryMethod(
  val code: String,
  val label: String,
  val subtitle: String,
  val fee: Double,
) {
  HOME_DELIVERY("HOME_DELIVERY", "Home Delivery", "Standard rider delivery (1–2 days)", 0.0),
  EXPRESS_DELIVERY("EXPRESS_DELIVERY", "Express Delivery", "Priority doorstep drop (Today)", 4.50),
  STORE_PICKUP("STORE_PICKUP", "Store Pickup", "Collect at seller counter", 0.0),
}

data class DeliveryRequest(
  val address: String,
  val landmark: String,
  val buyerPhone: String,
  val method: DeliveryMethod,
  val latitude: Double?,
  val longitude: Double?,
)

@Entity(tableName = "products")
data class ProductEntity(
  @PrimaryKey(autoGenerate = true) val id: Int = 0,
  val name: String,
  val category: String,
  val sellerName: String,
  val description: String,
  val originalPrice: Double,
  val maxDiscountPercent: Int,
  val imageKey: String,
  val rating: Double,
  val reviewCount: Int,
  val stockCount: Int,
  val inWishlist: Boolean = false,
)

@Entity(tableName = "discount_offers")
data class DiscountOfferEntity(
  @PrimaryKey(autoGenerate = true) val id: Int = 0,
  val productId: Int,
  val productName: String,
  val sellerName: String,
  val imageKey: String,
  val originalPrice: Double,
  val requestedDiscountPercent: Int,
  val discountedPrice: Double,
  val counterDiscountPercent: Int? = null,
  val buyerNote: String = "",
  val sellerNote: String = "",
  val status: String = OfferStatus.CLAIMED,
  val deliveryAddress: String = "",
  val deliveryLandmark: String = "",
  val buyerPhone: String = "",
  val deliveryMethod: String = DeliveryMethod.HOME_DELIVERY.code,
  val deliveryLatitude: Double? = null,
  val deliveryLongitude: Double? = null,
  val deliveryStatus: String = "",
  val createdAt: Long = System.currentTimeMillis(),
  val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "cart_items")
data class CartItemEntity(
  @PrimaryKey(autoGenerate = true) val id: Int = 0,
  val offerId: Int?,
  val productId: Int,
  val productName: String,
  val sellerName: String,
  val imageKey: String,
  val originalPrice: Double,
  val unitPrice: Double,
  val discountPercent: Int,
  val quantity: Int = 1,
)

@Entity(tableName = "orders")
data class OrderEntity(
  @PrimaryKey(autoGenerate = true) val id: Int = 0,
  val orderCode: String,
  val linkedOfferIdsCsv: String = "",
  val totalPaid: Double,
  val totalSaved: Double,
  val deliveryFee: Double = 0.0,
  val itemCount: Int,
  val summary: String,
  val deliveryAddress: String = "",
  val deliveryLandmark: String = "",
  val buyerPhone: String = "",
  val deliveryMethod: String = DeliveryMethod.HOME_DELIVERY.code,
  val deliveryLatitude: Double? = null,
  val deliveryLongitude: Double? = null,
  val deliveryStatus: String = DeliveryStatus.LOCATION_SENT,
  val createdAt: Long = System.currentTimeMillis(),
)

fun calculateDiscountedPrice(originalPrice: Double, discountPercent: Int): Double {
  val clamped = discountPercent.coerceIn(0, 80)
  val raw = originalPrice * (1.0 - clamped / 100.0)
  return (raw * 100.0).roundToInt() / 100.0
}

fun deliveryMethodFromCode(code: String): DeliveryMethod =
  DeliveryMethod.entries.firstOrNull { it.code == code } ?: DeliveryMethod.HOME_DELIVERY

fun OfferStatusAwaitingSeller(status: String): Boolean =
  status == OfferStatus.CLAIMED || status == OfferStatus.PENDING
