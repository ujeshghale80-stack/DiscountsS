package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.AddShoppingCart
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DiscountOfferEntity
import com.example.data.OfferStatus
import com.example.data.ProductEntity
import com.example.ui.DealBazarUiState
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.ProductThumbnail
import com.example.ui.components.StatusPill
import com.example.ui.components.UnlockedDealStrip
import com.example.ui.formatMoney

@Composable
fun BrowseScreen(
  uiState: DealBazarUiState,
  onSelectCategory: (String) -> Unit,
  onSearchChange: (String) -> Unit,
  onOpenProduct: (Int) -> Unit,
  onToggleWishlist: (ProductEntity) -> Unit,
  onShopAcceptedOffer: (DiscountOfferEntity) -> Unit,
  onAcceptCounterOffer: (DiscountOfferEntity) -> Unit,
  onBuyFullPrice: (ProductEntity) -> Unit,
  onGoToDeals: () -> Unit,
  onGoToSeller: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val offerMap = uiState.activeOfferByProductId

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 680.dp),
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      item {
        HeroBannerCard(
          pendingCount = uiState.pendingSellerCount,
          acceptedCount = uiState.acceptedReadyCount,
          onOpenSeller = onGoToSeller,
          onOpenDeals = onGoToDeals,
        )
      }

      if (uiState.acceptedReadyCount > 0) {
        item(key = "browse_unlocked_banner") {
          UnlockedDealStrip(
            count = uiState.acceptedReadyCount,
            onClick = onGoToDeals,
            modifier = Modifier.testTag("unlocked_deals_banner"),
          )
        }
      }

      item {
        OutlinedTextField(
          value = uiState.searchQuery,
          onValueChange = onSearchChange,
          placeholder = {
            Text(
              "Search products, sellers, categories...",
              style = MaterialTheme.typography.bodyMedium,
            )
          },
          leadingIcon = {
            Icon(
              imageVector = Icons.Rounded.Search,
              contentDescription = "Search",
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          },
          trailingIcon = {
            if (uiState.searchQuery.isNotEmpty()) {
              IconButton(
                onClick = { onSearchChange("") },
                modifier = Modifier.testTag("clear_search_button"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Close,
                  contentDescription = "Clear search",
                )
              }
            }
          },
          singleLine = true,
          shape = RoundedCornerShape(16.dp),
          colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
            focusedBorderColor = MaterialTheme.colorScheme.primary,
          ),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("browse_search_input"),
        )
      }

      item {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          uiState.categories.forEach { category ->
            val selected = category == uiState.selectedCategory
            FilterChip(
              selected = selected,
              onClick = { onSelectCategory(category) },
              label = { Text(category) },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.primary,
                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                containerColor = MaterialTheme.colorScheme.surface,
              ),
              modifier = Modifier.testTag("category_chip_${category.lowercase()}"),
            )
          }
        }
      }

      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = if (uiState.selectedCategory == "All") "Featured Catalog" else uiState.selectedCategory,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
          )
          Text(
            text = "${uiState.filteredProducts.size} items",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      if (uiState.filteredProducts.isEmpty()) {
        item {
          EmptyStatePanel(
            icon = Icons.Rounded.Search,
            title = "No matching items",
            subtitle = "Try another keyword or clear the category filter to browse all deals.",
          )
        }
      } else {
        items(uiState.filteredProducts, key = { it.id }) { product ->
          val activeOffer = offerMap[product.id]
          ProductDealCard(
            product = product,
            activeOffer = activeOffer,
            onCardClick = { onOpenProduct(product.id) },
            onWishlistClick = { onToggleWishlist(product) },
            onSelectDiscount = { onOpenProduct(product.id) },
            onShopNow = {
              if (activeOffer != null && activeOffer.status == OfferStatus.ACCEPTED) {
                onShopAcceptedOffer(activeOffer)
              } else {
                onOpenProduct(product.id)
              }
            },
            onAcceptCounter = {
              if (activeOffer != null) onAcceptCounterOffer(activeOffer)
            },
            onReviewInSeller = onGoToSeller,
            onBuyFullPrice = { onBuyFullPrice(product) },
            onTrackDelivery = onGoToDeals,
          )
        }
      }
    }
  }
}

