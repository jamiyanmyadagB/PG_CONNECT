package com.pgconnect.app.resident.ui.payments

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.pgconnect.app.designsystem.components.EmptyState
import com.pgconnect.app.designsystem.components.ErrorState
import com.pgconnect.app.designsystem.components.GlassCard
import com.pgconnect.app.designsystem.components.GlassValueRow
import com.pgconnect.app.designsystem.components.LoadingSkeleton
import com.pgconnect.app.designsystem.components.NeuSurface
import com.pgconnect.app.designsystem.icons.PgIcons
import com.pgconnect.app.designsystem.theme.LocalRolePalette
import com.pgconnect.app.designsystem.theme.NeuDepth
import com.pgconnect.app.designsystem.theme.PgColor
import com.pgconnect.app.designsystem.theme.PgPalette
import com.pgconnect.app.designsystem.theme.PgRadius
import com.pgconnect.app.designsystem.theme.PgSize
import com.pgconnect.app.designsystem.theme.PgSpacing
import com.pgconnect.app.designsystem.theme.PgType
import com.pgconnect.app.resident.domain.BillResponse
import com.pgconnect.app.resident.domain.PaymentHistoryResponse
import com.pgconnect.app.ui.common.SectionTitle
import com.pgconnect.app.ui.common.SheetScreenScaffold
import com.pgconnect.app.ui.common.StatusPill

/** Payments: the current bill on the dark header, history and a UPI / Google Pay button. */
@Composable
fun PaymentsScreen(
    viewModel: PaymentsViewModel = hiltViewModel(),
    onBack: (() -> Unit)? = null,
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.loadBills()
        viewModel.loadPayments()
    }

    val bill = uiState.bills.firstOrNull()
    val payableBill = bill?.takeIf { !it.status.equals("paid", ignoreCase = true) }

    SheetScreenScaffold(
        title = "Payments",
        subtitle = "Rent, bills and receipts",
        onBack = onBack,
        modifier = Modifier.testTag("payments-screen"),
        headerExtra = {
            when {
                uiState.isLoading && bill == null -> GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Loading your bill",
                        style = PgType.body,
                        color = PgPalette.OnDarkSecondary.compose,
                    )
                }
                bill != null -> CurrentBillCard(bill = bill)
            }
        },
    ) {
        when {
            uiState.isLoading && uiState.payments.isEmpty() && bill == null ->
                LoadingSkeleton(rows = 3, label = "Loading your payments")
            uiState.error != null && uiState.payments.isEmpty() && bill == null -> ErrorState(
                title = "Couldn't load payments",
                message = uiState.error.orEmpty(),
                onRetry = {
                    viewModel.loadBills()
                    viewModel.loadPayments()
                },
            )
            else -> {
                if (bill == null) {
                    EmptyState(
                        icon = PgIcons.Wallet,
                        title = "No bill for this month",
                        message = "Your rent bill will appear here once your caretaker generates it.",
                    )
                }

                uiState.error?.let { message ->
                    Text(text = message, style = PgType.caption, color = PgPalette.Overdue.compose)
                }

                SectionTitle("Payment history")
                if (uiState.payments.isEmpty()) {
                    EmptyState(
                        icon = PgIcons.Wallet,
                        title = "No payments yet",
                        message = "Once you pay rent, every receipt lands here.",
                    )
                } else {
                    uiState.payments.forEach { payment -> PaymentCard(payment = payment) }
                }

                UpiPayCard(
                    bill = payableBill,
                    onPay = { amountRupees ->
                        val billId = payableBill?.id.orEmpty()
                        launchUpiPayment(
                            context = context,
                            amountRupees = amountRupees,
                            note = "PGConnect rent ${payableBill?.period.orEmpty()}".trim() +
                                if (billId.isNotEmpty()) " ($billId)" else "",
                        )
                    },
                )

                RefreshButton(
                    onRefresh = {
                        viewModel.loadBills()
                        viewModel.loadPayments()
                    },
                )
            }
        }
    }
}

