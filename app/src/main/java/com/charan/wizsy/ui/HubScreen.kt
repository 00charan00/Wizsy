@file:OptIn(ExperimentalMaterial3Api::class)

package com.charan.wizsy.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.charan.wizsy.data.dayStatus
import com.charan.wizsy.data.label
import com.charan.wizsy.finance.domain.Ledger
import com.charan.wizsy.finance.domain.Money
import com.charan.wizsy.finance.ui.FinanceViewModel
import com.charan.wizsy.ui.theme.HeroGradient
import java.time.format.DateTimeFormatter

/**
 * App home: a greeting and the two trackers. Everything else lives inside the tracker the user opens,
 * so this screen stays calm. Money figures are hidden while the Money lock is on.
 */
@Composable
fun HubScreen(
    onOpenOffice: () -> Unit,
    onOpenMoney: () -> Unit,
    onOpenProfile: () -> Unit,
    profileViewModel: ProfileViewModel = viewModel(),
    insightsViewModel: InsightsViewModel = viewModel(),
    financeViewModel: FinanceViewModel = viewModel(),
) {
    val settings by profileViewModel.settings.collectAsState()
    val state by insightsViewModel.state.collectAsState()
    val financeSettings by financeViewModel.settings.collectAsState()
    val home = state.home

    Scaffold(
        topBar = {
            TopAppBar(
                title = {},
                actions = { IconButton(onClick = onOpenProfile) { Icon(Icons.Filled.AccountCircle, "Profile", Modifier.size(28.dp)) } },
            )
        },
    ) { padding ->
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(padding).padding(horizontal = 20.dp).padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            AnimatedEntrance(0) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(greeting(settings?.profileName), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    Text(
                        state.today.format(DateTimeFormatter.ofPattern("EEEE, d MMMM")),
                        style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Text("What would you like to open?", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)

            // ---- Office tracker
            val status = home.today?.dayStatus()
            val stats = home.current
            AnimatedEntrance(1) {
                TrackerCard(
                    title = "Office tracker",
                    icon = Icons.Filled.Work,
                    gradient = HeroGradient,
                    headline = if (status != null) "Today: ${status.label()}" else "Today isn't marked yet",
                    lines = listOfNotNull(
                        stats.target?.let { "${stats.totalOffice} of $it office days this month" } ?: "${stats.totalOffice} office days this month",
                        home.needsMarking.size.takeIf { it > 0 }?.let { "$it earlier day${if (it == 1) "" else "s"} to mark" },
                    ),
                    onClick = onOpenOffice,
                )
            }

            // ---- Money tracker
            AnimatedEntrance(2) {
                if (financeSettings.requireAuth) {
                    TrackerCard(
                        title = "Money tracker",
                        icon = Icons.Filled.CurrencyRupee,
                        gradient = MoneyGradient,
                        headline = "Protected",
                        lines = listOf("Unlock with your fingerprint, face or screen lock"),
                        trailingIcon = Icons.Filled.Lock,
                        onClick = onOpenMoney,
                    )
                } else {
                    val snapshot by financeViewModel.snapshot.collectAsState()
                    val snap = snapshot
                    val nw = remember(snap) { snap?.let { Ledger.netWorth(it) } }
                    TrackerCard(
                        title = "Money tracker",
                        icon = Icons.Filled.CurrencyRupee,
                        gradient = MoneyGradient,
                        headline = nw?.let { "Available ${Money.format(it.available, false)}" } ?: "Accounts, SMS, deposits and more",
                        lines = listOfNotNull(
                            nw?.let { "Net worth ${Money.compact(it.netWorth)}" },
                            snap?.pendingSms?.size?.takeIf { it > 0 }?.let { "$it SMS transaction${if (it == 1) "" else "s"} to review" },
                        ),
                        onClick = onOpenMoney,
                    )
                }
            }
        }
    }
}

private val MoneyGradient = listOf(Color(0xFF0F766E), Color(0xFF134E4A))

@Composable
private fun TrackerCard(
    title: String,
    icon: ImageVector,
    gradient: List<Color>,
    headline: String,
    lines: List<String>,
    onClick: () -> Unit,
    trailingIcon: ImageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
    ) {
        Box(Modifier.fillMaxWidth().background(Brush.linearGradient(gradient)).padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(52.dp).clip(RoundedCornerShape(16.dp)).background(Color.White.copy(alpha = 0.16f)), contentAlignment = Alignment.Center) {
                    Icon(icon, null, tint = Color.White, modifier = Modifier.size(28.dp))
                }
                Spacer(Modifier.width(16.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(title, style = MaterialTheme.typography.labelLarge, color = Color.White.copy(alpha = 0.8f))
                    Text(headline, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color.White)
                    lines.forEach { Text(it, style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.9f)) }
                }
                Icon(trailingIcon, null, tint = Color.White)
            }
        }
    }
}
