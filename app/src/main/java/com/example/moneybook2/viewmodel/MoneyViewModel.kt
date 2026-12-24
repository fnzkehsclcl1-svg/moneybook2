package com.example.moneybook2.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.example.moneybook2.data.AppDatabase
import com.example.moneybook2.data.Category
import com.example.moneybook2.data.Transaction
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MoneyViewModel(app: Application) : AndroidViewModel(app) {

    private val db = Room.databaseBuilder(
        app.applicationContext,
        AppDatabase::class.java,
        "moneybook.db"
    )
        // ★ AppDatabase에 정의된 마이그레이션 참조 (1→2, 2→3)
        .addMigrations(AppDatabase.MIGRATION_1_2, AppDatabase.MIGRATION_2_3)
        .build()

    private val dao = db.transactionDao()
    private val categoryDao = db.categoryDao()  // ★ 추가

    val transactions = dao.getAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // ★ 임의 추가 카테고리 목록 (DB 연동)
    val customCategories = categoryDao.getAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addTransaction(t: Transaction) = viewModelScope.launch {
        dao.insert(t)
    }

    fun deleteTransaction(t: Transaction) = viewModelScope.launch {
        dao.delete(t)
    }

    // ★ id 기반 삭제 추가 (고정지출 펼친 항목 삭제용)
    fun deleteTransactionById(id: Long) = viewModelScope.launch {
        dao.deleteById(id)
    }

    fun updateTransaction(t: Transaction) = viewModelScope.launch {
        dao.update(t)
    }

    // ★ 카테고리 추가
    fun addCategory(name: String) = viewModelScope.launch {
        categoryDao.insert(Category(name = name))
    }

    // ★ 카테고리 삭제
    fun deleteCategory(name: String) = viewModelScope.launch {
        categoryDao.deleteByName(name)
    }
}