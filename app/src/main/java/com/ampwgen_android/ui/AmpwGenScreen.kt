package com.ampwgen_android.ui

import android.content.ClipData
import android.content.ClipDescription
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import android.os.PersistableBundle
import android.view.HapticFeedbackConstants
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitVerticalTouchSlopOrCancellation
import androidx.compose.foundation.gestures.verticalDrag
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ampwgen_android.core.LogoQuotes
import com.ampwgen_android.core.PassphraseGenerator
import com.ampwgen_android.core.SeparatorOption
import com.ampwgen_android.ui.components.AmpwGenLogo
import com.ampwgen_android.ui.components.InfoBottomSheet
import com.ampwgen_android.ui.theme.AmpwGenColors
import com.ampwgen_android.ui.theme.AmpwGenMono
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sign

@Composable
fun AmpwGenScreen(generator: PassphraseGenerator) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val view = LocalView.current
    val uriHandler = LocalUriHandler.current

    var wordCount by rememberSaveable { mutableIntStateOf(PassphraseGenerator.DEFAULT_WORDS) }
    var selectedSeparatorMode by rememberSaveable { mutableStateOf(PassphraseGenerator.RANDOM_MODE) }
    var passphrase by rememberSaveable {
        mutableStateOf(generator.generate(PassphraseGenerator.DEFAULT_WORDS, PassphraseGenerator.RANDOM_MODE))
    }

    var copyToastMessage by remember { mutableStateOf("") }
    var copyToastTrigger by remember { mutableIntStateOf(0) }
    var activeQuote by rememberSaveable { mutableStateOf<String?>(null) }
    var showInfoSheet by remember { mutableStateOf(false) }

    // Clear copy toast cleanly after 1.2s without race conditions
    LaunchedEffect(copyToastTrigger) {
        if (copyToastTrigger > 0) {
            delay(1200L)
            copyToastMessage = ""
        }
    }

    fun regenerate(newCount: Int = wordCount, newSep: String = selectedSeparatorMode) {
        passphrase = generator.generate(newCount, newSep)
    }

    fun copyCurrentPassphrase() {
        val copied = copyToClipboard(context, passphrase)
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        copyToastMessage = if (copied) {
            "Copied to clipboard!"
        } else {
            "Copy failed \u2014 long-press the passphrase to select"
        }
        copyToastTrigger++
    }

    fun showNextQuote() {
        val quotes = LogoQuotes.all
        val next = quotes[generator.randomInt(quotes.size)]
        activeQuote = next
    }

    val selectedOption = remember(selectedSeparatorMode) {
        SeparatorOption.entries.firstOrNull { it.mode == selectedSeparatorMode } ?: SeparatorOption.RANDOM
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(AmpwGenColors.BgDeep),
    ) {
        val widthPx = constraints.maxWidth.toFloat().coerceAtLeast(1f)
        val heightPx = constraints.maxHeight.toFloat().coerceAtLeast(1f)
        val isWideWindow = maxWidth >= 640.dp

        // Radial green gradient matching ampwgen-web (bottom-right #d7f0b2 -> #009933)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.radialGradient(
                        colorStops = arrayOf(
                            0.0f to AmpwGenColors.BgLight,
                            0.35f to AmpwGenColors.BgLight,
                            1.0f to AmpwGenColors.BgDeep,
                        ),
                        center = Offset(widthPx, heightPx),
                        radius = max(widthPx, heightPx) * 1.35f,
                    ),
                )
                .safeDrawingPadding(),
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Header pinned cleanly at the top
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 820.dp)
                        .padding(horizontal = if (isWideWindow) 28.dp else 16.dp)
                        .padding(top = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        val logoHoverSource = remember { MutableInteractionSource() }
                        val isLogoHovered by logoHoverSource.collectIsHoveredAsState()

                        LaunchedEffect(isLogoHovered) {
                            if (isLogoHovered) {
                                showNextQuote()
                            }
                        }

                        AmpwGenLogo(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .hoverable(logoHoverSource)
                                .clickable { showNextQuote() }
                                .padding(horizontal = 4.dp, vertical = 2.dp),
                        )

                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .padding(top = 12.dp)
                                .size(44.dp)
                                .clip(CircleShape)
                                .clickable { showInfoSheet = true }
                                .semantics { contentDescription = "About ampwGEN and links" },
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = Color(0xFF1E88E5),
                                border = BorderStroke(1.5.dp, Color(0xE6FFFFFF)),
                                modifier = Modifier
                                    .size(28.dp)
                                    .shadow(4.dp, CircleShape),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "i",
                                        fontFamily = FontFamily.Serif,
                                        fontStyle = FontStyle.Italic,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp,
                                        color = Color.White,
                                    )
                                }
                            }
                        }
                    }

                    // Fixed 3-line quote slot (prevents any vertical layout shift when tapping logo)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(68.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        activeQuote?.let { quote ->
                            Surface(
                                onClick = { activeQuote = null },
                                shape = RoundedCornerShape(10.dp),
                                color = AmpwGenColors.SurfaceStrong,
                                border = BorderStroke(1.dp, AmpwGenColors.BorderSubtle),
                                modifier = Modifier.fillMaxSize(),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 12.dp, vertical = 6.dp),
                                    contentAlignment = Alignment.CenterStart,
                                ) {
                                    Text(
                                        text = quote,
                                        fontSize = 13.sp,
                                        lineHeight = 18.sp,
                                        maxLines = 3,
                                        overflow = TextOverflow.Ellipsis,
                                        color = AmpwGenColors.ToastYellow,
                                    )
                                }
                            }
                        }
                    }
                }

                // Centered generator stage with iOS-grade critically-damped spring + velocity handoff (zero coroutine-per-touch lag)
                val scope = rememberCoroutineScope()
                val rubberBandY = remember { Animatable(0f) }
                val rippleProgress = remember { Animatable(1f) }
                val density = LocalDensity.current
                val maxPullPx = with(density) { 88.dp.toPx() }
                val resistancePx = with(density) { 180.dp.toPx() }
                val triggerFraction = 0.65f
                var armedForRegenerate by remember { mutableStateOf(false) }
                var isDragging by remember { mutableStateOf(false) }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clipToBounds()
                        .pointerInput(maxPullPx, resistancePx) {
                            // Apple-style near-critically-damped glide (zero jelly wobble, buttery deceleration)
                            val iosGlideSpring = spring<Float>(
                                dampingRatio = 0.86f,
                                stiffness = 240f,
                                visibilityThreshold = 0.01f,
                            )
                            awaitEachGesture {
                                val down = awaitFirstDown(requireUnconsumed = false)
                                var initialOver = 0f
                                val dragStart = awaitVerticalTouchSlopOrCancellation(down.id) { change, over ->
                                    if (over > 0f) {
                                        change.consume()
                                        initialOver = over
                                    }
                                }
                                if (dragStart == null || initialOver <= 0f) return@awaitEachGesture

                                val velocityTracker = VelocityTracker()
                                velocityTracker.addPosition(dragStart.uptimeMillis, dragStart.position)

                                isDragging = true
                                val cur = rubberBandY.value.coerceIn(0f, maxPullPx * 0.95f)
                                var rawDragY = if (cur < 0.5f) {
                                    initialOver
                                } else {
                                    ((cur * resistancePx) / (maxPullPx - cur)) + initialOver
                                }

                                val startEasedY = (maxPullPx * rawDragY) / (rawDragY + resistancePx)
                                scope.launch { rubberBandY.snapTo(startEasedY) }
                                armedForRegenerate = (startEasedY / maxPullPx) >= triggerFraction

                                val completed = verticalDrag(dragStart.id) { change ->
                                    velocityTracker.addPosition(change.uptimeMillis, change.position)
                                    val dy = change.positionChange().y
                                    rawDragY = (rawDragY + dy).coerceAtLeast(0f)
                                    if (rawDragY > 0f) {
                                        change.consume()
                                    }
                                    val easedY = (maxPullPx * rawDragY) / (rawDragY + resistancePx)
                                    val nowArmed = (easedY / maxPullPx) >= triggerFraction
                                    if (nowArmed && !armedForRegenerate) {
                                        view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                    }
                                    armedForRegenerate = nowArmed
                                    scope.launch { rubberBandY.snapTo(easedY) }
                                }

                                val shouldRegenerate = completed && armedForRegenerate
                                val pulledEnoughForRipple = rubberBandY.value > maxPullPx * 0.18f
                                val releaseVelocityY = (velocityTracker.calculateVelocity().y * 0.35f)
                                    .coerceIn(-1200f, 1200f)

                                isDragging = false
                                armedForRegenerate = false

                                if (shouldRegenerate) {
                                    val confirmConstant = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                                        HapticFeedbackConstants.CONFIRM
                                    } else {
                                        HapticFeedbackConstants.CLOCK_TICK
                                    }
                                    view.performHapticFeedback(confirmConstant)
                                    regenerate()
                                }

                                scope.launch {
                                    rubberBandY.animateTo(
                                        targetValue = 0f,
                                        initialVelocity = releaseVelocityY,
                                        animationSpec = iosGlideSpring,
                                    )
                                }
                                if (pulledEnoughForRipple) {
                                    scope.launch {
                                        rippleProgress.snapTo(0f)
                                        rippleProgress.animateTo(
                                            targetValue = 1f,
                                            animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing),
                                        )
                                    }
                                }
                            }
                        }
                        .padding(horizontal = if (isWideWindow) 28.dp else 16.dp, vertical = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    // Subtle expanding water-ripple ring on release (pure GPU Canvas, 0 frames at rest)
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val p = rippleProgress.value
                        if (p in 0.001f..0.999f) {
                            val center = Offset(size.width / 2f, size.height / 2f)
                            val maxRadius = max(size.width, size.height) * 0.62f
                            val fade = (1f - p) * (1f - p)
                            drawCircle(
                                color = AmpwGenColors.ToastYellow.copy(alpha = 0.24f * fade),
                                radius = maxRadius * p,
                                center = center,
                                style = Stroke(width = (2.8.dp.toPx() * (1f - p * 0.6f)).coerceAtLeast(1f)),
                            )
                        }
                    }

                    // Subtle starlight cue revealed in the space opened above the card while dragging
                    if (isDragging) {
                        Text(
                            text = if (armedForRegenerate) "\u2726 Release for new passphrase \u2726" else "\u2193 Pull to refresh",
                            fontFamily = AmpwGenMono,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = if (armedForRegenerate) AmpwGenColors.ToastYellow else AmpwGenColors.TextMuted,
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = 4.dp)
                                .graphicsLayer {
                                    val stretch = (rubberBandY.value / maxPullPx).coerceIn(0f, 1f)
                                    alpha = ((stretch - 0.08f) / 0.35f).coerceIn(0f, 1f)
                                    translationY = rubberBandY.value * 0.25f
                                    val cueScale = if (armedForRegenerate) 1.04f else 0.96f
                                    scaleX = cueScale
                                    scaleY = cueScale
                                },
                        )
                    }

                    // Main frosted generator panel — GPU-only transform (crisp text, zero recompositions during glide)
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = AmpwGenColors.Surface,
                        border = BorderStroke(
                            width = if (armedForRegenerate) 1.8.dp else 1.dp,
                            color = if (armedForRegenerate) AmpwGenColors.ToastYellow else AmpwGenColors.BorderSubtle,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 820.dp)
                            .graphicsLayer {
                                val y = rubberBandY.value
                                val stretch = (y / maxPullPx).coerceIn(0f, 1f)
                                val scale = 1f - (stretch * 0.015f)
                                translationY = y
                                scaleX = scale
                                scaleY = scale
                            },
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(if (isWideWindow) 24.dp else 18.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            // Passphrase output box
                            val outputHoverSource = remember { MutableInteractionSource() }
                            val isOutputHovered by outputHoverSource.collectIsHoveredAsState()

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isOutputHovered) AmpwGenColors.SurfaceHover else AmpwGenColors.SurfaceStrong,
                                border = BorderStroke(
                                    1.dp,
                                    if (isOutputHovered) AmpwGenColors.TextPrimary else AmpwGenColors.BorderStrong,
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 92.dp)
                                    .hoverable(outputHoverSource)
                                    .clickable { copyCurrentPassphrase() },
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 18.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    SelectionContainer {
                                        Text(
                                            text = passphrase,
                                            fontFamily = AmpwGenMono,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = when {
                                                passphrase.length > 42 -> 16.sp
                                                passphrase.length > 30 -> 19.sp
                                                else -> 22.sp
                                            },
                                            lineHeight = 28.sp,
                                            textAlign = TextAlign.Center,
                                            color = AmpwGenColors.TextPrimary,
                                        )
                                    }
                                }
                            }

                            // Inline copy confirmation toast
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 20.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (copyToastMessage.isNotEmpty()) {
                                    Text(
                                        text = copyToastMessage,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = AmpwGenColors.ToastYellow,
                                        textAlign = TextAlign.Center,
                                    )
                                }
                            }

                            // Primary & Secondary action buttons
                            if (isWideWindow) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    ActionButtons(
                                        modifier = Modifier.weight(1f),
                                        onNewPassphrase = {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            regenerate()
                                        },
                                        onCopy = { copyCurrentPassphrase() },
                                    )
                                }
                            } else {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    ActionButtons(
                                        modifier = Modifier.fillMaxWidth(),
                                        onNewPassphrase = {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            regenerate()
                                        },
                                        onCopy = { copyCurrentPassphrase() },
                                    )
                                }
                            }

                            HorizontalDivider(color = AmpwGenColors.BorderSubtle)

                            // Controls: Words slider + Separator selector
                            if (isWideWindow) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                                    verticalAlignment = Alignment.Top,
                                ) {
                                    WordsControl(
                                        wordCount = wordCount,
                                        onWordCountChange = { newCount ->
                                            if (newCount != wordCount) {
                                                wordCount = newCount
                                                regenerate(newCount = newCount)
                                            }
                                        },
                                        modifier = Modifier.weight(1.2f),
                                    )
                                    SeparatorControl(
                                        selectedOption = selectedOption,
                                        onSelect = { option ->
                                            selectedSeparatorMode = option.mode
                                            regenerate(newSep = option.mode)
                                        },
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            } else {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(16.dp),
                                ) {
                                    WordsControl(
                                        wordCount = wordCount,
                                        onWordCountChange = { newCount ->
                                            if (newCount != wordCount) {
                                                wordCount = newCount
                                                regenerate(newCount = newCount)
                                            }
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                    SeparatorControl(
                                        selectedOption = selectedOption,
                                        onSelect = { option ->
                                            selectedSeparatorMode = option.mode
                                            regenerate(newSep = option.mode)
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                }
                            }
                        }
                    }
                }

                // Rounded frosted footer card matching ampwgen browser extension
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = AmpwGenColors.Surface,
                    border = BorderStroke(1.dp, AmpwGenColors.BorderSubtle),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 820.dp)
                        .padding(horizontal = if (isWideWindow) 28.dp else 16.dp)
                        .padding(bottom = 12.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 11.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        FooterLink(
                            label = "\uD83C\uDF10 ampwgen.pwrusr.com",
                            onClick = { uriHandler.openUri("https://ampwgen.pwrusr.com") },
                        )
                        FooterLink(
                            label = "\uD83D\uDCBB GitHub",
                            onClick = { uriHandler.openUri("https://github.com/amatesi") },
                        )
                        FooterLink(
                            label = "\u2615 Support",
                            onClick = { uriHandler.openUri("https://ko-fi.com/amatesi") },
                        )
                    }
                }
            }
        }
    }

    if (showInfoSheet) {
        InfoBottomSheet(onDismiss = { showInfoSheet = false })
    }
}

