package com.example.data.repository

import com.example.data.local.AddressEntity
import com.example.data.local.CouponEntity
import com.example.data.local.HomepageSectionEntity
import com.example.data.local.NotificationEntity
import com.example.data.local.ProductEntity
import com.example.data.local.ThemeConfigEntity
import com.example.data.local.VendorEntity
import com.example.data.model.ProductVariant
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

object InitialData {
    private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()

    private fun toJson(obj: Any): String {
        return when (obj) {
            is List<*> -> {
                if (obj.isNotEmpty() && obj.first() is ProductVariant) {
                    val type = Types.newParameterizedType(List::class.java, ProductVariant::class.java)
                    moshi.adapter<List<ProductVariant>>(type).toJson(obj as List<ProductVariant>)
                } else {
                    val type = Types.newParameterizedType(List::class.java, String::class.java)
                    moshi.adapter<List<String>>(type).toJson(obj as List<String>)
                }
            }
            is Map<*, *> -> {
                val type = Types.newParameterizedType(Map::class.java, String::class.java, String::class.java)
                moshi.adapter<Map<String, String>>(type).toJson(obj as Map<String, String>)
            }
            else -> "{}"
        }
    }

    val sampleProducts: List<ProductEntity> = listOf(
        ProductEntity(
            id = "wj_prod_001",
            sku = "WJ-SKIN-24K-01",
            name = "24K Gold Radiant Glow Face Elixir",
            brand = "Wish Jinny Botanicals",
            category = "Skincare",
            subcategory = "Serums & Elixirs",
            description = "Infused with pure 24-karat gold flakes, rare damask rose extract, and cold-pressed botanical oils. Deeply hydrates, reduces fine lines, and imparts a celestial luminous radiance to all skin types.",
            imagesJson = toJson(listOf("https://images.unsplash.com/photo-1620916566398-39f1143ab7be?w=800", "https://images.unsplash.com/photo-1608248597359-0a2569e5d4a1?w=800")),
            videoUrl = null,
            mrp = 2499.0,
            sellingPrice = 1499.0,
            discountPercent = 40,
            stock = 25,
            variantsJson = toJson(listOf(
                ProductVariant("v1_30ml", "30 ml Standard", weight = "30ml", additionalPrice = 0.0, stock = 15),
                ProductVariant("v1_50ml", "50 ml Deluxe", weight = "50ml", additionalPrice = 600.0, stock = 10)
            )),
            specificationsJson = toJson(mapOf("Skin Type" to "All Skin Types", "Net Volume" to "30ml / 50ml", "Key Actives" to "24K Colloidal Gold, Rosehip Oil, Niacinamide", "Formulation" to "Lightweight Fast-Absorbing Oil")),
            ingredients = "Caprylic/Capric Triglyceride, 24K Gold Flakes, Rosa Damascena Flower Oil, Simmondsia Chinensis (Jojoba) Seed Oil, Tocopherol (Vitamin E), Niacinamide.",
            rating = 4.9,
            reviewsCount = 312,
            vendorId = "v_official",
            vendorName = "Wish Jinny Official",
            deliveryInfo = "Free Express Delivery in 2-3 Days",
            returnPolicy = "7-Day Easy Return & Full Replacement",
            isFeatured = true,
            isTrending = true,
            isBestSeller = true,
            isFlashSale = true,
            isNewArrival = false,
            tagsJson = toJson(listOf("skincare", "serum", "24k gold", "glow", "luxury", "beauty", "under 2000")),
            syncStatus = "SYNCHRONIZED"
        ),
        ProductEntity(
            id = "wj_prod_002",
            sku = "WJ-JEW-SOL-02",
            name = "Royal Emerald & Diamond Solitaire Ring",
            brand = "Wish Jinny Atelier",
            category = "Jewellery",
            subcategory = "Rings",
            description = "Handcrafted in 18K Hallmarked Yellow Gold featuring a certified Zambian Emerald center stone surrounded by a brilliant halo of micro-pave VVS1 lab-grown diamonds.",
            imagesJson = toJson(listOf("https://images.unsplash.com/photo-1605100804763-247f67b3557e?w=800", "https://images.unsplash.com/photo-1603561591411-07134e71a2a9?w=800")),
            videoUrl = null,
            mrp = 28999.0,
            sellingPrice = 19999.0,
            discountPercent = 31,
            stock = 8,
            variantsJson = toJson(listOf(
                ProductVariant("v2_size6", "Ring Size 6", size = "6", additionalPrice = 0.0, stock = 3),
                ProductVariant("v2_size7", "Ring Size 7", size = "7", additionalPrice = 0.0, stock = 3),
                ProductVariant("v2_size8", "Ring Size 8", size = "8", additionalPrice = 0.0, stock = 2)
            )),
            specificationsJson = toJson(mapOf("Metal" to "18K Yellow Gold", "Gemstone" to "Certified Natural Zambian Emerald (1.5 Ct)", "Diamond Clarity" to "VVS1 / D-E Color", "Certification" to "BIS Hallmarked & SGL Certified")),
            ingredients = null,
            rating = 5.0,
            reviewsCount = 89,
            vendorId = "v_atelier_jewels",
            vendorName = "Wish Jinny Atelier",
            deliveryInfo = "Insured Valuables Delivery in 3-5 Days with Tamper-Proof Seal",
            returnPolicy = "15-Day Inspection & Lifetime Exchange Guarantee",
            isFeatured = true,
            isTrending = true,
            isBestSeller = false,
            isFlashSale = false,
            isNewArrival = true,
            tagsJson = toJson(listOf("jewellery", "ring", "emerald", "gold", "diamond", "luxury", "gift for women")),
            syncStatus = "SYNCHRONIZED"
        ),
        ProductEntity(
            id = "wj_prod_003",
            sku = "WJ-COSM-VEL-03",
            name = "Imperial Velvet Matte Lipstick Set (4 Iconic Shades)",
            brand = "Wish Jinny Cosmetics",
            category = "Cosmetics",
            subcategory = "Lips",
            description = "A curated collection of 4 intensely pigmented velvet matte lipsticks designed to glide like silk and stay transfer-proof for up to 16 hours. Includes shades: Royal Ruby, Desert Rose, Nude Empress, and Berry Queen.",
            imagesJson = toJson(listOf("https://images.unsplash.com/photo-1586495777744-4413f21062fa?w=800", "https://images.unsplash.com/photo-1599732486981-8178d8a7c2b3?w=800")),
            videoUrl = null,
            mrp = 1899.0,
            sellingPrice = 899.0,
            discountPercent = 52,
            stock = 45,
            variantsJson = toJson(listOf(
                ProductVariant("v3_set4", "Complete 4-Piece Box", additionalPrice = 0.0, stock = 45)
            )),
            specificationsJson = toJson(mapOf("Finish" to "Velvet Matte", "Wear Time" to "Up to 16 Hours", "Weight" to "4 x 3.5g", "Cruelty-Free" to "100% Vegan & Paraben-Free")),
            ingredients = "Dimethicone, Polyglyceryl-2 Triisostearate, Shea Butter, Jojoba Esters, Hyaluronic Acid, Candelilla Wax, Mineral Pigments.",
            rating = 4.8,
            reviewsCount = 420,
            vendorId = "v_official",
            vendorName = "Wish Jinny Official",
            deliveryInfo = "Free Express Delivery in 2-3 Days",
            returnPolicy = "7-Day Return Policy (Unopened Sealed Pack)",
            isFeatured = true,
            isTrending = false,
            isBestSeller = true,
            isFlashSale = true,
            isNewArrival = false,
            tagsJson = toJson(listOf("cosmetics", "lipstick", "matte", "makeup", "under 1000", "gift for girl")),
            syncStatus = "SYNCHRONIZED"
        ),
        ProductEntity(
            id = "wj_prod_004",
            sku = "WJ-FASH-SILK-04",
            name = "Celestial Midnight Silk Handcrafted Anarkali Suit",
            brand = "Wish Jinny Couture",
            category = "Fashion",
            subcategory = "Ethnic Wear",
            description = "Woven from rich Mulberry raw silk with intricate zardozi, badla, and pearl hand-embroidery along the yoke and flare. Comes with a pure organza dupatta accented with scalloped borders.",
            imagesJson = toJson(listOf("https://images.unsplash.com/photo-1610030469983-98e550d6193c?w=800", "https://images.unsplash.com/photo-1583391733956-3750e0ff4e8b?w=800")),
            videoUrl = null,
            mrp = 14999.0,
            sellingPrice = 7999.0,
            discountPercent = 46,
            stock = 12,
            variantsJson = toJson(listOf(
                ProductVariant("v4_s", "Size S (Bust 36)", size = "S", color = "Midnight Navy", additionalPrice = 0.0, stock = 3),
                ProductVariant("v4_m", "Size M (Bust 38)", size = "M", color = "Midnight Navy", additionalPrice = 0.0, stock = 4),
                ProductVariant("v4_l", "Size L (Bust 40)", size = "L", color = "Midnight Navy", additionalPrice = 0.0, stock = 3),
                ProductVariant("v4_xl", "Size XL (Bust 42)", size = "XL", color = "Midnight Navy", additionalPrice = 200.0, stock = 2)
            )),
            specificationsJson = toJson(mapOf("Fabric" to "Pure Raw Mulberry Silk & Organza", "Work" to "Hand Zardozi & Resham Embroidery", "Care" to "Dry Clean Only", "Stitching" to "Fully Stitched with Cotton Lining")),
            ingredients = null,
            rating = 4.9,
            reviewsCount = 145,
            vendorId = "v_couture_house",
            vendorName = "Wish Jinny Couture",
            deliveryInfo = "Free Express Delivery in 3-4 Days",
            returnPolicy = "7-Day Exchange or Size Replacement",
            isFeatured = true,
            isTrending = true,
            isBestSeller = true,
            isFlashSale = false,
            isNewArrival = true,
            tagsJson = toJson(listOf("fashion", "suit", "anarkali", "silk", "ethnic", "party wear", "wedding")),
            syncStatus = "SYNCHRONIZED"
        ),
        ProductEntity(
            id = "wj_prod_005",
            sku = "WJ-PERF-OUD-05",
            name = "Oud Imperial Extrait De Parfum (100ml)",
            brand = "Wish Jinny Parfums",
            category = "Fragrance",
            subcategory = "Extrait de Parfum",
            description = "A majestic olfactory creation balancing Cambodian Agarwood (Oud), Damascus Rose, Smoked Amber, and warm Cardamom. Boasts a staggering 35% oil concentration for 24+ hour sillage.",
            imagesJson = toJson(listOf("https://images.unsplash.com/photo-1594035910387-fea47794261f?w=800", "https://images.unsplash.com/photo-1547887537-6158d64c35b3?w=800")),
            videoUrl = null,
            mrp = 5999.0,
            sellingPrice = 3499.0,
            discountPercent = 41,
            stock = 18,
            variantsJson = toJson(listOf(
                ProductVariant("v5_100ml", "100ml Luxury Glass Flacon", weight = "100ml", additionalPrice = 0.0, stock = 18)
            )),
            specificationsJson = toJson(mapOf("Concentration" to "Extrait De Parfum (35%)", "Fragrance Family" to "Oriental Woody", "Top Notes" to "Cardamom, Pink Pepper, Bergamot", "Heart Notes" to "Damascus Rose, Smoked Incense", "Base Notes" to "Cambodian Oud, Ambergris, Leather")),
            ingredients = "Alcohol Denat, Fragrance (Parfum), Cambodian Oud Oil, Benzyl Benzoate, Linalool, Limonene.",
            rating = 4.9,
            reviewsCount = 230,
            vendorId = "v_official",
            vendorName = "Wish Jinny Official",
            deliveryInfo = "Free Express Delivery in 2-3 Days",
            returnPolicy = "7-Day Sealed Product Guarantee",
            isFeatured = false,
            isTrending = true,
            isBestSeller = true,
            isFlashSale = false,
            isNewArrival = false,
            tagsJson = toJson(listOf("fragrance", "perfume", "oud", "luxury", "unisex", "gift")),
            syncStatus = "SYNCHRONIZED"
        ),
        ProductEntity(
            id = "wj_prod_006",
            sku = "WJ-GADG-MIRR-06",
            name = "Wish Jinny AI Smart Vanity Glow Mirror",
            brand = "Wish Jinny Living",
            category = "Gadgets",
            subcategory = "Smart Home & Beauty",
            description = "High-definition 10X magnifying smart mirror with tri-temperature studio LED lighting (Warm, Natural, Cool Daylight), integrated Bluetooth speaker, and wireless fast charging base.",
            imagesJson = toJson(listOf("https://images.unsplash.com/photo-1522337360788-8b13dee7a37e?w=800", "https://images.unsplash.com/photo-1512496015851-a90fb38ba796?w=800")),
            videoUrl = null,
            mrp = 4499.0,
            sellingPrice = 2299.0,
            discountPercent = 48,
            stock = 20,
            variantsJson = toJson(listOf(
                ProductVariant("v6_gold", "Rose Gold Rim", color = "Rose Gold", additionalPrice = 0.0, stock = 10),
                ProductVariant("v6_white", "Pearl White Rim", color = "Pearl White", additionalPrice = 0.0, stock = 10)
            )),
            specificationsJson = toJson(mapOf("Battery" to "4000mAh Rechargeable (15 Days Standby)", "Lighting" to "96 High-CRI LED Beads", "Magnification" to "1X and Detachable 10X Magnetic Lens", "Warranty" to "1 Year Brand Replacement Warranty")),
            ingredients = null,
            rating = 4.7,
            reviewsCount = 178,
            vendorId = "v_living_tech",
            vendorName = "Wish Jinny Living",
            deliveryInfo = "Free Safe Delivery in 2-4 Days",
            returnPolicy = "10-Day Replacement for Transit or Manufacturing Defects",
            isFeatured = false,
            isTrending = false,
            isBestSeller = true,
            isFlashSale = true,
            isNewArrival = true,
            tagsJson = toJson(listOf("gadgets", "mirror", "beauty tech", "home", "smart", "under 3000")),
            syncStatus = "SYNCHRONIZED"
        ),
        ProductEntity(
            id = "wj_prod_007",
            sku = "WJ-JEW-CHOK-07",
            name = "Imperial Heritage Kundan & Pearl Choker Necklace",
            brand = "Wish Jinny Atelier",
            category = "Jewellery",
            subcategory = "Necklaces",
            description = "Exquisite bridal & festive choker crafted with un-cut Kundan stones, freshwater seed pearls, and meenakari enameling on the reverse side. Comes with matching jhumka earrings and maang tikka.",
            imagesJson = toJson(listOf("https://images.unsplash.com/photo-1599643478518-a784e5dc4c8f?w=800", "https://images.unsplash.com/photo-1535632066927-ab7c9ab60908?w=800")),
            videoUrl = null,
            mrp = 12999.0,
            sellingPrice = 5499.0,
            discountPercent = 57,
            stock = 14,
            variantsJson = toJson(listOf(
                ProductVariant("v7_set", "Complete Bridal 3-Piece Set", additionalPrice = 0.0, stock = 14)
            )),
            specificationsJson = toJson(mapOf("Plating" to "22K Micron Gold Plated Brass", "Stones" to "Grade-A Glass Kundan & Natural Seed Pearls", "Necklace Type" to "Adjustable Dori Choker", "Set Includes" to "Choker + Pair of Earrings + Maang Tikka")),
            ingredients = null,
            rating = 4.9,
            reviewsCount = 205,
            vendorId = "v_atelier_jewels",
            vendorName = "Wish Jinny Atelier",
            deliveryInfo = "Free Express Delivery in 2-3 Days",
            returnPolicy = "7-Day Return Policy",
            isFeatured = true,
            isTrending = true,
            isBestSeller = true,
            isFlashSale = false,
            isNewArrival = false,
            tagsJson = toJson(listOf("jewellery", "necklace", "kundan", "choker", "pearl", "bridal", "wedding")),
            syncStatus = "SYNCHRONIZED"
        ),
        ProductEntity(
            id = "wj_prod_008",
            sku = "WJ-SKIN-ROSE-08",
            name = "Pure Himalayan Rose Botanical Mist & Toner",
            brand = "Wish Jinny Botanicals",
            category = "Skincare",
            subcategory = "Toners & Mists",
            description = "Steam-distilled from hand-picked wild Himalayan organic roses. Balances skin pH, tightens enlarged pores, and refreshes the complexion instantly throughout the day.",
            imagesJson = toJson(listOf("https://images.unsplash.com/photo-1556228720-195a672e8a03?w=800", "https://images.unsplash.com/photo-1571781926291-c477ebfd024b?w=800")),
            videoUrl = null,
            mrp = 999.0,
            sellingPrice = 499.0,
            discountPercent = 50,
            stock = 60,
            variantsJson = toJson(listOf(
                ProductVariant("v8_100ml", "100ml Glass Spray", weight = "100ml", additionalPrice = 0.0, stock = 35),
                ProductVariant("v8_200ml", "200ml Refill Pack", weight = "200ml", additionalPrice = 300.0, stock = 25)
            )),
            specificationsJson = toJson(mapOf("Ingredients" to "100% Pure Steam Distilled Rosa Damascena Hydrosol", "Skin Benefits" to "Hydration, Pore Tightening, Calming Redness", "Preservatives" to "Zero Artificial Fragrance, Alcohol, or Parabens")),
            ingredients = "100% Pure Hydro-Distilled Rose Water (Rosa Damascena).",
            rating = 4.8,
            reviewsCount = 510,
            vendorId = "v_official",
            vendorName = "Wish Jinny Official",
            deliveryInfo = "Free Delivery in 2-3 Days",
            returnPolicy = "7-Day Easy Replacement",
            isFeatured = false,
            isTrending = true,
            isBestSeller = true,
            isFlashSale = true,
            isNewArrival = false,
            tagsJson = toJson(listOf("skincare", "rose water", "toner", "organic", "under 1000", "under 500", "natural")),
            syncStatus = "SYNCHRONIZED"
        )
    )

