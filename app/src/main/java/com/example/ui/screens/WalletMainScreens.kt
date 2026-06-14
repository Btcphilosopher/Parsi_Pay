package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Contact
import com.example.data.model.Transaction
import com.example.ui.components.FarsiStrings
import com.example.ui.components.QrCodeView
import com.example.ui.theme.*
import com.example.ui.viewmodel.WalletStep
import com.example.ui.viewmodel.WalletViewModel
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun DashboardScreen(
    viewModel: WalletViewModel,
    onNavigateToSend: () -> Unit,
    onNavigateToReceive: () -> Unit,
    onNavigateToHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    val btcBalance by viewModel.btcBalance.collectAsState()
    val usdtBalance by viewModel.usdtBalance.collectAsState()
    val transactions by viewModel.transactionHistory.collectAsState()
    val prices by viewModel.priceState.collectAsState()

    // Calculations
    val totalBtcUsd = btcBalance * prices.btcUsd
    val totalUsdtUsd = usdtBalance * prices.usdtUsd
    val totalPortfolioUsd = totalBtcUsd + totalUsdtUsd
    val totalPortfolioIrr = totalPortfolioUsd * prices.usdToIrrRate

    val dfUsd = remember { DecimalFormat("$#,##0.00") }
    val dfCrypto = remember { DecimalFormat("0.000000") }
    val dfTether = remember { DecimalFormat("#,##0.00") }
    val dfIrr = remember { DecimalFormat("#,##0") }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(LightGrayBg)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "سلام کاربر گرامی 👋",
                        fontSize = 14.sp,
                        color = Color.Gray,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "کیف پول امن شما",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = DeepBlue
                    )
                }

                // Demo Test Faucet button on Dashboard
                Button(
                    onClick = { viewModel.triggerFaucet() },
                    colors = ButtonDefaults.buttonColors(containerColor = TetherGreen),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(38.dp)
                ) {
                    Icon(Icons.Default.CloudDownload, contentDescription = null, modifier = Modifier.size(16.dp), tint = SoftWhite)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("دریافت تستی", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SoftWhite)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Total Portfolio Balance Card
            Card(
                colors = CardDefaults.cardColors(containerColor = DeepBlue),
                shape = RoundedCornerShape(32.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(12.dp, RoundedCornerShape(32.dp))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(32.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(DeepBlue, Color(0xFF1D4ED8))
                            )
                        )
                ) {
                    // Decorative circular geometric balance element in top corner background
                    Box(
                        modifier = Modifier
                            .size(128.dp)
                            .offset(x = 64.dp, y = (-64).dp)
                            .background(Color.White.copy(alpha = 0.12f), CircleShape)
                            .align(Alignment.TopEnd)
                    )

                    Column(
                        modifier = Modifier.padding(28.dp)
                    ) {
                        Text(
                            text = FarsiStrings.totalBalance,
                            color = Color(0xFFDBEAFE),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "${dfIrr.format(totalPortfolioIrr / 10000)} تومان", // Convert Rials to Tomans
                            color = SoftWhite,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Black
                        )

                        Text(
                            text = "${dfUsd.format(totalPortfolioUsd)} USD",
                            color = Color(0xFF93C5FD),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        // Buttons
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Button(
                                onClick = onNavigateToSend,
                                colors = ButtonDefaults.buttonColors(containerColor = SoftWhite),
                                shape = RoundedCornerShape(18.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp)
                                    .testTag("dashboard_send_btn")
                            ) {
                                Icon(Icons.Default.ArrowUpward, contentDescription = null, tint = DeepBlue)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(FarsiStrings.sendBtn, color = DeepBlue, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }

                            Button(
                                onClick = onNavigateToReceive,
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1D4ED8)),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
                                shape = RoundedCornerShape(18.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp)
                                    .testTag("dashboard_receive_btn")
                            ) {
                                Icon(Icons.Default.ArrowDownward, contentDescription = null, tint = SoftWhite)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(FarsiStrings.receiveBtn, color = SoftWhite, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Asset balances
            Text(
                text = "دارایی‌های شما",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = DeepBlue,
                modifier = Modifier.padding(horizontal = 4.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // BTC Card
            Card(
                colors = CardDefaults.cardColors(containerColor = SoftWhite),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, CardBorderGray),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
                    .shadow(2.dp, RoundedCornerShape(24.dp))
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFFFEF3C7)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("₿", fontSize = 26.sp, color = BitcoinGold, fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text("بیت‌کوین (Bitcoin)", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text(
                            "قیمت: ${dfIrr.format(prices.btcIrr / 10000)} تومان",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            "${dfCrypto.format(btcBalance)} BTC",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            fontFamily = FontFamily.Monospace,
                            color = DeepBlue
                        )
                        Text(
                            "${dfUsd.format(totalBtcUsd)} USD",
                            fontSize = 13.sp,
                            color = Color.Gray
                        )
                    }
                }
            }

            // USDT Card
            Card(
                colors = CardDefaults.cardColors(containerColor = SoftWhite),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, CardBorderGray),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
                    .shadow(2.dp, RoundedCornerShape(24.dp))
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFFCCFBF1)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("₮", fontSize = 24.sp, color = TetherGreen, fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text("تتر (Tether TRC-20)", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text(
                            "قیمت: ${dfIrr.format(prices.usdtIrr / 10000)} تومان",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            "${dfTether.format(usdtBalance)} USDT",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            fontFamily = FontFamily.Monospace,
                            color = TetherGreen
                        )
                        Text(
                            "${dfUsd.format(totalUsdtUsd)} USD",
                            fontSize = 13.sp,
                            color = Color.Gray
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Recent activity header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = FarsiStrings.recentActivity,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = DeepBlue
                )

                TextButton(onClick = onNavigateToHistory) {
                    Text(FarsiStrings.viewAllTxs, color = LightBlue, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }

            // Simple preview list of 3 transactions
            if (transactions.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(FarsiStrings.emptyTransactions, fontSize = 13.sp, color = Color.Gray)
                }
            } else {
                for (tx in transactions.take(3)) {
                    TransactionRow(tx = tx)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun SendScreen(
    viewModel: WalletViewModel,
    modifier: Modifier = Modifier
) {
    val contacts by viewModel.contactsList.collectAsState()
    val prices by viewModel.priceState.collectAsState()
    val btcBalance by viewModel.btcBalance.collectAsState()
    val usdtBalance by viewModel.usdtBalance.collectAsState()

    var selectedAsset by remember { mutableStateOf("BTC") }
    var recipientAddress by remember { mutableStateOf("") }
    var amountStr by remember { mutableStateOf("") }
    var pinConfirmInput by remember { mutableStateOf("") }
    
    var showPinDialog by remember { mutableStateOf(false) }
    var showContactsDialog by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val dfIrr = remember { DecimalFormat("#,##0") }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(LightGrayBg)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Text(
                text = FarsiStrings.sendAssetTitle,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = DeepBlue
            )

            Text(
                text = FarsiStrings.sendSub,
                fontSize = 13.sp,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Send Fields Card
            Card(
                colors = CardDefaults.cardColors(containerColor = SoftWhite),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, CardBorderGray),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    // Pick asset
                    Text(FarsiStrings.selectAsset, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (selectedAsset == "BTC") Color(0xFFFEF3C7) else LightGrayBg,
                            border = BorderStroke(1.5.dp, if (selectedAsset == "BTC") BitcoinGold else Color.Transparent),
                            modifier = Modifier
                                .weight(1f)
                                .clickable { selectedAsset = "BTC" }
                                .padding(2.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("₿ Bitcoin (SegWit)", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text("موجودی: $btcBalance BTC", fontSize = 11.sp, color = Color.Gray)
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (selectedAsset == "USDT") Color(0xFFD1FAE5) else LightGrayBg,
                            border = BorderStroke(1.5.dp, if (selectedAsset == "USDT") TetherGreen else Color.Transparent),
                            modifier = Modifier
                                .weight(1f)
                                .clickable { selectedAsset = "USDT" }
                                .padding(2.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("$ Tether (TRC20)", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text("موجودی: $usdtBalance USDT", fontSize = 11.sp, color = Color.Gray)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Address Fields
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(FarsiStrings.destinationAddr, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        
                        TextButton(
                            onClick = { showContactsDialog = true },
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Icon(Icons.Default.ContactPhone, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("پر کردن از مخاطبین", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    
                    OutlinedTextField(
                        value = recipientAddress,
                        onValueChange = { recipientAddress = it },
                        placeholder = { Text(FarsiStrings.enterAddressHint, fontSize = 13.sp, color = Color.LightGray) },
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("send_address_input"),
                        trailingIcon = {
                            IconButton(onClick = { /* Simulated scanning */ 
                                recipientAddress = if (selectedAsset == "BTC") "bc1qdemoaddress9841zwy" else "TUSDTdemorecipientaddresstrc20"
                                Toast.makeText(context, "پردازش QR کد آدرس...", Toast.LENGTH_SHORT).show()
                            }) {
                                Icon(Icons.Default.QrCodeScanner, contentDescription = "Scan", tint = DeepBlue)
                            }
                        }
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // Amount
                    Text(FarsiStrings.amountLabel, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = amountStr,
                        onValueChange = { amountStr = it },
                        placeholder = { Text(FarsiStrings.enterAmountHint, fontSize = 14.sp) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("send_amount_input"),
                        trailingIcon = {
                            TextButton(onClick = {
                                amountStr = if (selectedAsset == "BTC") btcBalance.toString() else usdtBalance.toString()
                            }) {
                                Text("کل موجودی", fontWeight = FontWeight.Bold, color = LightBlue)
                            }
                        }
                    )

                    // Equivalent Display in Toman
                    val amtParsed = amountStr.toDoubleOrNull() ?: 0.0
                    val rate = if (selectedAsset == "BTC") prices.btcIrr else prices.usdtIrr
                    if (amtParsed > 0) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            "معادل تقریبی: ${dfIrr.format(amtParsed * rate / 10000)} تومان",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = ConfirmGreen
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Fee summary estimates
                    Divider(color = CardBorderGray)
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(FarsiStrings.estimateFee, fontSize = 12.sp, color = Color.Gray)
                        Text(
                            text = if (selectedAsset == "BTC") FarsiStrings.btcNetworkFee else FarsiStrings.usdtNetworkFee,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = DeepBlue
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    if (recipientAddress.isEmpty()) {
                        Toast.makeText(context, FarsiStrings.addressEmpty, Toast.LENGTH_SHORT).show()
                    } else if ((amountStr.toDoubleOrNull() ?: 0.0) <= 0.0) {
                        Toast.makeText(context, FarsiStrings.amountZero, Toast.LENGTH_SHORT).show()
                    } else {
                        showPinDialog = true
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = DeepBlue),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("send_submit_button")
            ) {
                Text(FarsiStrings.confirmTransaction, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = SoftWhite)
            }

            Spacer(modifier = Modifier.height(40.dp))
        }

        // Contact Select Dialog
        if (showContactsDialog) {
            AlertDialog(
                onDismissRequest = { showContactsDialog = false },
                title = { Text(FarsiStrings.contactsTitle, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = DeepBlue) },
                text = {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        if (contacts.isEmpty()) {
                            Text(FarsiStrings.noContacts, fontSize = 13.sp, color = Color.Gray, modifier = Modifier.padding(16.dp))
                        } else {
                            LazyColumn(modifier = Modifier.height(200.dp)) {
                                items(contacts) { contact ->
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = LightGrayBg),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp)
                                            .clickable {
                                                recipientAddress = contact.address
                                                selectedAsset = contact.assetType
                                                showContactsDialog = false
                                            }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Default.Person, contentDescription = null, tint = DeepBlue)
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Column {
                                                Text(contact.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                                Text(contact.address, maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 11.sp, color = Color.Gray)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showContactsDialog = false }) {
                        Text(FarsiStrings.cancel)
                    }
                }
            )
        }

        // Pin Check dialog
        if (showPinDialog) {
            AlertDialog(
                onDismissRequest = { showPinDialog = false },
                title = { Text(FarsiStrings.confirmSendPinTitle, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = DeepBlue) },
                text = {
                    Column {
                        Text(FarsiStrings.enterPinToConfirmSend, fontSize = 13.sp)
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = pinConfirmInput,
                            onValueChange = { if (it.length <= 4) pinConfirmInput = it },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("send_pin_input")
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.sendCrypto(
                                recipient = recipientAddress,
                                amount = amountStr.toDoubleOrNull() ?: 0.0,
                                assetType = selectedAsset,
                                pinConfirm = pinConfirmInput
                            ) { success, msg ->
                                Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                                if (success) {
                                    recipientAddress = ""
                                    amountStr = ""
                                    pinConfirmInput = ""
                                    showPinDialog = false
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = DeepBlue)
                    ) {
                        Text(FarsiStrings.submitTx)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showPinDialog = false }) {
                        Text(FarsiStrings.cancel)
                    }
                }
            )
        }
    }
}

@Composable
fun ReceiveScreen(
    viewModel: WalletViewModel,
    modifier: Modifier = Modifier
) {
    val btcAddr by viewModel.btcAddress.collectAsState()
    val usdtAddr by viewModel.usdtAddress.collectAsState()

    var selectedAsset by remember { mutableStateOf("BTC") }
    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(LightGrayBg)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = FarsiStrings.receiveAssetTitle,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = DeepBlue,
                modifier = Modifier.align(Alignment.Start)
            )

            Text(
                text = FarsiStrings.receiveSub,
                fontSize = 13.sp,
                color = Color.Gray,
                modifier = Modifier.align(Alignment.Start)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Pick asset to receive
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (selectedAsset == "BTC") Color(0xFFFEF3C7) else SoftWhite,
                    border = BorderStroke(1.5.dp, if (selectedAsset == "BTC") BitcoinGold else CardBorderGray),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { selectedAsset = "BTC" }
                ) {
                    Box(modifier = Modifier.padding(14.dp), contentAlignment = Alignment.Center) {
                        Text("₿ Bitcoin (BTC)", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (selectedAsset == "USDT") Color(0xFFD1FAE5) else SoftWhite,
                    border = BorderStroke(1.5.dp, if (selectedAsset == "USDT") TetherGreen else CardBorderGray),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { selectedAsset = "USDT" }
                ) {
                    Box(modifier = Modifier.padding(14.dp), contentAlignment = Alignment.Center) {
                        Text("$ Tether (USDT)", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            val currentAddress = if (selectedAsset == "BTC") btcAddr else usdtAddr

            // Modern high-fidelity QR Code drawing Canvas
            QrCodeView(
                data = currentAddress,
                qrColor = if (selectedAsset == "BTC") BitcoinGold else TetherGreen,
                modifier = Modifier
                    .size(240.dp)
                    .shadow(2.dp, RoundedCornerShape(16.dp))
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Address display card
            Card(
                colors = CardDefaults.cardColors(containerColor = SoftWhite),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, CardBorderGray),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (selectedAsset == "BTC") FarsiStrings.btcTargetAddress else FarsiStrings.usdtTargetAddress,
                        fontSize = 12.sp,
                        color = Color.Gray,
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = currentAddress,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = DeepBlue,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                clipboardManager.setText(AnnotatedString(currentAddress))
                                Toast.makeText(context, FarsiStrings.addressCopied, Toast.LENGTH_SHORT).show()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = DeepBlue),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = null, tint = SoftWhite)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(FarsiStrings.copyAddress, color = SoftWhite)
                        }

                        OutlinedButton(
                            onClick = {
                                Toast.makeText(context, "لینک با فرستنده به اشتراک گذاشته شد.", Toast.LENGTH_SHORT).show()
                            },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, DeepBlue),
                            modifier = Modifier
                                .weight(1.5f)
                                .height(44.dp)
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(FarsiStrings.shareAddress)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Faucet request trigger button
            OutlinedButton(
                onClick = { viewModel.triggerFaucet() },
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.5.dp, TetherGreen),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("receive_faucet_btn")
            ) {
                Icon(Icons.Default.SportsEsports, contentDescription = null, tint = TetherGreen)
                Spacer(modifier = Modifier.width(8.dp))
                Text(FarsiStrings.faucetBtn, color = TetherGreen, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

@Composable
fun TransactionsScreen(
    viewModel: WalletViewModel,
    modifier: Modifier = Modifier
) {
    val transactions by viewModel.transactionHistory.collectAsState()

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(LightGrayBg)
                .padding(16.dp)
        ) {
            Text(
                text = "تاریخچه تراکنش‌ها",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = DeepBlue
            )

            Text(
                text = "شامل کل پرداختی‌ها و دریافتی‌های این دستگاه",
                fontSize = 13.sp,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (transactions.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(FarsiStrings.emptyTransactions, fontSize = 14.sp, color = Color.Gray)
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(transactions) { tx ->
                        TransactionRow(tx = tx)
                    }
                }
            }
        }
    }
}

@Composable
fun ContactsScreen(
    viewModel: WalletViewModel,
    modifier: Modifier = Modifier
) {
    val contacts by viewModel.contactsList.collectAsState()
    var nameInput by remember { mutableStateOf("") }
    var addressInput by remember { mutableStateOf("") }
    var selectedAsset by remember { mutableStateOf("BTC") }
    var showAddDialog by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(LightGrayBg)
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = FarsiStrings.contactsTitle,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = DeepBlue
                    )
                    Text(
                        text = "مدیریت آدرس‌های پر تکرار شما",
                        fontSize = 13.sp,
                        color = Color.Gray
                    )
                }

                Button(
                    onClick = { showAddDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = DeepBlue),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp), tint = SoftWhite)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("افزودن", color = SoftWhite)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (contacts.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(FarsiStrings.noContacts, fontSize = 14.sp, color = Color.Gray)
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(contacts) { contact ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = SoftWhite),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, CardBorderGray),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(if (contact.assetType == "BTC") Color(0xFFFEF3C7) else Color(0xFFD1FAE5)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = if (contact.assetType == "BTC") "₿" else "$",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 18.sp,
                                            color = if (contact.assetType == "BTC") BitcoinGold else TetherGreen
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(12.dp))

                                    Column {
                                        Text(contact.name, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                        Text(
                                            contact.address,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 12.sp,
                                            color = Color.Gray
                                        )
                                    }
                                }

                                Row {
                                    IconButton(onClick = {
                                        clipboardManager.setText(AnnotatedString(contact.address))
                                        Toast.makeText(context, "آدرس مخاطب کپی شد.", Toast.LENGTH_SHORT).show()
                                    }) {
                                        Icon(Icons.Default.ContentCopy, contentDescription = "Copy", tint = LightBlue)
                                    }

                                    IconButton(onClick = { viewModel.deleteContact(contact.id) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = WarningRed)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Add Contact Dialog
        if (showAddDialog) {
            AlertDialog(
                onDismissRequest = { showAddDialog = false },
                title = { Text(FarsiStrings.addContact, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = DeepBlue) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(FarsiStrings.contactName, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        OutlinedTextField(
                            value = nameInput,
                            onValueChange = { nameInput = it },
                            placeholder = { Text("مثال: علی حسینی") },
                            shape = RoundedCornerShape(10.dp),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Text(FarsiStrings.contactAddress, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        OutlinedTextField(
                            value = addressInput,
                            onValueChange = { addressInput = it },
                            placeholder = { Text("bc1q... یا T...") },
                            shape = RoundedCornerShape(10.dp),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Text(FarsiStrings.contactAsset, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = selectedAsset == "BTC", onClick = { selectedAsset = "BTC" })
                                Text("₿ Bitcoin")
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = selectedAsset == "USDT", onClick = { selectedAsset = "USDT" })
                                Text("$ USDT (Tether)")
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (nameInput.isEmpty()) {
                                Toast.makeText(context, FarsiStrings.contactNameEmpty, Toast.LENGTH_SHORT).show()
                            } else if (addressInput.isEmpty()) {
                                Toast.makeText(context, FarsiStrings.contactAddressEmpty, Toast.LENGTH_SHORT).show()
                            } else {
                                viewModel.saveContact(nameInput, addressInput, selectedAsset)
                                nameInput = ""
                                addressInput = ""
                                showAddDialog = false
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = DeepBlue)
                    ) {
                        Text(FarsiStrings.saveContact)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAddDialog = false }) {
                        Text(FarsiStrings.cancel)
                    }
                }
            )
        }
    }
}

@Composable
fun SettingsScreen(
    viewModel: WalletViewModel,
    modifier: Modifier = Modifier
) {
    val mnemonic by viewModel.mnemonicPhrase.collectAsState()
    var isMnemonicVisible by remember { mutableStateOf(false) }
    var showResetDialog by remember { mutableStateOf(false) }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(LightGrayBg)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Text(
                text = FarsiStrings.settingsTitle,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = DeepBlue
            )

            Text(
                text = "امنیت کیف پول و جزئیات برنامه",
                fontSize = 13.sp,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Security Options
            Text("پیکربندی امنیت", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = DeepBlue)
            Spacer(modifier = Modifier.height(8.dp))

            Card(
                colors = CardDefaults.cardColors(containerColor = SoftWhite),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, CardBorderGray),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Security, contentDescription = null, tint = DeepBlue)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(FarsiStrings.revealMnemonic, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        }

                        Switch(
                            checked = isMnemonicVisible,
                            onCheckedChange = { isMnemonicVisible = it }
                        )
                    }

                    if (isMnemonicVisible) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(LightGrayBg)
                                .border(1.dp, CardBorderGray, RoundedCornerShape(12.dp))
                                .padding(12.dp)
                        ) {
                            Column {
                                Text(FarsiStrings.warningReveal, color = WarningRed, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    mnemonic,
                                    fontSize = 14.sp,
                                    color = Color.DarkGray,
                                    fontFamily = FontFamily.Monospace,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Advanced Options
            Text("عملیات پیشرفته", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = DeepBlue)
            Spacer(modifier = Modifier.height(8.dp))

            Card(
                colors = CardDefaults.cardColors(containerColor = SoftWhite),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, CardBorderGray),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Button(
                        onClick = { showResetDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = WarningRed),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.DeleteForever, contentDescription = null, tint = SoftWhite)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(FarsiStrings.wipeDataReset, color = SoftWhite)
                    }
                }
            }

            Spacer(modifier = Modifier.height(36.dp))

            // Version info footer
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("کیف پول پارسیپی - نسخه ۱.۰.۰", fontSize = 12.sp, color = Color.Gray)
                    Text("امن، ساده و متن‌باز", fontSize = 11.sp, color = Color.LightGray)
                }
            }

            Spacer(modifier = Modifier.height(40.dp))
        }

        // Reset Confirm Dialog
        if (showResetDialog) {
            AlertDialog(
                onDismissRequest = { showResetDialog = false },
                title = { Text("ریست کامل کیف پول؟", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = WarningRed) },
                text = { Text(FarsiStrings.resetWarning, fontSize = 13.sp) },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.resetWallet()
                            showResetDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = WarningRed)
                    ) {
                        Text("بله، پاک شود")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showResetDialog = false }) {
                        Text(FarsiStrings.cancel)
                    }
                }
            )
        }
    }
}

@Composable
fun TransactionRow(tx: Transaction) {
    val dfCrypto = remember { DecimalFormat("0.000000") }
    val dfTether = remember { DecimalFormat("#,##0.00") }
    val dfIrr = remember { DecimalFormat("#,##0") }

    Card(
        colors = CardDefaults.cardColors(containerColor = SoftWhite),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, CardBorderGray),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icon layout based on type
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(if (tx.type == "SEND") Color(0xFFFEE2E2) else Color(0xFFD1FAE5)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (tx.type == "SEND") Icons.Default.CallMade else Icons.Default.CallReceived,
                    contentDescription = null,
                    tint = if (tx.type == "SEND") WarningRed else ConfirmGreen,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (tx.type == "SEND") FarsiStrings.txTypeSend else FarsiStrings.txTypeReceive,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )

                Text(
                    text = "آدرس: " + if (tx.type == "SEND") tx.recipientAddress else tx.senderAddress,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    color = Color.Gray
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = (if (tx.type == "SEND") "-" else "+") +
                            (if (tx.assetType == "BTC") dfCrypto.format(tx.amount) else dfTether.format(tx.amount)) +
                            " " + tx.assetType,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    fontFamily = FontFamily.Monospace,
                    color = if (tx.type == "SEND") WarningRed else ConfirmGreen
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (tx.status == "PENDING") {
                        Icon(
                            Icons.Default.HourglassEmpty,
                            contentDescription = "Pending",
                            tint = Color.DarkGray,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text("در انتظار تایید", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                    } else if (tx.status == "CONFIRMED") {
                        Text(
                            "${dfIrr.format(tx.fiatValue / 10000)} تومان", // Convert Rials to Tomans
                            fontSize = 11.sp,
                            color = Color.Gray
                        )
                    } else {
                        Text("ناموفق", fontSize = 11.sp, color = WarningRed, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
