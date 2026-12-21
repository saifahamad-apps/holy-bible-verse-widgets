package com.holybibleversewidgets.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import android.app.Activity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.holybibleversewidgets.app.billing.BillingManager
import com.holybibleversewidgets.app.ui.theme.LocalAppTheme

private data class TipTier(val amount: Int, val label: String, val popular: Boolean = false)

private val TIP_TIERS = listOf(
    TipTier(1, "Kind Word"),
    TipTier(3, "Daily Blessing", popular = true),
    TipTier(5, "Generous Heart"),
    TipTier(10, "Sanctuary Patron")
)

@Composable
fun TipSupportDialog(
    headerBadge: String,
    onDismiss: () -> Unit,
    onTipCompleted: (Int) -> Unit
) {
    val theme = LocalAppTheme.current
    val context = LocalContext.current
    val activity = context as? Activity
    // Real Google Play Billing behind the same dialog. The manager is
    // application-scoped; connecting only starts while this dialog is open.
    val billingManager = remember { BillingManager.getInstance(context.applicationContext) }
    val billingState by billingManager.state.collectAsStateWithLifecycle()

    var selectedAmount by remember { mutableIntStateOf(3) }
    var customAmountText by remember { mutableStateOf("") }
    var showThanks by remember { mutableStateOf(false) }
    var chargedAmount by remember { mutableIntStateOf(0) }
    var isProcessing by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf<String?>(null) }

    val effectiveAmount = customAmountText.toIntOrNull()?.takeIf { it > 0 } ?: selectedAmount
    // Play Billing products are fixed amounts; a custom amount is charged
    // at the largest tier that does not exceed it (never more than typed).
    val billingAmount = BillingManager.productIdForAmount(effectiveAmount)
        .let { BillingManager.amountForProductId(it) ?: effectiveAmount }
    val isCustomRounded = customAmountText.isNotBlank() && billingAmount != effectiveAmount
    val selectedProductAvailable =
        billingState.availableProductIds.contains(BillingManager.productIdForAmount(effectiveAmount))

    LaunchedEffect(Unit) {
        billingManager.ensureConnected()
    }
    DisposableEffect(Unit) {
        onDispose { billingManager.endConnection() }
    }

    // One-shot purchase outcomes from the Play sheet.
    LaunchedEffect(billingState.lastResult) {
        when (val result = billingState.lastResult) {
            is BillingManager.TipResult.Success -> {
                isProcessing = false
                errorText = null
                chargedAmount = result.amount
                showThanks = true
                billingManager.clearResult()
            }
            is BillingManager.TipResult.Failed -> {
                isProcessing = false
                errorText = result.message
                billingManager.clearResult()
            }
            is BillingManager.TipResult.Canceled -> {
                isProcessing = false
                billingManager.clearResult()
            }
            null -> Unit
        }
    }

    // Send is only possible once Play has confirmed this tier's product
    // exists (products must be created in Play Console first).
    val canSend = billingState.status == BillingManager.BillingStatus.READY &&
        selectedProductAvailable && !isProcessing
    val billingUnavailableNote: String? = when {
        billingState.status == BillingManager.BillingStatus.UNAVAILABLE ->
            billingState.message
                ?: "Payments are not available on this device. Google Play is required for tips."
        billingState.status == BillingManager.BillingStatus.ERROR ->
            billingState.message ?: "Google Play billing is not available right now."
        billingState.status == BillingManager.BillingStatus.READY && billingState.availableProductIds.isEmpty() ->
            "Tips will be available once the app is live on Google Play."
        billingState.status == BillingManager.BillingStatus.READY && !selectedProductAvailable ->
            "The $$billingAmount tip is not available yet."
        else -> null
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = theme.surface,
        shape = RoundedCornerShape(24.dp),
        text = {
            if (!showThanks) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(theme.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Favorite,
                            contentDescription = null,
                            tint = theme.primary,
                            modifier = Modifier.size(26.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = theme.surfaceVariant
                    ) {
                        Text(
                            text = headerBadge,
                            color = theme.primary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Support Holy Bible Verse Widgets",
                        color = theme.textPrimary,
                        fontFamily = FontFamily.Serif,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "100% free, offline, and ad-free. If today's verse blessed you, leave an optional tip of any amount.",
                        color = theme.textSecondary,
                        fontSize = 12.5.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 18.sp
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    TIP_TIERS.chunked(2).forEach { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            row.forEach { tier ->
                                val isSelected = customAmountText.isBlank() && selectedAmount == tier.amount
                                Card(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable {
                                            selectedAmount = tier.amount
                                            customAmountText = ""
                                        },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isSelected) theme.primary else theme.surfaceVariant
                                    ),
                                    border = BorderStroke(
                                        1.5.dp,
                                        if (isSelected) theme.primary else theme.border
                                    )
                                ) {
                                    Column(modifier = Modifier.padding(11.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "$${tier.amount}",
                                                color = if (isSelected) theme.onPrimary else theme.textPrimary,
                                                fontSize = 16.sp,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                            if (tier.popular) {
                                                Surface(
                                                    shape = RoundedCornerShape(50),
                                                    color = Color(0xFFD6A74E)
                                                ) {
                                                    Text(
                                                        text = "TOP",
                                                        color = Color(0xFF1F160A),
                                                        fontSize = 8.sp,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                                    )
                                                }
                                            }
                                        }
                                        Text(
                                            text = tier.label,
                                            color = if (isSelected) theme.onPrimary.copy(alpha = 0.88f) else theme.textSecondary,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    OutlinedTextField(
                        value = customAmountText,
                        onValueChange = { input ->
                            customAmountText = input.filter { it.isDigit() }.take(5)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        prefix = { Text("$ ") },
                        placeholder = { Text("Custom amount (optional)", fontSize = 13.sp) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = {
                            if (activity == null) {
                                errorText = "Payments cannot be opened on this device."
                                return@Button
                            }
                            isProcessing = true
                            errorText = null
                            billingManager.launchTipFlow(activity, billingAmount)
                        },
                        enabled = canSend,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = theme.primary,
                            contentColor = theme.onPrimary
                        )
                    ) {
                        Text(
                            text = when {
                                isProcessing -> "Opening payment…"
                                billingState.status == BillingManager.BillingStatus.LOADING -> "Loading…"
                                else -> "Send $$billingAmount Tip"
                            },
                            fontWeight = FontWeight.Bold
                        )
                    }
                    if (isCustomRounded) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Custom tips are charged at the nearest fixed amount ($$billingAmount).",
                            color = theme.textSecondary,
                            fontSize = 11.5.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                    billingUnavailableNote?.let { note ->
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = note,
                            color = theme.textSecondary,
                            fontSize = 11.5.sp,
                            textAlign = TextAlign.Center,
                            lineHeight = 16.sp
                        )
                    }
                    errorText?.let { message ->
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = message,
                            color = Color(0xFFE57373),
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center,
                            lineHeight = 17.sp
                        )
                    }
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Maybe Later", color = theme.textSecondary)
                    }
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(theme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = null,
                            tint = theme.onPrimary,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Thank You So Much!",
                        color = theme.textPrimary,
                        fontFamily = FontFamily.Serif,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Your generous $$chargedAmount tip helps keep Holy Bible Verse Widgets 100% free, offline, and ad-free.",
                        color = theme.textSecondary,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 19.sp
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    Button(
                        onClick = {
                            onTipCompleted(chargedAmount)
                            onDismiss()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Back to App")
                    }
                }
            }
        },
        confirmButton = {}
    )
}