    val sampleCategories = listOf(
        "All Categories",
        "Skincare",
        "Jewellery",
        "Cosmetics",
        "Fashion",
        "Fragrance",
        "Footwear",
        "Home Products",
        "Gadgets"
    )

    val sampleHomepageSections: List<HomepageSectionEntity> = listOf(
        HomepageSectionEntity("sec_hero", "Hero Carousel", "Featured luxury collection banners", "HERO", 0, true, null),
        HomepageSectionEntity("sec_categories", "Shop by Category", "Explore curated luxury collections", "CATEGORIES", 1, true, null),
        HomepageSectionEntity("sec_flash_sale", "Flash Deals of the Day", "Limited time special offers", "FLASH_SALE", 2, true, null),
        HomepageSectionEntity("sec_ai_recs", "Wish Jinny AI Picks for You", "Smart personalized recommendations", "AI_RECOMMENDED", 3, true, null),
        HomepageSectionEntity("sec_trending", "Trending This Week", "Most sought after products", "TRENDING", 4, true, null),
        HomepageSectionEntity("sec_skincare", "Skincare & Botanicals", "Clean beauty & radiant elixirs", "CUSTOM", 5, true, "Skincare"),
        HomepageSectionEntity("sec_jewellery", "Royal Jewellery Collection", "Hallmarked gold & certified gems", "CUSTOM", 6, true, "Jewellery"),
        HomepageSectionEntity("sec_bestsellers", "All-Time Best Sellers", "Loved by over 50,000 customers", "BEST_SELLERS", 7, true, null),
        HomepageSectionEntity("sec_new_arrivals", "Fresh New Arrivals", "Latest trends just dropped", "NEW_ARRIVALS", 8, true, null),
        HomepageSectionEntity("sec_brands", "Curated Luxury Brands", "Certified partner ateliers", "BRANDS", 9, true, null)
    )

