package com.example.myapplication.finance

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.finance.data.AppDatabase
import com.example.myapplication.finance.data.Transaction
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.content
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.SharingStarted.Companion.WhileSubscribed
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FinanceViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    private val dao = db.transactionDao()

    private val generativeModel = Firebase.ai.generativeModel(
        modelName = "gemini-flash-latest",
    )

    private val _aiAdvice = MutableStateFlow<String?>(null)
    val aiAdvice: StateFlow<String?> = _aiAdvice.asStateFlow()

    private val _isAiLoading = MutableStateFlow(false)
    val isAiLoading: StateFlow<Boolean> = _isAiLoading.asStateFlow()

    val allTransactions: StateFlow<List<Transaction>> = dao.getAllTransactions()
        .stateIn(viewModelScope, WhileSubscribed(5000), emptyList())

    val totalIncome: StateFlow<Double?> = dao.getTotalIncome()
        .stateIn(viewModelScope, WhileSubscribed(5000), 0.0)

    val totalExpense: StateFlow<Double?> = dao.getTotalExpense()
        .stateIn(viewModelScope, WhileSubscribed(5000), 0.0)

    fun getAiAdvice() {
        val transactions = allTransactions.value
        if (transactions.isEmpty()) {
            _aiAdvice.value = "Bạn chưa có giao dịch nào để mình phân tích."
            return
        }

        val summary = transactions.filter { it.amount < 0 }
            .groupBy { it.category }
            .mapValues { it.value.sumOf { tx -> tx.amount } }
            .entries.joinToString { "${it.key}: ${it.value} VNĐ" }

        val prompt = "Đây là danh sách chi tiêu của tôi: $summary. " +
                "Hãy đóng vai chuyên gia tài chính, phân tích ngắn gọn và đưa ra 1 lời khuyên tiết kiệm cụ thể bằng tiếng Việt."

        viewModelScope.launch(Dispatchers.IO) {
            _isAiLoading.value = true
            try {
                val response = generativeModel.generateContent(prompt)
                _aiAdvice.value = response.text
            } catch (e: Exception) {
                _aiAdvice.value = "Lỗi khi lấy lời khuyên: ${e.localizedMessage}"
            } finally {
                _isAiLoading.value = false
            }
        }
    }
}
