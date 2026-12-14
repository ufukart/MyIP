package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.SettingsRemote
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.IpLookupResult
import com.example.ui.components.BrandHeader
import com.example.ui.components.ConnectionBadgeState
import com.example.ui.components.EndpointBadge
import com.example.ui.components.TelemetryStatItem
import com.example.ui.components.TvAutoRefreshChip
import com.example.ui.components.TvCopyIpButton
import com.example.ui.components.TvRefreshButton
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ZumboTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ZumboIpScreen(
  state: IpDashboardState,
  onRefresh: () -> Unit,
  onCycleAutoRefresh: () -> Unit,
  modifier: Modifier = Modifier
) {
  val refreshFocusRequester = remember { FocusRequester() }
  val extendedColors = ZumboTheme.extendedColors
  val backgroundColor = MaterialTheme.colorScheme.background
  val context = LocalContext.current

  val copyableIp =
    when (val ui = state.uiState) {
      IpUiState.Loading -> null
      is IpUiState.Success -> ui.result.ipAddress
      is IpUiState.Error -> ui.lastKnownResult?.ipAddress
    }

  var isCopied by remember { mutableStateOf(false) }
  var copyTriggerCount by remember { mutableIntStateOf(0) }

  LaunchedEffect(copyTriggerCount) {
    if (copyTriggerCount > 0) {
      isCopied = true
      delay(2_200L)
      isCopied = false
    }
  }

  val copyCurrentIp: () -> Unit = {
    val ip = copyableIp
    if (!ip.isNullOrBlank()) {
      val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
      clipboard?.setPrimaryClip(ClipData.newPlainText("Public IP", ip))
      copyTriggerCount++
    }
  }

  LaunchedEffect(Unit) {
    runCatching { refreshFocusRequester.requestFocus() }
  }

  val badgeState =
    when (val ui = state.uiState) {
      IpUiState.Loading -> ConnectionBadgeState.FETCHING
      is IpUiState.Success ->
        if (ui.isRefreshing) ConnectionBadgeState.FETCHING else ConnectionBadgeState.CONNECTED
      is IpUiState.Error ->
        if (ui.isRefreshing) ConnectionBadgeState.FETCHING else ConnectionBadgeState.ERROR
    }

  BoxWithConstraints(
    modifier =
      modifier
        .fillMaxSize()
        .background(backgroundColor)
        .onPreviewKeyEvent { keyEvent ->
          if (keyEvent.type == KeyEventType.KeyUp) {
            when (keyEvent.key) {
              Key.R, Key.F5 -> {
                onRefresh()
                true
              }
              Key.C -> {
                copyCurrentIp()
                true
              }
              else -> false
            }
          } else {
            false
          }
        }
        .drawBehind {
          val center = Offset(size.width * 0.5f, size.height * 0.44f)
          val maxDim = maxOf(size.width, size.height)

          // Primary atmospheric telemetry glow behind IP display
          drawRect(
            brush =
              Brush.radialGradient(
                colors =
                  listOf(
                    extendedColors.ambientGlowPrimary.copy(alpha = 0.14f),
                    extendedColors.ambientGlowSecondary.copy(alpha = 0.06f),
                    backgroundColor.copy(alpha = 0f)
                  ),
                center = center,
                radius = maxDim * 0.62f
              )
          )

          // Subtle geometric broadcast radar rings echoing brand emblem
          val ringColor = extendedColors.ambientGlowPrimary.copy(alpha = 0.045f)
          val ringRadii = listOf(maxDim * 0.24f, maxDim * 0.36f, maxDim * 0.49f)
          ringRadii.forEach { radius ->
            drawCircle(
              color = ringColor,
              radius = radius,
              center = center,
              style = Stroke(width = 1.5.dp.toPx())
            )
          }
        }
        .windowInsetsPadding(WindowInsets.safeDrawing)
  ) {
    val isWideLayout = maxWidth >= 700.dp
    val horizontalMargin = if (isWideLayout) 48.dp else 20.dp
    val verticalMargin = if (isWideLayout) 28.dp else 16.dp

    Column(
      modifier =
        Modifier
          .fillMaxSize()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = horizontalMargin, vertical = verticalMargin),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.SpaceBetween
    ) {
      BrandHeader(
        badgeState = badgeState,
        isWideLayout = isWideLayout,
        modifier = Modifier.fillMaxWidth().widthIn(max = 1160.dp)
      )

      Spacer(modifier = Modifier.height(if (isWideLayout) 24.dp else 20.dp))

      Column(
        modifier = Modifier.fillMaxWidth().widthIn(max = 1160.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(if (isWideLayout) 28.dp else 22.dp)
      ) {
        if (!isWideLayout) {
          EndpointBadge()
        }

        HeroIpConsoleCard(
          uiState = state.uiState,
          isWideLayout = isWideLayout,
          onCopyIp = copyCurrentIp,
          modifier = Modifier.fillMaxWidth()
        )

        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
          verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically)
        ) {
          TvRefreshButton(
            isRefreshing = state.isFetching,
            isWideLayout = isWideLayout,
            focusRequester = refreshFocusRequester,
            onClick = onRefresh
          )
          TvCopyIpButton(
            enabled = copyableIp != null,
            isCopied = isCopied,
            isWideLayout = isWideLayout,
            onClick = copyCurrentIp
          )
          TvAutoRefreshChip(
            intervalSeconds = state.autoRefreshIntervalSeconds,
            countdownSeconds = state.countdownSeconds,
            isWideLayout = isWideLayout,
            onClick = onCycleAutoRefresh
          )
        }
      }

      Spacer(modifier = Modifier.height(if (isWideLayout) 24.dp else 20.dp))

      RemoteHintFooter(
        modifier = Modifier.widthIn(max = 1160.dp)
      )
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HeroIpConsoleCard(
  uiState: IpUiState,
  isWideLayout: Boolean,
  onCopyIp: () -> Unit,
  modifier: Modifier = Modifier
) {
  val extendedColors = ZumboTheme.extendedColors
  val displayedResult: IpLookupResult? =
    when (uiState) {
      IpUiState.Loading -> null
      is IpUiState.Success -> uiState.result
      is IpUiState.Error -> uiState.lastKnownResult
    }
  val previousIp = (uiState as? IpUiState.Success)?.previousIp
  val isRefreshing =
    when (uiState) {
      IpUiState.Loading -> true
      is IpUiState.Success -> uiState.isRefreshing
      is IpUiState.Error -> uiState.isRefreshing
    }
  val errorMessage = (uiState as? IpUiState.Error)?.technicalDetail

  val borderColor =
    when {
      uiState is IpUiState.Error && displayedResult == null ->
        extendedColors.statusError.copy(alpha = 0.6f)
      isRefreshing -> MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
      else -> extendedColors.cardBorder
    }

  Surface(
    modifier = modifier.testTag("ip_display_card"),
    shape = RoundedCornerShape(if (isWideLayout) 32.dp else 24.dp),
    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
    border = BorderStroke(1.5.dp, borderColor),
    tonalElevation = 6.dp
  ) {
    Column(
      modifier = Modifier.fillMaxWidth()
    ) {
      // Top shimmer bar during active curl fetch
      if (isRefreshing) {
        LinearProgressIndicator(
          modifier = Modifier.fillMaxWidth().height(4.dp).testTag("refresh_progress_bar"),
          color = MaterialTheme.colorScheme.primary,
          trackColor = MaterialTheme.colorScheme.surfaceVariant,
          strokeCap = StrokeCap.Round
        )
      } else {
        Spacer(modifier = Modifier.height(4.dp))
      }

      Column(
        modifier =
          Modifier
            .fillMaxWidth()
            .padding(
              horizontal = if (isWideLayout) 44.dp else 22.dp,
              vertical = if (isWideLayout) 36.dp else 26.dp
            ),
        horizontalAlignment = Alignment.CenterHorizontally
      ) {
        // Card header row: Label + IPv4/IPv6 pill
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            Icon(
              imageVector = Icons.Rounded.Public,
              contentDescription = stringResource(R.string.cd_network_status_icon),
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(18.dp)
            )
            Text(
              text = stringResource(R.string.public_ip_label),
              style = MaterialTheme.typography.labelLarge,
              letterSpacing = 2.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }

          if (displayedResult != null) {
            Surface(
              shape = RoundedCornerShape(50),
              color = MaterialTheme.colorScheme.primaryContainer,
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f))
            ) {
              Text(
                text = displayedResult.ipVersion.label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(if (isWideLayout) 28.dp else 22.dp))

        // Main Giant IP Readout
        Box(
          modifier =
            Modifier
              .fillMaxWidth()
              .padding(vertical = if (isWideLayout) 12.dp else 8.dp),
          contentAlignment = Alignment.Center
        ) {
          when {
            displayedResult != null -> {
              AnimatedContent(
                targetState = displayedResult.ipAddress,
                transitionSpec = {
                  (fadeIn(tween(240)) + scaleIn(initialScale = 0.96f, animationSpec = tween(240)))
                    .togetherWith(fadeOut(tween(150)))
                },
                label = "ip_value_transition"
              ) { ipText ->
                AdaptiveHugeIpText(
                  ipAddress = ipText,
                  isWideLayout = isWideLayout,
                  modifier =
                    Modifier
                      .fillMaxWidth()
                      .clip(RoundedCornerShape(16.dp))
                      .clickable(onClick = onCopyIp)
                      .padding(vertical = 4.dp)
                )
              }
            }
            uiState is IpUiState.Loading -> {
              LoadingIpPlaceholder(isWideLayout = isWideLayout)
            }
            uiState is IpUiState.Error -> {
              ErrorIpPlaceholder(
                technicalDetail = errorMessage,
                isWideLayout = isWideLayout
              )
            }
          }
        }

        // Optional inline error notice if refresh failed while showing last known IP
        AnimatedVisibility(visible = uiState is IpUiState.Error && displayedResult != null) {
          Surface(
            modifier = Modifier.padding(top = 12.dp).testTag("stale_error_banner"),
            shape = RoundedCornerShape(14.dp),
            color = extendedColors.statusErrorContainer,
            border = BorderStroke(1.dp, extendedColors.statusError.copy(alpha = 0.45f))
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
              Icon(
                imageVector = Icons.Rounded.CloudOff,
                contentDescription = null,
                tint = extendedColors.statusError,
                modifier = Modifier.size(18.dp)
              )
              Text(
                text = stringResource(R.string.error_network_generic),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onErrorContainer
              )
            }
          }
        }

        // Previous IP changed badge
        AnimatedVisibility(visible = previousIp != null && displayedResult != null) {
          if (previousIp != null) {
            Surface(
              modifier = Modifier.padding(top = 14.dp).testTag("previous_ip_badge"),
              shape = RoundedCornerShape(50),
              color = MaterialTheme.colorScheme.surfaceVariant,
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                Icon(
                  imageVector = Icons.Rounded.History,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.secondary,
                  modifier = Modifier.size(16.dp)
                )
                Text(
                  text = stringResource(R.string.previous_ip_changed, previousIp),
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.onSecondaryContainer
                )
              }
            }
          }
        }

        // Telemetry Metadata Row
        if (displayedResult != null) {
          Spacer(modifier = Modifier.height(if (isWideLayout) 30.dp else 22.dp))
          HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
          Spacer(modifier = Modifier.height(if (isWideLayout) 22.dp else 16.dp))

          val formattedTime =
            remember(displayedResult.fetchedAtMillis) {
              SimpleDateFormat("HH:mm:ss", Locale.getDefault())
                .format(Date(displayedResult.fetchedAtMillis))
            }

          FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalArrangement = Arrangement.spacedBy(14.dp)
          ) {
            TelemetryStatItem(
              icon = Icons.Rounded.AccessTime,
              label = stringResource(R.string.last_updated_label),
              value = formattedTime,
              accentColor = MaterialTheme.colorScheme.primary
            )
            TelemetryStatItem(
              icon = Icons.Rounded.Speed,
              label = stringResource(R.string.latency_label),
              value = stringResource(R.string.latency_ms, displayedResult.latencyMs),
              accentColor = MaterialTheme.colorScheme.secondary
            )
            TelemetryStatItem(
              icon = Icons.Rounded.Lock,
              label = stringResource(R.string.protocol_label),
              value = displayedResult.protocol,
              accentColor = extendedColors.statusConnected
            )
          }
        }
      }
    }
  }
}

