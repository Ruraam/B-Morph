package com.ruraam.bmorph.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ruraam.bmorph.BuildConfig
import com.ruraam.bmorph.R
import com.ruraam.bmorph.core.AppIdentity
import com.ruraam.bmorph.core.SearchText
import com.ruraam.bmorph.ui.theme.BMorphTheme

const val PHASE0_SCREEN_TAG = "phase0-screen"
const val PHASE0_TITLE_TAG = "phase0-title"
const val SAMPLE_INPUT_TAG = "sample-input"
const val NORMALIZED_OUTPUT_TAG = "normalized-output"

@Composable
fun Phase0Screen(modifier: Modifier = Modifier) {
    var sampleLabel by rememberSaveable { mutableStateOf("Café au lait") }
    val normalizedLabel = remember(sampleLabel) { SearchText.normalize(sampleLabel) }
    val matchesCafe = remember(sampleLabel) { SearchText.matches("cafe", sampleLabel) }

    Surface(
        modifier = modifier
            .fillMaxSize()
            .testTag(PHASE0_SCREEN_TAG),
        color = MaterialTheme.colorScheme.background,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Header()
            StatusCard()
            DiagnosticCard(
                sampleLabel = sampleLabel,
                normalizedLabel = normalizedLabel,
                matchesCafe = matchesCafe,
                onSampleLabelChange = { sampleLabel = it },
            )
            Footer()
        }
    }
}

@Composable
private fun Header() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "B",
                color = MaterialTheme.colorScheme.onPrimary,
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = stringResource(R.string.app_name),
                modifier = Modifier.testTag(PHASE0_TITLE_TAG),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = stringResource(R.string.phase0_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun StatusCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(R.string.phase0_phase_badge),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = stringResource(R.string.phase0_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
            )
            HorizontalDivider()
            StatusLine(stringResource(R.string.phase0_status_launcher))
            StatusLine(stringResource(R.string.phase0_status_network))
            StatusLine(stringResource(R.string.phase0_status_license))
        }
    }
}

@Composable
private fun StatusLine(text: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary),
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun DiagnosticCard(
    sampleLabel: String,
    normalizedLabel: String,
    matchesCafe: Boolean,
    onSampleLabelChange: (String) -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
        ),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(R.string.phase0_diagnostic_heading),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = stringResource(R.string.phase0_diagnostic_body),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            OutlinedTextField(
                value = sampleLabel,
                onValueChange = onSampleLabelChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(SAMPLE_INPUT_TAG),
                label = { Text(stringResource(R.string.phase0_sample_label)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            )
            DiagnosticValue(
                label = stringResource(R.string.phase0_normalized_label),
                value = normalizedLabel.ifEmpty { "∅" },
                testTag = NORMALIZED_OUTPUT_TAG,
            )
            DiagnosticValue(
                label = stringResource(R.string.phase0_match_label),
                value = stringResource(
                    if (matchesCafe) R.string.phase0_match_yes else R.string.phase0_match_no,
                ),
            )
        }
    }
}

@Composable
private fun DiagnosticValue(label: String, value: String, testTag: String? = null) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            modifier = if (testTag != null) Modifier.testTag(testTag) else Modifier,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.End,
        )
    }
}

@Composable
private fun Footer() {
    Spacer(modifier = Modifier.height(4.dp))
    Text(
        text = stringResource(
            R.string.phase0_footer,
            BuildConfig.APPLICATION_ID,
            BuildConfig.VERSION_NAME,
            AppIdentity.MIN_SDK,
            AppIdentity.TARGET_SDK,
        ),
        modifier = Modifier.fillMaxWidth(),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
    )
}

@Suppress("UnusedPrivateMember")
@Preview(showBackground = true)
@Composable
private fun Phase0ScreenPreview() {
    BMorphTheme {
        Phase0Screen()
    }
}
