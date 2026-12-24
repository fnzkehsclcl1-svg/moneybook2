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
fun EditFixedExpenseScreen(
    viewModel: MoneyViewModel,
    transactionId: Long,          // ★ original 대신 id로 변경
    onBack: () -> Unit
) {
    val list by viewModel.transactions.collectAsState()
    val original = list.firstOrNull { it.id == transactionId }

    // 못 찾으면 자동으로 뒤로
    if (original == null) {
        LaunchedEffect(Unit) { onBack() }
        return
    }

    // 이 아래는 기존과 동일 (original 사용)
    var date by remember(original.id) { mutableStateOf(original.date) }
    var amount by remember(original.id) { mutableStateOf(original.amount.toString()) }
    var category by remember(original.id) { mutableStateOf(original.category) }
    var memo by remember(original.id) { mutableStateOf(original.memo) }

    var discountEnabled by remember(original.id) { mutableStateOf(original.discountPercent > 0) }
    var discountPercent by remember(original.id) {
        mutableStateOf(if (original.discountPercent > 0) original.discountPercent.toString() else "")
    }

    var recurringType by remember(original.id) {
        mutableStateOf(original.recurringType.ifBlank { "매달" })
    }
    var recurringWeekday by remember(original.id) {
        mutableStateOf(if (original.recurringWeekday > 0) original.recurringWeekday else 1)
    }
    var endDateUndecided by remember(original.id) { mutableStateOf(original.recurringEndDate.isBlank()) }
    var endDate by remember(original.id) { mutableStateOf(original.recurringEndDate) }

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
                title = { Text("고정지출 수정") },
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
                label = { Text("시작일 (yyyy-MM-dd)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = amount,
                onValueChange = { amount = it.filter { c -> c.isDigit() } },
                label = { Text("금액") },
                modifier = Modifier.fillMaxWidth()
            )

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
            Text("주기", style = MaterialTheme.typography.bodyMedium)
            Row {
                listOf("매일", "매주", "매달").forEach { r ->
                    FilterChip(
                        selected = recurringType == r,
                        onClick = { recurringType = r },
                        label = { Text(r) },
                        modifier = Modifier.padding(end = 4.dp)
                    )
                }
            }

            if (recurringType == "매주") {
                Spacer(modifier = Modifier.height(6.dp))
                Text("요일", style = MaterialTheme.typography.bodyMedium)
                Row {
                    val labels = listOf("월", "화", "수", "목", "금", "토", "일")
                    labels.forEachIndexed { idx, lbl ->
                        FilterChip(
                            selected = recurringWeekday == idx + 1,
                            onClick = { recurringWeekday = idx + 1 },
                            label = { Text(lbl) },
                            modifier = Modifier.padding(end = 2.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = endDateUndecided,
                    onCheckedChange = {
                        endDateUndecided = it
                        if (it) endDate = ""
                    }
                )
                Text("종료일 미정")
            }
            if (!endDateUndecided) {
                OutlinedTextField(
                    value = endDate,
                    onValueChange = { endDate = it },
                    label = { Text("종료일 (yyyy-MM-dd)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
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
                                type = "지출",
                                amount = finalAmt,
                                originalAmount = if (discountEnabled) base else finalAmt,
                                discountPercent = p,
                                category = category,
                                memo = memo,
                                date = date,
                                isFixed = true,
                                recurringType = recurringType,
                                recurringWeekday = if (recurringType == "매주") recurringWeekday else -1,
                                recurringEndDate = if (!endDateUndecided) endDate else ""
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