@Composable
private fun AdaptiveHugeIpText(
  ipAddress: String,
  isWideLayout: Boolean,
  modifier: Modifier = Modifier
) {
  BoxWithConstraints(
    modifier = modifier,
    contentAlignment = Alignment.Center
  ) {
    val availableWidthDp = maxWidth.value.coerceAtLeast(220f)
    val charCount = ipAddress.length.coerceAtLeast(8)
    val maxCapSp = if (isWideLayout) 114f else 56f
    val minCapSp = if (isWideLayout) 34f else 22f

    // JetBrains Mono advance width is ~0.60em; leave slight breathing room so IP never clips
    val computedSp = (availableWidthDp / (charCount * 0.64f)).coerceIn(minCapSp, maxCapSp)
    val allowTwoLines = ipAddress.length > 20 && !isWideLayout

    Text(
      text = ipAddress,
      fontFamily = JetBrainsMonoFontFamily,
      fontWeight = FontWeight.Bold,
      fontSize = computedSp.sp,
      lineHeight = (computedSp * 1.12f).sp,
      letterSpacing = if (isWideLayout) (-1.2).sp else (-0.5).sp,
      color = MaterialTheme.colorScheme.onBackground,
      textAlign = TextAlign.Center,
      softWrap = allowTwoLines,
      maxLines = if (allowTwoLines) 2 else 1,
      overflow = TextOverflow.Ellipsis,
      modifier = Modifier.testTag("ip_address_text")
    )
  }
}

