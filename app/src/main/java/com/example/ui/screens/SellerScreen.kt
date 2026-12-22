package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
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
import com.example.data.DeliveryStatus
import com.example.data.DiscountOfferEntity
import com.example.data.OfferStatus
import com.example.data.OfferStatusAwaitingSeller
import com.example.data.OrderEntity
import com.example.data.deliveryMethodFromCode
import com.example.ui.DealBazarUiState
import com.example.ui.components.DeliveryProgressStepper
import com.example.ui.components.DeliveryStatusPill
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.ProductThumbnail
import com.example.ui.components.StatusPill
import com.example.ui.components.UnlockedDealStrip
import com.example.ui.formatMoney
import com.example.util.LocationHelper

@Composable
fun SellerScreen(
  uiState: DealBazarUiState,
  onAcceptOffer: (DiscountOfferEntity) -> Unit,
  onOpenCounterDialog: (DiscountOfferEntity) -> Unit,
  onDeclineOffer: (DiscountOfferEntity) -> Unit,
  onOpenUnlockedShop: (DiscountOfferEntity) -> Unit,
  onOpenReadyDeals: () -> Unit,
  onAdvanceDelivery: (OrderEntity) -> Unit,
  onGoToBrowse: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val pendingOffers = uiState.offers.filter { OfferStatusAwaitingSeller(it.status) }
  val handledOffers = uiState.offers.filter { !OfferStatusAwaitingSeller(it.status) }
  val orders = uiState.orders

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 680.dp),
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = "Seller Hub & Delivery",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground,
          )
          Text(
            text = "Accept claimed discounts, view buyer delivery locations, and dispatch orders.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          SellerMetricTile(
            label = "Claimed",
            value = "${uiState.pendingSellerCount}",
            highlight = uiState.pendingSellerCount > 0,
            modifier = Modifier.weight(1f),
          )
          SellerMetricTile(
            label = "To Deliver",
            value = "${uiState.activeDeliveryCount}",
            highlight = uiState.activeDeliveryCount > 0,
            modifier = Modifier.weight(1f),
          )
          SellerMetricTile(
            label = "Deal Value",
            value = "$${formatMoney(uiState.totalOrderRevenue)}",
            highlight = false,
            modifier = Modifier.weight(1.25f),
          )
        }
      }

      if (uiState.acceptedReadyCount > 0) {
        item(key = "seller_unlocked_banner") {
          UnlockedDealStrip(
            count = uiState.acceptedReadyCount,
            onClick = onOpenReadyDeals,
            modifier = Modifier.testTag("seller_unlocked_shop_banner"),
          )
        }
      }

      if (orders.isNotEmpty()) {
        item(key = "delivery_header") {
          Text(
            text = "Confirmed Orders & Delivery (${orders.size})",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
          )
        }
        items(orders, key = { "seller_order_${it.id}" }) { order ->
          SellerDeliveryCard(
            order = order,
            onAdvanceDelivery = { onAdvanceDelivery(order) },
          )
        }
      }

      if (pendingOffers.isNotEmpty()) {
        item(key = "waiting_header") {
          Text(
            text = "Claimed Discounts (${pendingOffers.size})",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
          )
        }
        items(pendingOffers, key = { "pending_${it.id}" }) { offer ->
          SellerRequestCard(
            offer = offer,
            onAccept = { onAcceptOffer(offer) },
            onCounter = { onOpenCounterDialog(offer) },
            onDecline = { onDeclineOffer(offer) },
          )
        }
      }

      if (handledOffers.isNotEmpty()) {
        item(key = "handled_header") {
          Text(
            text = "Approved & Recent Decisions",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
          )
        }
        items(handledOffers, key = { "handled_${it.id}" }) { offer ->
          SellerHandledCard(
            offer = offer,
            onOpenShop = { onOpenUnlockedShop(offer) },
          )
        }
      } else if (pendingOffers.isEmpty() && orders.isEmpty()) {
        item(key = "seller_empty_all") {
          EmptyStatePanel(
            icon = Icons.Rounded.Storefront,
            title = "All caught up!",
            subtitle = "Claim a discount on any product in Shop to see it appear here for approval and delivery.",
            action = {
              Button(
                onClick = onGoToBrowse,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.height(48.dp),
              ) {
                Text("Go to Shop")
              }
            },
          )
        }
      }
    }
  }
}