@Composable
private fun FooterLink(
    label: String,
    onClick: () -> Unit,
) {
    Text(
        text = label,
        style = TextStyle(
            color = AmpwGenColors.TextPrimary,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            shadow = Shadow(
                color = Color(0x73000000),
                offset = Offset(0f, 1f),
                blurRadius = 2f,
            ),
        ),
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 2.dp),
    )
}

@Composable
private fun ActionButtons(
    modifier: Modifier,
    onNewPassphrase: () -> Unit,
    onCopy: () -> Unit,
) {
    val buttonTextStyle = TextStyle(
        color = AmpwGenColors.TextPrimary,
        fontSize = 16.sp,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = 0.3.sp,
        shadow = Shadow(
            color = Color(0x47000000),
            offset = Offset(0f, 1f),
            blurRadius = 2f,
        ),
    )

    val primaryInteraction = remember { MutableInteractionSource() }
    val isPrimaryHovered by primaryInteraction.collectIsHoveredAsState()
    val isPrimaryPressed by primaryInteraction.collectIsPressedAsState()

    Button(
        onClick = onNewPassphrase,
        interactionSource = primaryInteraction,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = when {
                isPrimaryPressed -> AmpwGenColors.AccentActive
                isPrimaryHovered -> AmpwGenColors.AccentHover
                else -> AmpwGenColors.Accent
            },
            contentColor = AmpwGenColors.TextPrimary,
        ),
        border = BorderStroke(
            2.dp,
            if (isPrimaryHovered || isPrimaryPressed) AmpwGenColors.TextPrimary else AmpwGenColors.AccentBorder,
        ),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        modifier = modifier
            .heightIn(min = 52.dp)
            .hoverable(primaryInteraction),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(9.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PlusVectorIcon(modifier = Modifier.size(18.dp))
            Text(text = "New passphrase", style = buttonTextStyle)
        }
    }

    val secondaryInteraction = remember { MutableInteractionSource() }
    val isSecondaryHovered by secondaryInteraction.collectIsHoveredAsState()
    val isSecondaryPressed by secondaryInteraction.collectIsPressedAsState()

    Button(
        onClick = onCopy,
        interactionSource = secondaryInteraction,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = when {
                isSecondaryPressed -> AmpwGenColors.AccentActive
                isSecondaryHovered -> AmpwGenColors.Accent
                else -> AmpwGenColors.AccentSoft
            },
            contentColor = AmpwGenColors.TextPrimary,
        ),
        border = BorderStroke(
            2.dp,
            if (isSecondaryHovered || isSecondaryPressed) AmpwGenColors.TextPrimary else AmpwGenColors.Accent,
        ),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        modifier = modifier
            .heightIn(min = 52.dp)
            .hoverable(secondaryInteraction),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(9.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CopyVectorIcon(modifier = Modifier.size(18.dp))
            Text(text = "Copy", style = buttonTextStyle)
        }
    }
}

