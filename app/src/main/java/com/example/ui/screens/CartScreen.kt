package com.example.ui.screens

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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CartItemEntity
import com.example.data.OrderEntity
import com.example.data.deliveryMethodFromCode
import com.example.ui.DealBazarUiState
import com.example.ui.components.DeliveryProgressStepper
import com.example.ui.components.DeliveryStatusPill
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.ProductThumbnail
import com.example.ui.formatMoney
import com.example.util.LocationHelper

@Composable
fun CartScreen(
  uiState: DealBazarUiState,
  onUpdateQty: (Int, Int) -> Unit,
  onRemoveItem: (Int) -> Unit,
  onCheckout: () -> Unit,
  onGoToBrowse: () -> Unit,
  onGoToDeals: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 680.dp),
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = "Shopping Cart",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground,
          )
          Text(
            text = if (uiState.cartItemCount == 0) {
              "Accepted discount deals you tap Shop Now on appear here."
            } else {
              "${uiState.cartItemCount} item${if (uiState.cartItemCount > 1) "s" else ""} ready for checkout"
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      if (uiState.cartItems.isEmpty()) {
        item {
          EmptyStatePanel(
            icon = Icons.Rounded.ShoppingBag,
            title = "Your cart is empty",
            subtitle = if (uiState.acceptedReadyCount > 0) {
              "You have ${uiState.acceptedReadyCount} accepted deal${if (uiState.acceptedReadyCount > 1) "s" else ""} ready to shop!"
            } else {
              "Browse items, select a discount, and unlock shopping once the seller accepts."
            },
            action = {
              Button(
                onClick = if (uiState.acceptedReadyCount > 0) onGoToDeals else onGoToBrowse,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                  .height(48.dp)
                  .testTag("empty_cart_cta"),
              ) {
                Text(if (uiState.acceptedReadyCount > 0) "Open Accepted Deals" else "Start Shopping")
              }
            },
          )
        }
      } else {
        items(uiState.cartItems, key = { it.id }) { item ->
          CartItemCard(
            item = item,
            onDecrease = { onUpdateQty(item.id, -1) },
            onIncrease = { onUpdateQty(item.id, 1) },
            onRemove = { onRemoveItem(item.id) },
          )
        }

        item {
          CheckoutSummaryCard(
            originalTotal = uiState.cartOriginalTotal,
            totalSavings = uiState.cartSavings,
            finalTotal = uiState.cartSubtotal,
            onCheckout = onCheckout,
          )
        }
      }

      if (uiState.orders.isNotEmpty()) {
        item {
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = "Recent Orders",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
          )
        }
        items(uiState.orders, key = { "order_${it.id}" }) { order ->
          OrderHistoryCard(order = order)
        }
      }
    }
  }
}