@Composable
private fun UpiPayCard(
    bill: BillResponse?,
    onPay: (Long) -> Unit,
) {
    val palette = LocalRolePalette.current
    val amountRupees = (bill?.totalPaise ?: 0L) / 100
    NeuSurface(modifier = Modifier.fillMaxWidth(), depth = NeuDepth.Light) {
        Column(
            modifier = Modifier.padding(PgSpacing.md),
            verticalArrangement = Arrangement.spacedBy(PgSpacing.xs),
        ) {
            Text(
                text = "Pay from your UPI app",
                style = PgType.title,
                color = PgPalette.TextPrimary.compose,
            )
            Text(
                text = if (bill != null) {
                    "Opens Google Pay or any installed UPI app for ₹$amountRupees."
                } else {
                    "Nothing to pay right now — the button activates when a bill is due."
                },
                style = PgType.caption,
                color = PgPalette.TextSecondary.compose,
            )
            Button(
                onClick = { onPay(amountRupees) },
                enabled = bill != null && amountRupees > 0,
                shape = PgRadius.pillShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.strong.compose,
                    contentColor = palette.onStrong.compose,
                ),
                modifier = Modifier.fillMaxWidth().sizeIn(minHeight = PgSize.minTouchTarget),
            ) {
                Text(text = "Pay via UPI / Google Pay", style = PgType.label)
            }
        }
    }
}

/**
 * Tries Google Pay first, then any UPI app, and finally shows a clear message instead of
 * crashing when the emulator has no UPI app installed.
 */
private fun launchUpiPayment(
    context: Context,
    amountRupees: Long,
    note: String,
) {
    val uri = Uri.Builder()
        .scheme("upi")
        .authority("pay")
        .appendQueryParameter("pa", "pgconnect@upi")
        .appendQueryParameter("pn", "PGConnect")
        .appendQueryParameter("am", amountRupees.toString())
        .appendQueryParameter("cu", "INR")
        .appendQueryParameter("tn", note)
        .build()

    val googlePay = Intent(Intent.ACTION_VIEW, uri)
        .setPackage("com.google.android.apps.nbu.paisa.user")
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    try {
        context.startActivity(googlePay)
        return
    } catch (_: ActivityNotFoundException) {
        // Fall through to any UPI app.
    }

    val anyUpi = Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    try {
        context.startActivity(anyUpi)
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(
            context,
            "No UPI app found on this device. Install Google Pay or another UPI app to pay.",
            Toast.LENGTH_LONG,
        ).show()
    }
}

@Composable
private fun CurrentBillCard(bill: BillResponse) {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Current bill",
            style = PgType.caption,
            color = PgPalette.OnDarkSecondary.compose,
        )
        Text(
            text = "₹${bill.totalPaise / 100}",
            style = PgType.numeric,
            color = PgPalette.OnDark.compose,
        )
        if (bill.period.isNotEmpty()) {
            Text(
                text = bill.period,
                style = PgType.body,
                color = PgPalette.OnDarkSecondary.compose,
            )
        }
        GlassValueRow(label = "Status", value = bill.status.replaceFirstChar { it.uppercase() })
        if (bill.dueDate.isNotEmpty()) {
            GlassValueRow(label = "Due", value = bill.dueDate)
        }
    }
}

@Composable
private fun PaymentCard(payment: PaymentHistoryResponse) {
    NeuSurface(modifier = Modifier.fillMaxWidth(), depth = NeuDepth.Light) {
        Column(
            modifier = Modifier.padding(PgSpacing.md),
            verticalArrangement = Arrangement.spacedBy(PgSpacing.xs),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = payment.period.ifBlank { "Rent payment" },
                        style = PgType.title,
                        color = PgPalette.TextPrimary.compose,
                    )
                    Text(
                        text = "₹${payment.effectiveAmountPaise / 100}",
                        style = PgType.bodyStrong,
                        color = PgPalette.TextPrimary.compose,
                    )
                }
                StatusPill(
                    label = payment.status.replaceFirstChar { it.uppercase() },
                    tint = paymentTint(payment.status),
                    icon = if (payment.status.equals("paid", ignoreCase = true)) PgIcons.Check else PgIcons.Alert,
                )
            }
            val meta = listOfNotNull(
                payment.effectiveDate.takeIf { it.isNotBlank() },
                payment.method?.takeIf { it.isNotBlank() }?.replaceFirstChar { it.uppercase() },
            ).joinToString(" · ")
            if (meta.isNotEmpty()) {
                Text(
                    text = meta,
                    style = PgType.caption,
                    color = PgPalette.TextSecondary.compose,
                )
            }
        }
    }
}

@Composable
private fun RefreshButton(onRefresh: () -> Unit) {
    val palette = LocalRolePalette.current
    Button(
        onClick = onRefresh,
        shape = PgRadius.pillShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = palette.strong.compose,
            contentColor = palette.onStrong.compose,
        ),
        modifier = Modifier.fillMaxWidth().sizeIn(minHeight = PgSize.minTouchTarget),
    ) {
        Text(text = "Refresh", style = PgType.label)
    }
}

private fun paymentTint(status: String): PgColor =
    when (status.lowercase()) {
        "paid", "captured", "success", "succeeded" -> PgPalette.Paid
        "failed", "refunded" -> PgPalette.Overdue
        else -> PgPalette.Pending
    }

