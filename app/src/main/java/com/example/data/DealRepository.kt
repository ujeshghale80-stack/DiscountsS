package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.Locale

class DealRepository(private val dao: DealDao) {

  private val seedMutex = Mutex()

  val products: Flow<List<ProductEntity>> = dao.observeProducts()
  val offers: Flow<List<DiscountOfferEntity>> = dao.observeOffers()
  val cartItems: Flow<List<CartItemEntity>> = dao.observeCartItems()
  val orders: Flow<List<OrderEntity>> = dao.observeOrders()

  suspend fun ensureSeeded() = seedMutex.withLock {
    if (dao.countProducts() > 0) return@withLock
    val seededProducts = listOf(
      ProductEntity(
        name = "Aura ANC Headphones",
        category = "Audio",
        sellerName = "SonicHub Studio",
        description = "Matte forest-green wireless over-ear headphones with 42-hour battery life, adaptive noise cancellation, and memory foam ear cushions.",
        originalPrice = 180.00,
        maxDiscountPercent = 30,
        imageKey = "headphones",
        rating = 4.8,
        reviewCount = 342,
        stockCount = 14,
      ),
      ProductEntity(
        name = "Canvas Suede Sneakers",
        category = "Footwear",
        sellerName = "Kaski Footwear",
        description = "Breathable cream canvas low-tops accented with warm terracotta suede panels and a cushioned vulcanized cup sole.",
        originalPrice = 95.00,
        maxDiscountPercent = 25,
        imageKey = "sneakers",
        rating = 4.7,
        reviewCount = 218,
        stockCount = 22,
      ),
      ProductEntity(
        name = "Nomad Steel Watch",
        category = "Accessories",
        sellerName = "Meridian Goods",
        description = "Brushed 316L stainless steel case paired with an ivory sunburst dial, sapphire crystal glass, and Italian cognac leather strap.",
        originalPrice = 240.00,
        maxDiscountPercent = 28,
        imageKey = "watch",
        rating = 4.9,
        reviewCount = 164,
        stockCount = 8,
      ),
      ProductEntity(
        name = "Studio Sound Pods",
        category = "Audio",
        sellerName = "SonicHub Studio",
        description = "Pocket-sized spatial audio wireless earbuds featuring dual transparency mics, sweat resistance, and fast USB-C charging.",
        originalPrice = 120.00,
        maxDiscountPercent = 25,
        imageKey = "headphones",
        rating = 4.6,
        reviewCount = 129,
        stockCount = 19,
      ),
      ProductEntity(
        name = "Trail Court Runners",
        category = "Footwear",
        sellerName = "Kaski Footwear",
        description = "Lightweight everyday trainers built for city miles with reinforced heel collars and high-grip recycled rubber tread.",
        originalPrice = 110.00,
        maxDiscountPercent = 30,
        imageKey = "sneakers",
        rating = 4.8,
        reviewCount = 97,
        stockCount = 16,
      ),
      ProductEntity(
        name = "Classic Chrono Timepiece",
        category = "Accessories",
        sellerName = "Meridian Goods",
        description = "Refined analog dress watch with subtle luminous indices, quick-release leather straps, and 5 ATM water resistance.",
        originalPrice = 195.00,
        maxDiscountPercent = 20,
        imageKey = "watch",
        rating = 4.7,
        reviewCount = 84,
        stockCount = 11,
      ),
    )
    val insertedIds = dao.insertProducts(seededProducts)
    val firstProduct = seededProducts.first()
    val firstProductId = insertedIds.first().toInt()

    // Pre-seed one claimed discount offer so the full Claim -> Accept -> Confirm Shop & Location -> Deliver flow is immediately testable.
    val now = System.currentTimeMillis()
    dao.insertOffer(
      DiscountOfferEntity(
        productId = firstProductId,
        productName = firstProduct.name,
        sellerName = firstProduct.sellerName,
        imageKey = firstProduct.imageKey,
        originalPrice = firstProduct.originalPrice,
        requestedDiscountPercent = 20,
        discountedPrice = calculateDiscountedPrice(firstProduct.originalPrice, 20),
        buyerNote = "Claimed 20% off — ready to share my delivery location once accepted!",
        status = OfferStatus.CLAIMED,
        createdAt = now - 120_000L,
        updatedAt = now - 120_000L,
      )
    )
  }

  suspend fun toggleWishlist(productId: Int, current: Boolean) {
    dao.setWishlist(productId, !current)
  }