@Composable
private fun PlusVectorIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val stroke = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val cx = size.width / 2f
        val cy = size.height / 2f
        val pad = size.width * 0.21f
        drawLine(Color.White, Offset(cx, pad), Offset(cx, size.height - pad), strokeWidth = stroke.width, cap = StrokeCap.Round)
        drawLine(Color.White, Offset(pad, cy), Offset(size.width - pad, cy), strokeWidth = stroke.width, cap = StrokeCap.Round)
    }
}

@Composable
private fun CopyVectorIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val s = size.width / 24f
        val stroke = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        // Front rounded square (x=9..20, y=9..20, rx=2)
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(9f * s, 9f * s),
            size = Size(11f * s, 11f * s),
            cornerRadius = CornerRadius(2f * s, 2f * s),
            style = stroke,
        )
        // Back overlapping sheet path: M5 15 H4 a2 2 0 0 1 -2 -2 V4 a2 2 0 0 1 2 -2 h9 a2 2 0 0 1 2 2 v1
        val backPath = Path().apply {
            moveTo(5f * s, 15f * s)
            lineTo(4f * s, 15f * s)
            quadraticTo(2f * s, 15f * s, 2f * s, 13f * s)
            lineTo(2f * s, 4f * s)
            quadraticTo(2f * s, 2f * s, 4f * s, 2f * s)
            lineTo(13f * s, 2f * s)
            quadraticTo(15f * s, 2f * s, 15f * s, 4f * s)
            lineTo(15f * s, 5f * s)
        }
        drawPath(path = backPath, color = Color.White, style = stroke)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WordsControl(
    wordCount: Int,
    onWordCountChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
        ) {
            Text(
                text = "Words",
                style = TextStyle(
                    color = AmpwGenColors.TextPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    shadow = Shadow(
                        color = Color(0x47000000),
                        offset = Offset(0f, 1f),
                        blurRadius = 2f,
                    ),
                ),
            )
            Text(
                text = wordCount.toString(),
                fontFamily = AmpwGenMono,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = AmpwGenColors.ToastYellow,
            )
        }

        // Tactile circular magenta thumb + rounded pill track matching ampwgen-web 1:1
        Slider(
            value = wordCount.toFloat(),
            onValueChange = {
                onWordCountChange(
                    it.roundToInt().coerceIn(PassphraseGenerator.MIN_WORDS, PassphraseGenerator.MAX_WORDS),
                )
            },
            valueRange = PassphraseGenerator.MIN_WORDS.toFloat()..PassphraseGenerator.MAX_WORDS.toFloat(),
            steps = PassphraseGenerator.MAX_WORDS - PassphraseGenerator.MIN_WORDS - 1,
            thumb = {
                Surface(
                    shape = CircleShape,
                    color = AmpwGenColors.Accent,
                    border = BorderStroke(3.dp, Color.White),
                    modifier = Modifier
                        .size(28.dp)
                        .shadow(4.dp, CircleShape),
                ) {}
            },
            track = {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0x47FFFFFF),
                    border = BorderStroke(1.dp, Color(0x40FFFFFF)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp),
                ) {}
            },
            modifier = Modifier.fillMaxWidth(),
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            for (n in PassphraseGenerator.MIN_WORDS..PassphraseGenerator.MAX_WORDS) {
                Text(
                    text = n.toString(),
                    fontFamily = AmpwGenMono,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = AmpwGenColors.TextMuted,
                )
            }
        }

        AnimatedVisibility(
            visible = wordCount <= 2,
            enter = expandVertically(animationSpec = tween(180)) + fadeIn(animationSpec = tween(180)),
            exit = shrinkVertically(animationSpec = tween(180)) + fadeOut(animationSpec = tween(180)),
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = AmpwGenColors.WarnBg,
                border = BorderStroke(1.dp, AmpwGenColors.WarnBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
            ) {
                Text(
                    text = "Short passphrase (1 to 2 words): fine for low-risk or MFA/passkey-protected accounts, not ideal standalone for high-value logins.",
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    color = AmpwGenColors.TextPrimary,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                )
            }
        }
    }
}

