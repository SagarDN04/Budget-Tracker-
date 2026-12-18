package com.example.solospend

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.solospend.data.ExpenseEntity
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(viewModel: SoloSpendViewModel) {
    val scrollState = rememberScrollState()
    val expenses by viewModel.allExpenses.collectAsStateWithLifecycle()
    val totalSpent by viewModel.totalSpent.collectAsStateWithLifecycle()
    val budget by viewModel.monthlyBudget.collectAsStateWithLifecycle()
    val remaining = budget - totalSpent
    val progress = if (budget > 0) (totalSpent / budget).toFloat() else 0f

    var showAddSheet by remember { mutableStateOf(false) }
    var showBudgetSheet by remember { mutableStateOf(false) }

    val accentTurquoise = Color(0xFF4AB8C2)
    val primaryLight = Color(0xFF2E8B9A)

    Scaffold(
        containerColor = Color.Transparent,
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddSheet = true },
                containerColor = Color.Transparent,
                contentColor = Color.White,
                modifier = Modifier
                    .padding(bottom = 16.dp)
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(accentTurquoise, primaryLight)
                        ),
                        shape = RoundedCornerShape(16.dp)
                    ),
                elevation = FloatingActionButtonDefaults.elevation(0.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add")
                Spacer(modifier = Modifier.width(8.dp))
                Text("Add Expense", fontWeight = FontWeight.SemiBold)
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF000000),
                            Color(0xFF050505),
                            Color(0xFF0A0A0A)
                        )
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(horizontal = 24.dp)
                    .padding(top = 64.dp, bottom = 120.dp)
            ) {
                Text(
                    text = "Solo Spend",
                    color = Color.White,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                
                Spacer(modifier = Modifier.height(32.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BalanceHero(
                        modifier = Modifier.weight(1f),
                        remaining = remaining,
                        spent = totalSpent,
                        budget = budget,
                        progress = progress,
                        onEditBudget = { showBudgetSheet = true }
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    DatePill()
                }

                Spacer(modifier = Modifier.height(32.dp))
                
                SectionTitle(title = "Overview", subtitle = "Track your spending insights")
                Spacer(modifier = Modifier.height(24.dp))
                
                SummaryCards(totalSpent = totalSpent, expensesCount = expenses.size)

                Spacer(modifier = Modifier.height(28.dp))
                SectionTitle(title = "History", subtitle = "Recent expenses")
                Spacer(modifier = Modifier.height(18.dp))
                
                if (expenses.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No expenses yet", color = Color.White.copy(alpha = 0.5f))
                    }
                } else {
                    for (expense in expenses.take(10)) {
                        ExpenseItem(expense)
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            }
        }
        
        if (showAddSheet) {
            ModalBottomSheet(
                onDismissRequest = { showAddSheet = false },
                sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
                containerColor = Color(0xFFE2F1F0),
                shape = RoundedCornerShape(topStart = 34.dp, topEnd = 34.dp)
            ) {
                AddExpenseContent(
                    onSave = { amt, category, note ->
                        viewModel.addExpense(amt, category, note)
                        showAddSheet = false
                    },
                    onClose = { showAddSheet = false }
                )
            }
        }

        if (showBudgetSheet) {
            ModalBottomSheet(
                onDismissRequest = { showBudgetSheet = false },
                sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
                containerColor = Color(0xFFE2F1F0),
                shape = RoundedCornerShape(topStart = 34.dp, topEnd = 34.dp)
            ) {
                SetBudgetContent(
                    currentBudget = budget,
                    onSave = { newBudget ->
                        viewModel.setMonthlyBudget(newBudget)
                        showBudgetSheet = false
                    },
                    onClose = { showBudgetSheet = false }
                )
            }
        }
    }
}

@Composable
fun SummaryCards(totalSpent: Double, expensesCount: Int) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Card(
            modifier = Modifier.weight(1f).height(120.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.05f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Total Spent", color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
                Spacer(modifier = Modifier.weight(1f))
                Text("₹${totalSpent.toInt()}", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text("$expensesCount items", color = Color.White.copy(alpha = 0.5f), fontSize = 12.sp)
            }
        }
        Spacer(modifier = Modifier.width(16.dp))
        Card(
            modifier = Modifier.weight(1f).height(120.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.05f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Daily Avg", color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
                Spacer(modifier = Modifier.weight(1f))
                Text("₹${(totalSpent/30).toInt()}", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text("est. monthly", color = Color.White.copy(alpha = 0.5f), fontSize = 12.sp)
            }
        }
    }
}

@Composable
fun ExpenseItem(expense: ExpenseEntity) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.05f))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(expense.category, color = Color.White, fontWeight = FontWeight.Bold)
            if (expense.note.isNotEmpty()) {
                Text(expense.note, color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp)
            }
        }
        Text("₹${expense.amount.toInt()}", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddExpenseContent(onSave: (Double, String, String) -> Unit, onClose: () -> Unit) {
    var amount by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Dining") }
    val categories = listOf("Dining", "Grocery", "Transport", "Shopping", "Bills", "Health", "Others")

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp)
            .padding(bottom = 32.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Add Expense", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = Color.Black)
            Spacer(modifier = Modifier.weight(1f))
            IconButton(onClick = onClose) {
                Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.Black)
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
        TextField(
            value = amount,
            onValueChange = { amount = it },
            placeholder = { Text("₹ 0.00", color = Color.Gray) },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            colors = TextFieldDefaults.colors(
                unfocusedContainerColor = Color(0xFFF7FBFB),
                focusedContainerColor = Color(0xFFF7FBFB),
                unfocusedIndicatorColor = Color.Transparent,
                focusedIndicatorColor = Color.Transparent
            ),
            shape = RoundedCornerShape(24.dp)
        )
        Spacer(modifier = Modifier.height(20.dp))
        
        Text("Category", fontWeight = FontWeight.Bold, color = Color.Black)
        Spacer(modifier = Modifier.height(12.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(categories) { cat ->
                val isSelected = selectedCategory == cat
                Surface(
                    onClick = { selectedCategory = cat },
                    shape = RoundedCornerShape(20.dp),
                    color = if (isSelected) Color(0xFF3DBCC0) else Color.White,
                    contentColor = if (isSelected) Color.White else Color.Black,
                    modifier = Modifier.border(
                        1.dp, 
                        if (isSelected) Color.Transparent else Color.Black.copy(alpha = 0.1f), 
                        RoundedCornerShape(20.dp)
                    )
                ) {
                    Text(cat, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp), fontWeight = FontWeight.SemiBold)
                }
            }
        }
        
        Spacer(modifier = Modifier.height(20.dp))
        TextField(
            value = note,
            onValueChange = { note = it },
            placeholder = { Text("Write a note...", color = Color.Gray) },
            modifier = Modifier.fillMaxWidth().height(100.dp),
            colors = TextFieldDefaults.colors(
                unfocusedContainerColor = Color(0xFFF7FBFB),
                focusedContainerColor = Color(0xFFF7FBFB),
                unfocusedIndicatorColor = Color.Transparent,
                focusedIndicatorColor = Color.Transparent
            ),
            shape = RoundedCornerShape(24.dp)
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = { 
                amount.toDoubleOrNull()?.let { onSave(it, selectedCategory, note) }
            },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0D7C80))
        ) {
            Text("Save Expense", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun SetBudgetContent(
    currentBudget: Double,
    onSave: (Double) -> Unit,
    onClose: () -> Unit
) {
    val initialText = if (currentBudget % 1.0 == 0.0) {
        currentBudget.toInt().toString()
    } else {
        currentBudget.toString()
    }
    var budgetInput by remember(currentBudget) { mutableStateOf(initialText) }
    val parsedBudget = budgetInput.trim().toDoubleOrNull()
    val isValid = parsedBudget != null && parsedBudget > 0.0

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp)
            .padding(bottom = 32.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "Set Monthly Budget",
                fontSize = 26.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.Black
            )
            Spacer(modifier = Modifier.weight(1f))
            IconButton(onClick = onClose) {
                Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.Black)
            }
        }
        Spacer(modifier = Modifier.height(20.dp))
        TextField(
            value = budgetInput,
            onValueChange = { budgetInput = it },
            placeholder = { Text("₹ 10000", color = Color.Gray) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            colors = TextFieldDefaults.colors(
                unfocusedContainerColor = Color(0xFFF7FBFB),
                focusedContainerColor = Color(0xFFF7FBFB),
                unfocusedIndicatorColor = Color.Transparent,
                focusedIndicatorColor = Color.Transparent
            ),
            shape = RoundedCornerShape(24.dp)
        )
        if (budgetInput.isNotEmpty() && !isValid) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Enter a valid budget greater than 0",
                color = Color(0xFFB00020),
                fontSize = 12.sp
            )
        }
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = { parsedBudget?.let(onSave) },
            enabled = isValid,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0D7C80))
        ) {
            Text("Save Budget", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun BalanceHero(
    modifier: Modifier = Modifier,
    remaining: Double,
    spent: Double,
    budget: Double,
    progress: Float,
    onEditBudget: () -> Unit
) {
    val accentTurquoise = Color(0xFF4AB8C2)
    val primaryLight = Color(0xFF2E8B9A)
    val accentSage = Color(0xFF7AB8A3)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(32.dp))
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(accentTurquoise, primaryLight, accentSage)
                )
            )
            .clickable(onClick = onEditBudget)
            .padding(24.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "REMAINING BUDGET",
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.2.sp,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Edit Budget",
                    tint = Color.White.copy(alpha = 0.9f),
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                "₹${remaining.toInt()}",
                color = Color.White,
                fontSize = 36.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                LinearProgressIndicator(
                    progress = progress.coerceIn(0f, 1f),
                    modifier = Modifier
                        .weight(1f)
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = Color.White,
                    trackColor = Color.White.copy(alpha = 0.24f)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    "${(progress * 100).toInt()}%",
                    color = Color.White.copy(alpha = 0.9f),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "Spent ₹${spent.toInt()} of ₹${budget.toInt()}",
                color = Color.White.copy(alpha = 0.85f),
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun DatePill() {
    val now = LocalDateTime.now()
    val dateFormatter = DateTimeFormatter.ofPattern("dd/MM")
    val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(24.dp))
            .background(Color.White.copy(alpha = 0.15f))
            .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(24.dp))
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = now.format(dateFormatter),
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = now.format(timeFormatter),
                color = Color.White.copy(alpha = 0.8f),
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun SectionTitle(title: String, subtitle: String) {
    Column {
        Box(
            modifier = Modifier
                .background(Color.White.copy(alpha = 0.1f), RoundedCornerShape(20.dp))
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Text(
                text = title,
                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = subtitle,
            color = Color.White.copy(alpha = 0.7f),
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium
        )
    }
}
