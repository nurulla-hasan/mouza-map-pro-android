package com.mouzamappro.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.mouzamappro.core.common.CoreCommonInfo
import com.mouzamappro.core.designsystem.component.MmpBadge
import com.mouzamappro.core.designsystem.component.MmpBadgeVariant
import com.mouzamappro.core.designsystem.component.MmpLogo
import com.mouzamappro.core.designsystem.component.MmpLogoSize
import com.mouzamappro.core.designsystem.component.MmpScreenScaffold
import com.mouzamappro.core.designsystem.component.MmpTopBar
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme
import dagger.hilt.android.AndroidEntryPoint

/** Main entry activity hosting the Compose UI for Mouza Map Pro. */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MmpTheme {
                MouzaMapProPlaceholderScreen()
            }
        }
    }
}

@Composable
private fun MouzaMapProPlaceholderScreen(modifier: Modifier = Modifier) {
    MmpScreenScaffold(
        modifier = modifier,
        topBar = {
            MmpTopBar(
                title = "",
                leadingContent = {
                    MmpLogo(size = MmpLogoSize.Small)
                },
                actions = {
                    MmpBadge(
                        text = "v2.0",
                        variant = MmpBadgeVariant.Pro,
                    )
                },
            )
        },
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(MmpSpacing.md, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            MmpLogo(
                size = MmpLogoSize.Large,
                showTagline = true,
            )
            Text(
                text = "${CoreCommonInfo.APP_NAME_BN} ডিজাইন সিস্টেম প্রস্তুত",
                style = MmpTheme.typography.bodyLarge,
                color = MmpTheme.colors.mutedForeground,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Preview(name = "Main Placeholder - Light", showBackground = true)
@Composable
private fun MouzaMapProPlaceholderLightPreview() {
    MmpTheme(darkTheme = false) {
        MouzaMapProPlaceholderScreen()
    }
}

@Preview(name = "Main Placeholder - Dark", showBackground = true)
@Composable
private fun MouzaMapProPlaceholderDarkPreview() {
    MmpTheme(darkTheme = true) {
        MouzaMapProPlaceholderScreen()
    }
}
