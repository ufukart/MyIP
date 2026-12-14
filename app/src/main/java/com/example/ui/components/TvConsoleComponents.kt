package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.ZumboTheme

enum class ConnectionBadgeState {
  CONNECTED,
  FETCHING,
  ERROR
}

@Composable
fun BrandHeader(
  badgeState: ConnectionBadgeState,
  isWideLayout: Boolean,
  modifier: Modifier = Modifier
) {
  Row(
    modifier = modifier,
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
      Image(
        painter = painterResource(id = R.drawable.img_zumbo_ip_icon_1797209090986),
        contentDescription = stringResource(R.string.cd_tv_emblem),
        contentScale = ContentScale.Crop,
        modifier =
          Modifier
            .size(if (isWideLayout) 52.dp else 44.dp)
            .clip(RoundedCornerShape(14.dp))
            .border(
              width = 1.dp,
              color = MaterialTheme.colorScheme.outline,
              shape = RoundedCornerShape(14.dp)
            )
      )
      Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = stringResource(R.string.app_name),
          style =
            if (isWideLayout) MaterialTheme.typography.headlineMedium
            else MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onBackground
        )
        Text(
          text = stringResource(R.string.header_subtitle),
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
    }

    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      if (isWideLayout) {
        EndpointBadge()
      }
      StatusPill(state = badgeState)
    }
  }
}

@Composable
fun EndpointBadge(modifier: Modifier = Modifier) {
  Surface(
    modifier = modifier.testTag("endpoint_badge"),
    shape = RoundedCornerShape(50),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      Icon(
        imageVector = Icons.Rounded.Terminal,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(16.dp)
      )
      Text(
        text = stringResource(R.string.endpoint_badge),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurface
      )
    }
  }
}

@Composable
fun StatusPill(state: ConnectionBadgeState, modifier: Modifier = Modifier) {
  val extended = ZumboTheme.extendedColors
  val dotColor =
    when (state) {
      ConnectionBadgeState.CONNECTED -> extended.statusConnected
      ConnectionBadgeState.FETCHING -> extended.statusLoading
      ConnectionBadgeState.ERROR -> extended.statusError
    }
  val containerColor =
    when (state) {
      ConnectionBadgeState.CONNECTED -> extended.statusConnectedContainer
      ConnectionBadgeState.FETCHING -> extended.statusLoadingContainer
      ConnectionBadgeState.ERROR -> extended.statusErrorContainer
    }
  val label =
    when (state) {
      ConnectionBadgeState.CONNECTED -> stringResource(R.string.status_connected)
      ConnectionBadgeState.FETCHING -> stringResource(R.string.status_fetching)
      ConnectionBadgeState.ERROR -> stringResource(R.string.status_error)
    }

  val pulseTransition = rememberInfiniteTransition(label = "status_pulse")
  val pulseAlpha by
    pulseTransition.animateFloat(
      initialValue = 0.45f,
      targetValue = 1f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Reverse
        ),
      label = "status_dot_alpha"
    )

  Surface(
    modifier = modifier.testTag("connection_status_pill"),
    shape = RoundedCornerShape(50),
    color = containerColor,
    border = BorderStroke(1.dp, dotColor.copy(alpha = 0.45f))
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      Box(
        modifier =
          Modifier
            .size(9.dp)
            .clip(CircleShape)
            .background(
              if (state == ConnectionBadgeState.ERROR) dotColor else dotColor.copy(alpha = pulseAlpha)
            )
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        color = dotColor
      )
    }
  }
}

