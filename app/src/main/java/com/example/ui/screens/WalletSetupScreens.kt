package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.FarsiStrings
import com.example.ui.theme.*
import com.example.ui.viewmodel.WalletStep
import com.example.ui.viewmodel.WalletViewModel

@Composable
fun OnboardingScreen(
    viewModel: WalletViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var restorePhraseInput by remember { mutableStateOf("") }
    var showRestoreDialog by remember { mutableStateOf(false) }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(LightGrayBg, SoftWhite)
                    )
                )
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(modifier = Modifier.height(40.dp))

            // App Brand Logo Illustration
            Box(
                modifier = Modifier
                    .size(110.dp)
                    .clip(RoundedCornerShape(32.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(DeepBlue, LightBlue)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.AccountBalanceWallet,
                    contentDescription = "Wallet Logo",
                    tint = SoftWhite,
                    modifier = Modifier.size(56.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = FarsiStrings.welcomeTitle,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = DeepBlue,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = FarsiStrings.welcomeSubtitle,
                fontSize = 15.sp,
                color = androidx.compose.ui.graphics.Color(0xFF64748B),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(48.dp))

            // Action Card
            Card(
                colors = CardDefaults.cardColors(containerColor = SoftWhite),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                border = BorderStroke(1.dp, CardBorderGray),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Button(
                        onClick = { viewModel.startCreateWallet() },
                        colors = ButtonDefaults.buttonColors(containerColor = DeepBlue),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .testTag("create_wallet_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = SoftWhite)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(FarsiStrings.createNewWallet, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = SoftWhite)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedButton(
                        onClick = { showRestoreDialog = true },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = DeepBlue),
                        border = BorderStroke(1.5.dp, DeepBlue),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .testTag("restore_wallet_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Default.Restore, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(FarsiStrings.importOldWallet, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Security info warning
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFFFEF3C7))
                    .padding(16.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(
                    imageVector = Icons.Default.Security,
                    contentDescription = "Warning",
                    tint = Color(0xFFD97706),
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = FarsiStrings.createWarning,
                    fontSize = 13.sp,
                    color = Color(0xFF92400E)
                )
            }

            Spacer(modifier = Modifier.height(40.dp))
        }

        // Restore Mnemonic dialog
        if (showRestoreDialog) {
            AlertDialog(
                onDismissRequest = { showRestoreDialog = false },
                confirmButton = {
                    Button(
                        onClick = {
                            if (viewModel.restoreWallet(restorePhraseInput)) {
                                showRestoreDialog = false
                            } else {
                                Toast.makeText(context, "عبارت معتبر نیست. کلمات خود را بازبینی کنید", Toast.LENGTH_LONG).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = DeepBlue)
                    ) {
                        Text("بازگردانی و ادامه")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showRestoreDialog = false }) {
                        Text("انصراف", color = Color.Gray)
                    }
                },
                title = { Text(FarsiStrings.importOldWallet, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = DeepBlue) },
                text = {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text("لطفاً کلمات عبارت بازیابی ۱۲ رقمی خود را با فاصله وارد نمایید:", fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = restorePhraseInput,
                            onValueChange = { restorePhraseInput = it },
                            placeholder = { Text("abandon ability able about ...", color = Color.LightGray) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp)
                        )
                    }
                }
            )
        }
    }
}