  suspend fun addProduct(
    name: String,
    category: String,
    sellerName: String,
    description: String,
    originalPrice: Double,
    maxDiscountPercent: Int,
    imageKey: String,
    stockCount: Int,
    initialClaimPercent: Int? = null,
  ): ProductEntity {
    val cleanPrice = originalPrice.coerceAtLeast(1.0)
    val cleanDiscount = maxDiscountPercent.coerceIn(5, 60)
    val cleanStock = stockCount.coerceAtLeast(1)
    val product = ProductEntity(
      name = name.trim(),
      category = category.trim().ifEmpty { "General" },
      sellerName = sellerName.trim().ifEmpty { "My Store" },
      description = description.trim().ifEmpty { "Discount eligible item — claim your discount and confirm delivery." },
      originalPrice = cleanPrice,
      maxDiscountPercent = cleanDiscount,
      imageKey = imageKey,
      rating = 5.0,
      reviewCount = 0,
      stockCount = cleanStock,
    )
    val id = dao.insertProduct(product).toInt()
    val savedProduct = product.copy(id = id)

    if (initialClaimPercent != null) {
      val claimPct = initialClaimPercent.coerceIn(5, cleanDiscount)
      val now = System.currentTimeMillis()
      dao.insertOffer(
        DiscountOfferEntity(
          productId = id,
          productName = savedProduct.name,
          sellerName = savedProduct.sellerName,
          imageKey = savedProduct.imageKey,
          originalPrice = cleanPrice,
          requestedDiscountPercent = claimPct,
          discountedPrice = calculateDiscountedPrice(cleanPrice, claimPct),
          buyerNote = "Added directly with $claimPct% discount.",
          status = OfferStatus.CLAIMED,
          createdAt = now,
          updatedAt = now,
        )
      )
    }

    return savedProduct
  }

  suspend fun submitDiscountRequest(
    product: ProductEntity,
    discountPercent: Int,
    buyerNote: String,
  ): DiscountOfferEntity {
    val cleanPercent = discountPercent.coerceIn(5, 50)
    val discounted = calculateDiscountedPrice(product.originalPrice, cleanPercent)
    val now = System.currentTimeMillis()
    val existingActive = dao.getActiveOfferForProduct(product.id)

    val shouldUpdateInPlace = existingActive != null && existingActive.status in setOf(
      OfferStatus.CLAIMED,
      OfferStatus.PENDING,
      OfferStatus.COUNTERED,
      OfferStatus.DECLINED,
    )

    return if (shouldUpdateInPlace) {
      val updated = existingActive.copy(
        requestedDiscountPercent = cleanPercent,
        discountedPrice = discounted,
        buyerNote = buyerNote.trim(),
        sellerNote = "",
        counterDiscountPercent = null,
        status = OfferStatus.CLAIMED,
        updatedAt = now,
      )
      dao.updateOffer(updated)
      updated
    } else {
      val offer = DiscountOfferEntity(
        productId = product.id,
        productName = product.name,
        sellerName = product.sellerName,
        imageKey = product.imageKey,
        originalPrice = product.originalPrice,
        requestedDiscountPercent = cleanPercent,
        discountedPrice = discounted,
        buyerNote = buyerNote.trim(),
        status = OfferStatus.CLAIMED,
        createdAt = now,
        updatedAt = now,
      )
      val id = dao.insertOffer(offer).toInt()
      offer.copy(id = id)
    }
  }

  suspend fun acceptOfferAsSeller(offerId: Int, sellerNote: String): DiscountOfferEntity? {
    val existing = dao.getOfferById(offerId) ?: return null
    val finalPercent = if (existing.status == OfferStatus.COUNTERED && existing.counterDiscountPercent != null) {
      existing.counterDiscountPercent
    } else {
      existing.requestedDiscountPercent
    }
    val finalPrice = calculateDiscountedPrice(existing.originalPrice, finalPercent)
    val updated = existing.copy(
      requestedDiscountPercent = finalPercent,
      discountedPrice = finalPrice,
      counterDiscountPercent = null,
      sellerNote = sellerNote.trim().ifEmpty { "Accepted! Confirm shop and send your location for delivery." },
      status = OfferStatus.ACCEPTED,
      updatedAt = System.currentTimeMillis(),
    )
    dao.updateOffer(updated)
    return updated
  }

  suspend fun counterOfferAsSeller(
    offerId: Int,
    counterPercent: Int,
    sellerNote: String,
  ): DiscountOfferEntity? {
    val existing = dao.getOfferById(offerId) ?: return null
    val cleanCounter = counterPercent.coerceIn(5, 50)
    val counterPrice = calculateDiscountedPrice(existing.originalPrice, cleanCounter)
    val updated = existing.copy(
      counterDiscountPercent = cleanCounter,
      discountedPrice = counterPrice,
      sellerNote = sellerNote.trim().ifEmpty { "Best I can do is $cleanCounter% off right now." },
      status = OfferStatus.COUNTERED,
      updatedAt = System.currentTimeMillis(),
    )
    dao.updateOffer(updated)
    return updated
  }

