package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CellTower
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.DataUsage
import androidx.compose.material.icons.outlined.SimCard
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ActiveSubscriptionEntity
import com.example.data.BeneficiaryEntity
import com.example.data.Carrier
import com.example.ui.NamamanshiUiState
import com.example.ui.components.formatDataSize
import com.example.ui.components.formatDaysRemaining
import com.example.ui.components.formatNgn
import com.example.ui.components.getCarrierStyle
import com.example.ui.theme.DeepTeal
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.MintAccent
import com.example.ui.theme.MintGlow
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.WarmAmber

@Composable
fun HomeScreen(
    uiState: NamamanshiUiState,
    onSelectCarrier: (String) -> Unit,
    onOpenPlans: () -> Unit,
    onOpenTopUp: () -> Unit,
    onOpenBeneficiaries: () -> Unit,
    onAddBeneficiary: () -> Unit,
    onQuickSubBeneficiary: (BeneficiaryEntity) -> Unit,
    onLogUsage: (ActiveSubscriptionEntity) -> Unit,
    onToggleAutoRenew: (ActiveSubscriptionEntity) -> Unit,
    onRenewSubscription: (ActiveSubscriptionEntity) -> Unit,
    onDeleteSubscription: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            HeroDashboardCard(
                uiState = uiState,
                onOpenTopUp = onOpenTopUp,
                onOpenPlans = onOpenPlans,
                modifier = Modifier.widthIn(max = 680.dp)
            )
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = stringResource(R.string.home_carriers_section),
                    style = MaterialTheme.typography.titleMedium
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Carrier.entries.forEach { carrier ->
                        val count = uiState.plans.count {
                            it.carrier.equals(carrier.displayName, ignoreCase = true)
                        }
                        CarrierTile(
                            carrier = carrier,
                            planCount = count,
                            onClick = { onSelectCarrier(carrier.displayName) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.home_saved_numbers_section),
                        style = MaterialTheme.typography.titleMedium
                    )
                    TextButton(
                        onClick = onOpenBeneficiaries,
                        modifier = Modifier.testTag("view_all_numbers_button")
                    ) {
                        Text(stringResource(R.string.home_view_all))
                    }
                }

                if (uiState.beneficiaries.isEmpty()) {
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 1.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = stringResource(R.string.home_empty_numbers_hint),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f).padding(end = 12.dp)
                            )
                            FilledTonalButton(
                                onClick = onAddBeneficiary,
                                modifier = Modifier.testTag("home_add_number_button")
                            ) {
                                Icon(
                                    Icons.Default.PersonAdd,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(stringResource(R.string.home_add_number_cta))
                            }
                        }
                    }
                } else {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(uiState.beneficiaries, key = { it.id }) { beneficiary ->
                            QuickBeneficiaryCard(
                                beneficiary = beneficiary,
                                onClick = { onQuickSubBeneficiary(beneficiary) }
                            )
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.home_active_subs_section),
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = stringResource(
                        R.string.home_active_plans_count,
                        uiState.activeSubscriptions.count { it.status != "EXPIRED" }
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        if (uiState.activeSubscriptions.isEmpty()) {
            item {
                EmptySubscriptionsCard(
                    onBrowsePlans = onOpenPlans,
                    modifier = Modifier.widthIn(max = 680.dp)
                )
            }
        } else {
            items(uiState.activeSubscriptions, key = { it.id }) { subscription ->
                AnimatedVisibility(
                    visible = true,
                    enter = fadeIn(animationSpec = spring())
                ) {
                    ActiveSubscriptionCard(
                        subscription = subscription,
                        onLogUsage = { onLogUsage(subscription) },
                        onToggleAutoRenew = { onToggleAutoRenew(subscription) },
                        onRenew = { onRenewSubscription(subscription) },
                        onDelete = { onDeleteSubscription(subscription.id) },
                        modifier = Modifier.widthIn(max = 680.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroDashboardCard(
    uiState: NamamanshiUiState,
    onOpenTopUp: () -> Unit,
    onOpenPlans: () -> Unit,
    modifier: Modifier = Modifier
) {
    val budget = uiState.ledger.monthlyBudgetNgn.coerceAtLeast(1)
    val spendProgress = (uiState.monthlySubSpendNgn.toFloat() / budget.toFloat()).coerceIn(0f, 1f)

    Card(
        shape = MaterialTheme.shapes.extraLarge,
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(id = R.drawable.img_hero_data_wave),
                contentDescription = stringResource(R.string.hero_banner_desc),
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                DeepTeal.copy(alpha = 0.86f),
                                Color(0xFF041C19).copy(alpha = 0.92f)
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.home_brand_title),
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White
                        )
                        Text(
                            text = stringResource(R.string.home_brand_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MintGlow.copy(alpha = 0.85f)
                        )
                    }
                    Surface(
                        color = MintAccent.copy(alpha = 0.2f),
                        shape = MaterialTheme.shapes.small
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.DataUsage,
                                contentDescription = null,
                                tint = MintGlow,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = formatDataSize(uiState.totalRemainingMb),
                                style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMono),
                                color = MintGlow
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = stringResource(R.string.home_data_credit_label),
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.72f)
                    )
                    Text(
                        text = formatNgn(uiState.ledger.availableCreditNgn),
                        style = MaterialTheme.typography.displaySmall.copy(fontFamily = JetBrainsMono),
                        color = Color.White
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${stringResource(R.string.home_monthly_spend_label)}: ${formatNgn(uiState.monthlySubSpendNgn)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                        Text(
                            text = "Target ${formatNgn(uiState.ledger.monthlyBudgetNgn)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = WarmAmber
                        )
                    }
                    LinearProgressIndicator(
                        progress = { spendProgress },
                        color = MintAccent,
                        trackColor = Color.White.copy(alpha = 0.16f),
                        strokeCap = StrokeCap.Round,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onOpenPlans,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MintAccent,
                            contentColor = DeepTeal
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("hero_new_sub_button")
                    ) {
                        Icon(Icons.Default.Bolt, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.home_new_sub), fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = onOpenTopUp,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("hero_top_up_button")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.home_top_up_credit))
                    }
                }
            }
        }
    }
}

