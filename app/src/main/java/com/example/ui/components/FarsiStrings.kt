package com.example.ui.components

object FarsiStrings {
    // Onboarding
    const val welcomeTitle = "به پارسیپی خوش آمدید"
    const val welcomeSubtitle = "کیف پول امن، سریع و ساده بیت‌کوین و تتر به زبان فارسی"
    const val createNewWallet = "ساخت کیف پول جدید"
    const val importOldWallet = "بازیابی کیف پول قدیمی (عبارت بازیابی)"
    const val createWarning = "لطفاً در محیطی امن و بدون حضور دیگران اقدام به ساخت یا بازیابی کیف پول فرمایید."

    // Seed Phrase Generation
    const val seedTitle = "عبارت بازیابی ۱۲ کلمه‌ای"
    const val seedSubtitle = "این ۱۲ کلمه کلید گاوصندوق شماست. حتماً آن را روی کاغذ یادداشت کنید و در محلی امن نگه دارید. هرگز آن را با دیگران به اشتراک نگذارید!"
    const val seedWarning = "هشدار امنیتی: پشتیبانی از این کلمات آفلاین است. صورت گم شدن این کلمات، دارایی شما برای همیشه غیرقابل دسترسی خواهد بود!"
    const val copiedToClipboard = "عبارت با موفقیت در حافظه کپی شد."
    const val copyMnemonicBtn = "کپی کلمات بازیابی"
    const val iWroteItDown = "کلمات را یادداشت کردم و تایید می‌کنم"

    // Seed Verification
    const val verifySeedTitle = "تایید عبارت بازیابی"
    const val verifySeedSubtitle = "جهت تایید یادداشت شما، لطفاً کلمات بازیابی خود را به ترتیب درست وارد یا بررسی فرمایید:"
    const val clickInOrder = "کلمات را برای ساخت عبارت کلیک کنید:"
    const val verificationSuccess = "عبارت بازیابی با موفقیت ثبت شد!"
    const val verificationFailed = "کلمات وارد شده درست نیستند. لطفا مجدد تلاش کنید."
    const val checkAndProgress = "تایید عبارت و ادامه"

    // PIN Setup
    const val setupPinTitle = "تنظیم کد پین امنیتی"
    const val setupPinSubtitle = "برای محافظت از دارایی‌های خود و ورود به برنامه، یک کد امنیتی ۴ رقمی تنظیم کنید."
    const val enterPin = "کد پین را وارد کنید"
    const val confirmPin = "تکرار کد پین جهت تایید"
    const val registerPinBtn = "ثبت کد پین امنیتی"
    const val pinMismatch = "کدهای پین وارد شده با یکدیگر مطابقت ندارند."
    const val pinRequiredLength = "کد پین باید دقیقاً ۴ رقم باشد."

    // Locked Screen
    const val welcomeBack = "خوش آمدید"
    const val unlockTitle = "ورود به پارسیپی"
    const val unlockSubtitle = "لطفاً کد پین امنیتی خود را جهت باز کردن کیف پول وارد کنید:"
    const val unlockBtn = "باز کردن قفل"
    const val invalidPin = "کد پین اشتباه است."

    // Dashboard
    const val totalBalance = "ارزش کل دارایی‌ها"
    const val recentActivity = "تراکنش‌های اخیر"
    const val sendBtn = "ارسال ارز"
    const val receiveBtn = "دریافت ارز"
    const val noTx = "تراکنشی یافت نشد"
    const val emptyTransactions = "هنوز تراکنشی در این کیف پول ثبت نشده است."
    const val btcBalanceLabel = "موجودی بیت‌کوین"
    const val usdtBalanceLabel = "موجودی تتر (TRC-20)"
    const val viewAllTxs = "مشاهده تاریخچه تراکنش‌ها"

