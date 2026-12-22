package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.AppTab
import com.example.ui.DealBazarViewModel
import com.example.ui.DealFilter
import com.example.ui.screens.AddProductSheet
import com.example.ui.screens.BrowseScreen
import com.example.ui.screens.CartScreen
import com.example.ui.screens.MyDealsScreen
import com.example.ui.screens.OrderSuccessDialog
import com.example.ui.screens.ProductDealSheet
import com.example.ui.screens.SellerCounterDialog
import com.example.ui.screens.SellerScreen
import com.example.ui.screens.ShopConfirmSheet
import com.example.ui.theme.DealBazarTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      DealBazarTheme {
        DealBazarApp()
      }
    }
  }
}

private data class NavDestination(
  val tab: AppTab,
  val label: String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DealBazarApp(vm: DealBazarViewModel = viewModel()) {
  val uiState by vm.uiState.collectAsStateWithLifecycle()
  val snackbarHostState = remember { SnackbarHostState() }

  LaunchedEffect(Unit) {
    vm.events.collect { event ->
      snackbarHostState.currentSnackbarData?.dismiss()
      val result = snackbarHostState.showSnackbar(
        message = event.message,
        actionLabel = event.actionLabel,
        duration = SnackbarDuration.Long,
      )
      if (result == SnackbarResult.ActionPerformed) {
        when (event.targetTab) {
          AppTab.DEALS -> vm.openReadyDeals()
          null -> Unit
          else -> vm.selectTab(event.targetTab)
        }
        event.focusProductId?.let { vm.openProductSheet(it) }
      }
    }
  }

  // Handle back button on secondary tabs to return to Browse
  BackHandler(enabled = uiState.activeTab != AppTab.BROWSE) {
    vm.selectTab(AppTab.BROWSE)
  }

  val navItems = remember {
    listOf(
      NavDestination(
        tab = AppTab.BROWSE,
        label = "Shop",
        selectedIcon = Icons.Rounded.Storefront,
        unselectedIcon = Icons.Outlined.Storefront,
        testTag = "nav_shop",
      ),
      NavDestination(
        tab = AppTab.DEALS,
        label = "My Deals",
        selectedIcon = Icons.Rounded.LocalOffer,
        unselectedIcon = Icons.Outlined.LocalOffer,
        testTag = "nav_deals",
      ),
      NavDestination(
        tab = AppTab.SELLER,
        label = "Seller",
        selectedIcon = Icons.Rounded.Verified,
        unselectedIcon = Icons.Outlined.Verified,
        testTag = "nav_seller",
      ),
      NavDestination(
        tab = AppTab.CART,
        label = "Cart",
        selectedIcon = Icons.Rounded.ShoppingBag,
        unselectedIcon = Icons.Outlined.ShoppingBag,
        testTag = "nav_cart",
      ),
    )
  }

  Scaffold(
    modifier = Modifier.fillMaxSize(),
    contentWindowInsets = WindowInsets.safeDrawing,
    containerColor = MaterialTheme.colorScheme.background,
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    floatingActionButton = {
      if (uiState.activeTab != AppTab.CART) {
        ExtendedFloatingActionButton(
          onClick = vm::openAddProductSheet,
          icon = {
            Icon(
              imageVector = Icons.Rounded.Add,
              contentDescription = if (uiState.activeTab == AppTab.DEALS) "Add discount" else "Add product",
            )
          },
          text = { Text(if (uiState.activeTab == AppTab.DEALS) "Add Deal" else "Add") },
          containerColor = MaterialTheme.colorScheme.primary,
          contentColor = MaterialTheme.colorScheme.onPrimary,
          modifier = Modifier.testTag("fab_add_product"),
        )
      }
    },
    topBar = {
      TopAppBar(
        title = {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(32.dp),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                  imageVector = Icons.Rounded.LocalOffer,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onPrimary,
                  modifier = Modifier.size(18.dp),
                )
              }
            }
            Text(
              text = "DealBazar",
              style = MaterialTheme.typography.headlineSmall,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onBackground,
            )
          }
        },
        actions = {
          val modeLabel = if (uiState.activeTab == AppTab.SELLER) "Seller Mode" else "Buyer Mode"
          Surface(
            onClick = {
              vm.selectTab(if (uiState.activeTab == AppTab.SELLER) AppTab.BROWSE else AppTab.SELLER)
            },
            shape = RoundedCornerShape(50),
            color = if (uiState.activeTab == AppTab.SELLER) {
              MaterialTheme.colorScheme.secondaryContainer
            } else {
              MaterialTheme.colorScheme.primaryContainer
            },
            modifier = Modifier
              .padding(end = 12.dp)
              .testTag("mode_switch_pill"),
          ) {
            Text(
              text = modeLabel,
              style = MaterialTheme.typography.labelMedium,
              color = if (uiState.activeTab == AppTab.SELLER) {
                MaterialTheme.colorScheme.onSecondaryContainer
              } else {
                MaterialTheme.colorScheme.onPrimaryContainer
              },
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            )
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(
          containerColor = MaterialTheme.colorScheme.background,
        ),
      )
    },
    bottomBar = {
      NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
      ) {
        navItems.forEach { item ->
          val selected = uiState.activeTab == item.tab
          val badgeCount = when (item.tab) {
            AppTab.DEALS -> uiState.acceptedReadyCount
            AppTab.SELLER -> uiState.sellerBadgeCount
            AppTab.CART -> uiState.cartItemCount
            AppTab.BROWSE -> 0
          }
          NavigationBarItem(
            selected = selected,
            onClick = { vm.selectTab(item.tab) },
            icon = {
              BadgedBox(
                badge = {
                  if (badgeCount > 0) {
                    Badge(
                      containerColor = when (item.tab) {
                        AppTab.SELLER -> MaterialTheme.colorScheme.secondary
                        else -> MaterialTheme.colorScheme.primary
                      }
                    ) {
                      Text("$badgeCount")
                    }
                  }
                }
              ) {
                Icon(
                  imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                  contentDescription = item.label,
                )
              }
            },
            label = { Text(item.label) },
            colors = NavigationBarItemDefaults.colors(
              selectedIconColor = MaterialTheme.colorScheme.primary,
              selectedTextColor = MaterialTheme.colorScheme.primary,
              indicatorColor = MaterialTheme.colorScheme.primaryContainer,
            ),
            modifier = Modifier.testTag(item.testTag),
          )
        }
      }
    },
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
    ) {
      when (uiState.activeTab) {
        AppTab.BROWSE -> BrowseScreen(
          uiState = uiState,
          onSelectCategory = vm::selectCategory,
          onSearchChange = vm::updateSearchQuery,
          onOpenProduct = vm::openProductSheet,
          onToggleWishlist = vm::toggleWishlist,
          onShopAcceptedOffer = vm::openConfirmShopForOffer,
          onAcceptCounterOffer = vm::buyerAcceptCounter,
          onBuyFullPrice = { product -> vm.addProductRegularToCart(product, goToCart = false) },
          onGoToDeals = vm::openReadyDeals,
          onGoToSeller = { vm.selectTab(AppTab.SELLER) },
        )

        AppTab.DEALS -> MyDealsScreen(
          uiState = uiState,
          onFilterChange = vm::selectDealFilter,
          onConfirmShopOffer = vm::openConfirmShopForOffer,
          onAddAcceptedOfferToCart = { offer -> vm.addOfferToCartAndShop(offer, goToCart = false) },
          onAcceptCounterOffer = vm::buyerAcceptCounter,
          onOpenProduct = vm::openProductSheet,
          onGoToBrowse = { vm.selectTab(AppTab.BROWSE) },
          onGoToSeller = { vm.selectTab(AppTab.SELLER) },
        )

        AppTab.SELLER -> SellerScreen(
          uiState = uiState,
          onAcceptOffer = vm::sellerAcceptOffer,
          onOpenCounterDialog = { offer -> vm.openSellerCounterDialog(offer.id) },
          onDeclineOffer = vm::sellerDeclineOffer,
          onOpenUnlockedShop = { offer -> vm.openProductSheet(offer.productId) },
          onOpenReadyDeals = vm::openReadyDeals,
          onAdvanceDelivery = vm::advanceDeliveryStatus,
          onGoToBrowse = { vm.selectTab(AppTab.BROWSE) },
        )

        AppTab.CART -> CartScreen(
          uiState = uiState,
          onUpdateQty = vm::updateCartQuantity,
          onRemoveItem = vm::removeCartItem,
          onCheckout = vm::openConfirmShopForCart,
          onGoToBrowse = { vm.selectTab(AppTab.BROWSE) },
          onGoToDeals = vm::openReadyDeals,
        )
      }
    }
  }

  val activeProduct = uiState.activeProductForSheet
  if (activeProduct != null) {
    ProductDealSheet(
      product = activeProduct,
      activeOffer = uiState.activeOfferByProductId[activeProduct.id],
      onDismiss = vm::dismissProductSheet,
      onSubmitDiscount = vm::submitDiscountRequest,
      onConfirmShopOffer = vm::openConfirmShopForOffer,
      onAddOfferToCart = { offer -> vm.addOfferToCartAndShop(offer, goToCart = false) },
      onAcceptCounterOffer = vm::buyerAcceptCounter,
      onGoToSeller = { vm.selectTab(AppTab.SELLER) },
      onBuyFullPrice = { product -> vm.addProductRegularToCart(product, goToCart = true) },
    )
  }

  val confirmTarget = uiState.confirmShopTarget
  if (confirmTarget != null) {
    ShopConfirmSheet(
      target = confirmTarget,
      cartSubtotal = uiState.cartSubtotal,
      cartSavings = uiState.cartSavings,
      cartItemCount = uiState.cartItemCount,
      onDismiss = vm::dismissConfirmShopSheet,
      onConfirmAndSendLocation = { delivery ->
        vm.confirmShopAndSendLocation(confirmTarget, delivery)
      },
    )
  }

  val counterOffer = uiState.activeOfferForSellerCounter
  if (counterOffer != null) {
    SellerCounterDialog(
      offer = counterOffer,
      onDismiss = vm::dismissSellerCounterDialog,
      onSubmitCounter = { percent, note ->
        vm.sellerSubmitCounter(counterOffer.id, percent, note)
      },
    )
  }

  if (uiState.isAddProductSheetOpen) {
    AddProductSheet(
      defaultAddToDiscounts = uiState.activeTab == AppTab.DEALS,
      onDismiss = vm::dismissAddProductSheet,
      onAddProduct = vm::addProduct,
    )
  }

  val orderSuccess = uiState.lastCompletedOrder
  if (orderSuccess != null) {
    OrderSuccessDialog(
      order = orderSuccess,
      onDismiss = vm::dismissOrderSuccess,
    )
  }
}
