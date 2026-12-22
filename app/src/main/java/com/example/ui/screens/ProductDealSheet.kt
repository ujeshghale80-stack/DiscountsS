package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddShoppingCart
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.data.DiscountOfferEntity
import com.example.data.OfferStatus
import com.example.data.OfferStatusAwaitingSeller
import com.example.data.OrderEntity
import com.example.data.ProductEntity
import com.example.data.calculateDiscountedPrice
import com.example.data.deliveryMethodFromCode
import com.example.ui.components.DealProgressStepper
import com.example.ui.components.DeliveryProgressStepper
import com.example.ui.components.DeliveryStatusPill
import com.example.ui.components.ProductThumbnail
import com.example.ui.components.StatusPill
import com.example.ui.formatMoney
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDealSheet(
  product: ProductEntity,
  activeOffer: DiscountOfferEntity?,
  onDismiss: () -> Unit,
  onSubmitDiscount: (ProductEntity, Int, String) -> Unit,
  onConfirmShopOffer: (DiscountOfferEntity) -> Unit,
  onAddOfferToCart: (DiscountOfferEntity) -> Unit,
  onAcceptCounterOffer: (DiscountOfferEntity) -> Unit,
  onGoToSeller: () -> Unit,
  onBuyFullPrice: (ProductEntity) -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var selectedPercent by remember(product.id, activeOffer?.id) {
    mutableIntStateOf(
      activeOffer?.requestedDiscountPercent ?: 15.coerceAtMost(product.maxDiscountPercent)
    )
  }
  var note by remember(product.id, activeOffer?.id) {
    mutableStateOf(activeOffer?.buyerNote.orEmpty())
  }
  val previewPrice = calculateDiscountedPrice(product.originalPrice, selectedPercent)
  val savings = (product.originalPrice - previewPrice).coerceAtLeast(0.0)
  val presetPercentages = listOf(5, 10, 15, 20, 25, 30)

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(start = 20.dp, end = 20.dp, bottom = 32.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        ProductThumbnail(
          imageKey = product.imageKey,
          contentDescription = product.name,
          cornerRadius = 16.dp,
          modifier = Modifier.size(88.dp),
        )
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = product.category.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
          )
          Text(
            text = product.name,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = "${product.sellerName} · $${formatMoney(product.originalPrice)}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      Text(
        text = product.description,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      DealProgressStepper(offerStatus = activeOffer?.status)

      when (activeOffer?.status) {
        OfferStatus.ACCEPTED -> {
          val dealSave = (activeOffer.originalPrice - activeOffer.discountedPrice).coerceAtLeast(0.0)
          Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier
              .fillMaxWidth()
              .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f), RoundedCornerShape(18.dp)),
          ) {
            Column(
              modifier = Modifier.padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.CheckCircle,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                )
                Text(
                  text = "Accepted! Shop Option Unlocked",
                  style = MaterialTheme.typography.titleMedium,
                  color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
              }
              Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Text(
                  text = "$${formatMoney(activeOffer.discountedPrice)}",
                  style = MaterialTheme.typography.headlineLarge,
                  color = MaterialTheme.colorScheme.primary,
                  fontWeight = FontWeight.Bold,
                )
                Text(
                  text = "$${formatMoney(activeOffer.originalPrice)}",
                  style = MaterialTheme.typography.titleMedium,
                  color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f),
                  textDecoration = TextDecoration.LineThrough,
                )
              }
              Text(
                text = "You save $${formatMoney(dealSave)} (${activeOffer.requestedDiscountPercent}% off agreed with ${activeOffer.sellerName}).",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
              )
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Button(
              onClick = { onConfirmShopOffer(activeOffer) },
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier
                .weight(1f)
                .height(52.dp)
                .testTag("sheet_shop_now_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.LocationOn,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text("Shop Now · Delivery")
            }
            OutlinedButton(
              onClick = { onAddOfferToCart(activeOffer) },
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier
                .height(52.dp)
                .testTag("sheet_add_to_cart_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.AddShoppingCart,
                contentDescription = "Add to cart",
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text("Cart")
            }
          }
        }

        OfferStatus.CONFIRMED -> {
          Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.6f),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              DeliveryStatusPill(deliveryStatus = activeOffer.deliveryStatus)
              Text(
                text = "Order confirmed for ${activeOffer.deliveryAddress}",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
              )
              DeliveryProgressStepper(deliveryStatus = activeOffer.deliveryStatus)
            }
          }
          OutlinedButton(
            onClick = {
              onDismiss()
              onGoToSeller()
            },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
              .fillMaxWidth()
              .height(52.dp),
          ) {
            Icon(imageVector = Icons.Rounded.Storefront, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Manage Delivery in Seller")
          }
        }

        OfferStatus.COUNTERED -> {
          val pct = activeOffer.counterDiscountPercent ?: activeOffer.requestedDiscountPercent
          Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.tertiaryContainer,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              StatusPill(status = OfferStatus.COUNTERED, discountPercent = pct)
              Text(
                text = "Seller offered $pct% off ($${formatMoney(activeOffer.discountedPrice)})",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onTertiaryContainer,
              )
              if (activeOffer.sellerNote.isNotEmpty()) {
                Text(
                  text = "\"${activeOffer.sellerNote}\"",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onTertiaryContainer,
                )
              }
            }
          }
          Button(
            onClick = { onAcceptCounterOffer(activeOffer) },
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary),
            modifier = Modifier
              .fillMaxWidth()
              .height(52.dp)
              .testTag("sheet_accept_counter_button"),
          ) {
            Icon(imageVector = Icons.Rounded.SwapHoriz, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Accept $pct% Off & Unlock Shop Now")
          }
        }

        else -> {
          if (activeOffer != null && OfferStatusAwaitingSeller(activeOffer.status)) {
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = MaterialTheme.colorScheme.secondaryContainer,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Text(
                  text = "${activeOffer.requestedDiscountPercent}% discount claimed — awaiting seller OK",
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.onSecondaryContainer,
                  modifier = Modifier.weight(1f),
                )
                TextButton(
                  onClick = {
                    onDismiss()
                    onGoToSeller()
                  },
                  modifier = Modifier.testTag("sheet_go_seller_btn"),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Storefront,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                  )
                  Spacer(modifier = Modifier.width(4.dp))
                  Text("Approve")
                }
              }
            }
          }

          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "Select Discount",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = "$selectedPercent% OFF",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
              )
            }

            Row(
              modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              presetPercentages.forEach { pct ->
                val isSelected = selectedPercent == pct
                FilterChip(
                  selected = isSelected,
                  onClick = { selectedPercent = pct },
                  label = { Text("$pct%") },
                  colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                  ),
                  modifier = Modifier.testTag("discount_chip_$pct"),
                )
              }
            }

            Slider(
              value = selectedPercent.toFloat(),
              onValueChange = { selectedPercent = it.roundToInt() },
              valueRange = 5f..40f,
              steps = 34,
              modifier = Modifier.testTag("discount_slider"),
            )

            Box(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f))
                .padding(14.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column {
                  Text(
                    text = "Your Deal Price",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                  Text(
                    text = "$${formatMoney(previewPrice)}",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                  )
                }
                Column(horizontalAlignment = Alignment.End) {
                  Text(
                    text = "You Save",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                  Text(
                    text = "$${formatMoney(savings)}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary,
                  )
                }
              }
            }
          }

          OutlinedTextField(
            value = note,
            onValueChange = { note = it },
            label = { Text("Note to seller (optional)") },
            placeholder = { Text("Ready to purchase immediately once approved!") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("discount_note_input"),
          )

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Button(
              onClick = { onSubmitDiscount(product, selectedPercent, note) },
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier
                .weight(1f)
                .height(52.dp)
                .testTag("submit_discount_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.LocalOffer,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                if (activeOffer != null && OfferStatusAwaitingSeller(activeOffer.status)) {
                  "Update Confirmed ($selectedPercent%)"
                } else {
                  "Confirm $selectedPercent% Discount"
                }
              )
            }
            OutlinedButton(
              onClick = { onBuyFullPrice(product) },
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier
                .height(52.dp)
                .testTag("sheet_buy_regular_button"),
            ) {
              Text("Buy")
            }
          }
        }
      }
    }
  }
}