@Composable
private fun LoadingIpPlaceholder(isWideLayout: Boolean) {
  val transition = rememberInfiniteTransition(label = "loading_shimmer")
  val alpha by
    transition.animateFloat(
      initialValue = 0.25f,
      targetValue = 0.65f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 800, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Reverse
        ),
      label = "placeholder_alpha"
    )

  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(16.dp),
    modifier = Modifier.padding(vertical = 12.dp).testTag("loading_placeholder")
  ) {
    Box(
      modifier =
        Modifier
          .fillMaxWidth(if (isWideLayout) 0.65f else 0.85f)
          .height(if (isWideLayout) 76.dp else 48.dp)
          .clip(RoundedCornerShape(16.dp))
          .background(MaterialTheme.colorScheme.primary.copy(alpha = alpha * 0.35f))
    )
    Text(
      text = stringResource(R.string.loading_placeholder),
      style = MaterialTheme.typography.titleMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant
    )
  }
}

@Composable
private fun ErrorIpPlaceholder(technicalDetail: String?, isWideLayout: Boolean) {
  val extendedColors = ZumboTheme.extendedColors
  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(12.dp),
    modifier = Modifier.padding(vertical = 12.dp).testTag("error_placeholder")
  ) {
    Icon(
      imageVector = Icons.Rounded.CloudOff,
      contentDescription = null,
      tint = extendedColors.statusError,
      modifier = Modifier.size(if (isWideLayout) 56.dp else 44.dp)
    )
    Text(
      text = stringResource(R.string.error_network_generic),
      style =
        if (isWideLayout) MaterialTheme.typography.titleLarge
        else MaterialTheme.typography.titleMedium,
      color = MaterialTheme.colorScheme.onBackground,
      textAlign = TextAlign.Center,
      modifier = Modifier.widthIn(max = 640.dp)
    )
    if (!technicalDetail.isNullOrBlank()) {
      Text(
        text = technicalDetail,
        style = MaterialTheme.typography.labelMedium,
        color = extendedColors.statusError,
        textAlign = TextAlign.Center
      )
    }
  }
}

@Composable
private fun RemoteHintFooter(modifier: Modifier = Modifier) {
  Row(
    modifier = modifier.padding(top = 4.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(8.dp)
  ) {
    Icon(
      imageVector = Icons.Rounded.SettingsRemote,
      contentDescription = null,
      tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
      modifier = Modifier.size(16.dp)
    )
    Text(
      text = stringResource(R.string.tv_remote_hint),
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
      textAlign = TextAlign.Center
    )
  }
}
