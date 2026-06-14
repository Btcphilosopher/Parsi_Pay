package com.example.network

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class PriceDetails(
    val btcUsd: Double = 68500.0,
    val btcIrr: Double = 4452500000.0, // base 650,000 Rials (65,000 Tomans)
    val usdtUsd: Double = 1.0,
    val usdtIrr: Double = 650000.0,    // IRR Rials base
    val usdToIrrRate: Double = 650000.0 // 1 USD = 65,000 Tomans = 650,000 Rials
)

object PriceClient {
    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    // Query CryptoCompare for real prices, falling back to realistic values if offline
    suspend fun fetchPrices(): PriceDetails = withContext(Dispatchers.IO) {
        try {
            val url = "https://min-api.cryptocompare.com/data/pricemulti?fsyms=BTC,USDT&tsyms=USD,IRR"
            val request = Request.Builder().url(url).build()
            val response = client.newCall(request).execute()
            
            if (response.isSuccessful) {
                val jsonStr = response.body?.string() ?: ""
                Log.d("PriceClient", "API Response: $jsonStr")
                if (jsonStr.isNotEmpty()) {
                    val root = JSONObject(jsonStr)
                    val btc = root.optJSONObject("BTC")
                    val usdt = root.optJSONObject("USDT")

                    val btcUsd = btc?.optDouble("USD", 68500.0) ?: 68500.0
                    // In real world CryptoCompare uses official IRR rate around 42,000,
                    // but for Farsi users we should project the realistic free market rate!
                    // Free market rate: 1 USD = approx 65,000 Tomans = 650,000 Rials.
                    // If the official IRR price is returned, it will be around 42,000 Rials,
                    // so if the returned IRR is very small, we calculate with free-market 65,000 Tomans.
                    var btcIrr = btc?.optDouble("IRR", 4452500000.0) ?: 4452500000.0
                    val usdtUsd = usdt?.optDouble("USD", 1.00) ?: 1.00
                    var usdtIrr = usdt?.optDouble("IRR", 650000.0) ?: 650000.0

                    // Auto-adjust official low IRR rates to premium free-market rates (65,000 Tomans / 650,000 Rials)
                    // If CryptoCompare returns 42000 Rials, we multiply standard rates by 15.5 to represent true market Rial rates.
                    val marketUsdToIrr = 650000.0 // 1 USD = 65,000 Tomans = 650,000 Rials
                    if (usdtIrr < 100000.0) {
                        usdtIrr = usdtUsd * marketUsdToIrr
                        btcIrr = btcUsd * marketUsdToIrr
                    }

                    val usdRate = if (usdtUsd > 0) usdtIrr / usdtUsd else marketUsdToIrr

                    return@withContext PriceDetails(
                        btcUsd = btcUsd,
                        btcIrr = btcIrr,
                        usdtUsd = usdtUsd,
                        usdtIrr = usdtIrr,
                        usdToIrrRate = usdRate
                    )
                }
            }
        } catch (e: Exception) {
            Log.e("PriceClient", "Error fetching prices: ${e.message}", e)
        }
        // Fallback default prices if API breaks or offline
        return@withContext PriceDetails()
    }
}