    val sampleCoupons: List<CouponEntity> = listOf(
        CouponEntity("WISHJINNY10", "10% Off Sitewide", "Get 10% instant discount on your purchase", 10.0, 0.0, 500.0, 1000.0, "2026-12-31", null, true),
        CouponEntity("FIRSTWISH", "Flat ₹200 Off First Order", "Welcome bonus for new Wish Jinny shoppers", 0.0, 200.0, 999.0, 200.0, "2026-12-31", null, false),
        CouponEntity("GOLD500", "₹500 Off Luxury Orders", "Exclusive discount on orders above ₹3,000", 0.0, 500.0, 3000.0, 500.0, "2026-12-31", null, false),
        CouponEntity("LUXURY20", "20% Off Jewellery & Couture", "Flat 20% savings on high-end collections", 20.0, 0.0, 5000.0, 2500.0, "2026-12-31", "Jewellery", false)
    )

    val sampleAddresses: List<AddressEntity> = listOf(
        AddressEntity(
            id = 1,
            fullName = "Ananya Sharma",
            phoneNumber = "+91 98765 43210",
            streetAddress = "42, Royal Palms Boulevard, Sector 18",
            apartment = "Tower B, Penthouse 402",
            city = "Mumbai",
            state = "Maharashtra",
            pincode = "400050",
            addressType = "Home",
            isDefault = true
        ),
        AddressEntity(
            id = 2,
            fullName = "Ananya Sharma",
            phoneNumber = "+91 98765 43210",
            streetAddress = "Wish Jinny Studio, BKC Complex",
            apartment = "Floor 8, Corporate Wing",
            city = "Mumbai",
            state = "Maharashtra",
            pincode = "400051",
            addressType = "Work",
            isDefault = false
        )
    )

