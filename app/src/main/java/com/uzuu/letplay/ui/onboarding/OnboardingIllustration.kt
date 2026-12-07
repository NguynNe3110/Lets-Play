package com.uzuu.letplay.ui.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.uzuu.letplay.resources.R
import com.uzuu.letplay.resources.theme.LetsPlayThemeTokens

// Illustrative examples from Flutter onboarding; never room or account data.
@Composable
internal fun OnboardingIllustration(index: Int) {
    val colors = MaterialTheme.colorScheme
    val background = when (index) {
        0 -> colors.primary
        1 -> LetsPlayThemeTokens.colors.paleGreen
        else -> LetsPlayThemeTokens.colors.peach
    }
    Surface(
        modifier = Modifier.fillMaxWidth().widthIn(max = 360.dp),
        color = background,
        shape = RoundedCornerShape(24.dp)
    ) {
        when (index) {
            0 -> InviteIllustration()
            1 -> PlanningIllustration()
            else -> AlbumIllustration()
        }
    }
}

@Composable
private fun InviteIllustration() {
    Column(Modifier.padding(24.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(painterResource(R.drawable.ic_keo_users), null, Modifier.size(22.dp), tint = MaterialTheme.colorScheme.onPrimary)
            Text(
                stringResource(R.string.onboarding_example_label),
                color = MaterialTheme.colorScheme.onPrimary,
                style = MaterialTheme.typography.labelLarge
            )
        }
        Spacer(Modifier.height(24.dp))
        Text(
            stringResource(R.string.onboarding_example_title),
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onPrimary
        )
        Spacer(Modifier.height(22.dp))
        Surface(color = LetsPlayThemeTokens.colors.paper, shape = RoundedCornerShape(14.dp)) {
            Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    stringResource(R.string.onboarding_example_code),
                    Modifier.weight(1f),
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Icon(painterResource(R.drawable.ic_keo_link), null, tint = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
private fun PlanningIllustration() {
    Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
        Text(
            stringResource(R.string.onboarding_example_choose),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("18:30", "19:00", "19:30").forEachIndexed { index, time ->
                Surface(
                    Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    color = if (index == 1) MaterialTheme.colorScheme.primary else LetsPlayThemeTokens.colors.paper
                ) {
                    Box(Modifier.padding(vertical = 15.dp), contentAlignment = Alignment.Center) { Text(time) }
                }
            }
        }
        Text(stringResource(R.string.onboarding_example_time), style = MaterialTheme.typography.bodyMedium)
        Text(stringResource(R.string.onboarding_example_split), style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun AlbumIllustration() {
    Column(Modifier.padding(24.dp)) {
        Text(stringResource(R.string.onboarding_example_album), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(16.dp))
        repeat(3) { row ->
            Row {
                repeat(7) { column ->
                    val day = row * 7 + column + 1
                    val highlighted = day in listOf(5, 12, 20)
                    Box(
                        Modifier.weight(1f).aspectRatio(1f).padding(2.dp)
                            .background(
                                if (highlighted) MaterialTheme.colorScheme.primary else LetsPlayThemeTokens.colors.paper,
                                RoundedCornerShape(8.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (highlighted) {
                            Icon(
                                painterResource(R.drawable.ic_keo_camera),
                                null,
                                Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.onPrimary
                            )
                        } else {
                            Text(day.toString(), style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        Text(stringResource(R.string.onboarding_example_memories), style = MaterialTheme.typography.bodyMedium)
    }
}
