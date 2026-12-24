package com.example.moneybook2.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class Transaction(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String,          // "수입" or "지출"
    val amount: Int,           // 실제 저장 금액 (할인 적용 후)
    val category: String,      // 카테고리
    val memo: String = "",     // 메모
    val date: String,          // "2025-01-15" 형식

    // ===== 할인 =====
    val originalAmount: Int = 0,
    val discountPercent: Int = 0,

    // ===== 고정지출 =====
    val isFixed: Boolean = false,
    val recurringType: String = "",
    val recurringWeekday: Int = -1,
    val recurringEndDate: String = "",
    val recurringGroupId: Long = 0L
)