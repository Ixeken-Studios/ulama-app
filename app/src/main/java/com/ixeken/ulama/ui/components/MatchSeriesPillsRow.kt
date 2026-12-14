package com.ixeken.ulama.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ixeken.ulama.R
import com.ixeken.ulama.core.model.Match
import com.ixeken.ulama.core.model.MatchState
import com.ixeken.ulama.ui.theme.RadiusPill
import com.ixeken.ulama.ui.theme.UlamaTheme

/**
 * Fila centrada a ancho completo para mostrar el marcador global acumulado y el tanteo de penales.
 * Cuando coexisten ambos datos los une en una capsula conectada Material 3 Expressive con
 * esquinas internas suaves evitando amontonamiento en la columna central estrecha.
 */
@Composable
fun MatchSeriesPillsRow(
    match: Match,
    useFullLabels: Boolean,
    modifier: Modifier = Modifier
) {
    val homeShootout = match.homeTeam.shootoutScore
    val awayShootout = match.awayTeam.shootoutScore
    val showShootout = homeShootout != null && awayShootout != null && (
        match.status.state == MatchState.FINISHED ||
            (match.status.state == MatchState.LIVE && match.status.isShootout)
        )
    val showAggregate = match.isAggregateActive

    if (!showShootout && !showAggregate) return

    val innerRadius = UlamaTheme.shapes.cardConnectedInnerRadius
    val leftConnectedShape = remember(innerRadius) {
        RoundedCornerShape(
            topStart = RadiusPill,
            bottomStart = RadiusPill,
            topEnd = innerRadius,
            bottomEnd = innerRadius
        )
    }
    val rightConnectedShape = remember(innerRadius) {
        RoundedCornerShape(
            topStart = innerRadius,
            bottomStart = innerRadius,
            topEnd = RadiusPill,
            bottomEnd = RadiusPill
        )
    }

    val isConnectedPair = showAggregate && showShootout
    val aggregateShape = if (isConnectedPair) leftConnectedShape else CircleShape
    val shootoutShape = if (isConnectedPair) rightConnectedShape else CircleShape

    Row(
        horizontalArrangement = Arrangement.spacedBy(UlamaTheme.spacing.matrixGap, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
    ) {
        if (showAggregate) {
            val aggregateText = stringResource(
                id = if (useFullLabels || !showShootout) {
                    R.string.match_aggregate_full
                } else {
                    R.string.match_aggregate_pill
                },
                match.aggregateHomeScore ?: 0,
                match.aggregateAwayScore ?: 0
            )
            SeriesScorePill(
                text = aggregateText,
                shape = aggregateShape,
                containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                borderColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)
            )
        }

        if (showShootout) {
            val shootoutText = stringResource(
                id = if (useFullLabels) {
                    R.string.match_penalties_full
                } else {
                    R.string.match_penalties_compact
                },
                homeShootout,
                awayShootout
            )
            SeriesScorePill(
                text = shootoutText,
                shape = shootoutShape,
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                contentColor = MaterialTheme.colorScheme.primary,
                borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
            )
        }
    }
}

@Composable
private fun SeriesScorePill(
    text: String,
    shape: Shape,
    containerColor: Color,
    contentColor: Color,
    borderColor: Color
) {
    Surface(
        shape = shape,
        color = containerColor,
        border = BorderStroke(UlamaTheme.dimensions.borderThin, borderColor),
        modifier = Modifier.clip(shape)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
        )
    }
}
