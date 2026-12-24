package com.example.moneybook2.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.moneybook2.viewmodel.MoneyViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsScreen(viewModel: MoneyViewModel, onBack: () -> Unit) {
    val list by viewModel.transactions.collectAsState()

    val byCategory = list.filter { it.type == "지출" }
        .groupBy { it.category }
        .mapValues { (_, v) -> v.sumOf { it.amount } }
        .toList()
        .sortedByDescending { it.second }

    Scaffold(topBar = { TopAppBar(title = { Text("카테고리별 지출") }) }) { padding ->
        Column(modifier = Modifier.padding(padding).padding(16.dp)) {
            if (byCategory.isEmpty()) {
                Text("지출 내역이 없습니다.")
            } else {
                val max = byCategory.maxOf { it.second }
                byCategory.forEach { (cat, sum) ->
                    Text("$cat: ${sum}원", fontWeight = FontWeight.Bold)
                    LinearProgressIndicator(
                        progress = { sum.toFloat() / max },
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        color = Color(0xFFE53935)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}