@Composable
private fun SellerDeliveryCard(
  order: OrderEntity,
  onAdvanceDelivery: () -> Unit,
) {
  val context = LocalContext.current
  val method = deliveryMethodFromCode(order.deliveryMethod)
  val isDelivered = order.deliveryStatus == DeliveryStatus.DELIVERED

  ElevatedCard(
    shape = RoundedCornerShape(22.dp),
    colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.elevatedCardElevation(defaultElevation = if (isDelivered) 1.dp else 3.dp),
    modifier = Modifier
      .fillMaxWidth()
      .border(
        1.5.dp,
        if (isDelivered) MaterialTheme.colorScheme.outlineVariant else MaterialTheme.colorScheme.tertiary.copy(alpha = 0.6f),
        RoundedCornerShape(22.dp),
      )
      .testTag("seller_delivery_card_${order.id}"),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Order ${order.orderCode}",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = "${order.summary} · ${method.label}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        Text(
          text = "$${formatMoney(order.totalPaid)}",
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.primary,
        )
      }

      DeliveryStatusPill(deliveryStatus = order.deliveryStatus)
      DeliveryProgressStepper(deliveryStatus = order.deliveryStatus)

      // Buyer's sent delivery location
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f),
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
              tint = MaterialTheme.colorScheme.tertiary,
              modifier = Modifier.size(18.dp),
            )
            Text(
              text = order.deliveryAddress.ifBlank { "No address attached" },
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
          if (order.deliveryLandmark.isNotBlank()) {
            Text(
              text = "Landmark: ${order.deliveryLandmark}",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          if (order.deliveryLatitude != null && order.deliveryLongitude != null) {
            Text(
              text = "GPS: ${LocationHelper.formatCoords(order.deliveryLatitude, order.deliveryLongitude)}",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.primary,
            )
          }
          Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(top = 4.dp),
          ) {
            OutlinedButton(
              onClick = {
                LocationHelper.openLocationInMaps(
                  context = context,
                  latitude = order.deliveryLatitude,
                  longitude = order.deliveryLongitude,
                  address = order.deliveryAddress,
                  label = "Deliver ${order.orderCode}",
                )
              },
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier
                .height(48.dp)
                .testTag("seller_open_map_btn_${order.id}"),
            ) {
              Icon(imageVector = Icons.Rounded.Map, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Open Map")
            }
            if (order.buyerPhone.isNotBlank()) {
              OutlinedButton(
                onClick = { LocationHelper.dialBuyer(context, order.buyerPhone) },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                  .height(48.dp)
                  .testTag("seller_call_buyer_btn_${order.id}"),
              ) {
                Icon(imageVector = Icons.Rounded.Phone, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Call")
              }
            }
          }
        }
      }

      if (!isDelivered) {
        Button(
          onClick = onAdvanceDelivery,
          shape = RoundedCornerShape(14.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = if (order.deliveryStatus == DeliveryStatus.OUT_FOR_DELIVERY) {
              MaterialTheme.colorScheme.primary
            } else {
              MaterialTheme.colorScheme.secondary
            },
          ),
          modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .testTag("seller_delivery_action_btn_${order.id}"),
        ) {
          Icon(
            imageVector = if (order.deliveryStatus == DeliveryStatus.OUT_FOR_DELIVERY) {
              Icons.Rounded.CheckCircle
            } else {
              Icons.Rounded.LocalShipping
            },
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            if (order.deliveryStatus == DeliveryStatus.OUT_FOR_DELIVERY) {
              "Mark Delivered"
            } else {
              "Start Delivery"
            }
          )
        }
      }
    }
  }
}

