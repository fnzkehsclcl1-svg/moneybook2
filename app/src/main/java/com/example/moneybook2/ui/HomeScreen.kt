package com.example.moneybook2.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.moneybook2.data.Transaction
import com.example.moneybook2.data.expandFixedUntil
import com.example.moneybook2.viewmodel.MoneyViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: MoneyViewModel,
    onAddClick: () -> Unit,
    onStatsClick: () -> Unit,
    onFixedClick: () -> Unit,
    onEditClick: (Transaction) -> Unit
) {
    val list by viewModel.transactions.collectAsState()

    val today = LocalDate.now()

    // 고정지출을 오늘까지 펼친 리스트 (공용 함수 사용)
    val expandedList: List<Transaction> = list.expandFixedUntil(today)

    // === 이번 달 지출 및 잔액 계산 ===
    val currentMonthPrefix = today.format(DateTimeFormatter.ofPattern("yyyy-MM"))

    // 이번 달 지출
    val monthlyExpense = expandedList
        .filter { it.type == "지출" && it.date.startsWith(currentMonthPrefix) }
        .sumOf { it.amount }

    // 이번 달 수입 (잔액 계산용)
    val monthlyIncome = expandedList
        .filter { it.type == "수입" && it.date.startsWith(currentMonthPrefix) }
        .sumOf { it.amount }

    // 이번 달 잔액
    val monthlyBalance = monthlyIncome - monthlyExpense

    // === 최근 30일 데이터만 필터링 ===
    val thirtyDaysAgo = today.minusDays(29).toString() // 오늘 포함 30일
    val recent30DaysList = expandedList.filter { it.date >= thirtyDaysAgo }

    Scaffold(
        topBar = { TopAppBar(title = { Text("쉬운 가계부") }) },
        floatingActionButton = {
            var expanded by remember { mutableStateOf(false) }

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // === "고정지출" 버튼 (맨 위) ===
                AnimatedVisibility(
                    visible = expanded,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    ExtendedFloatingActionButton(
                        onClick = {
                            expanded = false
                            onFixedClick()
                        },
                        icon = { Icon(Icons.Default.Add, contentDescription = null) },
                        text = { Text("고정지출") }
                    )
                }

                // === "내역 추가" 버튼 (가운데) ===
                AnimatedVisibility(
                    visible = expanded,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    ExtendedFloatingActionButton(
                        onClick = {
                            expanded = false
                            onAddClick()
                        },
                        icon = { Icon(Icons.Default.Add, contentDescription = null) },
                        text = { Text("내역 추가") }
                    )
                }

                // === 메인 "+" 버튼 (맨 아래) ===
                FloatingActionButton(onClick = { expanded = !expanded }) {
                    Icon(Icons.Default.Add, contentDescription = "추가")
                }
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(16.dp)) {

            // === 요약 카드 (이번 달 지출 & 잔액만 표시) ===
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("이번 달 지출: ${monthlyExpense}원", color = Color(0xFFE53935), fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "잔액: ${monthlyBalance}원",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            TextButton(onClick = onStatsClick) { Text("📊 월별 통계") }
            Spacer(modifier = Modifier.height(8.dp))

            // === 내역 목록 (최근 30일만) ===
            val grouped = recent30DaysList
                .groupBy { it.date }
                .toSortedMap(compareByDescending { it })

            LazyColumn {
                grouped.forEach { (date, itemsOfDate) ->
                    item(key = "header_$date") {
                        Text(
                            text = date.replace("-", "."),
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = Color.Gray,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }
                    items(itemsOfDate, key = { "${it.id}_${it.date}" }) { t ->
                        TransactionRow(
                            t = t,
                            onDelete = { viewModel.deleteTransactionById(t.id) },
                            onClick = {
                                if (t.isFixed) onFixedClick() else onEditClick(t)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TransactionRow(
    t: Transaction,
    onDelete: () -> Unit,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(12.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                val title = if (t.memo.isBlank()) t.category else "${t.category} - ${t.memo}"
                Text(title, fontWeight = FontWeight.Bold)
                if (t.isFixed) {
                    Text("고정지출", fontSize = 11.sp, color = Color.Gray)
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "${if (t.type == "수입") "+" else "-"}${t.amount}원",
                    color = if (t.type == "수입") Color(0xFF2196F3) else Color(0xFFE53935),
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "삭제")
                }
            }
        }
    }
}