  suspend fun declineOfferAsSeller(offerId: Int, sellerNote: String): DiscountOfferEntity? {
    val existing = dao.getOfferById(offerId) ?: return null
    val updated = existing.copy(
      sellerNote = sellerNote.trim().ifEmpty { "Sorry, we cannot offer that discount today." },
      status = OfferStatus.DECLINED,
      updatedAt = System.currentTimeMillis(),
    )
    dao.updateOffer(updated)
    return updated
  }

  suspend fun acceptCounterOfferAsBuyer(offerId: Int): DiscountOfferEntity? {
    val existing = dao.getOfferById(offerId) ?: return null
    val agreedPercent = existing.counterDiscountPercent ?: existing.requestedDiscountPercent
    val agreedPrice = calculateDiscountedPrice(existing.originalPrice, agreedPercent)
    val updated = existing.copy(
      requestedDiscountPercent = agreedPercent,
      discountedPrice = agreedPrice,
      counterDiscountPercent = null,
      sellerNote = "Counter offer accepted! Confirm shop and send your delivery location.",
      status = OfferStatus.ACCEPTED,
      updatedAt = System.currentTimeMillis(),
    )
    dao.updateOffer(updated)
    return updated
  }

  suspend fun confirmOfferAndSendLocation(
    offerId: Int,
    delivery: DeliveryRequest,
  ): OrderEntity? {
    val offer = dao.getOfferById(offerId) ?: return null
    val now = System.currentTimeMillis()
    val deliveryFee = delivery.method.fee
    val totalPaid = offer.discountedPrice + deliveryFee
    val totalSaved = (offer.originalPrice - offer.discountedPrice).coerceAtLeast(0.0)
    val code = generateOrderCode(now)

    val updatedOffer = offer.copy(
      status = OfferStatus.CONFIRMED,
      deliveryAddress = delivery.address.trim(),
      deliveryLandmark = delivery.landmark.trim(),
      buyerPhone = delivery.buyerPhone.trim(),
      deliveryMethod = delivery.method.code,
      deliveryLatitude = delivery.latitude,
      deliveryLongitude = delivery.longitude,
      deliveryStatus = DeliveryStatus.LOCATION_SENT,
      updatedAt = now,
    )
    dao.updateOffer(updatedOffer)

    val order = OrderEntity(
      orderCode = code,
      linkedOfferIdsCsv = offer.id.toString(),
      totalPaid = totalPaid,
      totalSaved = totalSaved,
      deliveryFee = deliveryFee,
      itemCount = 1,
      summary = "1× ${offer.productName}",
      deliveryAddress = delivery.address.trim(),
      deliveryLandmark = delivery.landmark.trim(),
      buyerPhone = delivery.buyerPhone.trim(),
      deliveryMethod = delivery.method.code,
      deliveryLatitude = delivery.latitude,
      deliveryLongitude = delivery.longitude,
      deliveryStatus = DeliveryStatus.LOCATION_SENT,
      createdAt = now,
    )
    val orderId = dao.insertOrder(order).toInt()
    return order.copy(id = orderId)
  }

  suspend fun addOfferToCart(offerId: Int): CartItemEntity? {
    val offer = dao.getOfferById(offerId) ?: return null
    val agreedPercent = if (offer.status == OfferStatus.ACCEPTED) offer.requestedDiscountPercent else 0
    val unitPrice = if (offer.status == OfferStatus.ACCEPTED) offer.discountedPrice else offer.originalPrice
    val existing = dao.findCartItem(offer.productId, offer.id)
    return if (existing != null) {
      val updated = existing.copy(
        unitPrice = unitPrice,
        discountPercent = agreedPercent,
        quantity = existing.quantity + 1,
      )
      dao.updateCartItem(updated)
      updated
    } else {
      val item = CartItemEntity(
        offerId = offer.id,
        productId = offer.productId,
        productName = offer.productName,
        sellerName = offer.sellerName,
        imageKey = offer.imageKey,
        originalPrice = offer.originalPrice,
        unitPrice = unitPrice,
        discountPercent = agreedPercent,
        quantity = 1,
      )
      val id = dao.insertCartItem(item).toInt()
      item.copy(id = id)
    }
  }

