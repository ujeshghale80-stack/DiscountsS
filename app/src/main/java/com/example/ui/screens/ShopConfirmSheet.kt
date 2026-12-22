package com.example.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.DeliveryMethod
import com.example.data.DeliveryRequest
import com.example.ui.ConfirmShopTarget
import com.example.ui.formatMoney
import com.example.util.LocationFetchResult
import com.example.util.LocationHelper
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShopConfirmSheet(
  target: ConfirmShopTarget,
  cartSubtotal: Double,
  cartSavings: Double,
  cartItemCount: Int,
  onDismiss: () -> Unit,
  onConfirmAndSendLocation: (DeliveryRequest) -> Unit,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  var address by remember { mutableStateOf("") }
  var landmark by remember { mutableStateOf("") }
  var phone by remember { mutableStateOf("") }
  var method by remember { mutableStateOf(DeliveryMethod.HOME_DELIVERY) }
  var capturedLat by remember { mutableStateOf<Double?>(null) }
  var capturedLng by remember { mutableStateOf<Double?>(null) }
  var isFetchingGps by remember { mutableStateOf(false) }
  var locationMessage by remember { mutableStateOf<String?>(null) }
  var locationError by remember { mutableStateOf(false) }
  var addressError by remember { mutableStateOf(false) }
  var phoneError by remember { mutableStateOf(false) }

  fun fetchGpsLocation() {
    isFetchingGps = true
    locationError = false
    locationMessage = "Getting your live GPS location..."
    scope.launch {
      when (val result = LocationHelper.fetchCurrentLocation(context)) {
        is LocationFetchResult.Success -> {
          capturedLat = result.location.latitude
          capturedLng = result.location.longitude
          if (address.isBlank()) {
            address = result.location.readableAddress
            addressError = false
          }
          locationMessage = "GPS pin attached: ${LocationHelper.formatCoords(result.location.latitude, result.location.longitude)}"
          locationError = false
        }
        LocationFetchResult.PermissionDenied -> {
          locationMessage = "Location permission denied. Enter your delivery address below."
          locationError = true
        }
        LocationFetchResult.ProviderDisabled -> {
          locationMessage = "GPS is turned off on this device. Enable location or type your address."
          locationError = true
        }
        LocationFetchResult.Unavailable -> {
          locationMessage = "No GPS fix available right now. Please type your full delivery address."
          locationError = true
        }
      }
      isFetchingGps = false
    }
  }

  val permissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestMultiplePermissions()
  ) { grants ->
    val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
      grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
    if (granted) {
      fetchGpsLocation()
    } else {
      locationMessage = "Permission denied. You can still type your delivery address below."
      locationError = true
    }
  }

  val itemTitle = when (target) {
    is ConfirmShopTarget.SingleOffer -> target.offer.productName
    ConfirmShopTarget.CartCheckout -> "$cartItemCount item${if (cartItemCount > 1) "s" else ""} in Cart"
  }
  val subtotal = when (target) {
    is ConfirmShopTarget.SingleOffer -> target.offer.discountedPrice
    ConfirmShopTarget.CartCheckout -> cartSubtotal
  }
  val savings = when (target) {
    is ConfirmShopTarget.SingleOffer -> (target.offer.originalPrice - target.offer.discountedPrice).coerceAtLeast(0.0)
    ConfirmShopTarget.CartCheckout -> cartSavings
  }
  val finalTotal = subtotal + method.fee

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
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Box(
          modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primaryContainer),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Rounded.LocationOn,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
          )
        }
        Column {
          Text(
            text = "Confirm Shop & Delivery",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = "$itemTitle · Save $${formatMoney(savings)}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.primary,
          )
        }
      }

      // Live GPS location button
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (capturedLat != null) {
          MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
        } else {
          MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
        },
        modifier = Modifier
          .fillMaxWidth()
          .border(
            1.dp,
            if (capturedLat != null) MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
            else MaterialTheme.colorScheme.outlineVariant,
            RoundedCornerShape(16.dp),
          ),
      ) {
        Column(
          modifier = Modifier.padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Buyer Delivery Location",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = "Share your GPS pin so the seller can deliver directly to you.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }

          OutlinedButton(
            onClick = {
              if (LocationHelper.hasLocationPermission(context)) {
                fetchGpsLocation()
              } else {
                permissionLauncher.launch(
                  arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                  )
                )
              }
            },
            enabled = !isFetchingGps,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
              .fillMaxWidth()
              .height(48.dp)
              .testTag("use_gps_location_button"),
          ) {
            if (isFetchingGps) {
              CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                strokeWidth = 2.dp,
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text("Finding location...")
            } else {
              Icon(
                imageVector = if (capturedLat != null) Icons.Rounded.CheckCircle else Icons.Rounded.MyLocation,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(if (capturedLat != null) "Refresh My GPS Location" else "Use My Live GPS Location")
            }
          }

          locationMessage?.let { msg ->
            Text(
              text = msg,
              style = MaterialTheme.typography.labelSmall,
              color = if (locationError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
            )
          }
        }
      }

      OutlinedTextField(
        value = address,
        onValueChange = {
          address = it
          if (addressError && it.isNotBlank()) addressError = false
        },
        isError = addressError,
        label = { Text("Delivery Address *") },
        placeholder = { Text("Street, ward, city (e.g., Thamel Marg, Kathmandu)") },
        supportingText = if (addressError) {
          { Text("Please enter your delivery address or share your GPS location.") }
        } else null,
        leadingIcon = {
          Icon(imageVector = Icons.Rounded.LocationOn, contentDescription = null)
        },
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("delivery_address_input"),
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedTextField(
          value = landmark,
          onValueChange = { landmark = it },
          label = { Text("Landmark / Note") },
          placeholder = { Text("Near chowk, gate...") },
          singleLine = true,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier
            .weight(1f)
            .testTag("delivery_landmark_input"),
        )
        OutlinedTextField(
          value = phone,
          onValueChange = {
            phone = it
            if (phoneError && it.trim().length >= 7) phoneError = false
          },
          isError = phoneError,
          label = { Text("Contact No. *") },
          placeholder = { Text("98XXXXXXXX") },
          supportingText = if (phoneError) {
            { Text("Enter contact number") }
          } else null,
          leadingIcon = {
            Icon(imageVector = Icons.Rounded.Phone, contentDescription = null, modifier = Modifier.size(18.dp))
          },
          singleLine = true,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier
            .weight(1f)
            .testTag("delivery_phone_input"),
        )
      }

      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = "Delivery Option",
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
        DeliveryMethod.entries.forEach { option ->
          val selected = method == option
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
            else MaterialTheme.colorScheme.surface,
            modifier = Modifier
              .fillMaxWidth()
              .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(14.dp),
              )
              .clickable { method = option }
              .testTag("delivery_method_${option.code.lowercase()}"),
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              RadioButton(
                selected = selected,
                onClick = { method = option },
              )
              Icon(
                imageVector = if (option == DeliveryMethod.STORE_PICKUP) {
                  Icons.Rounded.Storefront
                } else {
                  Icons.Rounded.LocalShipping
                },
                contentDescription = null,
                tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(8.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = option.label,
                  style = MaterialTheme.typography.titleSmall,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                  text = option.subtitle,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Text(
                text = if (option.fee == 0.0) "Free" else "$${formatMoney(option.fee)}",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = if (option.fee == 0.0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
              )
            }
          }
        }
      }

      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "Total Payable",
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

      Button(
        onClick = {
          val missingAddress = address.isBlank()
          val missingPhone = phone.trim().length < 7
          if (missingAddress) addressError = true
          if (missingPhone) phoneError = true
          if (missingAddress || missingPhone) return@Button
          onConfirmAndSendLocation(
            DeliveryRequest(
              address = address.trim(),
              landmark = landmark.trim(),
              buyerPhone = phone.trim(),
              method = method,
              latitude = capturedLat,
              longitude = capturedLng,
            )
          )
        },
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
          .fillMaxWidth()
          .height(52.dp)
          .testTag("confirm_send_location_button"),
      ) {
        Icon(
          imageVector = Icons.Rounded.CheckCircle,
          contentDescription = null,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text("Confirm Delivery")
      }
    }
  }
}