@Composable
fun TvRefreshButton(
  isRefreshing: Boolean,
  isWideLayout: Boolean,
  focusRequester: FocusRequester,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val interactionSource = remember { MutableInteractionSource() }
  val isFocused by interactionSource.collectIsFocusedAsState()

  val scale by
    animateFloatAsState(
      targetValue = if (isFocused) 1.06f else 1.0f,
      animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
      label = "refresh_focus_scale"
    )

  val containerColor by
    animateColorAsState(
      targetValue =
        if (isFocused) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.primaryContainer,
      animationSpec = tween(180),
      label = "refresh_bg"
    )

  val contentColor by
    animateColorAsState(
      targetValue =
        if (isFocused) MaterialTheme.colorScheme.onPrimary
        else MaterialTheme.colorScheme.onPrimaryContainer,
      animationSpec = tween(180),
      label = "refresh_fg"
    )

  val borderColor by
    animateColorAsState(
      targetValue =
        if (isFocused) MaterialTheme.colorScheme.onBackground
        else MaterialTheme.colorScheme.primary.copy(alpha = 0.55f),
      animationSpec = tween(180),
      label = "refresh_border"
    )

  val infiniteTransition = rememberInfiniteTransition(label = "refresh_spin")
  val spinAngle by
    infiniteTransition.animateFloat(
      initialValue = 0f,
      targetValue = 360f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 850, easing = LinearEasing),
          repeatMode = RepeatMode.Restart
        ),
      label = "refresh_rotation"
    )

  val shape = RoundedCornerShape(20.dp)
  val buttonHeight = if (isWideLayout) 64.dp else 56.dp

  Box(
    modifier =
      modifier
        .scale(scale)
        .shadow(
          elevation = if (isFocused) 20.dp else 4.dp,
          shape = shape,
          ambientColor = MaterialTheme.colorScheme.primary,
          spotColor = MaterialTheme.colorScheme.primary
        )
        .clip(shape)
        .background(containerColor)
        .border(
          width = if (isFocused) 3.dp else 1.5.dp,
          color = borderColor,
          shape = shape
        )
        .focusRequester(focusRequester)
        .focusable(interactionSource = interactionSource)
        .clickable(
          interactionSource = interactionSource,
          indication = ripple(color = contentColor),
          enabled = !isRefreshing,
          role = Role.Button,
          onClick = onClick
        )
        .defaultMinSize(minWidth = 180.dp, minHeight = buttonHeight)
        .padding(horizontal = if (isWideLayout) 36.dp else 28.dp, vertical = 14.dp)
        .testTag("refresh_button"),
    contentAlignment = Alignment.Center
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Center
    ) {
      Icon(
        imageVector = Icons.Rounded.Refresh,
        contentDescription = stringResource(R.string.cd_refresh_icon),
        tint = contentColor,
        modifier =
          Modifier
            .size(if (isWideLayout) 26.dp else 22.dp)
            .rotate(if (isRefreshing) spinAngle else 0f)
      )
      Spacer(modifier = Modifier.width(12.dp))
      Text(
        text =
          if (isRefreshing) stringResource(R.string.refreshing_button)
          else stringResource(R.string.refresh_button),
        style =
          if (isWideLayout) MaterialTheme.typography.titleLarge
          else MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = contentColor
      )
    }
  }
}

@Composable
fun TvCopyIpButton(
  enabled: Boolean,
  isCopied: Boolean,
  isWideLayout: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val interactionSource = remember { MutableInteractionSource() }
  val isFocused by interactionSource.collectIsFocusedAsState()
  val extendedColors = ZumboTheme.extendedColors

  val scale by
    animateFloatAsState(
      targetValue = if (isFocused && enabled) 1.05f else 1.0f,
      animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
      label = "copy_ip_scale"
    )

  val containerColor by
    animateColorAsState(
      targetValue =
        when {
          !enabled -> MaterialTheme.colorScheme.surface.copy(alpha = 0.55f)
          isCopied -> extendedColors.statusConnectedContainer
          isFocused -> MaterialTheme.colorScheme.primary
          else -> MaterialTheme.colorScheme.surfaceVariant
        },
      animationSpec = tween(180),
      label = "copy_ip_bg"
    )

  val contentColor by
    animateColorAsState(
      targetValue =
        when {
          !enabled -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
          isCopied -> extendedColors.statusConnected
          isFocused -> MaterialTheme.colorScheme.onPrimary
          else -> MaterialTheme.colorScheme.onSurface
        },
      animationSpec = tween(180),
      label = "copy_ip_fg"
    )

  val borderColor =
    when {
      !enabled -> MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
      isFocused -> MaterialTheme.colorScheme.onBackground
      isCopied -> extendedColors.statusConnected.copy(alpha = 0.7f)
      else -> MaterialTheme.colorScheme.outline
    }

  val shape = RoundedCornerShape(20.dp)
  val buttonHeight = if (isWideLayout) 64.dp else 56.dp

  Box(
    modifier =
      modifier
        .scale(scale)
        .clip(shape)
        .background(containerColor)
        .border(
          width = if (isFocused && enabled) 3.dp else 1.5.dp,
          color = borderColor,
          shape = shape
        )
        .focusable(enabled = enabled, interactionSource = interactionSource)
        .clickable(
          interactionSource = interactionSource,
          indication = ripple(color = contentColor),
          enabled = enabled,
          role = Role.Button,
          onClick = onClick
        )
        .defaultMinSize(minWidth = 156.dp, minHeight = buttonHeight)
        .padding(horizontal = 24.dp, vertical = 14.dp)
        .testTag("copy_ip_button"),
    contentAlignment = Alignment.Center
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      Icon(
        imageVector = if (isCopied) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
        contentDescription = stringResource(R.string.cd_copy_ip_icon),
        tint = contentColor,
        modifier = Modifier.size(if (isWideLayout) 22.dp else 20.dp)
      )
      Text(
        text =
          if (isCopied) stringResource(R.string.ip_copied_feedback)
          else stringResource(R.string.copy_ip_button),
        style =
          if (isWideLayout) MaterialTheme.typography.titleLarge
          else MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        color = contentColor
      )
    }
  }
}

