package com.ixeken.ulama.ui.components.detail

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ixeken.ulama.R
import com.ixeken.ulama.core.model.Match
import com.ixeken.ulama.core.model.ShootoutKick
import com.ixeken.ulama.core.model.ShootoutSummary
import com.ixeken.ulama.core.model.Team
import com.ixeken.ulama.ui.components.TeamColorText
import com.ixeken.ulama.ui.components.TeamCrestImage
import com.ixeken.ulama.ui.components.bounceClick
import com.ixeken.ulama.ui.theme.UlamaTheme

/**
 * Tarjeta dedicada de Material 3 Expressive para la tanda de penales.
 * Reutiliza el lenguaje de formas de racha (circulo verde para gol, diamante rojo para fallo)
 * mostrando la secuencia exacta por equipo y permitiendo expandir la lista oficial de cobradores.
 */
@Composable
fun MatchShootoutCard(
    shootout: ShootoutSummary,
    match: Match,
    homeColor: Color,
    awayColor: Color,
    modifier: Modifier = Modifier
) {
    if (shootout.homeKicks.isEmpty() && shootout.awayKicks.isEmpty()) return

    var expanded by rememberSaveable(match.id) { mutableStateOf(false) }
    val motion = UlamaTheme.motion
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 90f else 0f,
        animationSpec = motion.spatialSpec(),
        label = "ShootoutExpandChevron"
    )
    val interactionSource = remember { MutableInteractionSource() }
    val cardShape = UlamaTheme.shapes.card

    Surface(
        shape = cardShape,
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = UlamaTheme.borders.cardBorder,
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = UlamaTheme.dimensions.minTouchTarget)
            .bounceClick(enabled = true, interactionSource = interactionSource)
            .clip(cardShape)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(),
                onClick = { expanded = !expanded }
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(UlamaTheme.spacing.cardPadding)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = stringResource(R.string.shootout_card_title),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(UlamaTheme.spacing.extraSmall)
                ) {
                    Text(
                        text = stringResource(
                            if (expanded) R.string.shootout_tap_to_collapse else R.string.shootout_tap_to_expand
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Icon(
                        painter = painterResource(R.drawable.ic_chevron_right),
                        contentDescription = stringResource(R.string.cd_shootout_expand),
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .size(UlamaTheme.dimensions.iconSmall)
                            .graphicsLayer { rotationZ = chevronRotation }
                    )
                }
            }

            Spacer(modifier = Modifier.height(UlamaTheme.spacing.medium))

            ShootoutTeamRow(
                team = match.homeTeam,
                kicks = shootout.homeKicks,
                shootoutScore = match.homeTeam.shootoutScore ?: shootout.homeKicks.count { it.didScore },
                isLoser = match.isHomeLoser,
                teamColor = homeColor
            )

            Spacer(modifier = Modifier.height(UlamaTheme.spacing.small))

            ShootoutTeamRow(
                team = match.awayTeam,
                kicks = shootout.awayKicks,
                shootoutScore = match.awayTeam.shootoutScore ?: shootout.awayKicks.count { it.didScore },
                isLoser = match.isAwayLoser,
                teamColor = awayColor
            )

            AnimatedVisibility(
                visible = expanded,
                enter = fadeIn(animationSpec = motion.effectsSpec()) + expandVertically(animationSpec = motion.spatialSpec()),
                exit = fadeOut(animationSpec = motion.effectsSpec()) + shrinkVertically(animationSpec = motion.spatialSpec())
            ) {
                ShootoutKickersBreakdown(
                    homeKicks = shootout.homeKicks,
                    awayKicks = shootout.awayKicks,
                    homeTeam = match.homeTeam,
                    awayTeam = match.awayTeam,
                    homeColor = homeColor,
                    awayColor = awayColor
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ShootoutTeamRow(
    team: Team,
    kicks: List<ShootoutKick>,
    shootoutScore: Int,
    isLoser: Boolean,
    teamColor: Color
) {
    val isDark = UlamaTheme.isDark
    val logoUrl = remember(team.id, isDark) { team.getLogoUrl(isDark) }
    val scoredLabel = stringResource(R.string.shootout_kick_scored)
    val missedLabel = stringResource(R.string.shootout_kick_missed)
    val summaryDescription = remember(team.shortName, kicks, scoredLabel, missedLabel) {
        val sequence = kicks.joinToString(", ") { kick ->
            val outcome = if (kick.didScore) scoredLabel else missedLabel
            "${kick.shotNumber} ${kick.playerName} $outcome"
        }
        "${team.shortName.ifBlank { team.name }}: $sequence"
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {
                contentDescription = summaryDescription
            }
    ) {
        TeamCrestImage(
            logoUrl = logoUrl,
            teamName = team.name,
            abbreviation = team.abbreviation,
            teamId = team.id,
            showMonogram = false,
            contentDescription = null,
            modifier = Modifier.size(UlamaTheme.dimensions.crestSmall)
        )

        Spacer(modifier = Modifier.width(UlamaTheme.spacing.small))

        TeamColorText(
            text = team.abbreviation.ifBlank { team.shortName.take(3) },
            color = teamColor,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.widthIn(min = 38.dp)
        )

        Spacer(modifier = Modifier.width(UlamaTheme.spacing.small))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(UlamaTheme.spacing.extraSmall),
            verticalArrangement = Arrangement.spacedBy(UlamaTheme.spacing.extraSmall),
            modifier = Modifier.weight(1f)
        ) {
            kicks.forEach { kick ->
                ShootoutKickMarker(
                    shotNumber = kick.shotNumber,
                    didScore = kick.didScore
                )
            }
        }

        Spacer(modifier = Modifier.width(UlamaTheme.spacing.small))

        Text(
            text = shootoutScore.toString(),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Black,
            color = if (isLoser) {
                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.42f)
            } else {
                MaterialTheme.colorScheme.primary
            },
            textAlign = TextAlign.End
        )
    }
}

@Composable
private fun ShootoutKickMarker(
    shotNumber: Int,
    didScore: Boolean,
    modifier: Modifier = Modifier
) {
    val shape = if (didScore) CircleShape else CutCornerShape(50)
    val color = if (didScore) UlamaTheme.colors.formWin else UlamaTheme.colors.formLoss

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(UlamaTheme.dimensions.shootoutMarkerSize)
            .clip(shape)
            .background(color)
    ) {
        Text(
            text = shotNumber.toString(),
            fontSize = 10.sp,
            lineHeight = 10.sp,
            fontWeight = FontWeight.Bold,
            color = UlamaTheme.colors.formContent
        )
    }
}