    // Send Money
    const val sendAssetTitle = "ارسال ارز دیجیتال"
    const val sendSub = "ارسال سریع بیت‌کوین (BTC) یا تتر (USDT) روی شبکه ترون"
    const val destinationAddr = "آدرس کیف پول مقصد"
    const val selectAsset = "نوع ارز را انتخاب کنید:"
    const val amountLabel = "مقدار ارسال"
    const val estimateFee = "کارمزد تخمینی انتقال"
    const val btcNetworkFee = "0.0002 BTC (SegWit Fast)"
    const val usdtNetworkFee = "1.5 USDT (TRC-20 Low Fee)"
    const val enterAddressHint = "آدرس مقصد را وارد کنید یا از مخاطبین انتخاب کنید"
    const val enterAmountHint = "0.0"
    const val confirmTransaction = "تایید و ثبت تراکنش"
    const val addressEmpty = "لطفا آدرس مقصد را وارد کنید."
    const val amountZero = "مقدار ارسال باید بزرگتر از صفر باشد."
    const val confirmSendPinTitle = "کد امنیتی پین را وارد کنید"
    const val enterPinToConfirmSend = "جهت نهایی کردن انتقال، رمز عبور ۴ رقمی خود را وارد نمایید:"
    const val cancel = "انصراف"
    const val submitTx = "تایید و ارسال تراکنش"

    // Receive Money
    const val receiveAssetTitle = "دریافت ارز دیجیتال"
    const val receiveSub = "برای دریافت وجه، یکی از ارزهای زیر را انتخاب کرده و آدرس یا کد QR مربوطه را با فرستنده به اشتراک بگذارید."
    const val chooseReceiveAsset = "انتخاب ارز برای دریافت:"
    const val btcTargetAddress = "آدرس بیت‌کوین شما"
    const val usdtTargetAddress = "آدرس تتر شما (TRON TRC-20)"
    const val copyAddress = "کپی کردن آدرس"
    const val shareAddress = "اشتراک‌گذاری آدرس"
    const val addressCopied = "آدرس با موفقیت کپی شد."
    const val faucetBtn = "ارز آزمایشی بفرست (تست)"

    // Transaction History
    const val txDetailsTitle = "جزئیات تراکنش"
    const val txTypeSend = "ارسال شده"
    const val txTypeReceive = "دریافت شده"
    const val txStatusPending = "در حال پردازش ( Pending )"
    const val txStatusConfirmed = "تایید شده ( Confirmed )"
    const val txStatusFailed = "تراکنش ناموفق"
    const val txAmount = "مبلغ تراکنش"
    const val txDate = "تاریخ و زمان"
    const val txHashLabel = "شناسه تراکنش (TxHash)"

    // Contacts
    const val contactsTitle = "دفترچه مخاطبین"
    const val addContact = "افزودن مخاطب جدید"
    const val contactName = "نام مخاطب"
    const val contactAddress = "آدرس کیف پول"
    const val contactAsset = "نوع ارز پیش‌فرض"
    const val saveContact = "ذخیره مخاطب"
    const val noContacts = "لیست مخاطبین خالی است."
    const val contactNameEmpty = "لطفاً نام مخاطب را وارد کنید."
    const val contactAddressEmpty = "لطفاً آدرس معتبری وارد کنید."

    // Settings
    const val settingsTitle = "تنظیمات کیف پول"
    const val securityConfig = "تنظیمات امنیتی"
    const val revealMnemonic = "مشاهده عبارت بازیابی ۱۲ کلمه‌ای"
    const val warningReveal = "احتیاط: هرگز کلمات خود را در دید دیگران قرار ندهید."
    const val fiatLanguage = "ارز مرجع نمایش"
    const val backupReminder = "پشتیبان‌گیری فراموش نشود"
    const val wipeDataReset = "حذف اطلاعات و خروج (ریست کیف پول)"
    const val resetWarning = "هشدار: با ریست کردن برنامه، کل اطلاعات و دارایی‌ها روی این دستگاه حذف شده و تنها با عبارت بازیابی قابل بازگشت خواهند بود."
    const val appVersion = "نسخه برنامه"
    const val currentMnemonicTitle = "عبارت بازیابی فعلی شما:"
}
