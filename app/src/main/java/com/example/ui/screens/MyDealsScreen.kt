package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddShoppingCart
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.DiscountOfferEntity
import com.example.data.OfferStatus
import com.example.data.OfferStatusAwaitingSeller
import com.example.data.deliveryMethodFromCode
import com.example.ui.DealBazarUiState
import com.example.ui.DealFilter
import com.example.ui.components.DealProgressStepper
import com.example.ui.components.DeliveryProgressStepper
import com.example.ui.components.DeliveryStatusPill
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.ProductThumbnail
import com.example.ui.components.StatusPill
import com.example.ui.formatMoney
import com.example.util.LocationHelper

@Composable
fun MyDealsScreen(
  uiState: DealBazarUiState,
  onFilterChange: (DealFilter) -> Unit,
  onConfirmShopOffer: (DiscountOfferEntity) -> Unit,
  onAddAcceptedOfferToCart: (DiscountOfferEntity) -> Unit,
  onAcceptCounterOffer: (DiscountOfferEntity) -> Unit,
  onOpenProduct: (Int) -> Unit,
  onGoToBrowse: () -> Unit,
  onGoToSeller: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val filteredOffers = when (uiState.dealFilter) {
    DealFilter.ALL -> uiState.offers
    DealFilter.READY -> uiState.offers.filter { it.status == OfferStatus.ACCEPTED }
    DealFilter.PENDING -> uiState.offers.filter {
      OfferStatusAwaitingSeller(it.status) || it.status == OfferStatus.COUNTERED
    }
    DealFilter.DELIVERIES -> uiState.offers.filter {
      it.status == OfferStatus.CONFIRMED ||
        it.status == OfferStatus.PURCHASED ||
        it.status == OfferStatus.DECLINED
    }
  }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 680.dp),
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = "My Discount Deals",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground,
          )
          Text(
            text = "Claim a discount, get seller approval, then confirm shop and send your delivery location.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      item {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          DealFilter.entries.forEach { filter ->
            val count = when (filter) {
              DealFilter.ALL -> uiState.offers.size
              DealFilter.READY -> uiState.offers.count { it.status == OfferStatus.ACCEPTED }
              DealFilter.PENDING -> uiState.offers.count {
                OfferStatusAwaitingSeller(it.status) || it.status == OfferStatus.COUNTERED
              }
              DealFilter.DELIVERIES -> uiState.offers.count {
                it.status == OfferStatus.CONFIRMED ||
                  it.status == OfferStatus.PURCHASED ||
                  it.status == OfferStatus.DECLINED
              }
            }
            val selected = uiState.dealFilter == filter
            FilterChip(
              selected = selected,
              onClick = { onFilterChange(filter) },
              label = { Text("${filter.label} ($count)") },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.primary,
                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                containerColor = MaterialTheme.colorScheme.surface,
              ),
              modifier = Modifier.testTag("deal_filter_${filter.name.lowercase()}"),
            )
          }
        }
      }

      if (filteredOffers.isEmpty()) {
        item {
          EmptyStatePanel(
            icon = Icons.Rounded.LocalOffer,
            title = if (uiState.dealFilter == DealFilter.READY) "No accepted deals yet" else "No deals here",
            subtitle = if (uiState.dealFilter == DealFilter.READY) {
              "Accept a claimed discount in the Seller tab to unlock Confirm Shop & Delivery."
            } else {
              "Claim a product discount from the Shop tab to start negotiating."
            },
            action = {
              Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                  onClick = onGoToBrowse,
                  shape = RoundedCornerShape(14.dp),
                  modifier = Modifier.height(48.dp),
                ) {
                  Text("Browse Products")
                }
                if (uiState.pendingSellerCount > 0) {
                  OutlinedButton(
                    onClick = onGoToSeller,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.height(48.dp),
                  ) {
                    Text("Seller Inbox")
                  }
                }
              }
            },
          )
        }
      } else {
        items(filteredOffers, key = { it.id }) { offer ->
          BuyerDealCard(
            offer = offer,
            onConfirmShop = { onConfirmShopOffer(offer) },
            onAddToCart = { onAddAcceptedOfferToCart(offer) },
            onAcceptCounter = { onAcceptCounterOffer(offer) },
            onReviewInSeller = onGoToSeller,
            onRequestAgain = { onOpenProduct(offer.productId) },
          )
        }
      }
    }
  }
}