@Composable
private fun SeparatorControl(
    selectedOption: SeparatorOption,
    onSelect: (SeparatorOption) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = "Separator",
            style = TextStyle(
                color = AmpwGenColors.TextPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold,
                shadow = Shadow(
                    color = Color(0x47000000),
                    offset = Offset(0f, 1f),
                    blurRadius = 2f,
                ),
            ),
        )

        Box(modifier = Modifier.fillMaxWidth()) {
            Surface(
                onClick = { expanded = true },
                shape = RoundedCornerShape(8.dp),
                color = AmpwGenColors.DropdownBg,
                border = BorderStroke(1.dp, AmpwGenColors.BorderStrong),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 46.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = selectedOption.label,
                        fontFamily = AmpwGenMono,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = AmpwGenColors.DropdownText,
                    )
                    Text(
                        text = "\u25BE",
                        fontSize = 16.sp,
                        color = AmpwGenColors.DropdownText,
                    )
                }
            }

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                containerColor = AmpwGenColors.DropdownBg,
            ) {
                SeparatorOption.entries.forEach { option ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = option.label,
                                fontFamily = AmpwGenMono,
                                fontWeight = if (option == selectedOption) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 15.sp,
                                color = AmpwGenColors.DropdownText,
                            )
                        },
                        onClick = {
                            expanded = false
                            onSelect(option)
                        },
                    )
                }
            }
        }

        Text(
            text = "Appends a 4-digit number and 3 typeable symbols automatically.",
            fontSize = 13.sp,
            lineHeight = 18.sp,
            color = AmpwGenColors.TextMuted,
        )
    }
}

/**
 * Copies [text] to the Android clipboard.
 * On Android 13+ (API 33+), marks the clip as sensitive so the OS hides the passphrase from clipboard previews.
 * On Android 8.0–12 (API 26–32), performs a standard clipboard copy with zero compatibility issues.
 */
private fun copyToClipboard(context: Context, text: String): Boolean {
    return try {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText("ampwGEN passphrase", text)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            clip.description.extras = PersistableBundle().apply {
                putBoolean(ClipDescription.EXTRA_IS_SENSITIVE, true)
            }
        }
        clipboard.setPrimaryClip(clip)
        true
    } catch (_: Exception) {
        false
    }
}