@Composable
private fun SellerMetricTile(
  label: String,
  value: String,
  highlight: Boolean,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(18.dp),
    color = if (highlight) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface,
    tonalElevation = 1.dp,
  ) {
    Column(
      modifier = Modifier
        .border(
          1.dp,
          if (highlight) MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f) else MaterialTheme.colorScheme.outlineVariant,
          RoundedCornerShape(18.dp),
        )
        .padding(horizontal = 12.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = if (highlight) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Text(
        text = value,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        color = if (highlight) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun SellerRequestCard(
  offer: DiscountOfferEntity,
  onAccept: () -> Unit,
  onCounter: () -> Unit,
  onDecline: () -> Unit,
) {
  ElevatedCard(
    shape = RoundedCornerShape(22.dp),
    colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
    modifier = Modifier
      .fillMaxWidth()
      .border(1.5.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.55f), RoundedCornerShape(22.dp))
      .testTag("seller_pending_card_${offer.id}"),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        ProductThumbnail(
          imageKey = offer.imageKey,
          contentDescription = offer.productName,
          cornerRadius = 14.dp,
          modifier = Modifier.size(72.dp),
        )
        Column(
          modifier = Modifier.weight(1f),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          StatusPill(status = offer.status, discountPercent = offer.requestedDiscountPercent)
          Text(
            text = offer.productName,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "$${formatMoney(offer.discountedPrice)}",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.primary,
            )
            Text(
              text = "from $${formatMoney(offer.originalPrice)}",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              textDecoration = TextDecoration.LineThrough,
            )
          }
        }
      }

      if (offer.buyerNote.isNotEmpty()) {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f))
            .padding(horizontal = 12.dp, vertical = 9.dp),
        ) {
          Text(
            text = "Buyer note: \"${offer.buyerNote}\"",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Button(
          onClick = onAccept,
          shape = RoundedCornerShape(14.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
          ),
          modifier = Modifier
            .weight(1.25f)
            .height(48.dp)
            .testTag("seller_accept_btn_${offer.id}"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Check,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text("Confirm Deal")
        }
        OutlinedButton(
          onClick = onCounter,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier
            .weight(1f)
            .height(48.dp)
            .testTag("seller_counter_btn_${offer.id}"),
        ) {
          Icon(
            imageVector = Icons.Rounded.SwapHoriz,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text("Counter")
        }
        TextButton(
          onClick = onDecline,
          colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
          modifier = Modifier
            .height(48.dp)
            .testTag("seller_decline_btn_${offer.id}"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Close,
            contentDescription = "Decline offer",
            modifier = Modifier.size(18.dp),
          )
        }
      }
    }
  }
}

@Composable
private fun SellerHandledCard(
  offer: DiscountOfferEntity,
  onOpenShop: () -> Unit,
) {
  val isAccepted = offer.status == OfferStatus.ACCEPTED
  val displayPercent = if (offer.status == OfferStatus.COUNTERED) {
    offer.counterDiscountPercent ?: offer.requestedDiscountPercent
  } else {
    offer.requestedDiscountPercent
  }

  Surface(
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surface,
    modifier = Modifier
      .fillMaxWidth()
      .border(
        1.dp,
        if (isAccepted) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outlineVariant,
        RoundedCornerShape(18.dp),
      )
      .testTag("seller_handled_card_${offer.id}"),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        ProductThumbnail(
          imageKey = offer.imageKey,
          contentDescription = offer.productName,
          cornerRadius = 12.dp,
          modifier = Modifier.size(56.dp),
        )
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = offer.productName,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Spacer(modifier = Modifier.height(4.dp))
          StatusPill(status = offer.status, discountPercent = displayPercent)
        }
        Text(
          text = "$${formatMoney(offer.discountedPrice)}",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          color = if (isAccepted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
        )
      }

      if (isAccepted) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.weight(1f),
          ) {
            Icon(
              imageVector = Icons.Rounded.CheckCircle,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(16.dp),
            )
            Text(
              text = "Shop Now is active for buyer",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.primary,
            )
          }
          Button(
            onClick = onOpenShop,
            shape = RoundedCornerShape(12.dp),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
            modifier = Modifier
              .height(48.dp)
              .testTag("seller_open_shop_btn_${offer.id}"),
          ) {
            Icon(
              imageVector = Icons.Rounded.ShoppingBag,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("View Shop")
          }
        }
      }
    }
  }
}
