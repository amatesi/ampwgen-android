package com.ampwgen_android.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ampwgen_android.BuildConfig
import com.ampwgen_android.ui.theme.AmpwGenColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InfoBottomSheet(onDismiss: () -> Unit) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val uriHandler = LocalUriHandler.current

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = AmpwGenColors.SheetBg,
        contentColor = AmpwGenColors.TextPrimary,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = "Built for privacy and everyday typing",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = AmpwGenColors.TextPrimary,
            )

            PrincipleBlock(
                title = "100% local randomness",
                body = "Every word, digit, and symbol is selected directly on your device using Android's SecureRandom. Zero permissions, zero network calls, zero telemetry.",
            )

            PrincipleBlock(
                title = "7,776-word EFF-style list",
                body = "Capitalized dictionary words are paired with your chosen or random separator, a 4-digit number, and 3 easy-to-type trailing symbols.",
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Inspired by XKCD 936",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = AmpwGenColors.TextPrimary,
                )
                Text(
                    text = "Strong passphrases should be easy for humans to remember and type on any keyboard.",
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    color = AmpwGenColors.TextMuted,
                )
                Text(
                    text = "Learn more at xkcd.com/936",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = AmpwGenColors.ToastYellow,
                    textDecoration = TextDecoration.Underline,
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .clickable { uriHandler.openUri("https://xkcd.com/936/") },
                )
            }

            HorizontalDivider(color = AmpwGenColors.BorderSubtle)

            Text(
                text = "Get ampwGEN & support",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = AmpwGenColors.TextPrimary,
            )

            LinkRowCard(
                title = "ampwgen.pwrusr.com",
                description = "Official website, web generator & browser extensions",
                onClick = { uriHandler.openUri("https://ampwgen.pwrusr.com") },
            )

            LinkRowCard(
                title = "GitHub",
                description = "Inspect the open-source code and releases",
                onClick = { uriHandler.openUri("https://github.com/amatesi") },
            )

            LinkRowCard(
                title = "Ko-Fi",
                description = "Buy Andrea a coffee to support ampwGEN",
                onClick = { uriHandler.openUri("https://ko-fi.com/amatesi") },
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "ampwGEN v${BuildConfig.VERSION_NAME} \u00B7 Apache-2.0 \u00B7 \u00A9 2026 Andrea Matesi",
                fontSize = 13.sp,
                color = AmpwGenColors.TextMuted,
            )
        }
    }
}

@Composable
private fun PrincipleBlock(title: String, body: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = title,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = AmpwGenColors.TextPrimary,
        )
        Text(
            text = body,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            color = AmpwGenColors.TextMuted,
        )
    }
}

@Composable
private fun LinkRowCard(
    title: String,
    description: String,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = AmpwGenColors.SurfaceStrong,
        border = BorderStroke(1.dp, AmpwGenColors.BorderSubtle),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = AmpwGenColors.TextPrimary,
                )
                Text(
                    text = description,
                    fontSize = 13.sp,
                    color = AmpwGenColors.TextMuted,
                )
            }
            Text(
                text = "\u2197",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = AmpwGenColors.ToastYellow,
                modifier = Modifier.padding(start = 12.dp),
            )
        }
    }
}
