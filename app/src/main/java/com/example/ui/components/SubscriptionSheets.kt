package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Dialpad
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.SimCard
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BeneficiaryEntity
import com.example.data.Carrier
import com.example.data.DataPlanEntity
import com.example.data.TransactionEntity
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusWarning

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubscribeBottomSheet(
    plan: DataPlanEntity,
    beneficiaries: List<BeneficiaryEntity>,
    availableCreditNgn: Int,
    initialPhone: String,
    initialLabel: String,
    onDismiss: () -> Unit,
    onConfirm: (
        phoneNumber: String,
        recipientLabel: String,
        autoRenew: Boolean,
        saveToBeneficiaries: Boolean,
        deductFromAllowance: Boolean
    ) -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var phone by remember(plan.id, initialPhone) { mutableStateOf(initialPhone) }
    var label by remember(plan.id, initialLabel) { mutableStateOf(initialLabel) }
    var saveNumber by remember { mutableStateOf(initialPhone.isBlank()) }
    var autoRenew by remember { mutableStateOf(false) }
    var deductCredit by remember { mutableStateOf(availableCreditNgn >= plan.priceNgn) }
    var showPhoneError by remember { mutableStateOf(false) }

    val detectedCarrier = remember(phone) { Carrier.detectFromPhone(phone) }
    val carrierStyle = getCarrierStyle(plan.carrier)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = stringResource(R.string.sheet_subscribe_title),
                style = MaterialTheme.typography.headlineSmall
            )

            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                color = carrierStyle.containerColor,
                                shape = MaterialTheme.shapes.extraSmall
                            ) {
                                Text(
                                    text = plan.carrier,
                                    color = carrierStyle.contentColor,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            Text(
                                text = plan.category,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = plan.name,
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = "${formatDataSize(plan.dataMb)} • Valid ${plan.validityDays} days",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = formatNgn(plan.priceNgn),
                        style = MaterialTheme.typography.headlineSmall.copy(fontFamily = JetBrainsMono),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            if (beneficiaries.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = stringResource(R.string.sheet_pick_saved_number),
                        style = MaterialTheme.typography.labelLarge
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(beneficiaries, key = { it.id }) { item ->
                            FilterChip(
                                selected = phone.filter { it.isDigit() } == item.phoneNumber.filter { it.isDigit() },
                                onClick = {
                                    phone = item.phoneNumber
                                    label = item.label
                                    saveNumber = false
                                    showPhoneError = false
                                },
                                label = { Text("${item.label} (${item.carrier})") }
                            )
                        }
                    }
                }
            }

            OutlinedTextField(
                value = phone,
                onValueChange = {
                    phone = it
                    showPhoneError = false
                },
                label = { Text(stringResource(R.string.sheet_recipient_phone_label)) },
                placeholder = { Text(stringResource(R.string.sheet_recipient_phone_hint)) },
                leadingIcon = { Icon(Icons.Outlined.SimCard, contentDescription = null) },
                trailingIcon = {
                    if (detectedCarrier != null) {
                        val badge = getCarrierStyle(detectedCarrier.displayName)
                        Surface(
                            color = badge.containerColor,
                            shape = MaterialTheme.shapes.extraSmall,
                            modifier = Modifier.padding(end = 8.dp)
                        ) {
                            Text(
                                text = detectedCarrier.displayName,
                                color = badge.contentColor,
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                },
                isError = showPhoneError,
                supportingText = if (showPhoneError) {
                    { Text(stringResource(R.string.sheet_phone_error)) }
                } else null,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("subscribe_phone_input")
            )

            OutlinedTextField(
                value = label,
                onValueChange = { label = it },
                label = { Text(stringResource(R.string.sheet_recipient_label_input)) },
                placeholder = { Text(stringResource(R.string.sheet_recipient_label_hint)) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("subscribe_label_input")
            )

            ToggleRow(
                title = stringResource(R.string.sheet_save_beneficiary_toggle),
                checked = saveNumber,
                onCheckedChange = { saveNumber = it }
            )
            ToggleRow(
                title = stringResource(R.string.sheet_auto_renew_toggle),
                checked = autoRenew,
                onCheckedChange = { autoRenew = it }
            )
            ToggleRow(
                title = stringResource(R.string.sheet_deduct_credit_toggle),
                subtitle = "Available: ${formatNgn(availableCreditNgn)}",
                checked = deductCredit,
                onCheckedChange = { deductCredit = it }
            )

            if (deductCredit && availableCreditNgn < plan.priceNgn) {
                Text(
                    text = stringResource(R.string.sheet_insufficient_credit),
                    style = MaterialTheme.typography.bodySmall,
                    color = StatusWarning
                )
            }

            Button(
                onClick = {
                    val digits = phone.filter { it.isDigit() }
                    if (digits.length < 10 || digits.length > 14) {
                        showPhoneError = true
                    } else {
                        onConfirm(phone.trim(), label.trim(), autoRenew, saveNumber, deductCredit)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("confirm_subscribe_button")
            ) {
                Text(stringResource(R.string.sheet_activate_now))
            }

            OutlinedButton(
                onClick = {
                    val dialIntent = Intent(Intent.ACTION_DIAL).apply {
                        data = Uri.parse("tel:${Uri.encode(plan.ussdDialString)}")
                    }
                    context.startActivity(dialIntent)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("dial_ussd_button")
            ) {
                Icon(Icons.Default.Dialpad, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("${stringResource(R.string.sheet_dial_ussd)} (${plan.ussdDialString})")
            }
        }
    }
}

@Composable
private fun ToggleRow(
    title: String,
    subtitle: String? = null,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(text = title, style = MaterialTheme.typography.bodyMedium)
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReceiptBottomSheet(
    transaction: TransactionEntity,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .navigationBarsPadding()
                .padding(bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = null,
                tint = StatusSuccess,
                modifier = Modifier.size(48.dp)
            )
            Text(
                text = stringResource(R.string.receipt_title),
                style = MaterialTheme.typography.headlineSmall
            )
            Text(
                text = formatNgn(transaction.amountNgn),
                style = MaterialTheme.typography.displaySmall.copy(fontFamily = JetBrainsMono),
                color = MaterialTheme.colorScheme.primary
            )

            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ReceiptRow(stringResource(R.string.receipt_reference), transaction.referenceCode, mono = true)
                    HorizontalDivider()
                    ReceiptRow(stringResource(R.string.receipt_carrier), transaction.carrier)
                    ReceiptRow(stringResource(R.string.receipt_plan), transaction.planName)
                    ReceiptRow(
                        stringResource(R.string.receipt_recipient),
                        "${transaction.recipientLabel} (${transaction.phoneNumber})"
                    )
                    ReceiptRow(stringResource(R.string.receipt_status), transaction.status)
                    ReceiptRow(stringResource(R.string.receipt_date), formatTimestamp(transaction.timestampMillis))
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        val shareBody = buildString {
                            appendLine("Namamanshi Data Receipt")
                            appendLine("Ref: ${transaction.referenceCode}")
                            appendLine("Network: ${transaction.carrier}")
                            appendLine("Bundle: ${transaction.planName}")
                            appendLine("Recipient: ${transaction.recipientLabel} (${transaction.phoneNumber})")
                            appendLine("Amount: ${formatNgn(transaction.amountNgn)}")
                            appendLine("Date: ${formatTimestamp(transaction.timestampMillis)}")
                        }
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, shareBody)
                        }
                        context.startActivity(Intent.createChooser(intent, "Share Receipt"))
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("share_receipt_button")
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.receipt_share_cta))
                }
                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("close_receipt_button")
                ) {
                    Text(stringResource(R.string.receipt_done_cta))
                }
            }
        }
    }
}

