package com.code4galaxy.splitvise.data.remote

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.net.URL

data class NominatimPlace(
    val placeId: String,
    val name: String,
    val category: String?,
    val type: String?
)

object NominatimApi {
    suspend fun search(query: String, limit: Int = 10): List<NominatimPlace> =
        withContext(Dispatchers.IO) {
            if (query.isBlank()) return@withContext emptyList()
            val encoded = URLEncoder.encode(query, StandardCharsets.UTF_8.toString())
            val url = URL("https://nominatim.openstreetmap.org/search?q=$encoded&format=jsonv2&addressdetails=0&limit=$limit")
            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                setRequestProperty("User-Agent", "SplitVise/1.0 (contact: support@splitvise.com)")
                connectTimeout = 8000
                readTimeout = 8000
            }
            try {
                val code = conn.responseCode
                if (code != 200) return@withContext emptyList()
                val body = conn.inputStream.bufferedReader().use { it.readText() }
                val arr = JSONArray(body)
                val results = ArrayList<NominatimPlace>(arr.length())
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val displayName = o.optString("display_name")
                    val placeId = o.optString("place_id")
                    val category = o.optString("category", null)
                    val type = o.optString("type", null)
                    if (placeId.isNotBlank() && displayName.isNotBlank()) {
                        results.add(
                            NominatimPlace(
                                placeId = placeId,
                                name = displayName,
                                category = category,
                                type = type
                            )
                        )
                    }
                }
                results
            } catch (_: Exception) {
                emptyList()
            } finally {
                conn.disconnect()
            }
        }
}


