package com.ampwgen_android.ui

import android.content.ClipData
import android.content.ClipDescription
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import android.os.PersistableBundle
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
import kotlin.math.max
import kotlin.math.roundToInt

@Composable
fun AmpwGenScreen(generator: PassphraseGenerator) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current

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

                        Surface(
                            onClick = { showInfoSheet = true },
                            shape = CircleShape,
                            color = AmpwGenColors.Surface,
                            border = BorderStroke(1.dp, AmpwGenColors.BorderSubtle),
                            modifier = Modifier
                                .size(40.dp)
                                .semantics { contentDescription = "About ampwGEN and links" },
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "i",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AmpwGenColors.TextPrimary,
                                )
                            }
                        }
                    }

                    // Optional quote pill (mobile tap alternative to desktop logo hover)
                    activeQuote?.let { quote ->
                        Surface(
                            onClick = { activeQuote = null },
                            shape = RoundedCornerShape(10.dp),
                            color = AmpwGenColors.SurfaceStrong,
                            border = BorderStroke(1.dp, AmpwGenColors.BorderSubtle),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = quote,
                                fontSize = 13.sp,
                                lineHeight = 18.sp,
                                color = AmpwGenColors.ToastYellow,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            )
                        }
                    }
                }

                // Centered generator stage — fits cleanly in viewport (zero scroll on phones, native overscroll feel)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = if (isWideWindow) 28.dp else 16.dp, vertical = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    // Main frosted generator panel
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = AmpwGenColors.Surface,
                        border = BorderStroke(1.dp, AmpwGenColors.BorderSubtle),
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 820.dp),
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

                // ampwgen-web style full-width footer bar
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(AmpwGenColors.SurfaceStrong),
                ) {
                    HorizontalDivider(color = AmpwGenColors.BorderSubtle)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "100% local",
                            fontFamily = AmpwGenMono,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = AmpwGenColors.TextMuted,
                        )
                        Text(
                            text = "|",
                            fontFamily = AmpwGenMono,
                            fontSize = 12.sp,
                            color = AmpwGenColors.BorderStrong,
                        )
                        Text(
                            text = "Zero Permissions",
                            fontFamily = AmpwGenMono,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = AmpwGenColors.TextMuted,
                        )
                        Text(
                            text = "|",
                            fontFamily = AmpwGenMono,
                            fontSize = 12.sp,
                            color = AmpwGenColors.BorderStrong,
                        )
                        Text(
                            text = "SecureRandom",
                            fontFamily = AmpwGenMono,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = AmpwGenColors.TextMuted,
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
private fun ActionButtons(
    modifier: Modifier,
    onNewPassphrase: () -> Unit,
    onCopy: () -> Unit,
) {
    val primaryHover = remember { MutableInteractionSource() }
    val isPrimaryHovered by primaryHover.collectIsHoveredAsState()

    Button(
        onClick = onNewPassphrase,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isPrimaryHovered) AmpwGenColors.AccentHover else AmpwGenColors.Accent,
            contentColor = AmpwGenColors.TextPrimary,
        ),
        border = BorderStroke(
            2.dp,
            if (isPrimaryHovered) AmpwGenColors.TextPrimary else AmpwGenColors.AccentBorder,
        ),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        modifier = modifier
            .heightIn(min = 52.dp)
            .hoverable(primaryHover),
    ) {
        Text(
            text = "+  New passphrase",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.3.sp,
        )
    }

    val secondaryHover = remember { MutableInteractionSource() }
    val isSecondaryHovered by secondaryHover.collectIsHoveredAsState()

    Button(
        onClick = onCopy,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isSecondaryHovered) AmpwGenColors.Accent else AmpwGenColors.AccentSoft,
            contentColor = AmpwGenColors.TextPrimary,
        ),
        border = BorderStroke(
            2.dp,
            if (isSecondaryHovered) AmpwGenColors.TextPrimary else AmpwGenColors.Accent,
        ),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        modifier = modifier
            .heightIn(min = 52.dp)
            .hoverable(secondaryHover),
    ) {
        Text(
            text = "Copy",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.3.sp,
        )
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
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = AmpwGenColors.TextPrimary,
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

        if (wordCount <= 2) {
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
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = AmpwGenColors.TextPrimary,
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
