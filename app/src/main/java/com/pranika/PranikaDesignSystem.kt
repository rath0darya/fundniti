package com.pranika

import android.provider.Settings
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.Typeface
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import kotlin.math.abs
import kotlinx.coroutines.launch

internal object PranikaPalette {
    val background = Color(0xFF0A0C0E)
    val elevated = Color(0xFF101317)
    val raised = Color(0xFF171C20)
    val text = Color(0xFFEDE7DC)
    val secondaryText = Color(0xFF9EA5A8)
    val muted = Color(0xFF6C7378)
    val amber = Color(0xFFE8913C)
    val teal = Color(0xFF2E6B72)
    val hairline = Color(0x21EDE7DC)
    val positive = Color(0xFF8ABF9D)
    val negative = Color(0xFFE47770)
}

private val SyneFamily = FontFamily(
    Font(R.font.syne_variable, FontWeight.W600),
    Font(R.font.syne_variable, FontWeight.W700),
    Font(R.font.syne_variable, FontWeight.W800)
)
private val GautamiBoldFamily = FontFamily(Typeface(android.graphics.Typeface.create("gautami", android.graphics.Typeface.BOLD)))
private val SoraFamily = FontFamily(
    Font(R.font.sora_variable, FontWeight.W400),
    Font(R.font.sora_variable, FontWeight.W500),
    Font(R.font.sora_variable, FontWeight.W600)
)

internal fun pranikaTypography(isTelugu: Boolean = false): Typography {
    val base = Typography()
    // Apply the same brand font system to every Material text role, not only selected screens.
    val headingFamily = if (isTelugu) GautamiBoldFamily else SyneFamily
    val bodyFamily = if (isTelugu) GautamiBoldFamily else SoraFamily
    val headingWeight = if (isTelugu) FontWeight.W700 else FontWeight.W700
    val bodyWeight = if (isTelugu) FontWeight.W700 else FontWeight.W400
    val labelTracking = if (isTelugu) 0.em else 0.13.em
    return base.copy(
        displayLarge = base.displayLarge.copy(fontFamily = headingFamily, fontWeight = if (isTelugu) FontWeight.W700 else FontWeight.W800, fontSize = 28.sp),
        displayMedium = base.displayMedium.copy(fontFamily = headingFamily, fontWeight = headingWeight, fontSize = 28.sp),
        displaySmall = base.displaySmall.copy(fontFamily = headingFamily, fontWeight = if (isTelugu) FontWeight.W700 else FontWeight.W600, fontSize = 28.sp),
        headlineLarge = base.headlineLarge.copy(fontFamily = headingFamily, fontWeight = if (isTelugu) FontWeight.W700 else FontWeight.W800, fontSize = 28.sp),
        headlineMedium = base.headlineMedium.copy(fontFamily = headingFamily, fontWeight = headingWeight, fontSize = 28.sp),
        headlineSmall = base.headlineSmall.copy(fontFamily = headingFamily, fontWeight = if (isTelugu) FontWeight.W700 else FontWeight.W600, fontSize = 28.sp),
        titleLarge = base.titleLarge.copy(fontFamily = headingFamily, fontWeight = headingWeight, fontSize = 20.sp),
        titleMedium = base.titleMedium.copy(fontFamily = headingFamily, fontWeight = if (isTelugu) FontWeight.W700 else FontWeight.W600, fontSize = 20.sp),
        titleSmall = base.titleSmall.copy(fontFamily = headingFamily, fontWeight = if (isTelugu) FontWeight.W700 else FontWeight.W600, fontSize = 20.sp),
        bodyLarge = base.bodyLarge.copy(fontFamily = bodyFamily, fontWeight = bodyWeight, fontSize = 16.sp),
        bodyMedium = base.bodyMedium.copy(fontFamily = bodyFamily, fontWeight = bodyWeight, fontSize = 16.sp),
        bodySmall = base.bodySmall.copy(fontFamily = bodyFamily, fontWeight = bodyWeight, fontSize = 14.sp),
        labelLarge = base.labelLarge.copy(fontFamily = bodyFamily, fontWeight = if (isTelugu) FontWeight.W700 else FontWeight.W600, fontSize = 14.sp, letterSpacing = labelTracking),
        labelMedium = base.labelMedium.copy(fontFamily = bodyFamily, fontWeight = if (isTelugu) FontWeight.W700 else FontWeight.W500, fontSize = 12.sp, letterSpacing = labelTracking),
        labelSmall = base.labelSmall.copy(fontFamily = bodyFamily, fontWeight = if (isTelugu) FontWeight.W700 else FontWeight.W400, fontSize = 11.sp, letterSpacing = labelTracking)
    )
}

