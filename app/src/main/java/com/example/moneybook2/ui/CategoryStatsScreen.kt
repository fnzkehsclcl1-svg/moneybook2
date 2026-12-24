package com.example.moneybook2.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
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
import com.example.moneybook2.data.expandFixedUntil
import com.example.moneybook2.viewmodel.MoneyViewModel
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryStatsScreen(
    viewModel: MoneyViewModel,
    month: String, // "2026-11"
    onBack: () -> Unit
) {
    val list by viewModel.transactions.collectAsState()

    // 고정지출을 오늘까지 펼친 리스트 (공용 함수 사용)
    val today = LocalDate.now()
    val expanded = list.expandFixedUntil(today)

    // 해당 월의 지출만 필터
    val monthExpenses = expanded.filter {
        it.date.startsWith(month) && it.type == "지출"
    }

    // 카테고리별 합계
    val byCategory = monthExpenses
        .groupBy { it.category }
        .mapValues { (_, v) -> v.sumOf { it.amount } }
        .toList()
        .sortedByDescending { it.second }

    val totalExpense = byCategory.sumOf { it.second }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("${month.replace("-", ".")} 카테고리별 지출") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "뒤로")
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(16.dp)) {
            if (byCategory.isEmpty()) {
                Text("이 달의 지출 내역이 없습니다.")
                return@Column
            }

            // 엑셀형 표 헤더
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFEFEFEF))
                    .padding(vertical = 10.dp, horizontal = 8.dp)
            ) {
                Text("카테고리", modifier = Modifier.weight(2f), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text("금액", modifier = Modifier.weight(2f), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text("비율", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
            HorizontalDivider()

            LazyColumn(modifier = Modifier.weight(1f)) {
                items(byCategory, key = { it.first }) { (category, amount) ->
                    val percent = if (totalExpense > 0)
                        (amount * 100.0 / totalExpense) else 0.0
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp, horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(category, modifier = Modifier.weight(2f), fontSize = 14.sp)
                        Text("${amount}원", modifier = Modifier.weight(2f), fontSize = 14.sp, color = Color(0xFFE53935), fontWeight = FontWeight.Bold)
                        Text(String.format("%.1f%%", percent), modifier = Modifier.weight(1f), fontSize = 13.sp)
                    }
                    HorizontalDivider(color = Color(0xFFEEEEEE))
                }
            }

            // 합계
            HorizontalDivider(thickness = 2.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFF5F5F5))
                    .padding(vertical = 12.dp, horizontal = 8.dp)
            ) {
                Text("합계", modifier = Modifier.weight(2f), fontWeight = FontWeight.Bold)
                Text("${totalExpense}원", modifier = Modifier.weight(2f), fontWeight = FontWeight.Bold, color = Color(0xFFE53935))
                Text("100%", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold)
            }
        }
    }
}