@Composable
private fun HeroBannerCard(
  pendingCount: Int,
  acceptedCount: Int,
  onOpenSeller: () -> Unit,
  onOpenDeals: () -> Unit,
) {
  Box(
    modifier = Modifier
      .fillMaxWidth()
      .height(198.dp)
      .clip(RoundedCornerShape(24.dp))
      .clickable {
        if (acceptedCount > 0) onOpenDeals() else onOpenSeller()
      },
  ) {
    Image(
      painter = painterResource(id = R.drawable.img_hero_bazaar),
      contentDescription = "Curated DealBazar products banner",
      contentScale = ContentScale.Crop,
      modifier = Modifier.fillMaxSize(),
    )
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(
          Brush.horizontalGradient(
            colors = listOf(
              Color(0xE80A3629),
              Color(0xBB0D4A38),
              Color(0x450D4A38),
            )
          )
        )
    )
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(20.dp),
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      Surface(
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.secondary,
      ) {
        Text(
          text = "FAIR DEAL MARKET",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSecondary,
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
      }

      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
          text = "Pick your discount.\nUnlock instant shop.",
          style = MaterialTheme.typography.headlineMedium,
          color = Color.White,
        )
        Text(
          text = when {
            acceptedCount > 0 -> "$acceptedCount accepted offer ready to buy now."
            pendingCount > 0 -> "$pendingCount offer waiting in Seller Inbox for approval."
            else -> "Select a discount and get seller approval."
          },
          style = MaterialTheme.typography.bodySmall,
          color = Color.White.copy(alpha = 0.9f),
        )
      }

      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        if (pendingCount > 0) {
          Surface(
            onClick = onOpenSeller,
            shape = RoundedCornerShape(50),
            color = Color.White,
            modifier = Modifier.testTag("hero_seller_cta"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.Verified,
                contentDescription = null,
                tint = Color(0xFF0D674E),
                modifier = Modifier.size(16.dp),
              )
              Text(
                text = "Approve $pendingCount Offer${if (pendingCount > 1) "s" else ""}",
                style = MaterialTheme.typography.labelMedium,
                color = Color(0xFF0D674E),
              )
            }
          }
        }
        if (acceptedCount > 0) {
          Surface(
            onClick = onOpenDeals,
            shape = RoundedCornerShape(50),
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.testTag("hero_shop_cta"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.ShoppingBag,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(16.dp),
              )
              Text(
                text = "Shop Accepted",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun ProductDealCard(
  product: ProductEntity,
  activeOffer: DiscountOfferEntity?,
  onCardClick: () -> Unit,
  onWishlistClick: () -> Unit,
  onSelectDiscount: () -> Unit,
  onShopNow: () -> Unit,
  onAcceptCounter: () -> Unit,
  onReviewInSeller: () -> Unit,
  onBuyFullPrice: () -> Unit,
  onTrackDelivery: () -> Unit,
) {
  val isAccepted = activeOffer?.status == OfferStatus.ACCEPTED
  val borderColor = if (isAccepted) {
    MaterialTheme.colorScheme.primary
  } else {
    MaterialTheme.colorScheme.outlineVariant
  }

  ElevatedCard(
    onClick = onCardClick,
    shape = RoundedCornerShape(22.dp),
    colors = CardDefaults.elevatedCardColors(
      containerColor = MaterialTheme.colorScheme.surface,
    ),
    elevation = CardDefaults.elevatedCardElevation(defaultElevation = if (isAccepted) 3.dp else 1.dp),
    modifier = Modifier
      .fillMaxWidth()
      .border(if (isAccepted) 1.5.dp else 1.dp, borderColor, RoundedCornerShape(22.dp))
      .testTag("product_card_${product.id}"),
  ) {
    Column {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(176.dp)
          .padding(10.dp),
      ) {
        ProductThumbnail(
          imageKey = product.imageKey,
          contentDescription = product.name,
          cornerRadius = 16.dp,
          modifier = Modifier.fillMaxSize(),
        )

        // Top-left status or max discount badge
        Box(
          modifier = Modifier
            .align(Alignment.TopStart)
            .padding(10.dp)
        ) {
          when {
            activeOffer != null -> {
              val displayPercent = if (activeOffer.status == OfferStatus.COUNTERED) {
                activeOffer.counterDiscountPercent ?: activeOffer.requestedDiscountPercent
              } else {
                activeOffer.requestedDiscountPercent
              }
              StatusPill(status = activeOffer.status, discountPercent = displayPercent)
            }
            else -> {
              Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.LocalOffer,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(14.dp),
                  )
                  Text(
                    text = "Up to ${product.maxDiscountPercent}% OFF",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                }
              }
            }
          }
        }

        // Top-right wishlist button (48dp touch target)
        Surface(
          shape = CircleShape,
          color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
          modifier = Modifier
            .align(Alignment.TopEnd)
            .padding(6.dp),
        ) {
          IconButton(
            onClick = onWishlistClick,
            modifier = Modifier.testTag("wishlist_btn_${product.id}"),
          ) {
            Icon(
              imageVector = if (product.inWishlist) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
              contentDescription = if (product.inWishlist) "Remove from wishlist" else "Save to wishlist",
              tint = if (product.inWishlist) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.size(22.dp),
            )
          }
        }
      }

      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.Top,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = product.name,
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Text(
                text = product.sellerName,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Text(
                text = "•",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.outline,
              )
              Icon(
                imageVector = Icons.Rounded.Star,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(14.dp),
              )
              Text(
                text = "${product.rating} (${product.reviewCount})",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }

          Column(horizontalAlignment = Alignment.End) {
            if (isAccepted) {
              Text(
                text = "$${formatMoney(activeOffer.discountedPrice)}",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text = "$${formatMoney(product.originalPrice)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textDecoration = TextDecoration.LineThrough,
              )
            } else {
              Text(
                text = "$${formatMoney(product.originalPrice)}",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text = "${product.stockCount} left",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }

        // Action area dynamically unlocks SHOP NOW after seller approval!
        when (activeOffer?.status) {
          OfferStatus.ACCEPTED -> {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f))
                .padding(horizontal = 12.dp, vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
              )
              Text(
                text = "Seller accepted ${activeOffer.requestedDiscountPercent}% off — confirm & send location!",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
              )
            }
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Button(
                onClick = onShopNow,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                  containerColor = MaterialTheme.colorScheme.primary,
                  contentColor = MaterialTheme.colorScheme.onPrimary,
                ),
                modifier = Modifier
                  .weight(1f)
                  .height(48.dp)
                  .testTag("shop_now_button_${product.id}"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.LocationOn,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Confirm Shop · $${formatMoney(activeOffer.discountedPrice)}")
              }
              OutlinedButton(
                onClick = onCardClick,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                  .height(48.dp)
                  .testTag("details_button_${product.id}"),
              ) {
                Text("Details")
              }
            }
          }

          OfferStatus.CONFIRMED -> {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Button(
                onClick = onTrackDelivery,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                  containerColor = MaterialTheme.colorScheme.tertiary,
                  contentColor = MaterialTheme.colorScheme.onTertiary,
                ),
                modifier = Modifier
                  .weight(1f)
                  .height(48.dp)
                  .testTag("track_delivery_btn_${product.id}"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.LocalShipping,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Track Delivery")
              }
              OutlinedButton(
                onClick = onCardClick,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.height(48.dp),
              ) {
                Text("Details")
              }
            }
          }

          OfferStatus.COUNTERED -> {
            val counterPct = activeOffer.counterDiscountPercent ?: activeOffer.requestedDiscountPercent
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Button(
                onClick = onAcceptCounter,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                  containerColor = MaterialTheme.colorScheme.tertiary,
                  contentColor = MaterialTheme.colorScheme.onTertiary,
                ),
                modifier = Modifier
                  .weight(1f)
                  .height(48.dp)
                  .testTag("accept_counter_btn_${product.id}"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.SwapHoriz,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Accept $counterPct% & Shop")
              }
              OutlinedButton(
                onClick = onSelectDiscount,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.height(48.dp),
              ) {
                Text("View")
              }
            }
          }

          OfferStatus.CLAIMED, OfferStatus.PENDING -> {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Button(
                onClick = onReviewInSeller,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                  containerColor = MaterialTheme.colorScheme.secondary,
                  contentColor = MaterialTheme.colorScheme.onSecondary,
                ),
                modifier = Modifier
                  .weight(1f)
                  .height(48.dp)
                  .testTag("review_seller_btn_${product.id}"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Storefront,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Accept in Seller")
              }
              OutlinedButton(
                onClick = onSelectDiscount,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                  .height(48.dp)
                  .testTag("edit_offer_btn_${product.id}"),
              ) {
                Text("Edit ${activeOffer.requestedDiscountPercent}%")
              }
            }
          }

          else -> {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Button(
                onClick = onSelectDiscount,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                  .weight(1f)
                  .height(48.dp)
                  .testTag("select_discount_btn_${product.id}"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.LocalOffer,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Claim Discount")
              }
              TextButton(
                onClick = onBuyFullPrice,
                modifier = Modifier
                  .height(48.dp)
                  .testTag("buy_regular_btn_${product.id}"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.AddShoppingCart,
                  contentDescription = null,
                  modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Add")
              }
            }
          }
        }
      }
    }
  }
}