@Composable
private fun CartItemCard(
  item: CartItemEntity,
  onDecrease: () -> Unit,
  onIncrease: () -> Unit,
  onRemove: () -> Unit,
) {
  ElevatedCard(
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.elevatedCardElevation(defaultElevation = 1.dp),
    modifier = Modifier
      .fillMaxWidth()
      .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp))
      .testTag("cart_item_${item.id}"),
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
          imageKey = item.imageKey,
          contentDescription = item.productName,
          cornerRadius = 14.dp,
          modifier = Modifier.size(72.dp),
        )
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
          Text(
            text = item.productName,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = item.sellerName,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          if (item.discountPercent > 0) {
            Surface(
              shape = RoundedCornerShape(50),
              color = MaterialTheme.colorScheme.primaryContainer,
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.LocalOffer,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(12.dp),
                )
                Text(
                  text = "Seller Accepted · ${item.discountPercent}% OFF",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
              }
            }
          }
        }
        IconButton(
          onClick = onRemove,
          modifier = Modifier.testTag("remove_cart_btn_${item.id}"),
        ) {
          Icon(
            imageVector = Icons.Rounded.DeleteOutline,
            contentDescription = "Remove item",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              IconButton(
                onClick = onDecrease,
                modifier = Modifier.testTag("qty_minus_${item.id}"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Remove,
                  contentDescription = "Decrease quantity",
                  modifier = Modifier.size(18.dp),
                )
              }
              Text(
                text = "${item.quantity}",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 6.dp),
              )
              IconButton(
                onClick = onIncrease,
                modifier = Modifier.testTag("qty_plus_${item.id}"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Add,
                  contentDescription = "Increase quantity",
                  modifier = Modifier.size(18.dp),
                )
              }
            }
          }
        }

        Column(horizontalAlignment = Alignment.End) {
          Text(
            text = "$${formatMoney(item.unitPrice * item.quantity)}",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
          )
          if (item.discountPercent > 0) {
            Text(
              text = "$${formatMoney(item.originalPrice * item.quantity)}",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              textDecoration = TextDecoration.LineThrough,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun CheckoutSummaryCard(
  originalTotal: Double,
  totalSavings: Double,
  finalTotal: Double,
  onCheckout: () -> Unit,
) {
  ElevatedCard(
    shape = RoundedCornerShape(22.dp),
    colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
    modifier = Modifier
      .fillMaxWidth()
      .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(22.dp)),
  ) {
    Column(
      modifier = Modifier.padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Text(
        text = "Order Summary",
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onSurface,
      )
      SummaryRow("Original Total", "$${formatMoney(originalTotal)}", subtle = true)
      if (totalSavings > 0.0) {
        SummaryRow(
          label = "Approved Deal Savings",
          value = "-$${formatMoney(totalSavings)}",
          highlight = true,
        )
      }
      SummaryRow("Delivery", "Free", subtle = true)
      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "Total to Pay",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = "$${formatMoney(finalTotal)}",
          style = MaterialTheme.typography.headlineSmall,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.primary,
        )
      }
      Spacer(modifier = Modifier.height(4.dp))
      Button(
        onClick = onCheckout,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
          .fillMaxWidth()
          .height(52.dp)
          .testTag("place_order_button"),
      ) {
        Icon(
          imageVector = Icons.Rounded.LocationOn,
          contentDescription = null,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text("Confirm & Send Location · $${formatMoney(finalTotal)}")
      }
    }
  }
}

@Composable
private fun SummaryRow(
  label: String,
  value: String,
  subtle: Boolean = false,
  highlight: Boolean = false,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodyMedium,
      color = if (highlight) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Text(
      text = value,
      style = MaterialTheme.typography.bodyMedium,
      fontWeight = if (highlight) FontWeight.Bold else FontWeight.Medium,
      color = when {
        highlight -> MaterialTheme.colorScheme.primary
        subtle -> MaterialTheme.colorScheme.onSurface
        else -> MaterialTheme.colorScheme.onSurface
      },
    )
  }
}

@Composable
private fun OrderHistoryCard(order: OrderEntity) {
  val context = LocalContext.current
  val method = deliveryMethodFromCode(order.deliveryMethod)
  Surface(
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surface,
    modifier = Modifier
      .fillMaxWidth()
      .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp)),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = MaterialTheme.colorScheme.primaryContainer,
          modifier = Modifier.size(44.dp),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.Rounded.CheckCircle,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(22.dp),
            )
          }
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = "Order ${order.orderCode}",
            style = MaterialTheme.typography.titleSmall,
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
        Column(horizontalAlignment = Alignment.End) {
          Text(
            text = "$${formatMoney(order.totalPaid)}",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
          )
          if (order.totalSaved > 0.0) {
            Text(
              text = "Saved $${formatMoney(order.totalSaved)}",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.primary,
            )
          }
        }
      }
      DeliveryStatusPill(deliveryStatus = order.deliveryStatus)
      DeliveryProgressStepper(deliveryStatus = order.deliveryStatus)
      if (order.deliveryAddress.isNotBlank()) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = order.deliveryAddress,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
          )
          TextButton(
            onClick = {
              LocationHelper.openLocationInMaps(
                context = context,
                latitude = order.deliveryLatitude,
                longitude = order.deliveryLongitude,
                address = order.deliveryAddress,
                label = order.orderCode,
              )
            },
          ) {
            Icon(imageVector = Icons.Rounded.Map, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Map")
          }
        }
      }
    }
  }
}