@Composable
fun TvAutoRefreshChip(
  intervalSeconds: Int?,
  countdownSeconds: Int?,
  isWideLayout: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val interactionSource = remember { MutableInteractionSource() }
  val isFocused by interactionSource.collectIsFocusedAsState()
  val isEnabled = intervalSeconds != null

  val scale by
    animateFloatAsState(
      targetValue = if (isFocused) 1.05f else 1.0f,
      animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
      label = "auto_refresh_scale"
    )

  val containerColor by
    animateColorAsState(
      targetValue =
        when {
          isFocused -> MaterialTheme.colorScheme.secondary
          isEnabled -> MaterialTheme.colorScheme.surfaceVariant
          else -> MaterialTheme.colorScheme.surface
        },
      animationSpec = tween(180),
      label = "auto_refresh_bg"
    )

  val contentColor by
    animateColorAsState(
      targetValue =
        when {
          isFocused -> MaterialTheme.colorScheme.onSecondary
          isEnabled -> MaterialTheme.colorScheme.secondary
          else -> MaterialTheme.colorScheme.onSurfaceVariant
        },
      animationSpec = tween(180),
      label = "auto_refresh_fg"
    )

  val borderColor =
    when {
      isFocused -> MaterialTheme.colorScheme.onBackground
      isEnabled -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.55f)
      else -> MaterialTheme.colorScheme.outline
    }

  val shape = RoundedCornerShape(20.dp)
  val buttonHeight = if (isWideLayout) 64.dp else 56.dp
  val label =
    if (isEnabled) {
      stringResource(R.string.auto_refresh_on, countdownSeconds ?: intervalSeconds ?: 30)
    } else {
      stringResource(R.string.auto_refresh_off)
    }

  Box(
    modifier =
      modifier
        .scale(scale)
        .clip(shape)
        .background(containerColor)
        .border(
          width = if (isFocused) 3.dp else 1.dp,
          color = borderColor,
          shape = shape
        )
        .focusable(interactionSource = interactionSource)
        .clickable(
          interactionSource = interactionSource,
          indication = ripple(color = contentColor),
          role = Role.Button,
          onClick = onClick
        )
        .defaultMinSize(minWidth = 156.dp, minHeight = buttonHeight)
        .padding(horizontal = 22.dp, vertical = 14.dp)
        .testTag("auto_refresh_button"),
    contentAlignment = Alignment.Center
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      Icon(
        imageVector = Icons.Rounded.Schedule,
        contentDescription = stringResource(R.string.cd_auto_refresh_icon),
        tint = contentColor,
        modifier = Modifier.size(20.dp)
      )
      Text(
        text = label,
        style = MaterialTheme.typography.titleMedium,
        color = contentColor
      )
    }
  }
}

@Composable
fun TelemetryStatItem(
  icon: ImageVector,
  label: String,
  value: String,
  accentColor: Color = MaterialTheme.colorScheme.primary,
  modifier: Modifier = Modifier
) {
  Row(
    modifier = modifier,
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(10.dp)
  ) {
    Box(
      modifier =
        Modifier
          .size(34.dp)
          .clip(RoundedCornerShape(10.dp))
          .background(accentColor.copy(alpha = 0.14f)),
      contentAlignment = Alignment.Center
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = accentColor,
        modifier = Modifier.size(18.dp)
      )
    }
    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )
      Text(
        text = value,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurface
      )
    }
  }
}