@Composable
private fun ShootoutKickersBreakdown(
    homeKicks: List<ShootoutKick>,
    awayKicks: List<ShootoutKick>,
    homeTeam: Team,
    awayTeam: Team,
    homeColor: Color,
    awayColor: Color
) {
    val rounds = maxOf(homeKicks.size, awayKicks.size)
    if (rounds == 0) return

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = UlamaTheme.spacing.medium)
    ) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
        Spacer(modifier = Modifier.height(UlamaTheme.spacing.small))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            TeamColorText(
                text = homeTeam.shortName.ifBlank { homeTeam.name },
                color = homeColor,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.End,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(44.dp))
            TeamColorText(
                text = awayTeam.shortName.ifBlank { awayTeam.name },
                color = awayColor,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Start,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(UlamaTheme.spacing.extraSmall))

        Column(verticalArrangement = Arrangement.spacedBy(UlamaTheme.spacing.extraSmall)) {
            for (index in 0 until rounds) {
                val homeKick = homeKicks.getOrNull(index)
                val awayKick = awayKicks.getOrNull(index)
                val roundNumber = homeKick?.shotNumber ?: awayKick?.shotNumber ?: (index + 1)

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    ShootoutKickerCell(
                        kick = homeKick,
                        alignEnd = true,
                        modifier = Modifier.weight(1f)
                    )

                    Text(
                        text = stringResource(R.string.shootout_round_format, roundNumber),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.width(44.dp)
                    )

                    ShootoutKickerCell(
                        kick = awayKick,
                        alignEnd = false,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun ShootoutKickerCell(
    kick: ShootoutKick?,
    alignEnd: Boolean,
    modifier: Modifier = Modifier
) {
    if (kick == null) {
        Spacer(modifier = modifier)
        return
    }

    val indicatorShape = if (kick.didScore) CircleShape else CutCornerShape(50)
    val indicatorColor = if (kick.didScore) UlamaTheme.colors.formWin else UlamaTheme.colors.formLoss

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = if (alignEnd) Arrangement.End else Arrangement.Start,
        modifier = modifier
    ) {
        if (alignEnd) {
            Text(
                text = kick.playerName,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = if (kick.didScore) 0.9f else 0.65f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.End,
                modifier = Modifier.weight(1f, fill = false)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(indicatorShape)
                    .background(indicatorColor)
            )
        } else {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(indicatorShape)
                    .background(indicatorColor)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = kick.playerName,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = if (kick.didScore) 0.9f else 0.65f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Start,
                modifier = Modifier.weight(1f, fill = false)
            )
        }
    }
}
