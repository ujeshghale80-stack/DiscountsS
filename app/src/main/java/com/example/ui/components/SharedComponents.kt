package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.HourglassTop
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DeliveryStatus
import com.example.data.OfferStatus

fun productDrawableRes(imageKey: String): Int = when (imageKey) {
  "headphones" -> R.drawable.img_prod_headphones
  "sneakers" -> R.drawable.img_prod_sneakers
  "watch" -> R.drawable.img_prod_watch
  else -> R.drawable.img_prod_headphones
}

@Composable
fun ProductThumbnail(
  imageKey: String,
  contentDescription: String,
  modifier: Modifier = Modifier,
  cornerRadius: Dp = 16.dp,
) {
  Box(
    modifier = modifier
      .clip(RoundedCornerShape(cornerRadius))
      .background(MaterialTheme.colorScheme.surfaceVariant)
  ) {
    Image(
      painter = painterResource(id = productDrawableRes(imageKey)),
      contentDescription = contentDescription,
      contentScale = ContentScale.Crop,
      modifier = Modifier.matchParentSize(),
    )
  }
}

@Composable
fun StatusPill(
  status: String,
  discountPercent: Int,
  modifier: Modifier = Modifier,
) {
  val style = when (status) {
    OfferStatus.ACCEPTED -> StatusStyle(
      bg = MaterialTheme.colorScheme.primaryContainer,
      fg = MaterialTheme.colorScheme.onPrimaryContainer,
      icon = Icons.Rounded.CheckCircle,
      label = "Accepted · $discountPercent% OFF",
    )
    OfferStatus.CLAIMED, OfferStatus.PENDING -> StatusStyle(
      bg = MaterialTheme.colorScheme.secondaryContainer,
      fg = MaterialTheme.colorScheme.onSecondaryContainer,
      icon = Icons.Outlined.HourglassTop,
      label = "Claimed · $discountPercent% OFF",
    )
    OfferStatus.COUNTERED -> StatusStyle(
      bg = MaterialTheme.colorScheme.tertiaryContainer,
      fg = MaterialTheme.colorScheme.onTertiaryContainer,
      icon = Icons.Rounded.SwapHoriz,
      label = "Counter · $discountPercent% OFF",
    )
    OfferStatus.CONFIRMED -> StatusStyle(
      bg = MaterialTheme.colorScheme.primaryContainer,
      fg = MaterialTheme.colorScheme.onPrimaryContainer,
      icon = Icons.Rounded.LocationOn,
      label = "Confirmed · Location Sent",
    )
    OfferStatus.DECLINED -> StatusStyle(
      bg = MaterialTheme.colorScheme.errorContainer,
      fg = MaterialTheme.colorScheme.onErrorContainer,
      icon = Icons.Rounded.Block,
      label = "Declined",
    )
    OfferStatus.PURCHASED -> StatusStyle(
      bg = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
      fg = MaterialTheme.colorScheme.onPrimaryContainer,
      icon = Icons.Rounded.LocalShipping,
      label = "Delivered · $discountPercent% OFF",
    )
    else -> StatusStyle(
      bg = MaterialTheme.colorScheme.surfaceVariant,
      fg = MaterialTheme.colorScheme.onSurfaceVariant,
      icon = Icons.Rounded.LocalOffer,
      label = "$discountPercent% OFF",
    )
  }

  PillSurface(style, modifier)
}

@Composable
fun DeliveryStatusPill(
  deliveryStatus: String,
  modifier: Modifier = Modifier,
) {
  val style = when (deliveryStatus) {
    DeliveryStatus.LOCATION_SENT -> StatusStyle(
      bg = MaterialTheme.colorScheme.tertiaryContainer,
      fg = MaterialTheme.colorScheme.onTertiaryContainer,
      icon = Icons.Rounded.LocationOn,
      label = "Location Sent · Ready",
    )
    DeliveryStatus.OUT_FOR_DELIVERY -> StatusStyle(
      bg = MaterialTheme.colorScheme.secondaryContainer,
      fg = MaterialTheme.colorScheme.onSecondaryContainer,
      icon = Icons.Rounded.LocalShipping,
      label = "Out for Delivery",
    )
    DeliveryStatus.DELIVERED -> StatusStyle(
      bg = MaterialTheme.colorScheme.primaryContainer,
      fg = MaterialTheme.colorScheme.onPrimaryContainer,
      icon = Icons.Rounded.CheckCircle,
      label = "Delivered",
    )
    else -> StatusStyle(
      bg = MaterialTheme.colorScheme.surfaceVariant,
      fg = MaterialTheme.colorScheme.onSurfaceVariant,
      icon = Icons.Rounded.ShoppingBag,
      label = "Confirmed",
    )
  }

  PillSurface(style, modifier)
}