@Composable
fun SeedGenerationScreen(
    viewModel: WalletViewModel,
    modifier: Modifier = Modifier
) {
    val words by viewModel.generatedWords.collectAsState()
    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(LightGrayBg)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = FarsiStrings.seedTitle,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = DeepBlue
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = FarsiStrings.seedSubtitle,
                fontSize = 14.sp,
                color = Color.DarkGray,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 8.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Words Grid
            Card(
                colors = CardDefaults.cardColors(containerColor = SoftWhite),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, CardBorderGray),
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(1.dp, RoundedCornerShape(24.dp))
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    // Display words in 4x3 compact layout
                    for (i in 0 until 4) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            for (j in 0 until 3) {
                                val idx = i * 3 + j
                                if (idx < words.size) {
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(6.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(LightGrayBg)
                                            .border(1.dp, CardBorderGray, RoundedCornerShape(12.dp))
                                            .padding(vertical = 12.dp, horizontal = 4.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "${idx + 1}. ${words[idx]}",
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 14.sp,
                                            fontFamily = FontFamily.Monospace,
                                            color = DeepBlue
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedButton(
                        onClick = {
                            val raw = words.joinToString(" ")
                            clipboardManager.setText(AnnotatedString(raw))
                            Toast.makeText(context, FarsiStrings.copiedToClipboard, Toast.LENGTH_SHORT).show()
                        },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, LightBlue),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null, tint = LightBlue)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(FarsiStrings.copyMnemonicBtn, color = LightBlue, fontSize = 14.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Danger info reminder
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFFFEE2E2))
                    .padding(16.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(
                    imageVector = Icons.Default.Report,
                    contentDescription = "Danger",
                    tint = WarningRed,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = FarsiStrings.seedWarning,
                    fontSize = 13.sp,
                    color = Color(0xFF991B1B)
                )
            }

            Spacer(modifier = Modifier.height(36.dp))

            Button(
                onClick = { viewModel.setScreen(WalletStep.VerifySeed) },
                colors = ButtonDefaults.buttonColors(containerColor = DeepBlue),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("confirm_phrase_button")
            ) {
                Text(FarsiStrings.iWroteItDown, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = SoftWhite)
            }

            Spacer(modifier = Modifier.height(16.dp))

            TextButton(
                onClick = { viewModel.setScreen(WalletStep.Onboarding) }
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.ArrowBack, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("بازگشت به منوی قبل")
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun SeedVerificationScreen(
    viewModel: WalletViewModel,
    modifier: Modifier = Modifier
) {
    val originalWords by viewModel.generatedWords.collectAsState()
    val shuffledWords = remember(originalWords) { originalWords.shuffled() }
    val selectedWords = remember { mutableStateListOf<String>() }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(LightGrayBg)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = FarsiStrings.verifySeedTitle,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = DeepBlue
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = FarsiStrings.verifySeedSubtitle,
                fontSize = 14.sp,
                color = Color.DarkGray,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Display of built phrase
            Card(
                colors = CardDefaults.cardColors(containerColor = SoftWhite),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, CardBorderGray),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp)
                ) {
                    if (selectedWords.isEmpty()) {
                        Text(
                            text = "کلمات منتخب در اینجا ظاهر می‌شوند...",
                            color = Color.LightGray,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    } else {
                        // Display selected elements flow list
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                        ) {
                            Text(
                                text = selectedWords.joinToString(" "),
                                fontSize = 16.sp,
                                fontFamily = FontFamily.Monospace,
                                color = DeepBlue,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Shuffled elements to click
            Text(FarsiStrings.clickInOrder, fontSize = 13.sp, color = Color.Gray, modifier = Modifier.align(Alignment.Start))
            Spacer(modifier = Modifier.height(8.dp))

            // Grid of remaining Shuffled items
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(SoftWhite)
                    .border(1.dp, CardBorderGray, RoundedCornerShape(16.dp))
                    .padding(12.dp)
            ) {
                Column {
                    for (i in 0 until 4) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            for (j in 0 until 3) {
                                val idx = i * 3 + j
                                if (idx < shuffledWords.size) {
                                    val word = shuffledWords[idx]
                                    val isSelected = selectedWords.contains(word)
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(4.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(if (isSelected) Color(0xFFE2E8F0) else LightGrayBg)
                                            .clickable(enabled = !isSelected) {
                                                selectedWords.add(word)
                                            }
                                            .padding(vertical = 10.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            word,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = if (isSelected) Color.LightGray else Color.Black
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            IconButton(
                onClick = { selectedWords.clear() },
                modifier = Modifier.align(Alignment.End)
            ) {
                Icon(Icons.Default.Refresh, contentDescription = "Clear Choice", tint = WarningRed)
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    if (selectedWords.toList() == originalWords) {
                        viewModel.confirmSeedVerified()
                    } else {
                        selectedWords.clear()
                        // Highlight failure and trigger retry
                    }
                },
                enabled = selectedWords.size == 12,
                colors = ButtonDefaults.buttonColors(containerColor = DeepBlue),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("verify_seed_button")
            ) {
                Text(FarsiStrings.checkAndProgress, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = SoftWhite)
            }

            Spacer(modifier = Modifier.height(48.dp))
        }
    }
}

@Composable
fun PinSetupScreen(
    viewModel: WalletViewModel,
    modifier: Modifier = Modifier
) {
    var pin by remember { mutableStateOf("") }
    var pinConfirm by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(LightGrayBg)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.Lock,
                contentDescription = "Lock Secure",
                tint = DeepBlue,
                modifier = Modifier.size(64.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = FarsiStrings.setupPinTitle,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = DeepBlue
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = FarsiStrings.setupPinSubtitle,
                fontSize = 13.sp,
                color = Color.DarkGray,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(36.dp))

            Card(
                colors = CardDefaults.cardColors(containerColor = SoftWhite),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, CardBorderGray),
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(1.dp, RoundedCornerShape(24.dp))
            ) {
                Column(
                    modifier = Modifier.padding(24.dp)
                ) {
                    Text(FarsiStrings.enterPin, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color.Gray)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = pin,
                        onValueChange = { if (it.length <= 4) pin = it },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("pin_setup_input_1"),
                        trailingIcon = { Icon(Icons.Default.Password, contentDescription = null) }
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Text(FarsiStrings.confirmPin, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color.Gray)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = pinConfirm,
                        onValueChange = { if (it.length <= 4) pinConfirm = it },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("pin_setup_input_2"),
                        trailingIcon = { Icon(Icons.Default.Password, contentDescription = null) }
                    )
                }
            }

            if (errorMessage.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(errorMessage, color = WarningRed, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(36.dp))

            Button(
                onClick = {
                    if (pin.length != 4) {
                        errorMessage = FarsiStrings.pinRequiredLength
                    } else if (pin != pinConfirm) {
                        errorMessage = FarsiStrings.pinMismatch
                    } else {
                        errorMessage = ""
                        viewModel.registerPin(pin)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = DeepBlue),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("confirm_pin_setup_button")
            ) {
                Text(FarsiStrings.registerPinBtn, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = SoftWhite)
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

@Composable
fun PinUnlockScreen(
    viewModel: WalletViewModel,
    modifier: Modifier = Modifier
) {
    var input by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(DeepBlue, DarkBackground)
                    )
                )
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(90.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0x20FFFFFF))
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.LockOpen,
                    contentDescription = null,
                    tint = SoftWhite,
                    modifier = Modifier.size(48.dp)
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = "کیف پول پارسیپی",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = SoftWhite
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = FarsiStrings.unlockSubtitle,
                fontSize = 14.sp,
                color = Color.LightGray,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(36.dp))

            // Enter Pin Dots Indicators
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (i in 0 until 4) {
                    val dotFilled = i < input.length
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (dotFilled) ConfirmGreen else Color(0x30FFFFFF))
                            .border(1.5.dp, SoftWhite, RoundedCornerShape(8.dp))
                    )
                }
            }

            Spacer(modifier = Modifier.height(36.dp))

            if (isError) {
                Text(FarsiStrings.invalidPin, color = Color(0xFFFCA5A5), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Keyboard Grid 3x4 Custom Design
            Box(
                modifier = Modifier
                    .width(300.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0x10FFFFFF))
                    .padding(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    val rows = listOf(
                        listOf("1", "2", "3"),
                        listOf("4", "5", "6"),
                        listOf("7", "8", "9"),
                        listOf("پاک کردن", "0", "تایید")
                    )

                    for (row in rows) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            for (key in row) {
                                val isAction = key == "پاک کردن" || key == "تایید"
                                Box(
                                    modifier = Modifier
                                        .size(72.dp)
                                        .clip(RoundedCornerShape(36.dp))
                                        .background(if (isAction) Color(0x15FFFFFF) else Color(0x05FFFFFF))
                                        .clickable {
                                            isError = false
                                            if (key == "پاک کردن") {
                                                if (input.isNotEmpty()) input = input.dropLast(1)
                                            } else if (key == "تایید") {
                                                if (input.length == 4) {
                                                    if (!viewModel.verifyUnlockPin(input)) {
                                                        isError = true
                                                        input = ""
                                                    }
                                                }
                                            } else {
                                                if (input.length < 4) {
                                                    input += key
                                                    if (input.length == 4) {
                                                        // Auto verify PIN if entered 4 digits
                                                        if (viewModel.verifyUnlockPin(input)) {
                                                            isError = false
                                                        } else {
                                                            isError = true
                                                            input = ""
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                        .padding(4.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = key,
                                        fontSize = if (isAction) 13.sp else 22.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = SoftWhite
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}
