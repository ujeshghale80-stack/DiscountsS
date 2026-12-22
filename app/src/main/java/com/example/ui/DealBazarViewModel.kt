package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.CartItemEntity
import com.example.data.DealRepository
import com.example.data.DeliveryRequest
import com.example.data.DeliveryStatus
import com.example.data.DiscountOfferEntity
import com.example.data.OfferStatus
import com.example.data.OfferStatusAwaitingSeller
import com.example.data.OrderEntity
import com.example.data.ProductEntity
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppTab {
  BROWSE,
  DEALS,
  SELLER,
  CART,
}

enum class DealFilter(val label: String) {
  ALL("All"),
  READY("Ready to Shop"),
  PENDING("Claimed"),
  DELIVERIES("Delivery"),
}

sealed interface ConfirmShopTarget {
  data class SingleOffer(val offer: DiscountOfferEntity) : ConfirmShopTarget
  data object CartCheckout : ConfirmShopTarget
}

data class BannerEvent(
  val message: String,
  val actionLabel: String? = null,
  val targetTab: AppTab? = null,
  val focusProductId: Int? = null,
)

data class DealBazarUiState(
  val activeTab: AppTab = AppTab.BROWSE,
  val selectedCategory: String = "All",
  val searchQuery: String = "",
  val dealFilter: DealFilter = DealFilter.ALL,
  val products: List<ProductEntity> = emptyList(),
  val offers: List<DiscountOfferEntity> = emptyList(),
  val cartItems: List<CartItemEntity> = emptyList(),
  val orders: List<OrderEntity> = emptyList(),
  val activeProductForSheet: ProductEntity? = null,
  val activeOfferForSellerCounter: DiscountOfferEntity? = null,
  val confirmShopTarget: ConfirmShopTarget? = null,
  val isAddProductSheetOpen: Boolean = false,
  val lastCompletedOrder: OrderEntity? = null,
  val isLoading: Boolean = true,
) {
  val categories: List<String>
    get() = listOf("All") + products.map { it.category }.distinct()

  val filteredProducts: List<ProductEntity>
    get() = products.filter { product ->
      val catMatch = selectedCategory == "All" || product.category == selectedCategory
      val q = searchQuery.trim()
      val queryMatch = q.isEmpty() ||
        product.name.contains(q, ignoreCase = true) ||
        product.sellerName.contains(q, ignoreCase = true) ||
        product.category.contains(q, ignoreCase = true)
      catMatch && queryMatch
    }

  val activeOfferByProductId: Map<Int, DiscountOfferEntity>
    get() {
      val priority = mapOf(
        OfferStatus.ACCEPTED to 0,
        OfferStatus.COUNTERED to 1,
        OfferStatus.CLAIMED to 2,
        OfferStatus.PENDING to 2,
        OfferStatus.CONFIRMED to 3,
      )
      return offers
        .filter { it.status in priority.keys }
        .groupBy { it.productId }
        .mapValues { (_, list) ->
          list.minWith(
            compareBy<DiscountOfferEntity> { priority[it.status] ?: 99 }
              .thenByDescending { it.updatedAt }
          )
        }
    }

  val acceptedReadyCount: Int
    get() = offers.count { it.status == OfferStatus.ACCEPTED }

  val pendingSellerCount: Int
    get() = offers.count { OfferStatusAwaitingSeller(it.status) }

  val activeDeliveryCount: Int
    get() = orders.count {
      it.deliveryStatus == DeliveryStatus.LOCATION_SENT ||
        it.deliveryStatus == DeliveryStatus.OUT_FOR_DELIVERY
    }

  val sellerBadgeCount: Int
    get() = pendingSellerCount + activeDeliveryCount

  val cartItemCount: Int
    get() = cartItems.sumOf { it.quantity }

  val cartSubtotal: Double
    get() = cartItems.sumOf { it.unitPrice * it.quantity }

  val cartOriginalTotal: Double
    get() = cartItems.sumOf { it.originalPrice * it.quantity }

  val cartSavings: Double
    get() = (cartOriginalTotal - cartSubtotal).coerceAtLeast(0.0)

  val totalOrderRevenue: Double
    get() = orders.sumOf { it.totalPaid } + offers
      .filter { it.status == OfferStatus.ACCEPTED }
      .sumOf { it.discountedPrice }
}

