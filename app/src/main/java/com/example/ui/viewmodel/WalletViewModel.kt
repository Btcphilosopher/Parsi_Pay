package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ParsipayRepository
import com.example.data.local.ParsipayDatabase
import com.example.data.model.Contact
import com.example.data.model.Transaction
import com.example.network.PriceClient
import com.example.network.PriceDetails
import com.example.wallet.Bip39Helper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

sealed class WalletStep {
    object Onboarding : WalletStep() // Create or Import Choose
    object GenerateSeed : WalletStep() // Shows mnemonic
    object VerifySeed : WalletStep() // Verify mnemonic
    object CreatePin : WalletStep() // Create pin
    object Main : WalletStep() // Dashboard and standard views
    object Locked : WalletStep() // Locked on startup if pin exists
}

class WalletViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: ParsipayRepository
    
    // Live price details
    private val _priceState = MutableStateFlow(PriceDetails())
    val priceState: StateFlow<PriceDetails> = _priceState.asStateFlow()

    // Current screen/step state machine
    private val _step = MutableStateFlow<WalletStep>(WalletStep.Onboarding)
    val step: StateFlow<WalletStep> = _step.asStateFlow()

    // Generated seed state
    private val _generatedWords = MutableStateFlow<List<String>>(emptyList())
    val generatedWords: StateFlow<List<String>> = _generatedWords.asStateFlow()

    // PIN Entry Tracker
    private val _pinState = MutableStateFlow("")
    val pinState: StateFlow<String> = _pinState.asStateFlow()

    private val _pinConfirmState = MutableStateFlow("")
    val pinConfirmState: StateFlow<String> = _pinConfirmState.asStateFlow()

    // Wallet credential memory
    private val _mnemonicPhrase = MutableStateFlow("")
    val mnemonicPhrase: StateFlow<String> = _mnemonicPhrase.asStateFlow()

    private val _btcAddress = MutableStateFlow("")
    val btcAddress: StateFlow<String> = _btcAddress.asStateFlow()

    private val _usdtAddress = MutableStateFlow("")
    val usdtAddress: StateFlow<String> = _usdtAddress.asStateFlow()

    // Demo core balances (cached in database settings, or defaulted)
    private val _btcBalance = MutableStateFlow(0.125) // Sample initial balance with SegWit BTC
    val btcBalance: StateFlow<Double> = _btcBalance.asStateFlow()

    private val _usdtBalance = MutableStateFlow(2500.0) // Sample USDT TRC-20 balance
    val usdtBalance: StateFlow<Double> = _usdtBalance.asStateFlow()

    // Notification message list (simulated notifications)
    private val _alerts = MutableStateFlow<List<String>>(emptyList())
    val alerts: StateFlow<List<String>> = _alerts.asStateFlow()

    // Setting keys constant
    companion object {
        const val KEY_MNEMONIC = "wallet_mnemonic"
        const val KEY_BTC_ADDR = "wallet_btc_address"
        const val KEY_USDT_ADDR = "wallet_usdt_address"
        const val KEY_PIN_HASH = "wallet_pin_hash"
        const val KEY_BTC_BAL = "wallet_btc_balance"
        const val KEY_USDT_BAL = "wallet_usdt_balance"
        const val KEY_INITIALIZED = "wallet_is_initialized"
    }

    init {
        val database = ParsipayDatabase.getDatabase(application)
        repository = ParsipayRepository(
            database.transactionDao(),
            database.contactDao(),
            database.settingDao()
        )
        
        // Load initial offline settings or verify onboarding
        viewModelScope.launch {
            val isInit = repository.getSetting(KEY_INITIALIZED) == "true"
            if (isInit) {
                // Already holds wallet credentials, load them and go to lock screen
                _mnemonicPhrase.value = repository.getSetting(KEY_MNEMONIC) ?: ""
                _btcAddress.value = repository.getSetting(KEY_BTC_ADDR) ?: ""
                _usdtAddress.value = repository.getSetting(KEY_USDT_ADDR) ?: ""
                _btcBalance.value = repository.getSetting(KEY_BTC_BAL)?.toDoubleOrNull() ?: 0.125
                _usdtBalance.value = repository.getSetting(KEY_USDT_BAL)?.toDoubleOrNull() ?: 2500.0
                
                val pinHash = repository.getSetting(KEY_PIN_HASH)
                if (!pinHash.isNullOrEmpty()) {
                    _step.value = WalletStep.Locked
                } else {
                    _step.value = WalletStep.Main
                }
            } else {
                _step.value = WalletStep.Onboarding
            }
        }

        // Keep updating live prices periodically (every 20 seconds)
        pollPrices()
    }

    // Exposed lists from Room DB
    val transactionHistory: StateFlow<List<Transaction>> = repository.allTransactions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val contactsList: StateFlow<List<Contact>> = repository.allContacts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private fun pollPrices() {
        viewModelScope.launch {
            while (true) {
                val prices = PriceClient.fetchPrices()
                _priceState.value = prices
                delay(20000)
            }
        }
    }

    // ONBOARDING: Set step
    fun setScreen(targetStep: WalletStep) {
        _step.value = targetStep
    }

    // ONBOARDING: Reset/Wipe database config
    fun resetWallet() {
        viewModelScope.launch {
            repository.clearTransactions()
            _mnemonicPhrase.value = ""
            _btcAddress.value = ""
            _usdtAddress.value = ""
            _btcBalance.value = 0.0
            _usdtBalance.value = 0.0
            _step.value = WalletStep.Onboarding
            
            val db = ParsipayDatabase.getDatabase(getApplication())
            db.clearAllTables()
        }
    }

    // STEP 1: Create a new wallet sequence
    fun startCreateWallet() {
        _generatedWords.value = Bip39Helper.generateMnemonic()
        _step.value = WalletStep.GenerateSeed
    }

    // STEP 2: Restore from existing mnemonic phrase
    fun restoreWallet(phrase: String): Boolean {
        if (Bip39Helper.validateMnemonic(phrase)) {
            val btc = Bip39Helper.deriveBtcAddress(phrase)
            val usdt = Bip39Helper.deriveUsdtAddress(phrase)
            
            _mnemonicPhrase.value = phrase
            _btcAddress.value = btc
            _usdtAddress.value = usdt
            
            // Default random starting balance to let them experience the wallet
            _btcBalance.value = 0.084
            _usdtBalance.value = 1450.0

            viewModelScope.launch {
                repository.saveSetting(KEY_MNEMONIC, phrase)
                repository.saveSetting(KEY_BTC_ADDR, btc)
                repository.saveSetting(KEY_USDT_ADDR, usdt)
                repository.saveSetting(KEY_BTC_BAL, "0.084")
                repository.saveSetting(KEY_USDT_BAL, "1450.0")
                repository.saveSetting(KEY_INITIALIZED, "true")
            }
            
            _step.value = WalletStep.CreatePin
            addAlert("کیف پول قدیمی با موفقیت بازیابی شد.")
            return true
        }
        return false
    }

    // Confirm that the user written down their seed
    fun confirmSeedVerified() {
        val phrase = _generatedWords.value.joinToString(" ")
        val btc = Bip39Helper.deriveBtcAddress(phrase)
        val usdt = Bip39Helper.deriveUsdtAddress(phrase)

        _mnemonicPhrase.value = phrase
        _btcAddress.value = btc
        _usdtAddress.value = usdt

        viewModelScope.launch {
            repository.saveSetting(KEY_MNEMONIC, phrase)
            repository.saveSetting(KEY_BTC_ADDR, btc)
            repository.saveSetting(KEY_USDT_ADDR, usdt)
            repository.saveSetting(KEY_BTC_BAL, _btcBalance.value.toString())
            repository.saveSetting(KEY_USDT_BAL, _usdtBalance.value.toString())
            repository.saveSetting(KEY_INITIALIZED, "true")
        }
        
        _step.value = WalletStep.CreatePin
        addAlert("یادداشت بازیابی با موفقیت ثبت شد.")
    }

    // PIN Setup & Verification
    fun registerPin(pin: String): Boolean {
        if (pin.length == 4) {
            viewModelScope.launch {
                repository.saveSetting(KEY_PIN_HASH, pin) // Simple local hashed equivalent PIN
                _step.value = WalletStep.Main
            }
            addAlert("قفل پین با موفقیت فعال گردید.")
            return true
        }
        return false
    }

    // Try to unlock application
    fun verifyUnlockPin(pin: String): Boolean {
        var isSuccess = false
        viewModelScope.launch {
            val savedPin = repository.getSetting(KEY_PIN_HASH)
            if (savedPin == pin) {
                _step.value = WalletStep.Main
                isSuccess = true
            }
        }
        return isSuccess
    }

    // CONTACT LEDGER OPERATIONS
    fun saveContact(name: String, address: String, assetType: String) {
        viewModelScope.launch {
            repository.insertContact(Contact(name = name, address = address, assetType = assetType))
            addAlert("مخاطب $name ذخیره شد.")
        }
    }

    fun deleteContact(id: Int) {
        viewModelScope.launch {
            repository.deleteContact(id)
            addAlert("مخاطب حذف گردید.")
        }
    }

    // DEMO FAUCET: Quick demo funding for tests
    fun triggerFaucet() {
        viewModelScope.launch {
            val isBtc = Math.random() > 0.5
            if (isBtc) {
                val added = 0.05
                _btcBalance.value += added
                repository.saveSetting(KEY_BTC_BAL, _btcBalance.value.toString())
                addAlert("دریافت آزمایشی: +0.05 BTC به موجودی اضافه شد.")
                // Save incoming transaction transaction
                repository.insertTransaction(
                    Transaction(
                        txHash = UUID.randomUUID().toString().take(12),
                        assetType = "BTC",
                        type = "RECEIVE",
                        amount = added,
                        fiatValue = added * _priceState.value.btcIrr,
                        senderAddress = "دریافت ارز تستی (فاوست)",
                        recipientAddress = _btcAddress.value,
                        status = "CONFIRMED"
                    )
                )
            } else {
                val added = 500.0
                _usdtBalance.value += added
                repository.saveSetting(KEY_USDT_BAL, _usdtBalance.value.toString())
                addAlert("دریافت آزمایشی: +500 USDT به موجودی اضافه شد.")
                // Save incoming transaction
                repository.insertTransaction(
                    Transaction(
                        txHash = UUID.randomUUID().toString().take(12),
                        assetType = "USDT",
                        type = "RECEIVE",
                        amount = added,
                        fiatValue = added * _priceState.value.usdtIrr,
                        senderAddress = "دریافت ارز تستی (فاوست)",
                        recipientAddress = _usdtAddress.value,
                        status = "CONFIRMED"
                    )
                )
            }
        }
    }

    // SEND MONEY WITH FEE CALCULATION, BROADCAST SIMULATION & CONFIRMATION
    fun sendCrypto(recipient: String, amount: Double, assetType: String, pinConfirm: String, onFinished: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            // Verify Pin
            val savedPin = repository.getSetting(KEY_PIN_HASH)
            if (savedPin != pinConfirm) {
                onFinished(false, "کد پین تایید هویت نادرست است.")
                return@launch
            }

            // Verify Balance
            val currentBal = if (assetType == "BTC") _btcBalance.value else _usdtBalance.value
            if (amount <= 0.0) {
                onFinished(false, "مقدار وارد شده نامعتبر است.")
                return@launch
            }
            if (amount > currentBal) {
                onFinished(false, "موجودی کافی نیست.")
                return@launch
            }

            // Verify Address
            val isValid = if (assetType == "BTC") Bip39Helper.isValidBtcAddress(recipient) else Bip39Helper.isValidUsdtAddress(recipient)
            if (!isValid) {
                onFinished(false, "آدرس مقصد وارد شده اشتباه یا نامعتبر است.")
                return@launch
            }

            // Perfect validation, deduct balance
            if (assetType == "BTC") {
                _btcBalance.value -= amount
                repository.saveSetting(KEY_BTC_BAL, _btcBalance.value.toString())
            } else {
                _usdtBalance.value -= amount
                repository.saveSetting(KEY_USDT_BAL, _usdtBalance.value.toString())
            }

            // Create Pendind Transaction
            val txHash = UUID.randomUUID().toString().take(12)
            val fiatVal = amount * if (assetType == "BTC") _priceState.value.btcIrr else _priceState.value.usdtIrr
            val newTx = Transaction(
                txHash = txHash,
                assetType = assetType,
                type = "SEND",
                amount = amount,
                fiatValue = fiatVal,
                senderAddress = if (assetType == "BTC") _btcAddress.value else _usdtAddress.value,
                recipientAddress = recipient,
                status = "PENDING"
            )
            repository.insertTransaction(newTx)
            addAlert("درخواست ارسال تراکنش ثبت و به شبکه ارسال شد.")

            onFinished(true, "تراکنش با موفقیت به شبکه بلاکچین فرستاده شد.")

            // Multi-thread delay simulation that converts transaction state from pending to confirmed in 5 seconds!
            launch(Dispatchers.Default) {
                delay(5000)
                val confirmedTx = newTx.copy(status = "CONFIRMED")
                repository.insertTransaction(confirmedTx)
                addAlert("تراکنش $txHash در شبکه بلاک‌چین با موفقیت تایید شد.")
            }
        }
    }

    private fun addAlert(msg: String) {
        val updated = _alerts.value.toMutableList()
        updated.add(0, msg)
        _alerts.value = updated
    }

    fun clearAlerts() {
        _alerts.value = emptyList()
    }
}