@Composable
fun SellerCounterDialog(
  offer: DiscountOfferEntity,
  onDismiss: () -> Unit,
  onSubmitCounter: (Int, String) -> Unit,
) {
  var counterPercent by remember(offer.id) {
    mutableIntStateOf((offer.requestedDiscountPercent - 5).coerceAtLeast(5))
  }
  var sellerNote by remember(offer.id) { mutableStateOf("") }
  val counterPrice = calculateDiscountedPrice(offer.originalPrice, counterPercent)

  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Text("Send Counter Offer", style = MaterialTheme.typography.headlineSmall)
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
          text = "Buyer asked for ${offer.requestedDiscountPercent}% off ${offer.productName}. Propose your best discount:",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "$counterPercent% OFF",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = "$${formatMoney(counterPrice)}",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Bold,
          )
        }
        Slider(
          value = counterPercent.toFloat(),
          onValueChange = { counterPercent = it.roundToInt() },
          valueRange = 5f..35f,
          steps = 29,
          modifier = Modifier.testTag("counter_slider"),
        )
        OutlinedTextField(
          value = sellerNote,
          onValueChange = { sellerNote = it },
          label = { Text("Seller note (optional)") },
          placeholder = { Text("Best price I can confirm today!") },
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth(),
        )
      }
    },
    confirmButton = {
      Button(
        onClick = { onSubmitCounter(counterPercent, sellerNote) },
        modifier = Modifier.testTag("confirm_counter_button"),
      ) {
        Text("Send $counterPercent%")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text("Cancel")
      }
    },
  )
}

@Composable
fun OrderSuccessDialog(
  order: OrderEntity,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    icon = {
      Box(
        modifier = Modifier
          .size(56.dp)
          .clip(CircleShape)
          .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Rounded.CheckCircle,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(30.dp),
        )
      }
    },
    title = {
      Text("Delivery Confirmed!", style = MaterialTheme.typography.headlineSmall)
    },
    text = {
      Column(
        verticalArrangement = Arrangement.spacedBy(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text(
          text = "Reference: ${order.orderCode}",
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.primary,
        )
        Text(
          text = order.summary,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = "Paid $${formatMoney(order.totalPaid)}",
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Bold,
        )
        if (order.deliveryAddress.isNotBlank()) {
          Text(
            text = "${deliveryMethodFromCode(order.deliveryMethod).label} to ${order.deliveryAddress}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        if (order.buyerPhone.isNotBlank()) {
          Text(
            text = "Contact: ${order.buyerPhone}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        if (order.totalSaved > 0.0) {
          Text(
            text = "You saved $${formatMoney(order.totalSaved)} · Location sent to seller!",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
          )
        }
      }
    },
    confirmButton = {
      Button(
        onClick = onDismiss,
        modifier = Modifier.testTag("order_done_button"),
      ) {
        Text("Done")
      }
    },
  )
}