  suspend fun addProductRegularToCart(product: ProductEntity): CartItemEntity {
    val existing = dao.findCartItem(product.id, null)
    return if (existing != null) {
      val updated = existing.copy(quantity = existing.quantity + 1)
      dao.updateCartItem(updated)
      updated
    } else {
      val item = CartItemEntity(
        offerId = null,
        productId = product.id,
        productName = product.name,
        sellerName = product.sellerName,
        imageKey = product.imageKey,
        originalPrice = product.originalPrice,
        unitPrice = product.originalPrice,
        discountPercent = 0,
        quantity = 1,
      )
      val id = dao.insertCartItem(item).toInt()
      item.copy(id = id)
    }
  }

  suspend fun updateCartQuantity(cartItemId: Int, delta: Int) {
    val item = dao.getCartItemById(cartItemId) ?: return
    val newQty = item.quantity + delta
    if (newQty <= 0) {
      dao.deleteCartItemById(cartItemId)
    } else {
      dao.updateCartItem(item.copy(quantity = newQty))
    }
  }

  suspend fun removeCartItem(cartItemId: Int) {
    dao.deleteCartItemById(cartItemId)
  }

  suspend fun checkoutCartWithLocation(
    items: List<CartItemEntity>,
    delivery: DeliveryRequest,
  ): OrderEntity? {
    if (items.isEmpty()) return null
    val now = System.currentTimeMillis()
    val deliveryFee = delivery.method.fee
    val subtotal = items.sumOf { it.unitPrice * it.quantity }
    val totalPaid = subtotal + deliveryFee
    val totalOriginal = items.sumOf { it.originalPrice * it.quantity }
    val totalSaved = (totalOriginal - subtotal).coerceAtLeast(0.0)
    val totalQty = items.sumOf { it.quantity }
    val linkedIds = items.mapNotNull { it.offerId }.distinct()
    val code = generateOrderCode(now)
    val summary = items.joinToString(", ") { "${it.quantity}× ${it.productName}" }

    val order = OrderEntity(
      orderCode = code,
      linkedOfferIdsCsv = linkedIds.joinToString(","),
      totalPaid = totalPaid,
      totalSaved = totalSaved,
      deliveryFee = deliveryFee,
      itemCount = totalQty,
      summary = summary,
      deliveryAddress = delivery.address.trim(),
      deliveryLandmark = delivery.landmark.trim(),
      buyerPhone = delivery.buyerPhone.trim(),
      deliveryMethod = delivery.method.code,
      deliveryLatitude = delivery.latitude,
      deliveryLongitude = delivery.longitude,
      deliveryStatus = DeliveryStatus.LOCATION_SENT,
      createdAt = now,
    )
    val orderId = dao.insertOrder(order).toInt()

    // Mark associated accepted offers as confirmed with sent delivery location
    linkedIds.forEach { offerId ->
      val offer = dao.getOfferById(offerId)
      if (offer != null && offer.status == OfferStatus.ACCEPTED) {
        dao.updateOffer(
          offer.copy(
            status = OfferStatus.CONFIRMED,
            deliveryAddress = delivery.address.trim(),
            deliveryLandmark = delivery.landmark.trim(),
            buyerPhone = delivery.buyerPhone.trim(),
            deliveryMethod = delivery.method.code,
            deliveryLatitude = delivery.latitude,
            deliveryLongitude = delivery.longitude,
            deliveryStatus = DeliveryStatus.LOCATION_SENT,
            updatedAt = now,
          )
        )
      }
    }
    dao.clearCart()
    return order.copy(id = orderId)
  }

  suspend fun updateOrderDeliveryStatus(orderId: Int, newDeliveryStatus: String): OrderEntity? {
    val order = dao.getOrderById(orderId) ?: return null
    val updated = order.copy(deliveryStatus = newDeliveryStatus)
    dao.updateOrder(updated)

    val linkedOfferIds = order.linkedOfferIdsCsv
      .split(",")
      .mapNotNull { it.trim().toIntOrNull() }
    val now = System.currentTimeMillis()
    val nextOfferStatus = if (newDeliveryStatus == DeliveryStatus.DELIVERED) {
      OfferStatus.PURCHASED
    } else {
      OfferStatus.CONFIRMED
    }
    linkedOfferIds.forEach { offerId ->
      val offer = dao.getOfferById(offerId)
      if (offer != null) {
        dao.updateOffer(
          offer.copy(
            status = nextOfferStatus,
            deliveryStatus = newDeliveryStatus,
            updatedAt = now,
          )
        )
      }
    }
    return updated
  }

  private fun generateOrderCode(timestamp: Long): String =
    String.format(Locale.US, "DB-%04d", (1000 + (timestamp % 8999)).toInt())
}