@Composable
private fun CarrierTile(
    carrier: Carrier,
    planCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val style = getCarrierStyle(carrier.displayName)
    ElevatedCard(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        modifier = modifier.testTag("carrier_tile_${carrier.badgeCode.lowercase()}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(style.containerColor),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = carrier.badgeCode,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = style.contentColor
                )
            }
            Text(
                text = carrier.displayName,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "$planCount plans",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun QuickBeneficiaryCard(
    beneficiary: BeneficiaryEntity,
    onClick: () -> Unit
) {
    val style = getCarrierStyle(beneficiary.carrier)
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        modifier = Modifier
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
            .testTag("quick_beneficiary_${beneficiary.id}")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(style.containerColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.SimCard,
                    contentDescription = null,
                    tint = style.contentColor,
                    modifier = Modifier.size(18.dp)
                )
            }
            Column {
                Text(
                    text = beneficiary.label,
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${beneficiary.phoneNumber} • ${beneficiary.carrier}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun EmptySubscriptionsCard(
    onBrowsePlans: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(56.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.CellTower,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
            Text(
                text = stringResource(R.string.home_empty_subs_title),
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = stringResource(R.string.home_empty_subs_body),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(4.dp))
            Button(
                onClick = onBrowsePlans,
                modifier = Modifier
                    .height(48.dp)
                    .testTag("empty_browse_plans_button")
            ) {
                Text(stringResource(R.string.home_browse_plans_cta))
            }
        }
    }
}

@Composable
private fun ActiveSubscriptionCard(
    subscription: ActiveSubscriptionEntity,
    onLogUsage: () -> Unit,
    onToggleAutoRenew: () -> Unit,
    onRenew: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val style = getCarrierStyle(subscription.carrier)
    val remainingMb = (subscription.totalDataMb - subscription.usedDataMb).coerceAtLeast(0)
    val progress = (remainingMb.toFloat() / subscription.totalDataMb.coerceAtLeast(1).toFloat())
        .coerceIn(0f, 1f)
    val statusColor = when (subscription.status) {
        "EXPIRED" -> StatusError
        "LOW_DATA" -> StatusWarning
        else -> StatusSuccess
    }

    ElevatedCard(
        shape = MaterialTheme.shapes.large,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = style.containerColor,
                        shape = MaterialTheme.shapes.extraSmall
                    ) {
                        Text(
                            text = subscription.carrier,
                            color = style.contentColor,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Column {
                        Text(
                            text = subscription.planName,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "${subscription.recipientLabel} (${subscription.phoneNumber})",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = stringResource(R.string.sub_delete_desc),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${formatDataSize(remainingMb)} left of ${formatDataSize(subscription.totalDataMb)}",
                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMono),
                    color = statusColor
                )
                Text(
                    text = formatDaysRemaining(subscription.expiryMillis),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            LinearProgressIndicator(
                progress = { progress },
                color = statusColor,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                strokeCap = StrokeCap.Round,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onLogUsage,
                    enabled = remainingMb > 0,
                    modifier = Modifier.height(48.dp)
                ) {
                    Text(stringResource(R.string.sub_log_usage))
                }
                FilledTonalButton(
                    onClick = onRenew,
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(stringResource(R.string.sub_renew_cta))
                }
                Spacer(Modifier.weight(1f))
                IconButton(onClick = onToggleAutoRenew) {
                    Icon(
                        imageVector = Icons.Default.Autorenew,
                        contentDescription = if (subscription.autoRenew) {
                            stringResource(R.string.sub_auto_renew_on)
                        } else {
                            stringResource(R.string.sub_auto_renew_off)
                        },
                        tint = if (subscription.autoRenew) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                        }
                    )
                }
            }
        }
    }
}