@Composable
private fun ReceiptRow(label: String, value: String, mono: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = if (mono) {
                MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMono)
            } else {
                MaterialTheme.typography.labelLarge
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TopUpAllowanceDialog(
    currentCreditNgn: Int,
    currentBudgetNgn: Int,
    onDismiss: () -> Unit,
    onConfirm: (addedNgn: Int, monthlyBudgetNgn: Int) -> Unit
) {
    var addAmountText by remember { mutableStateOf("2000") }
    var budgetText by remember { mutableStateOf(currentBudgetNgn.toString()) }
    val presets = listOf(1000, 2500, 5000, 10000)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.dialog_topup_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Current allowance: ${formatNgn(currentCreditNgn)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    presets.forEach { preset ->
                        FilterChip(
                            selected = addAmountText == preset.toString(),
                            onClick = { addAmountText = preset.toString() },
                            label = { Text("+${formatNgn(preset)}") }
                        )
                    }
                }
                OutlinedTextField(
                    value = addAmountText,
                    onValueChange = { addAmountText = it.filter { ch -> ch.isDigit() } },
                    label = { Text(stringResource(R.string.dialog_topup_amount_label)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = budgetText,
                    onValueChange = { budgetText = it.filter { ch -> ch.isDigit() } },
                    label = { Text(stringResource(R.string.dialog_topup_budget_label)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val add = addAmountText.toIntOrNull() ?: 0
                    val budget = budgetText.toIntOrNull() ?: currentBudgetNgn
                    onConfirm(add, budget)
                },
                modifier = Modifier.testTag("confirm_topup_button")
            ) {
                Text(stringResource(R.string.dialog_topup_confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.dialog_cancel))
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddBeneficiaryDialog(
    onDismiss: () -> Unit,
    onSave: (label: String, phone: String, carrier: Carrier, isFavorite: Boolean) -> Unit
) {
    var phone by remember { mutableStateOf("") }
    var label by remember { mutableStateOf("") }
    var selectedCarrier by remember { mutableStateOf(Carrier.MTN) }
    var isFavorite by remember { mutableStateOf(false) }
    var phoneError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.numbers_add_cta)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = phone,
                    onValueChange = { input ->
                        phone = input
                        phoneError = false
                        Carrier.detectFromPhone(input)?.let { selectedCarrier = it }
                    },
                    label = { Text(stringResource(R.string.sheet_recipient_phone_label)) },
                    placeholder = { Text(stringResource(R.string.sheet_recipient_phone_hint)) },
                    isError = phoneError,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("beneficiary_phone_input")
                )
                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it },
                    label = { Text(stringResource(R.string.sheet_recipient_label_input)) },
                    placeholder = { Text(stringResource(R.string.sheet_recipient_label_hint)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("beneficiary_label_input")
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Carrier.entries.forEach { carrier ->
                        FilterChip(
                            selected = selectedCarrier == carrier,
                            onClick = { selectedCarrier = carrier },
                            label = { Text(carrier.displayName) }
                        )
                    }
                }
                ToggleRow(
                    title = "Pin to Favorites",
                    checked = isFavorite,
                    onCheckedChange = { isFavorite = it }
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val digits = phone.filter { it.isDigit() }
                    if (digits.length < 10 || digits.length > 14) {
                        phoneError = true
                    } else {
                        onSave(label, phone, selectedCarrier, isFavorite)
                    }
                },
                modifier = Modifier.testTag("save_beneficiary_button")
            ) {
                Text(stringResource(R.string.dialog_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.dialog_cancel))
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddCustomPlanDialog(
    onDismiss: () -> Unit,
    onSave: (carrier: Carrier, name: String, category: String, dataMb: Int, days: Int, price: Int) -> Unit
) {
    var carrier by remember { mutableStateOf(Carrier.MTN) }
    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("SME") }
    var dataMbText by remember { mutableStateOf("2048") }
    var daysText by remember { mutableStateOf("30") }
    var priceText by remember { mutableStateOf("600") }
    val categories = listOf("SME", "Corporate", "Gifting", "Daily", "Weekly")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.dialog_custom_plan_title)) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Carrier.entries.forEach { item ->
                        FilterChip(
                            selected = carrier == item,
                            onClick = { carrier = item },
                            label = { Text(item.displayName) }
                        )
                    }
                }
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(stringResource(R.string.dialog_plan_name_label)) },
                    placeholder = { Text("e.g. 2GB Special SME") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    categories.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat) }
                        )
                    }
                }
                OutlinedTextField(
                    value = dataMbText,
                    onValueChange = { dataMbText = it.filter { ch -> ch.isDigit() } },
                    label = { Text(stringResource(R.string.dialog_plan_data_label)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = daysText,
                        onValueChange = { daysText = it.filter { ch -> ch.isDigit() } },
                        label = { Text(stringResource(R.string.dialog_plan_days_label)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = priceText,
                        onValueChange = { priceText = it.filter { ch -> ch.isDigit() } },
                        label = { Text(stringResource(R.string.dialog_plan_price_label)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val mb = dataMbText.toIntOrNull()?.coerceAtLeast(50) ?: 1024
                    val days = daysText.toIntOrNull()?.coerceAtLeast(1) ?: 30
                    val price = priceText.toIntOrNull()?.coerceAtLeast(50) ?: 300
                    val finalName = name.trim().ifBlank { "${formatDataSize(mb)} $category" }
                    onSave(carrier, finalName, category, mb, days, price)
                },
                modifier = Modifier.testTag("save_custom_plan_button")
            ) {
                Text(stringResource(R.string.dialog_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.dialog_cancel))
            }
        }
    )
}
