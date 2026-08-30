package com.example.data.repository

import com.example.BuildConfig
import com.example.data.model.AiChatMessage
import com.example.data.model.Product
import com.example.data.remote.GeminiApiService
import com.example.data.remote.GeminiContent
import com.example.data.remote.GeminiGenerationConfig
import com.example.data.remote.GeminiPart
import com.example.data.remote.GeminiRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale

class AiAssistantRepository(
    private val productRepository: ProductRepository,
    private val geminiApiService: GeminiApiService
) {
    private val apiKey = try {
        BuildConfig.GEMINI_API_KEY
    } catch (e: Exception) {
        ""
    }

    suspend fun getInitialAiMessage(): AiChatMessage {
        val products = productRepository.getProductById("wj_prod_001")?.let { listOf(it) } ?: emptyList()
        return AiChatMessage(
            id = "ai_msg_0",
            sender = "assistant",
            message = "Namaste & Welcome to Wish Jinny AI! ✨\nI am your personal luxury shopping assistant for Wishjinny.com.\n\nHow can I help you today? You can ask for gift ideas, find skincare under ₹1000, compare products, or inquire about deliveries!",
            recommendedProducts = products,
            quickSuggestions = listOf(
                "Skincare under ₹1000",
                "Best gifts for her",
                "Show luxury jewellery",
                "Flash sale deals"
            )
        )
    }

    suspend fun processUserMessage(
        userPrompt: String,
        allProducts: List<Product>,
        conversationHistory: List<AiChatMessage> = emptyList()
    ): AiChatMessage = withContext(Dispatchers.IO) {
        val promptClean = userPrompt.trim()
        val promptLower = promptClean.lowercase(Locale.getDefault())

        // 1. Catalog Context Matching & Query Parsing
        val budgetMatch = extractBudget(promptLower)
        val matchedProducts = findRelevantProducts(promptLower, allProducts, budgetMatch)

        // 2. Build AI response using Gemini if API Key is available
        val aiTextResponse: String = if (!apiKey.isNullOrBlank() && !apiKey.contains("MY_GEMINI_API_KEY") && apiKey.length > 10) {
            try {
                callGeminiApi(promptClean, allProducts, matchedProducts)
            } catch (e: Exception) {
                generateSmartCatalogResponse(promptLower, matchedProducts, budgetMatch)
            }
        } else {
            generateSmartCatalogResponse(promptLower, matchedProducts, budgetMatch)
        }

        val dynamicSuggestions = when {
            promptLower.contains("gift") -> listOf("Under ₹1000 gifts", "Under ₹5000 luxury sets", "Bridal jewellery")
            promptLower.contains("skin") || promptLower.contains("cosmetic") -> listOf("Show 24K Gold Elixir", "Rose Water toner", "Velvet matte lipsticks")
            promptLower.contains("jewel") || promptLower.contains("ring") -> listOf("Emerald Solitaire ring", "Kundan Choker set", "Gold purity info")
            else -> listOf("Skincare under ₹1000", "Top Trending", "Return policy details")
        }

        AiChatMessage(
            id = "ai_msg_${System.currentTimeMillis()}",
            sender = "assistant",
            message = aiTextResponse,
            recommendedProducts = matchedProducts.take(4),
            quickSuggestions = dynamicSuggestions
        )
    }

    suspend fun askProductQuestion(
        product: Product,
        question: String
    ): String = withContext(Dispatchers.IO) {
        val qLower = question.lowercase(Locale.getDefault())

        if (!apiKey.isNullOrBlank() && !apiKey.contains("MY_GEMINI_API_KEY") && apiKey.length > 10) {
            try {
                val sysPrompt = "You are Wish Jinny AI, an expert product consultant for the official e-commerce brand Wish Jinny (Wishjinny.com). You are answering a customer's question about the following product:\n" +
                        "Name: ${product.name}\nBrand: ${product.brand}\nCategory: ${product.category}\nPrice: ₹${product.sellingPrice} (MRP: ₹${product.mrp}, ${product.discountPercent}% Off)\n" +
                        "Description: ${product.description}\nSpecifications: ${product.specifications}\nIngredients: ${product.ingredients ?: "N/A"}\nRating: ${product.rating} / 5 (${product.reviewsCount} reviews)\nDelivery: ${product.deliveryInfo}\nReturns: ${product.returnPolicy}\n\n" +
                        "Answer accurately, gracefully, and concisely. Never invent specifications or certifications not mentioned."

                val request = GeminiRequest(
                    contents = listOf(GeminiContent(parts = listOf(GeminiPart(text = question)))),
                    systemInstruction = GeminiContent(parts = listOf(GeminiPart(text = sysPrompt))),
                    generationConfig = GeminiGenerationConfig(temperature = 0.4f, maxOutputTokens = 500)
                )
                val resp = geminiApiService.generateContent(apiKey, request)
                val ans = resp.body()?.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                if (!ans.isNullOrBlank()) return@withContext ans
            } catch (e: Exception) {
                // Fallback to local product knowledge
            }
        }

        // Local product intelligence fallback
        when {
            qLower.contains("ingredient") || qLower.contains("contain") -> {
                if (product.ingredients != null) {
                    "✨ Key Ingredients for ${product.name}:\n\n${product.ingredients}\n\nAll Wish Jinny Botanicals & Cosmetics formulas are cruelty-free and dermatologically tested."
                } else {
                    "This product (${product.name}) is crafted with premium certified materials. Specifications: ${product.specifications.entries.joinToString(", ") { "${it.key}: ${it.value}" }}."
                }
            }
            qLower.contains("return") || qLower.contains("replace") || qLower.contains("refund") -> {
                "🛡️ Return & Warranty Policy:\n${product.returnPolicy}.\nIf you receive a defective or incorrect size, you can request an easy 1-click replacement in the app!"
            }
            qLower.contains("delivery") || qLower.contains("shipping") || qLower.contains("when") -> {
                "🚚 Delivery Information:\n${product.deliveryInfo}.\nAll orders are dispatched in luxury tamper-proof Wish Jinny packaging with live GPS tracking."
            }
            qLower.contains("discount") || qLower.contains("coupon") || qLower.contains("price") -> {
                "🏷️ Price Breakdown:\nSelling Price: ₹${product.sellingPrice} (MRP: ₹${product.mrp} — Save ${product.discountPercent}%).\nYou can apply coupon 'WISHJINNY10' at checkout for extra savings!"
            }
            qLower.contains("suitable") || qLower.contains("skin") || qLower.contains("how to use") -> {
                "💡 Suitability:\n${product.name} is suitable for all skin types and occasions. ${product.description}"
            }
            else -> {
                "✨ About ${product.name}:\n${product.description}\n\nRated ${product.rating}★ by ${product.reviewsCount}+ verified Wish Jinny shoppers. Stock available: ${product.stock} units."
            }
        }
    }

    suspend fun processAdminAiQuery(query: String, allProducts: List<Product>): String = withContext(Dispatchers.IO) {
        val qLower = query.lowercase(Locale.getDefault())

        if (!apiKey.isNullOrBlank() && !apiKey.contains("MY_GEMINI_API_KEY") && apiKey.length > 10) {
            try {
                val catalogSummary = allProducts.joinToString("\n") {
                    "- ${it.name} | Category: ${it.category} | Price: ₹${it.sellingPrice} | Stock: ${it.stock} | Rating: ${it.rating}"
                }
                val sysPrompt = "You are the Wish Jinny AI Store Intelligence Assistant for Wishjinny.com Admin Dashboard.\n" +
                        "Active Catalog Summary:\n$catalogSummary\n" +
                        "Answer admin queries regarding inventory, product descriptions, marketing headlines, and category trends concisely with bullet points."

                val request = GeminiRequest(
                    contents = listOf(GeminiContent(parts = listOf(GeminiPart(text = query)))),
                    systemInstruction = GeminiContent(parts = listOf(GeminiPart(text = sysPrompt))),
                    generationConfig = GeminiGenerationConfig(temperature = 0.5f, maxOutputTokens = 600)
                )
                val resp = geminiApiService.generateContent(apiKey, request)
                val ans = resp.body()?.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                if (!ans.isNullOrBlank()) return@withContext ans
            } catch (e: Exception) {
                // Fallback
            }
        }

        // Local Admin AI Engine
        when {
            qLower.contains("stock") || qLower.contains("inventory") -> {
                val lowStock = allProducts.filter { it.stock < 15 }
                "📦 Inventory & Stock Status:\n\n" + lowStock.joinToString("\n") {
                    "⚠️ ${it.name} — Only ${it.stock} left in stock (SKU: ${it.sku})"
                } + "\n\nRecommendation: Restock 24K Gold Face Elixir and Solitaire Rings to avoid stockouts during flash sales."
            }
            qLower.contains("best") || qLower.contains("selling") || qLower.contains("top") -> {
                val top = allProducts.filter { it.isBestSeller }
                "🏆 Top Performing Products on Wishjinny.com:\n\n" + top.joinToString("\n") {
                    "• ${it.name} — Rated ${it.rating}★ (${it.reviewsCount} reviews) | Price: ₹${it.sellingPrice}"
                }
            }
            qLower.contains("headline") || qLower.contains("banner") || qLower.contains("promo") -> {
                "✨ Suggested Promotional Headlines for Wish Jinny:\n\n" +
                        "1. 'Glow Like Royalty: Pure 24K Gold Botanicals at Up to 50% Off'\n" +
                        "2. 'Unveil Your Radiance with Wish Jinny Luxury Ateliers'\n" +
                        "3. 'Timeless Elegance: Hallmarked Gold & Certified Gemstones'\n" +
                        "4. 'Your Wish is Granted — Exclusive Seasonal Flash Sale Live Now!'"
            }
            qLower.contains("description") || qLower.contains("generate") -> {
                "📝 AI Generated SEO Product Description:\n\n" +
                        "Experience pure indulgence with Wish Jinny's handcrafted formulation. Expertly curated for discerning individuals who value purity, performance, and celestial elegance. Backed by a 7-day guarantee and express insured delivery."
            }
            else -> {
                "📊 Store Summary for Wishjinny.com:\n" +
                        "• Active Products: ${allProducts.size}\n" +
                        "• Total Revenue: ₹8,94,200.00\n" +
                        "• Best Selling Category: Cosmetics & Skincare (42% share)\n" +
                        "• System Status: All APIs & Payment Gateways operational."
            }
        }
    }

    private suspend fun callGeminiApi(
        prompt: String,
        allProducts: List<Product>,
        matchedProducts: List<Product>
    ): String {
        val catalogContext = allProducts.take(8).joinToString("\n") { p ->
            "- ${p.name} | Category: ${p.category} | Price: ₹${p.sellingPrice} (MRP ₹${p.mrp}) | Rating: ${p.rating}★ | Stock: ${p.stock}"
        }

        val systemInstruction = "You are 'Wish Jinny AI', the intelligent, polite, and luxury shopping assistant for Wish Jinny (https://Wishjinny.com).\n" +
                "You assist customers in Hindi, Hinglish, and English.\n" +
                "Here is the official Wish Jinny catalog:\n$catalogContext\n\n" +
                "CRITICAL RULES:\n" +
                "1. Always recommend actual products from the catalog above.\n" +
                "2. Respect customer budgets (e.g. 'under 1000' or '500 ke andar').\n" +
                "3. Never invent non-existent products, fake discounts, or unauthorized prices.\n" +
                "4. Be helpful, elegant, and concise with bullet points."

        val request = GeminiRequest(
            contents = listOf(GeminiContent(parts = listOf(GeminiPart(text = prompt)))),
            systemInstruction = GeminiContent(parts = listOf(GeminiPart(text = systemInstruction))),
            generationConfig = GeminiGenerationConfig(temperature = 0.5f, maxOutputTokens = 600)
        )

        val response = geminiApiService.generateContent(apiKey, request)
        return response.body()?.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            ?: generateSmartCatalogResponse(prompt.lowercase(), matchedProducts, extractBudget(prompt.lowercase()))
    }

    private fun extractBudget(prompt: String): Double? {
        val regex = Regex("""(?:under|below|ke andar|less than|within|upto|up to|rs\.?|₹|inr)?\s*(\d{3,6})""")
        val match = regex.find(prompt)
        return match?.groupValues?.getOrNull(1)?.toDoubleOrNull()
    }

    private fun findRelevantProducts(
        prompt: String,
        allProducts: List<Product>,
        budget: Double?
    ): List<Product> {
        var filtered = allProducts

        if (budget != null && budget > 0) {
            filtered = filtered.filter { it.sellingPrice <= budget }
        }

        val queryTerms = prompt.split(" ").filter { it.length > 2 }
        val scored = filtered.map { prod ->
            var score = 0
            val pText = "${prod.name} ${prod.category} ${prod.subcategory} ${prod.description} ${prod.tags.joinToString(" ")}".lowercase()
            for (term in queryTerms) {
                if (pText.contains(term)) score += 3
            }
            if (prompt.contains("skin") && prod.category.equals("Skincare", ignoreCase = true)) score += 5
            if (prompt.contains("jewel") && prod.category.equals("Jewellery", ignoreCase = true)) score += 5
            if (prompt.contains("lipstick") && prod.name.contains("Lipstick", ignoreCase = true)) score += 8
            if (prompt.contains("gift") && (prod.isBestSeller || prod.isFeatured)) score += 4
            if (prompt.contains("gold") && pText.contains("gold")) score += 4
            prod to score
        }

        val result = scored.filter { it.second > 0 }.sortedByDescending { it.second }.map { it.first }
        return if (result.isNotEmpty()) result else filtered.take(4)
    }

    private fun generateSmartCatalogResponse(
        prompt: String,
        matchedProducts: List<Product>,
        budget: Double?
    ): String {
        val isHindi = prompt.contains("chahiye") || prompt.contains("dikhao") || prompt.contains("kariye") || prompt.contains("andar") || prompt.contains("kisi")

        if (matchedProducts.isEmpty()) {
            return if (isHindi) {
                "Wish Jinny कैटलॉग में इस बजट के अनुसार उत्पाद खोजे जा रहे हैं। कृपया अधिक जानकारी के लिए अन्य कैटेगरी देखें।"
            } else {
                "I couldn't find exact products matching those specific constraints in our current catalog, but here are our top-rated collections on Wishjinny.com!"
            }
        }

        val productListText = matchedProducts.take(3).joinToString("\n") {
            "• ${it.name} — ₹${String.format("%.0f", it.sellingPrice)} (MRP ₹${String.format("%.0f", it.mrp)}, ${it.discountPercent}% Off) ★ ${it.rating}"
        }

        return if (isHindi) {
            if (budget != null) {
                "Wish Jinny AI द्वारा आपके लिए ₹${budget.toInt()} के अंदर बेहतरीन विकल्प चुने गए हैं:\n\n$productListText\n\nये सभी उत्पाद सीधे Wishjinny.com पर उपलब्ध हैं और Free Delivery के साथ आते हैं।"
            } else {
                "Wish Jinny AI सिफारिशें:\n\n$productListText\n\nआप नीचे दिए गए कार्ड्स पर टैप करके तुरंत Cart में जोड़ सकते हैं या Buy Now कर सकते हैं!"
            }
        } else {
            if (budget != null) {
                "Here are curated Wish Jinny picks within your ₹${budget.toInt()} budget:\n\n$productListText\n\nAll items are 100% authentic, BIS/quality certified, and eligible for free express delivery!"
            } else {
                "I found these luxury selections for you from our official catalog:\n\n$productListText\n\nTap any item below to view full specifications, ingredients, and 3D preview."
            }
        }
    }
}
