package com.example.moneybook2.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.example.moneybook2.viewmodel.MoneyViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun EditTransactionScreen(
    viewModel: MoneyViewModel,
    transactionId: Long,
    onBack: () -> Unit
) {
    val list by viewModel.transactions.collectAsState()
    val original = list.firstOrNull { it.id == transactionId }

    if (original == null) {
        LaunchedEffect(Unit) { onBack() }
        return
    }

    var date by remember(original.id) { mutableStateOf(original.date) }
    var type by remember(original.id) { mutableStateOf(original.type) }
    var amount by remember(original.id) { mutableStateOf(original.amount.toString()) }
    var category by remember(original.id) { mutableStateOf(original.category) }
    var memo by remember(original.id) { mutableStateOf(original.memo) }

    var discountEnabled by remember(original.id) { mutableStateOf(original.discountPercent > 0) }
    var discountPercent by remember(original.id) {
        mutableStateOf(if (original.discountPercent > 0) original.discountPercent.toString() else "")
    }

    val baseCategories = listOf("식비", "교통비", "생활용품", "문화생활", "급여")

    fun calcFinalAmount(): Int {
        val base = amount.toIntOrNull() ?: 0
        if (!discountEnabled) return base
        val p = (discountPercent.toIntOrNull() ?: 0).coerceIn(0, 100)
        return base * (100 - p) / 100
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("내역 수정") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "뒤로")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            OutlinedTextField(
                value = date,
                onValueChange = { date = it },
                label = { Text("날짜 (yyyy-MM-dd)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row {
                FilterChip(
                    selected = type == "지출",
                    onClick = { type = "지출" },
                    label = { Text("지출") }
                )
                Spacer(modifier = Modifier.width(8.dp))
                FilterChip(
                    selected = type == "수입",
                    onClick = { type = "수입" },
                    label = { Text("수입") }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = amount,
                onValueChange = { amount = it.filter { c -> c.isDigit() } },
                label = { Text("금액") },
                modifier = Modifier.fillMaxWidth()
            )

            // 할인
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = discountEnabled,
                    onCheckedChange = {
                        discountEnabled = it
                        if (!it) discountPercent = ""
                    }
                )
                Text("할인")
                if (discountEnabled) {
                    Spacer(modifier = Modifier.width(8.dp))
                    OutlinedTextField(
                        value = discountPercent,
                        onValueChange = { discountPercent = it.filter { c -> c.isDigit() }.take(3) },
                        label = { Text("할인율") },
                        singleLine = true,
                        modifier = Modifier.width(110.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("%")
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("→ ${calcFinalAmount()}원", fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text("카테고리")
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                maxItemsInEachRow = 4
            ) {
                baseCategories.forEach { c ->
                    FilterChip(
                        selected = category == c,
                        onClick = { category = c },
                        label = { Text(c) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = memo,
                onValueChange = { memo = it },
                label = { Text("메모") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    if (amount.isNotBlank()) {
                        val base = amount.toInt()
                        val p = if (discountEnabled) (discountPercent.toIntOrNull() ?: 0).coerceIn(0, 100) else 0
                        val finalAmt = base * (100 - p) / 100

                        viewModel.updateTransaction(
                            original.copy(
                                type = type,
                                amount = finalAmt,
                                originalAmount = if (discountEnabled) base else finalAmt,
                                discountPercent = p,
                                category = category,
                                memo = memo,
                                date = date
                            )
                        )
                        onBack()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("저장") }
        }
    }
}