@Composable
private fun BuyerDealCard(
  offer: DiscountOfferEntity,
  onConfirmShop: () -> Unit,
  onAddToCart: () -> Unit,
  onAcceptCounter: () -> Unit,
  onReviewInSeller: () -> Unit,
  onRequestAgain: () -> Unit,
) {
  val context = LocalContext.current
  val isAccepted = offer.status == OfferStatus.ACCEPTED
  val isConfirmedOrDone = offer.status == OfferStatus.CONFIRMED || offer.status == OfferStatus.PURCHASED
  val displayPercent = if (offer.status == OfferStatus.COUNTERED) {
    offer.counterDiscountPercent ?: offer.requestedDiscountPercent
  } else {
    offer.requestedDiscountPercent
  }
  val savings = (offer.originalPrice - offer.discountedPrice).coerceAtLeast(0.0)

  ElevatedCard(
    shape = RoundedCornerShape(22.dp),
    colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.elevatedCardElevation(defaultElevation = if (isAccepted) 3.dp else 1.dp),
    modifier = Modifier
      .fillMaxWidth()
      .border(
        width = if (isAccepted) 1.5.dp else 1.dp,
        color = if (isAccepted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
        shape = RoundedCornerShape(22.dp),
      )
      .testTag("buyer_deal_card_${offer.id}"),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      if (isAccepted) {
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = MaterialTheme.colorScheme.primaryContainer,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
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
              text = "Accepted! Confirm shop & send location · Save $${formatMoney(savings)}",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        ProductThumbnail(
          imageKey = offer.imageKey,
          contentDescription = offer.productName,
          cornerRadius = 14.dp,
          modifier = Modifier.size(76.dp),
        )
        Column(
          modifier = Modifier.weight(1f),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          if (isConfirmedOrDone && offer.deliveryStatus.isNotEmpty()) {
            DeliveryStatusPill(deliveryStatus = offer.deliveryStatus)
          } else {
            StatusPill(status = offer.status, discountPercent = displayPercent)
          }
          Text(
            text = offer.productName,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = "Seller: ${offer.sellerName}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Column(horizontalAlignment = Alignment.End) {
          Text(
            text = "$${formatMoney(offer.discountedPrice)}",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = if (isAccepted || isConfirmedOrDone) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = "$${formatMoney(offer.originalPrice)}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textDecoration = TextDecoration.LineThrough,
          )
        }
      }

      if (isConfirmedOrDone && offer.deliveryStatus.isNotEmpty()) {
        DeliveryProgressStepper(deliveryStatus = offer.deliveryStatus)
      } else if (offer.status != OfferStatus.DECLINED) {
        DealProgressStepper(offerStatus = offer.status)
      }

      if (offer.deliveryAddress.isNotBlank()) {
        val methodLabel = deliveryMethodFromCode(offer.deliveryMethod).label
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.LocationOn,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp),
              )
              Text(
                text = "$methodLabel · ${offer.deliveryAddress}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
            if (offer.deliveryLandmark.isNotBlank() || offer.buyerPhone.isNotBlank()) {
              Text(
                text = listOfNotNull(
                  offer.deliveryLandmark.takeIf { it.isNotBlank() },
                  offer.buyerPhone.takeIf { it.isNotBlank() }?.let { "Tel: $it" },
                ).joinToString(" · "),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              TextButton(
                onClick = {
                  LocationHelper.openLocationInMaps(
                    context = context,
                    latitude = offer.deliveryLatitude,
                    longitude = offer.deliveryLongitude,
                    address = offer.deliveryAddress,
                    label = offer.productName,
                  )
                },
                modifier = Modifier.testTag("deal_open_map_${offer.id}"),
              ) {
                Icon(imageVector = Icons.Rounded.Map, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("View Map")
              }
              TextButton(
                onClick = {
                  LocationHelper.shareLocationSummary(
                    context = context,
                    orderCode = offer.productName,
                    address = offer.deliveryAddress,
                    landmark = offer.deliveryLandmark,
                    phone = offer.buyerPhone,
                    latitude = offer.deliveryLatitude,
                    longitude = offer.deliveryLongitude,
                  )
                },
              ) {
                Icon(imageVector = Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Share")
              }
            }
          }
        }
      }

      if (offer.sellerNote.isNotEmpty() && !isConfirmedOrDone) {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
            .padding(horizontal = 12.dp, vertical = 9.dp),
        ) {
          Text(
            text = "Seller note: \"${offer.sellerNote}\"",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      when (offer.status) {
        OfferStatus.ACCEPTED -> {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Button(
              onClick = onConfirmShop,
              shape = RoundedCornerShape(14.dp),
              colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
              ),
              modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .testTag("deal_shop_now_btn_${offer.id}"),
            ) {
              Icon(
                imageVector = Icons.Rounded.LocationOn,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text("Confirm & Send Location")
            }
            OutlinedButton(
              onClick = onAddToCart,
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier
                .height(48.dp)
                .testTag("deal_add_cart_btn_${offer.id}"),
            ) {
              Icon(
                imageVector = Icons.Rounded.AddShoppingCart,
                contentDescription = "Add to cart",
                modifier = Modifier.size(18.dp),
              )
            }
          }
        }

        OfferStatus.COUNTERED -> {
          Button(
            onClick = onAcceptCounter,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
              containerColor = MaterialTheme.colorScheme.tertiary,
              contentColor = MaterialTheme.colorScheme.onTertiary,
            ),
            modifier = Modifier
              .fillMaxWidth()
              .height(48.dp)
              .testTag("deal_accept_counter_btn_${offer.id}"),
          ) {
            Icon(
              imageVector = Icons.Rounded.SwapHoriz,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Accept $displayPercent% & Confirm Shop")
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
                .testTag("deal_go_seller_btn_${offer.id}"),
            ) {
              Icon(
                imageVector = Icons.Rounded.Storefront,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text("Accept as Seller")
            }
            OutlinedButton(
              onClick = onRequestAgain,
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.height(48.dp),
            ) {
              Text("Edit")
            }
          }
        }

        OfferStatus.CONFIRMED -> {
          OutlinedButton(
            onClick = onReviewInSeller,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
              .fillMaxWidth()
              .height(48.dp)
              .testTag("deal_track_seller_btn_${offer.id}"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Storefront,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Manage Delivery in Seller")
          }
        }

        OfferStatus.DECLINED, OfferStatus.PURCHASED -> {
          OutlinedButton(
            onClick = onRequestAgain,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
              .fillMaxWidth()
              .height(48.dp)
              .testTag("deal_request_again_btn_${offer.id}"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Refresh,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(if (offer.status == OfferStatus.PURCHASED) "Order Again" else "Claim New Discount")
          }
        }
      }
    }
  }
}