    val sampleVendors: List<VendorEntity> = listOf(
        VendorEntity("v_official", "Wish Jinny Official", "Wish Jinny Team", "wishjinnyofficial@gmail.com", "+91 98765 00001", 4.9, 28, true, 5.0, 350000.0, "Active", "Jan 2025"),
        VendorEntity("v_atelier_jewels", "Wish Jinny Atelier", "Vikramaditya Mehta", "atelier@wishjinny.com", "+91 98765 00002", 5.0, 12, true, 8.0, 540000.0, "Active", "Nov 2025"),
        VendorEntity("v_couture_house", "Wish Jinny Couture", "Rhea Singhania", "couture@wishjinny.com", "+91 98765 00003", 4.8, 16, true, 7.5, 210000.0, "Active", "Dec 2025")
    )

    val sampleThemeConfig = ThemeConfigEntity(
        id = 1,
        primaryColorHex = "#D4AF37",
        secondaryColorHex = "#2A0845",
        accentColorHex = "#FFD700",
        backgroundColorHex = "#0D061A",
        cardRadiusDp = 16,
        themeMode = "dark"
    )

    val sampleNotifications: List<NotificationEntity> = listOf(
        NotificationEntity(1, "Welcome to Wish Jinny!", "Discover luxury fashion, gold jewellery, botanical skincare, and AI shopping assistance.", "PROMO", System.currentTimeMillis() - 86400000, true, "wishjinny://home"),
        NotificationEntity(2, "Flash Sale Active: Up to 50% Off", "24K Gold Elixirs and Luxury Velvet Matte sets are on special offer today!", "PROMO", System.currentTimeMillis() - 3600000, false, "wishjinny://flash_sale"),
        NotificationEntity(3, "Wish Jinny AI Assistant Ready", "Need gift ideas or budget recommendations? Tap the AI button anytime to chat.", "AI_SUGGESTION", System.currentTimeMillis() - 7200000, false, "wishjinny://ai_assistant")
    )
}