@Composable
internal fun PranikaTheme(content: @Composable () -> Unit) {
    val scheme = darkColorScheme(
        primary = PranikaPalette.amber,
        onPrimary = PranikaPalette.background,
        primaryContainer = Color(0xFF2A2118),
        onPrimaryContainer = PranikaPalette.text,
        secondary = PranikaPalette.teal,
        onSecondary = PranikaPalette.text,
        secondaryContainer = Color(0xFF172427),
        onSecondaryContainer = PranikaPalette.text,
        tertiary = PranikaPalette.positive,
        onTertiary = PranikaPalette.background,
        background = PranikaPalette.background,
        onBackground = PranikaPalette.text,
        surface = PranikaPalette.elevated,
        onSurface = PranikaPalette.text,
        surfaceVariant = PranikaPalette.raised,
        onSurfaceVariant = PranikaPalette.secondaryText,
        outline = PranikaPalette.hairline,
        outlineVariant = PranikaPalette.hairline,
        error = PranikaPalette.negative,
        onError = PranikaPalette.background
    )
    MaterialTheme(colorScheme = scheme, typography = pranikaTypography(PranithyaLanguage.current == "te"), content = content)
}

@Composable
internal fun AmbientBackground(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Box(modifier.fillMaxSize().background(PranikaPalette.background)) { content() }
}

@Composable
internal fun GlassCard(
    modifier: Modifier = Modifier,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = PranikaPalette.elevated),
        border = BorderStroke(1.dp, PranikaPalette.hairline),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp), content = content)
    }
}

@Composable
internal fun StatisticsCard(label: String, value: String, modifier: Modifier = Modifier) {
    GlassCard(modifier) {
        Text(uiText(label).uppercase(), style = MaterialTheme.typography.labelMedium, color = PranikaPalette.secondaryText, maxLines = 1)
        Text(value, style = MaterialTheme.typography.titleMedium, color = PranikaPalette.text, maxLines = 2, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
internal fun FinancialSummaryCard(label: String, value: String, detail: String? = null, modifier: Modifier = Modifier) {
    GlassCard(modifier) {
        Text(uiText(label).uppercase(), style = MaterialTheme.typography.labelMedium, color = PranikaPalette.amber)
        Text(value, style = MaterialTheme.typography.headlineMedium, color = PranikaPalette.text)
        if (!detail.isNullOrBlank()) Text(uiText(detail), style = MaterialTheme.typography.bodyMedium, color = PranikaPalette.secondaryText)
    }
}

@Composable
internal fun CategorySummaryCard(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit
) {
    GlassCard(modifier) {
        Text(uiText(title), style = MaterialTheme.typography.titleMedium)
        Text(uiText(subtitle), style = MaterialTheme.typography.bodyMedium, color = PranikaPalette.secondaryText)
        content()
    }
}

@Composable
internal fun SectionHeader(title: String, subtitle: String? = null) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(uiText(title), style = MaterialTheme.typography.titleMedium, color = PranikaPalette.text)
        if (!subtitle.isNullOrBlank()) Text(uiText(subtitle), style = MaterialTheme.typography.bodyMedium, color = PranikaPalette.secondaryText)
    }
}

@Composable
internal fun TransactionItem(title: String, metadata: String, amount: String, positive: Boolean = true) {
    Column(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, style = MaterialTheme.typography.bodyLarge, color = PranikaPalette.text)
                Text(metadata, style = MaterialTheme.typography.labelSmall, color = PranikaPalette.secondaryText)
            }
            Text(amount, style = MaterialTheme.typography.bodyLarge, color = if (positive) PranikaPalette.positive else PranikaPalette.negative)
        }
        Spacer(Modifier.height(8.dp))
        Box(Modifier.fillMaxWidth().height(1.dp).background(PranikaPalette.hairline))
    }
}

@Composable
internal fun PrimaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        border = BorderStroke(1.dp, PranikaPalette.hairline)
    ) { Text(uiText(text), style = MaterialTheme.typography.labelLarge, color = PranikaPalette.amber) }
}