@Composable
private fun PillSurface(
  style: StatusStyle,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(50),
    color = style.bg,
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
      Icon(
        imageVector = style.icon,
        contentDescription = null,
        tint = style.fg,
        modifier = Modifier.size(14.dp),
      )
      Text(
        text = style.label,
        style = MaterialTheme.typography.labelSmall,
        color = style.fg,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

private data class StatusStyle(
  val bg: Color,
  val fg: Color,
  val icon: ImageVector,
  val label: String,
)

@Composable
fun DealProgressStepper(
  offerStatus: String?,
  modifier: Modifier = Modifier,
) {
  val step1Done = offerStatus != null
  val step2Active = offerStatus == OfferStatus.CLAIMED ||
    offerStatus == OfferStatus.PENDING ||
    offerStatus == OfferStatus.COUNTERED
  val step2Done = offerStatus == OfferStatus.ACCEPTED ||
    offerStatus == OfferStatus.CONFIRMED ||
    offerStatus == OfferStatus.PURCHASED
  val step3Active = offerStatus == OfferStatus.ACCEPTED
  val step3Done = offerStatus == OfferStatus.CONFIRMED || offerStatus == OfferStatus.PURCHASED

  Row(
    modifier = modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(14.dp))
      .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f))
      .padding(horizontal = 10.dp, vertical = 10.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    StepNode(
      step = "1",
      label = "Claim",
      done = step1Done,
      active = offerStatus == null,
      modifier = Modifier.weight(1f),
    )
    StepConnector(active = step1Done)
    StepNode(
      step = "2",
      label = "Seller OK",
      done = step2Done,
      active = step2Active,
      modifier = Modifier.weight(1f),
    )
    StepConnector(active = step2Done)
    StepNode(
      step = "3",
      label = "Confirm",
      done = step3Done,
      active = step3Active,
      modifier = Modifier.weight(1f),
    )
  }
}

@Composable
fun DeliveryProgressStepper(
  deliveryStatus: String,
  modifier: Modifier = Modifier,
) {
  val sentDone = true
  val outActive = deliveryStatus == DeliveryStatus.LOCATION_SENT
  val outDone = deliveryStatus == DeliveryStatus.OUT_FOR_DELIVERY ||
    deliveryStatus == DeliveryStatus.DELIVERED
  val deliveredDone = deliveryStatus == DeliveryStatus.DELIVERED

  Row(
    modifier = modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(14.dp))
      .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
      .padding(horizontal = 10.dp, vertical = 10.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    StepNode(
      step = "1",
      label = "Location",
      done = sentDone,
      active = false,
      modifier = Modifier.weight(1f),
    )
    StepConnector(active = outDone)
    StepNode(
      step = "2",
      label = "Dispatch",
      done = outDone,
      active = outActive,
      modifier = Modifier.weight(1f),
    )
    StepConnector(active = deliveredDone)
    StepNode(
      step = "3",
      label = "Delivered",
      done = deliveredDone,
      active = deliveryStatus == DeliveryStatus.OUT_FOR_DELIVERY,
      modifier = Modifier.weight(1f),
    )
  }
}

@Composable
private fun StepNode(
  step: String,
  label: String,
  done: Boolean,
  active: Boolean,
  modifier: Modifier = Modifier,
) {
  val circleBg = when {
    done -> MaterialTheme.colorScheme.primary
    active -> MaterialTheme.colorScheme.secondary
    else -> MaterialTheme.colorScheme.surface
  }
  val circleFg = when {
    done -> MaterialTheme.colorScheme.onPrimary
    active -> MaterialTheme.colorScheme.onSecondary
    else -> MaterialTheme.colorScheme.onSurfaceVariant
  }
  val borderColor = if (!done && !active) MaterialTheme.colorScheme.outline else Color.Transparent

  Column(
    modifier = modifier,
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Box(
      modifier = Modifier
        .size(26.dp)
        .clip(CircleShape)
        .background(circleBg)
        .border(1.dp, borderColor, CircleShape),
      contentAlignment = Alignment.Center,
    ) {
      if (done) {
        Icon(
          imageVector = Icons.Rounded.CheckCircle,
          contentDescription = null,
          tint = circleFg,
          modifier = Modifier.size(16.dp),
        )
      } else {
        Text(
          text = step,
          style = MaterialTheme.typography.labelSmall,
          color = circleFg,
        )
      }
    }
    Spacer(modifier = Modifier.height(4.dp))
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      fontWeight = if (active || done) FontWeight.Bold else FontWeight.Medium,
      color = if (done || active) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
      maxLines = 1,
    )
  }
}

@Composable
private fun StepConnector(active: Boolean) {
  Box(
    modifier = Modifier
      .width(22.dp)
      .height(2.dp)
      .clip(CircleShape)
      .background(
        if (active) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.outlineVariant
      )
  )
}

@Composable
fun EmptyStatePanel(
  icon: ImageVector,
  title: String,
  subtitle: String,
  modifier: Modifier = Modifier,
  action: @Composable (() -> Unit)? = null,
) {
  Column(
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = 28.dp, vertical = 40.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Box(
      modifier = Modifier
        .size(68.dp)
        .clip(CircleShape)
        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(32.dp),
      )
    }
    Spacer(modifier = Modifier.height(14.dp))
    Text(
      text = title,
      style = MaterialTheme.typography.titleLarge,
      color = MaterialTheme.colorScheme.onBackground,
    )
    Spacer(modifier = Modifier.height(6.dp))
    Text(
      text = subtitle,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.padding(horizontal = 8.dp),
    )
    if (action != null) {
      Spacer(modifier = Modifier.height(18.dp))
      action()
    }
  }
}

@Composable
fun UnlockedDealStrip(
  count: Int,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    onClick = onClick,
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.primary,
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.weight(1f),
      ) {
        Box(
          modifier = Modifier
            .size(38.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.16f)),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Rounded.Storefront,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.size(20.dp),
          )
        }
        Column {
          Text(
            text = if (count == 1) "1 Deal Accepted!" else "$count Deals Accepted!",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onPrimary,
          )
          Text(
            text = "Confirm shop & send delivery location",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.88f),
          )
        }
      }
      Surface(
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.onPrimary,
      ) {
        Text(
          text = "Confirm",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.primary,
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
        )
      }
    }
  }
}
