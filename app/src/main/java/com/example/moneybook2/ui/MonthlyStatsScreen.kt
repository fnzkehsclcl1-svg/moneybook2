package com.example.moneybook2.ui

import androidx.compose.foundation.clickable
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
fun MonthlyStatsScreen(
    viewModel: MoneyViewModel,
    onBack: () -> Unit,
    onMonthClick: (String) -> Unit // "2026-11" 형태
) {
    val list by viewModel.transactions.collectAsState()

    // 고정지출을 오늘까지 펼친 리스트 (공용 함수 사용)
    val today = LocalDate.now()
    val expanded = list.expandFixedUntil(today)

    // 월별 그룹핑: "2026-11" -> List<Transaction>
    val byMonth = expanded
        .groupBy { it.date.substring(0, 7) } // date가 "yyyy-MM-dd" 형태라고 가정
        .toSortedMap(compareByDescending { it })

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("월별 통계") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "뒤로")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(modifier = Modifier.padding(padding).padding(16.dp)) {
            if (byMonth.isEmpty()) {
                item { Text("내역이 없습니다.") }
            }
            items(byMonth.entries.toList(), key = { it.key }) { (month, txList) ->
                val income = txList.filter { it.type == "수입" }.sumOf { it.amount }
                val expense = txList.filter { it.type == "지출" }.sumOf { it.amount }
                val balance = income - expense

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clickable { onMonthClick(month) }
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = month.replace("-", "."),
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("수입 ${income}원", color = Color(0xFF2196F3), fontWeight = FontWeight.Bold)
                            Text("지출 ${expense}원", color = Color(0xFFE53935), fontWeight = FontWeight.Bold)
                            Text(
                                "잔액 ${balance}원",
                                fontWeight = FontWeight.Bold,
                                color = if (balance >= 0) Color(0xFF2196F3) else Color(0xFFE53935)
                            )
                        }
                    }
                }
            }
        }
    }
}