private data class LocalUiSelection(
  val activeTab: AppTab = AppTab.BROWSE,
  val selectedCategory: String = "All",
  val searchQuery: String = "",
  val dealFilter: DealFilter = DealFilter.ALL,
  val activeProductIdForSheet: Int? = null,
  val activeOfferIdForCounter: Int? = null,
  val confirmShopTarget: ConfirmShopTarget? = null,
  val isAddProductSheetOpen: Boolean = false,
  val lastCompletedOrder: OrderEntity? = null,
  val isSeeded: Boolean = false,
)

class DealBazarViewModel(application: Application) : AndroidViewModel(application) {

  private val repository: DealRepository
  private val selection = MutableStateFlow(LocalUiSelection())

  private val _events = MutableSharedFlow<BannerEvent>(extraBufferCapacity = 4)
  val events: SharedFlow<BannerEvent> = _events.asSharedFlow()

  val uiState: StateFlow<DealBazarUiState>

  init {
    val db = AppDatabase.getInstance(application)
    repository = DealRepository(db.dealDao())

    viewModelScope.launch {
      repository.ensureSeeded()
      selection.value = selection.value.copy(isSeeded = true)
    }

    uiState = combine(
      repository.products,
      repository.offers,
      repository.cartItems,
      repository.orders,
      selection,
    ) { products, offers, cartItems, orders, sel ->
      DealBazarUiState(
        activeTab = sel.activeTab,
        selectedCategory = sel.selectedCategory,
        searchQuery = sel.searchQuery,
        dealFilter = sel.dealFilter,
        products = products,
        offers = offers,
        cartItems = cartItems,
        orders = orders,
        activeProductForSheet = products.firstOrNull { it.id == sel.activeProductIdForSheet },
        activeOfferForSellerCounter = offers.firstOrNull { it.id == sel.activeOfferIdForCounter },
        confirmShopTarget = sel.confirmShopTarget,
        isAddProductSheetOpen = sel.isAddProductSheetOpen,
        lastCompletedOrder = sel.lastCompletedOrder,
        isLoading = !sel.isSeeded && products.isEmpty(),
      )
    }.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5_000),
      initialValue = DealBazarUiState(),
    )
  }

  fun selectTab(tab: AppTab) {
    selection.value = selection.value.copy(activeTab = tab)
  }

  fun selectCategory(category: String) {
    selection.value = selection.value.copy(selectedCategory = category)
  }

  fun updateSearchQuery(query: String) {
    selection.value = selection.value.copy(searchQuery = query)
  }

  fun selectDealFilter(filter: DealFilter) {
    selection.value = selection.value.copy(dealFilter = filter)
  }

  fun openReadyDeals() {
    selection.value = selection.value.copy(
      activeTab = AppTab.DEALS,
      dealFilter = DealFilter.READY,
      selectedCategory = "All",
      searchQuery = "",
    )
  }

  fun openProductSheet(productId: Int) {
    selection.value = selection.value.copy(activeProductIdForSheet = productId)
  }

  fun dismissProductSheet() {
    selection.value = selection.value.copy(activeProductIdForSheet = null)
  }

  fun openConfirmShopForOffer(offer: DiscountOfferEntity) {
    selection.value = selection.value.copy(
      activeProductIdForSheet = null,
      confirmShopTarget = ConfirmShopTarget.SingleOffer(offer),
    )
  }

  fun openConfirmShopForCart() {
    if (uiState.value.cartItems.isEmpty()) return
    selection.value = selection.value.copy(
      activeProductIdForSheet = null,
      confirmShopTarget = ConfirmShopTarget.CartCheckout,
    )
  }

  fun dismissConfirmShopSheet() {
    selection.value = selection.value.copy(confirmShopTarget = null)
  }

  fun openAddProductSheet() {
    selection.value = selection.value.copy(isAddProductSheetOpen = true)
  }

  fun dismissAddProductSheet() {
    selection.value = selection.value.copy(isAddProductSheetOpen = false)
  }

  fun addProduct(
    name: String,
    category: String,
    sellerName: String,
    description: String,
    originalPrice: Double,
    maxDiscountPercent: Int,
    imageKey: String,
    stockCount: Int,
    initialClaimPercent: Int? = null,
  ) {
    viewModelScope.launch {
      val added = repository.addProduct(
        name = name,
        category = category,
        sellerName = sellerName,
        description = description,
        originalPrice = originalPrice,
        maxDiscountPercent = maxDiscountPercent,
        imageKey = imageKey,
        stockCount = stockCount,
        initialClaimPercent = initialClaimPercent,
      )
      val addedWithClaim = initialClaimPercent != null
      selection.value = selection.value.copy(
        isAddProductSheetOpen = false,
        selectedCategory = "All",
        searchQuery = "",
        dealFilter = if (addedWithClaim) DealFilter.PENDING else selection.value.dealFilter,
      )
      _events.tryEmit(
        BannerEvent(
          message = if (addedWithClaim) {
            "Added \"${added.name}\" with ${initialClaimPercent}% discount in My Deals!"
          } else {
            "Added \"${added.name}\" (up to ${added.maxDiscountPercent}% off) to Shop!"
          },
          actionLabel = if (addedWithClaim) "Accept in Seller" else "View in Shop",
          targetTab = if (addedWithClaim) AppTab.SELLER else AppTab.BROWSE,
          focusProductId = if (addedWithClaim) null else added.id,
        )
      )
    }
  }

  fun openSellerCounterDialog(offerId: Int) {
    selection.value = selection.value.copy(activeOfferIdForCounter = offerId)
  }

  fun dismissSellerCounterDialog() {
    selection.value = selection.value.copy(activeOfferIdForCounter = null)
  }

  fun dismissOrderSuccess() {
    selection.value = selection.value.copy(lastCompletedOrder = null)
  }

  fun toggleWishlist(product: ProductEntity) {
    viewModelScope.launch {
      repository.toggleWishlist(product.id, product.inWishlist)
    }
  }

  fun submitDiscountRequest(product: ProductEntity, discountPercent: Int, note: String) {
    viewModelScope.launch {
      repository.submitDiscountRequest(product, discountPercent, note)
      selection.value = selection.value.copy(activeProductIdForSheet = null)
      _events.tryEmit(
        BannerEvent(
          message = "$discountPercent% discount claimed! Waiting for ${product.sellerName} to accept.",
          actionLabel = "Accept in Seller",
          targetTab = AppTab.SELLER,
        )
      )
    }
  }

  fun sellerAcceptOffer(offer: DiscountOfferEntity) {
    viewModelScope.launch {
      val updated = repository.acceptOfferAsSeller(
        offer.id,
        "Accepted! Confirm shop and send your location for delivery.",
      )
      if (updated != null) {
        selection.value = selection.value.copy(
          dealFilter = DealFilter.READY,
          selectedCategory = "All",
          searchQuery = "",
        )
        _events.tryEmit(
          BannerEvent(
            message = "Accepted ${updated.requestedDiscountPercent}% off! Confirm Shop & send location for ${updated.productName}.",
            actionLabel = "Confirm Shop",
            targetTab = AppTab.DEALS,
            focusProductId = updated.productId,
          )
        )
      }
    }
  }

  fun sellerSubmitCounter(offerId: Int, counterPercent: Int, sellerNote: String) {
    viewModelScope.launch {
      val updated = repository.counterOfferAsSeller(offerId, counterPercent, sellerNote)
      selection.value = selection.value.copy(activeOfferIdForCounter = null)
      if (updated != null) {
        _events.tryEmit(
          BannerEvent(
            message = "Counter offer ($counterPercent% off) sent for ${updated.productName}.",
            actionLabel = "View Deals",
            targetTab = AppTab.DEALS,
          )
        )
      }
    }
  }

  fun sellerDeclineOffer(offer: DiscountOfferEntity) {
    viewModelScope.launch {
      repository.declineOfferAsSeller(offer.id, "Unable to approve that discount right now.")
      _events.tryEmit(
        BannerEvent(
          message = "Offer declined for ${offer.productName}.",
          targetTab = AppTab.DEALS,
        )
      )
    }
  }

  fun buyerAcceptCounter(offer: DiscountOfferEntity) {
    viewModelScope.launch {
      val updated = repository.acceptCounterOfferAsBuyer(offer.id)
      if (updated != null) {
        selection.value = selection.value.copy(
          dealFilter = DealFilter.READY,
          selectedCategory = "All",
          searchQuery = "",
        )
        _events.tryEmit(
          BannerEvent(
            message = "${updated.requestedDiscountPercent}% off accepted! Confirm shop and share your location.",
            actionLabel = "Confirm Shop",
            targetTab = AppTab.DEALS,
            focusProductId = updated.productId,
          )
        )
      }
    }
  }

  fun confirmShopAndSendLocation(target: ConfirmShopTarget, delivery: DeliveryRequest) {
    viewModelScope.launch {
      val order = when (target) {
        is ConfirmShopTarget.SingleOffer -> {
          repository.confirmOfferAndSendLocation(target.offer.id, delivery)
        }
        ConfirmShopTarget.CartCheckout -> {
          repository.checkoutCartWithLocation(uiState.value.cartItems, delivery)
        }
      }
      selection.value = selection.value.copy(
        confirmShopTarget = null,
        lastCompletedOrder = order,
        dealFilter = DealFilter.DELIVERIES,
      )
      if (order != null) {
        _events.tryEmit(
          BannerEvent(
            message = "Shop confirmed! Location sent to seller for order ${order.orderCode}.",
            actionLabel = "Track in Seller",
            targetTab = AppTab.SELLER,
          )
        )
      }
    }
  }

  fun advanceDeliveryStatus(order: OrderEntity) {
    val nextStatus = when (order.deliveryStatus) {
      DeliveryStatus.LOCATION_SENT -> DeliveryStatus.OUT_FOR_DELIVERY
      DeliveryStatus.OUT_FOR_DELIVERY -> DeliveryStatus.DELIVERED
      else -> return
    }
    viewModelScope.launch {
      repository.updateOrderDeliveryStatus(order.id, nextStatus)
      val message = if (nextStatus == DeliveryStatus.OUT_FOR_DELIVERY) {
        "Order ${order.orderCode} is now Out for Delivery!"
      } else {
        "Order ${order.orderCode} marked as Delivered!"
      }
      _events.tryEmit(
        BannerEvent(
          message = message,
          actionLabel = "View Status",
          targetTab = AppTab.DEALS,
        )
      )
    }
  }

  fun addOfferToCartAndShop(offer: DiscountOfferEntity, goToCart: Boolean = true) {
    viewModelScope.launch {
      repository.addOfferToCart(offer.id)
      selection.value = selection.value.copy(
        activeProductIdForSheet = null,
        activeTab = if (goToCart) AppTab.CART else selection.value.activeTab,
      )
      _events.tryEmit(
        BannerEvent(
          message = "${offer.productName} added at $${formatMoney(offer.discountedPrice)}.",
          actionLabel = if (goToCart) null else "Open Cart",
          targetTab = if (goToCart) null else AppTab.CART,
        )
      )
    }
  }

  fun addProductRegularToCart(product: ProductEntity, goToCart: Boolean = false) {
    viewModelScope.launch {
      repository.addProductRegularToCart(product)
      selection.value = selection.value.copy(
        activeProductIdForSheet = null,
        activeTab = if (goToCart) AppTab.CART else selection.value.activeTab,
      )
      _events.tryEmit(
        BannerEvent(
          message = "${product.name} added to your cart.",
          actionLabel = if (goToCart) null else "View Cart",
          targetTab = if (goToCart) null else AppTab.CART,
        )
      )
    }
  }

  fun updateCartQuantity(cartItemId: Int, delta: Int) {
    viewModelScope.launch {
      repository.updateCartQuantity(cartItemId, delta)
    }
  }

  fun removeCartItem(cartItemId: Int) {
    viewModelScope.launch {
      repository.removeCartItem(cartItemId)
    }
  }
}

fun formatMoney(amount: Double): String = String.format(java.util.Locale.US, "%.2f", amount)