@Composable
internal fun SecondaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    OutlinedButton(onClick = onClick, modifier = modifier, enabled = enabled, border = BorderStroke(1.dp, PranikaPalette.hairline)) {
        Text(uiText(text), style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
internal fun InputField(value: String, onValueChange: (String) -> Unit, label: String, modifier: Modifier = Modifier) {
    OutlinedTextField(value = value, onValueChange = onValueChange, label = { Text(uiText(label)) }, modifier = modifier, singleLine = true)
}

@Composable
internal fun CustomDialog(title: String, onDismiss: () -> Unit, content: @Composable () -> Unit) {
    AlertDialog(onDismissRequest = onDismiss, title = { Text(uiText(title), style = MaterialTheme.typography.titleMedium) },
        text = content, confirmButton = { TextButton(onClick = onDismiss) { Text(uiText("Close")) } })
}

internal data class PranikaNavigationItem(val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)

@Composable
internal fun BottomNavigation(items: List<PranikaNavigationItem>, selected: String, onSelected: (String) -> Unit) {
    NavigationBar(containerColor = PranikaPalette.elevated, tonalElevation = 0.dp) {
        items.forEach { item ->
            NavigationBarItem(
                selected = selected == item.label,
                onClick = { onSelected(item.label) },
                icon = { androidx.compose.material3.Icon(item.icon, contentDescription = uiText(item.label)) },
                label = { Text(uiText(item.label), maxLines = 1) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = PranikaPalette.amber,
                    selectedTextColor = PranikaPalette.amber,
                    indicatorColor = Color(0xFF2A2118),
                    unselectedIconColor = PranikaPalette.muted,
                    unselectedTextColor = PranikaPalette.muted
                )
            )
        }
    }
}

@Composable
internal fun <T> FinancialCardDeck(
    items: List<T>,
    modifier: Modifier = Modifier,
    itemLabel: (T) -> String,
    content: @Composable (T) -> Unit
) {
    if (items.isEmpty()) return
    var index by remember(items) { mutableIntStateOf(0) }
    val drag = remember(items) { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val context = LocalContext.current
    val reduceMotion = remember(context) {
        runCatching { Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f }.getOrDefault(false)
    }
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val widthPx = with(density) { maxWidth.toPx() }
        Box(Modifier.fillMaxWidth().height(176.dp), contentAlignment = Alignment.Center) {
            if (items.size > 2) Surface(
                Modifier.fillMaxWidth().padding(horizontal = 12.dp).offset(y = 8.dp).graphicsLayer { rotationZ = 1.2f; scaleX = 0.96f; scaleY = 0.96f },
                shape = RoundedCornerShape(20.dp), color = PranikaPalette.raised, shadowElevation = if (reduceMotion) 0.dp else 4.dp,
                border = BorderStroke(1.dp, PranikaPalette.hairline)
            ) { Spacer(Modifier.height(156.dp)) }
            if (items.size > 1) Surface(
                Modifier.fillMaxWidth().padding(horizontal = 6.dp).offset(y = 4.dp).graphicsLayer { rotationZ = -0.7f; scaleX = 0.98f; scaleY = 0.98f },
                shape = RoundedCornerShape(20.dp), color = PranikaPalette.elevated, shadowElevation = if (reduceMotion) 0.dp else 3.dp,
                border = BorderStroke(1.dp, PranikaPalette.hairline)
            ) { Spacer(Modifier.height(160.dp)) }
            Card(
                modifier = Modifier.fillMaxWidth().graphicsLayer {
                    translationX = drag.value
                    rotationZ = if (reduceMotion) 0f else (drag.value / widthPx.coerceAtLeast(1f)) * 5f
                    scaleX = if (reduceMotion) 1f else 1f - (abs(drag.value / widthPx.coerceAtLeast(1f)) * 0.035f)
                    scaleY = if (reduceMotion) 1f else 1f - (abs(drag.value / widthPx.coerceAtLeast(1f)) * 0.035f)
                }.pointerInput(items.size, index, reduceMotion) {
                    detectHorizontalDragGestures(
                        onHorizontalDrag = { change, amount ->
                            change.consume()
                            scope.launch { drag.snapTo((drag.value + amount).coerceIn(-widthPx, widthPx)) }
                        },
                        onDragEnd = {
                            scope.launch {
                                val distance = drag.value
                                if (abs(distance) > widthPx * 0.2f && items.size > 1) {
                                    if (!reduceMotion) drag.animateTo(if (distance > 0f) widthPx else -widthPx, spring(stiffness = 420f))
                                    index = (index + if (distance > 0f) -1 else 1).coerceIn(0, items.lastIndex)
                                }
                                if (reduceMotion) drag.snapTo(0f) else drag.animateTo(0f, spring(stiffness = 420f))
                            }
                        }
                    )
                },
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = PranikaPalette.elevated),
                border = BorderStroke(1.dp, PranikaPalette.hairline),
                elevation = CardDefaults.cardElevation(defaultElevation = if (reduceMotion) 0.dp else 4.dp)
            ) {
                Box(Modifier.fillMaxWidth().height(164.dp).padding(16.dp)) { content(items[index]) }
            }
        }
        Row(Modifier.fillMaxWidth().padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = { if (index > 0) { index--; scope.launch { if (reduceMotion) drag.snapTo(0f) else drag.animateTo(0f) } } }, enabled = index > 0) {
                androidx.compose.material3.Icon(Icons.Filled.ChevronLeft, contentDescription = "Previous card")
                Text(uiText("Previous"))
            }
            Spacer(Modifier.weight(1f))
            Text("${index + 1} / ${items.size} · ${itemLabel(items[index])}", style = MaterialTheme.typography.labelSmall,
                color = PranikaPalette.secondaryText, maxLines = 1)
            Spacer(Modifier.weight(1f))
            TextButton(onClick = { if (index < items.lastIndex) { index++; scope.launch { if (reduceMotion) drag.snapTo(0f) else drag.animateTo(0f) } } }, enabled = index < items.lastIndex) {
                Text(uiText("Next"))
                androidx.compose.material3.Icon(Icons.Filled.ChevronRight, contentDescription = "Next card")
            }
        }
    }
}
