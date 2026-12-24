package com.example.moneybook2.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.moneybook2.data.Transaction
import com.example.moneybook2.viewmodel.MoneyViewModel
import java.text.SimpleDateFormat
import java.util.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddScreen(viewModel: MoneyViewModel, onBack: () -> Unit) {
    var date by remember {
        mutableStateOf(SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()))
    }
    var type by remember { mutableStateOf("지출") }
    var amount by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("식비") }
    var memo by remember { mutableStateOf("") }

    // ===== 할인 =====
    var discountEnabled by remember { mutableStateOf(false) }
    var discountPercent by remember { mutableStateOf("") }

    // ===== 고정지출 =====
    var isFixed by remember { mutableStateOf(false) }
    var recurringType by remember { mutableStateOf("매달") } // "매일" / "매주" / "매달"
    var recurringWeekday by remember { mutableStateOf(1) }  // 1=월 ~ 7=일
    var endDate by remember { mutableStateOf("") }          // 빈 문자열 = 미정
    var endDateUndecided by remember { mutableStateOf(true) }

    val baseCategories = listOf("식비", "교통비", "생활용품", "문화생활", "급여")

    // ★ ViewModel에서 임의 카테고리 목록 가져오기 (DB 연동)
    val customCategories by viewModel.customCategories.collectAsState()
    val customNames = customCategories.map { it.name }

    var showCustomInput by remember { mutableStateOf(false) }
    var customInput by remember { mutableStateOf("") }

    // ★ 삭제 시 ViewModel 호출
    val removeCustomCategory: (String) -> Unit = { name ->
        viewModel.deleteCategory(name)
        if (category == name) category = baseCategories.first()
    }

    // 최종 금액 미리보기 계산
    fun calcFinalAmount(): Int {
        val base = amount.toIntOrNull() ?: 0
        if (!discountEnabled) return base
        val p = (discountPercent.toIntOrNull() ?: 0).coerceIn(0, 100)
        return base * (100 - p) / 100
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("내역 추가") }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {

            // 날짜 입력
            OutlinedTextField(
                value = date,
                onValueChange = { date = it },
                label = { Text("날짜") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            // 수입/지출 선택
            Row {
                FilterChip(selected = type == "지출", onClick = { type = "지출" }, label = { Text("지출") })
                Spacer(modifier = Modifier.width(8.dp))
                FilterChip(selected = type == "수입", onClick = { type = "수입" }, label = { Text("수입") })
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 금액
            OutlinedTextField(
                value = amount,
                onValueChange = { amount = it.filter { c -> c.isDigit() } },
                label = { Text("금액") },
                modifier = Modifier.fillMaxWidth()
            )

            // ========== 할인 ==========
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
                    Text(
                        "→ ${calcFinalAmount()}원",
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // ========== 고정지출 ==========
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = isFixed,
                    onCheckedChange = { isFixed = it }
                )
                Text("고정지출")
            }

            if (isFixed) {
                Column(modifier = Modifier.padding(start = 8.dp)) {
                    // 주기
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

                    // 매주일 때 요일 선택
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

                    // 종료일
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
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 카테고리
            Text("카테고리")
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                maxItemsInEachRow = 4
            ) {
                (baseCategories + customNames).forEach { c ->
                    FilterChip(
                        selected = category == c,
                        onClick = { category = c },
                        label = { Text(c) }
                    )
                }
                FilterChip(
                    selected = showCustomInput,
                    onClick = {
                        showCustomInput = !showCustomInput
                        if (showCustomInput) customInput = ""
                    },
                    label = { Text("임의추가") }
                )
            }

            // 임의추가 입력부
            if (showCustomInput) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = customInput,
                        onValueChange = { customInput = it },
                        label = { Text("새 카테고리") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val name = customInput.trim()
                            if (name.isNotBlank() &&
                                name !in baseCategories &&
                                name !in customNames
                            ) {
                                viewModel.addCategory(name)   // ★ DB에 저장
                                category = name
                            }
                            customInput = ""
                            showCustomInput = false
                        }
                    ) { Text("추가") }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 메모
            OutlinedTextField(
                value = memo, onValueChange = { memo = it },
                label = { Text("메모") }, modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))

            // 저장
            Button(
                onClick = {
                    if (amount.isNotBlank()) {
                        val base = amount.toInt()
                        val p = if (discountEnabled) (discountPercent.toIntOrNull() ?: 0).coerceIn(0, 100) else 0
                        val finalAmt = base * (100 - p) / 100

                        viewModel.addTransaction(
                            Transaction(
                                id = 0,
                                type = type,
                                amount = finalAmt,
                                originalAmount = if (discountEnabled) base else finalAmt,
                                discountPercent = p,
                                category = category,
                                memo = memo,
                                date = date,
                                isFixed = isFixed,
                                recurringType = if (isFixed) recurringType else "",
                                recurringWeekday = if (isFixed && recurringType == "매주") recurringWeekday else -1,
                                recurringEndDate = if (isFixed && !endDateUndecided) endDate else "",
                                recurringGroupId = if (isFixed) System.currentTimeMillis() else 0L
                            )
                        )
                        onBack()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("저장") }

            // ★ 임의 추가된 카테고리 삭제 영역 (중복 제거, 한 번만)
            if (customNames.isNotEmpty()) {
                Spacer(modifier = Modifier.height(24.dp))
                Text("추가한 카테고리 삭제")
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    maxItemsInEachRow = 4
                ) {
                    customNames.forEach { c ->
                        InputChip(
                            selected = false,
                            onClick = { removeCustomCategory(c) },
                            label = { Text(c) },
                            trailingIcon = {
                                Icon(Icons.Default.Close, contentDescription = "삭제")
                            }
                        )
                    }
                }
            }
        }
    }
}