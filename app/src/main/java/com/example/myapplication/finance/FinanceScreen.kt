package com.example.myapplication.finance

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.finance.data.Transaction
import java.text.NumberFormat
import java.util.*

@Composable
fun FinanceScreen(viewModel: FinanceViewModel = viewModel()) {
    val transactions by viewModel.allTransactions.collectAsState()
    val income by viewModel.totalIncome.collectAsState()
    val expense by viewModel.totalExpense.collectAsState()
    val aiAdvice by viewModel.aiAdvice.collectAsState()
    val isAiLoading by viewModel.isAiLoading.collectAsState()
    
    val context = LocalContext.current
    val currencyFormatter = NumberFormat.getCurrencyInstance(Locale("vi", "VN"))

    // Permission handling
    var hasSmsPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.RECEIVE_SMS
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED
        )
    }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        hasSmsPermission = permissions[android.Manifest.permission.RECEIVE_SMS] == true
    }

    // Convert transactions to SpendingData for the chart
    val chartData = remember(transactions) {
        transactions.filter { it.amount < 0 }
            .groupBy { it.category }
            .map { (category, list) ->
                SpendingData(
                    category = category,
                    amount = Math.abs(list.sumOf { it.amount }).toFloat(),
                    color = when (category) {
                        "Ăn uống" -> Color.Red
                        "Di chuyển" -> Color.Blue
                        "Mua sắm" -> Color.Magenta
                        else -> Color.Gray
                    }
                )
            }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Quản lý chi tiêu",
                style = MaterialTheme.typography.headlineMedium
            )
            
            if (!hasSmsPermission) {
                Button(onClick = {
                    launcher.launch(
                        arrayOf(
                            android.Manifest.permission.RECEIVE_SMS,
                            android.Manifest.permission.READ_SMS
                        )
                    )
                }) {
                    Text("Cấp quyền")
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Summary Card
        Card(
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Row(
                modifier = Modifier.padding(16.dp).fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Thu nhập", style = MaterialTheme.typography.labelMedium)
                    Text(currencyFormatter.format(income ?: 0.0), color = Color(0xFF4CAF50))
                }
                Column {
                    Text("Chi tiêu", style = MaterialTheme.typography.labelMedium)
                    Text(currencyFormatter.format(expense ?: 0.0), color = Color.Red)
                }
            }
        }

        // AI Advice Section
        Card(
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "Trợ lý AI Gemini", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.weight(1f))
                    if (isAiLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    } else {
                        TextButton(onClick = { viewModel.getAiAdvice() }) {
                            Text("Lấy lời khuyên")
                        }
                    }
                }
                
                aiAdvice?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodyMedium,
                        fontStyle = FontStyle.Italic,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                } ?: Text(
                    text = "Nhấn để nhận phân tích chi tiêu từ AI.",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }

        if (chartData.isNotEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "Phân bổ chi tiêu", style = MaterialTheme.typography.titleMedium)
                    SimpleBarChart(data = chartData)
                }
            }
        }

        Text(
            text = "Giao dịch gần đây",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(vertical = 8.dp)
        )

        LazyColumn(modifier = Modifier.weight(1f)) {
            items(transactions) { tx ->
                TransactionItem(tx, currencyFormatter)
            }
        }
    }
}

@Composable
fun TransactionItem(tx: Transaction, formatter: NumberFormat) {
    ListItem(
        headlineContent = { Text(tx.category) },
        supportingContent = { Text(tx.sender) },
        trailingContent = { 
            Text(
                formatter.format(tx.amount),
                color = if (tx.amount >= 0) Color(0xFF4CAF50) else Color.Red
            ) 
        }
    )
}
