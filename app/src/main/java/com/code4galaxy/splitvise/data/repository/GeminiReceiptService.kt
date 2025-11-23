package com.code4galaxy.splitvise.data.repository

import android.graphics.Bitmap
import com.code4galaxy.splitvise.domain.model.ReceiptItem
import com.code4galaxy.splitvise.domain.model.ReceiptScanResult
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import com.google.ai.client.generativeai.type.generationConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import javax.inject.Inject

class GeminiReceiptService @Inject constructor() {

    private val apiKey = "GEMINI_KEY"

    // CONFIGURATION FOR ACCURACY
    private val generativeModel = GenerativeModel(
        modelName = "gemini-2.5-flash",
        apiKey = apiKey,
        // Enforce JSON output. This significantly reduces "hallucinations" and parsing errors.
        generationConfig = generationConfig {
            responseMimeType = "application/json"
            temperature = 0.15f // Lower temperature = more deterministic/factual
        }
    )

    suspend fun scanReceipt(bitmap: Bitmap): ReceiptScanResult = withContext(Dispatchers.IO) {
        val prompt = """
            Analyze this receipt image exactly. 
            Extract the merchant name, the total amount, and a list of all purchased items with their individual prices.
            
            Rules:
            1. Ignore tax lines, subtotal lines, or discounts unless they are line items.
            2. If the merchant name is not clear, return "Unknown Merchant".
            3. Ensure price is a number.
            
            Return the result matching this specific JSON schema:
            {
              "merchant": "string",
              "total": double,
              "items": [
                { "name": "string", "price": double }
              ]
            }
        """.trimIndent()

        try {
            val response = generativeModel.generateContent(content {
                image(bitmap)
                text(prompt)
            })

            // Clean parsing since we enforced JSON mode
            val jsonString = response.text
            if (jsonString.isNullOrBlank()) {
                throw Exception("Empty response from AI")
            }

            val result = parseReceiptJson(jsonString)

            // Validate the result
            if (result.items.isEmpty()) {
                throw Exception("No items found in receipt")
            }

            result
        } catch (e: Exception) {
            e.printStackTrace()
            // Re-throw the exception so it can be caught by the ViewModel
            throw Exception("Failed to scan receipt: ${e.message ?: "Unknown error"}")
        }
    }

    private fun parseReceiptJson(json: String): ReceiptScanResult {
        return try {
            val root = JSONObject(json)
            val items = mutableListOf<ReceiptItem>()
            val jsonItems = root.optJSONArray("items") ?: JSONArray()

            for (i in 0 until jsonItems.length()) {
                val obj = jsonItems.getJSONObject(i)
                items.add(
                    ReceiptItem(
                        name = obj.optString("name", "Unknown"),
                        price = obj.optDouble("price", 0.0)
                    )
                )
            }

            ReceiptScanResult(
                items = items,
                totalAmount = root.optDouble("total").takeIf { !it.isNaN() },
                merchantName = root.optString("merchant", "Unknown Store")
            )
        } catch (e: Exception) {
            throw Exception("Failed to parse receipt data: ${e.message}")
        }
    }
}