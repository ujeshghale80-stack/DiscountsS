package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.calculateDiscountedPrice
import com.example.ui.components.ProductThumbnail
import com.example.ui.formatMoney
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddProductSheet(
  onDismiss: () -> Unit,
  onAddProduct: (
    name: String,
    category: String,
    sellerName: String,
    description: String,
    originalPrice: Double,
    maxDiscountPercent: Int,
    imageKey: String,
    stockCount: Int,
  ) -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var name by remember { mutableStateOf("") }
  var sellerName by remember { mutableStateOf("My Store") }
  var priceText by remember { mutableStateOf("") }
  var stockText by remember { mutableStateOf("10") }
  var description by remember { mutableStateOf("") }
  var category by remember { mutableStateOf("Audio") }
  var maxDiscount by remember { mutableIntStateOf(20) }
  var imageKey by remember { mutableStateOf("headphones") }
  var nameError by remember { mutableStateOf(false) }
  var priceError by remember { mutableStateOf(false) }

  val categories = listOf("Audio", "Footwear", "Accessories", "Apparel", "Home", "Gadgets")
  val imageChoices = listOf(
    "headphones" to "Audio",
    "sneakers" to "Shoes",
    "watch" to "Watch",
  )

  val parsedPrice = priceText.toDoubleOrNull()
  val minDealPrice = parsedPrice?.let { calculateDiscountedPrice(it, maxDiscount) }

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
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = "Add Discount Product",
          style = MaterialTheme.typography.headlineSmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = "List a product in your shop so buyers can claim discounts and send delivery locations.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      // Product photo preset picker
      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
          text = "Choose Product Style",
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          imageChoices.forEach { (key, label) ->
            val selected = imageKey == key
            Column(
              modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(14.dp))
                .border(
                  width = if (selected) 2.dp else 1.dp,
                  color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                  shape = RoundedCornerShape(14.dp),
                )
                .clickable { imageKey = key }
                .padding(6.dp)
                .testTag("add_image_choice_$key"),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              ProductThumbnail(
                imageKey = key,
                contentDescription = label,
                cornerRadius = 10.dp,
                modifier = Modifier
                  .fillMaxWidth()
                  .height(64.dp),
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }

      OutlinedTextField(
        value = name,
        onValueChange = {
          name = it
          if (nameError && it.isNotBlank()) nameError = false
        },
        isError = nameError,
        label = { Text("Product Name *") },
        placeholder = { Text("e.g., Wireless Studio Speaker") },
        supportingText = if (nameError) { { Text("Enter a product name") } } else null,
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("add_product_name_input"),
      )

      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
          text = "Category",
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          categories.forEach { cat ->
            FilterChip(
              selected = category == cat,
              onClick = { category = cat },
              label = { Text(cat) },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.primary,
                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
              ),
            )
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedTextField(
          value = priceText,
          onValueChange = {
            priceText = it
            if (priceError && (it.toDoubleOrNull() ?: 0.0) > 0.0) priceError = false
          },
          isError = priceError,
          label = { Text("Price ($) *") },
          placeholder = { Text("120") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
          singleLine = true,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier
            .weight(1.2f)
            .testTag("add_product_price_input"),
        )
        OutlinedTextField(
          value = stockText,
          onValueChange = { stockText = it.filter(Char::isDigit) },
          label = { Text("Stock") },
          placeholder = { Text("10") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          singleLine = true,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier
            .weight(0.8f)
            .testTag("add_product_stock_input"),
        )
      }

      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "Max Discount Allowed",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = "Up to $maxDiscount% OFF",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
          )
        }
        Slider(
          value = maxDiscount.toFloat(),
          onValueChange = { maxDiscount = it.roundToInt() },
          valueRange = 5f..60f,
          steps = 54,
          modifier = Modifier.testTag("add_product_discount_slider"),
        )
        if (minDealPrice != null && parsedPrice > 0.0) {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f))
              .padding(horizontal = 12.dp, vertical = 8.dp),
          ) {
            Text(
              text = "Lowest possible deal price: $${formatMoney(minDealPrice)} (from $${formatMoney(parsedPrice)})",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
          }
        }
      }

      OutlinedTextField(
        value = sellerName,
        onValueChange = { sellerName = it },
        label = { Text("Seller / Store Name") },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth(),
      )

      OutlinedTextField(
        value = description,
        onValueChange = { description = it },
        label = { Text("Description (optional)") },
        placeholder = { Text("Short product details...") },
        maxLines = 3,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth(),
      )

      Button(
        onClick = {
          val validName = name.trim()
          val validPrice = priceText.toDoubleOrNull()
          if (validName.isEmpty()) {
            nameError = true
            return@Button
          }
          if (validPrice == null || validPrice <= 0.0) {
            priceError = true
            return@Button
          }
          val stock = stockText.toIntOrNull()?.coerceAtLeast(1) ?: 10
          onAddProduct(
            validName,
            category,
            sellerName.trim().ifEmpty { "My Store" },
            description.trim(),
            validPrice,
            maxDiscount,
            imageKey,
            stock,
          )
        },
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
          .fillMaxWidth()
          .height(52.dp)
          .testTag("submit_add_product_button"),
      ) {
        Icon(imageVector = Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text("Add Product to Shop")
      }
    }
  }
}
