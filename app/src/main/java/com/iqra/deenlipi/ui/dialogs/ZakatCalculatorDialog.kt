package com.iqra.deenlipi.ui.dialogs

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.iqra.deenlipi.config.BengaliFormat
import com.iqra.deenlipi.ui.theme.DeepEmerald
import com.iqra.deenlipi.ui.theme.PrimaryGreen
import com.iqra.deenlipi.ui.theme.SoftGold

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ZakatCalculatorDialog(
    onDismiss: () -> Unit
) {
    var cashStr by remember { mutableStateOf("") }
    var goldStr by remember { mutableStateOf("") }
    var investmentStr by remember { mutableStateOf("") }
    var debtStr by remember { mutableStateOf("") }

    val cash = cashStr.toDoubleOrNull() ?: 0.0
    val gold = goldStr.toDoubleOrNull() ?: 0.0
    val investment = investmentStr.toDoubleOrNull() ?: 0.0
    val debt = debtStr.toDoubleOrNull() ?: 0.0

    val netWealth = (cash + gold + investment - debt).coerceAtLeast(0.0)
    // Zakat rate is 2.5% (1/40th)
    val zakatPayable = netWealth * 0.025
    val hasInput = cash > 0 || gold > 0 || investment > 0 || debt > 0

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        val safeInsets = com.iqra.deenlipi.ui.components.rememberSafeDialogInsets()
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surface)
                .padding(top = safeInsets.top, bottom = safeInsets.bottom)
                .imePadding()
                .testTag("zakat_calculator_dialog"),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                TopAppBar(
                    windowInsets = WindowInsets(0, 0, 0, 0),
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Calculate,
                                contentDescription = null,
                                tint = PrimaryGreen,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "যাকাত ক্যালকুলেটর",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "নিসাব ও বার্ষিক ২.৫% যাকাতের হিসাব",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "বন্ধ করুন")
                        }
                    },
                    actions = {
                        if (hasInput) {
                            TextButton(
                                onClick = {
                                    cashStr = ""
                                    goldStr = ""
                                    investmentStr = ""
                                    debtStr = ""
                                }
                            ) {
                                Text("রিসেট", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Live Calculated Result Hero Card
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = DeepEmerald,
                    border = BorderStroke(1.dp, SoftGold),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "নিট যাকাতযোগ্য সম্পদ: ৳ ${BengaliFormat.number(netWealth.toLong())}",
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "মোট যাকাত প্রযোজ্য (২.৫%):",
                            fontSize = 13.sp,
                            color = Color.White.copy(alpha = 0.92f)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "৳ ${BengaliFormat.number(zakatPayable.toLong())}",
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold,
                            color = SoftGold,
                            modifier = Modifier.testTag("zakat_payable_amount")
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "নিসাব (৮৫ গ্রাম স্বর্ণ বা ৫৯৫ গ্রাম রূপার সমমূল্য) ১ বছর পূর্ণ থাকলে ২.৫% যাকাত ফরজ হয়।",
                            fontSize = 11.sp,
                            lineHeight = 16.sp,
                            color = Color.White.copy(alpha = 0.82f),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // Categorized Wealth Input Card
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "সম্পদ ও দায়ের বিবরণ",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )

                        OutlinedTextField(
                            value = cashStr,
                            onValueChange = { cashStr = it.filter { ch -> ch.isDigit() || ch == '.' } },
                            label = { Text("নগদ টাকা ও ব্যাংক ব্যালেন্স (৳)", fontSize = 12.sp) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("zakat_cash_input"),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = goldStr,
                            onValueChange = { goldStr = it.filter { ch -> ch.isDigit() || ch == '.' } },
                            label = { Text("স্বর্ণ ও রূপার বাজারমূল্য (৳)", fontSize = 12.sp) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("zakat_gold_input"),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = investmentStr,
                            onValueChange = { investmentStr = it.filter { ch -> ch.isDigit() || ch == '.' } },
                            label = { Text("ব্যবসায়িক পুঁজি ও বিনিয়োগ (৳)", fontSize = 12.sp) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("zakat_investment_input"),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = debtStr,
                            onValueChange = { debtStr = it.filter { ch -> ch.isDigit() || ch == '.' } },
                            label = { Text("মাইনাস: বর্তমান ঋণ ও দেনা (৳)", fontSize = 12.sp) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("zakat_debt_input"),
                            singleLine = true
                        )
                    }
                }
            }
        }
    }
}
