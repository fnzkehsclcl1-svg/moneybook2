package com.example.moneybook2.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.moneybook2.data.Transaction
import com.example.moneybook2.viewmodel.MoneyViewModel
import androidx.compose.foundation.clickable

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FixedExpenseScreen(
    viewModel: MoneyViewModel,
    onBack: () -> Unit,
    onEditClick: (Transaction) -> Unit
) {
    val list by viewModel.transactions.collectAsState()
    val fixedList = list.filter { it.isFixed }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("고정지출 관리") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "뒤로")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(modifier = Modifier.padding(padding).padding(16.dp)) {
            if (fixedList.isEmpty()) {
                item { Text("저장된 고정지출이 없습니다.") }
            }
            items(fixedList, key = { it.id }) { t ->
                FixedExpenseRow(t, onDelete = { viewModel.deleteTransactionById(t.id) },
                    onClick = { onEditClick(t) }    )
            }
        }
    }
}

@Composable
fun FixedExpenseRow(t: Transaction, onDelete: () -> Unit,
                    onClick: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp) .clickable { onClick() }) {
        Row(
            modifier = Modifier.padding(12.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "${t.category}${if (t.memo.isNotBlank()) " - ${t.memo}" else ""}",
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                val recurringText = when (t.recurringType) {
                    "매주" -> {
                        val dayLabel = listOf("월","화","수","목","금","토","일")
                            .getOrNull(t.recurringWeekday - 1) ?: ""
                        "매주 ${dayLabel}요일"
                    }
                    "매달" -> "매달 ${t.date.substring(8, 10).toIntOrNull() ?: 1}일"
                    "매일" -> "매일"
                    else -> "반복 없음"
                }
                Text("주기: $recurringText", fontSize = 12.sp, color = Color.Gray)
                Text(
                    "금액: ${t.amount}원" + if (t.discountPercent > 0) " (${t.discountPercent}% 할인 적용)" else "",
                    fontSize = 12.sp,
                    color = Color(0xFFE53935)
                )
                val endText = if (t.recurringEndDate.isBlank()) "미정" else t.recurringEndDate
                Text("종료일: $endText", fontSize = 12.sp, color = Color.Gray)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "삭제")
            }
        }
    }
}