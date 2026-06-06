package com.example.projectakhirpam.data

import android.util.Log
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName
import java.util.UUID

// ── Model lokal khusus seeder (tanpa constraint user_id) ──────────────────────

@Serializable
data class CategorySeed(
    val id: String = UUID.randomUUID().toString(),
    val name: String
)

@Serializable
data class WishlistSeed(
    val id: String = UUID.randomUUID().toString(),
    @SerialName("user_id") val userId: String,
    @SerialName("category_id") val categoryId: String,
    @SerialName("item_name") val itemName: String,
    val description: String,
    val price: Double,
    @SerialName("store_name") val storeName: String,
    val priority: String,
    @SerialName("target_date") val targetDate: String,
    @SerialName("image_url") val imageUrl: String,
    @SerialName("is_purchased") val isPurchased: Boolean = false
)

// ── Seeder utama ──────────────────────────────────────────────────────────────

class DatabaseSeeder(private val repository: WishlistRepository) {

    private val client = SupabaseClient.client

    // Gambar dari Unsplash CDN — format photo langsung, bisa diakses tanpa login
    // Format: https://images.unsplash.com/photo-{ID}?w=400&q=80&fit=crop
    // Setiap photo ID sudah dipilih manual sesuai item

    suspend fun seedAll(): Result<String> {
        return try {
            val userId = repository.currentUserId()
                ?: return Result.failure(Exception("Harus login dulu sebelum seed data"))

            // ── 1. Seed Categories ─────────────────────────────────────────
            val existingCategories = repository.getCategories()

            val categories: List<CategorySeed>

            if (existingCategories.isEmpty()) {
                Log.d("Seeder", "Menyisipkan kategori baru...")
                categories = listOf(
                    CategorySeed(name = "Electronics"),
                    CategorySeed(name = "Fashion"),
                    CategorySeed(name = "Food & Beverage"),
                    CategorySeed(name = "Books"),
                    CategorySeed(name = "Sports & Outdoor")
                )
                client.postgrest["categories"].insert(categories)
                Log.d("Seeder", "${categories.size} kategori berhasil ditambahkan")
            } else {
                Log.d("Seeder", "Kategori sudah ada (${existingCategories.size}), skip insert")
                categories = existingCategories.map { CategorySeed(id = it.id, name = it.name) }
            }

            fun catId(name: String): String =
                categories.find { it.name.contains(name, ignoreCase = true) }?.id
                    ?: categories.first().id

            // ── 2. Seed Wishlists ──────────────────────────────────────────
            val wishlists = listOf(

                // Electronics — Headphone
                // Photo: headphone over-ear putih di atas meja
                WishlistSeed(
                    userId = userId,
                    categoryId = catId("Electronics"),
                    itemName = "Sony WH-1000XM5",
                    description = "Headphone noise-cancelling terbaik untuk kerja dan travelling. Baterai tahan 30 jam dan kualitas suara premium.",
                    price = 4999000.0,
                    storeName = "iBox Malang",
                    priority = "High",
                    targetDate = "2025-08-01",
                    imageUrl = "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=400&q=80&fit=crop"
                ),

                // Electronics — Tablet / iPad
                // Photo: tablet di atas meja kayu dengan stylus
                WishlistSeed(
                    userId = userId,
                    categoryId = catId("Electronics"),
                    itemName = "iPad Air M2",
                    description = "Tablet untuk sketching dan desain. Cocok dipasangkan dengan Apple Pencil untuk produktivitas maksimal.",
                    price = 9499000.0,
                    storeName = "Apple Store Surabaya",
                    priority = "Medium",
                    targetDate = "2025-10-15",
                    imageUrl = "https://images.unsplash.com/photo-1544244015-0df4b3ffc6b0?w=400&q=80&fit=crop"
                ),

                // Electronics — Keyboard mekanikal
                // Photo: keyboard mekanikal RGB di atas meja
                WishlistSeed(
                    userId = userId,
                    categoryId = catId("Electronics"),
                    itemName = "Mechanical Keyboard Keychron K2",
                    description = "Keyboard mekanikal compact 75% layout. Switch red untuk gaming dan coding malam hari tanpa berisik.",
                    price = 1250000.0,
                    storeName = "Tokopedia - KeyboardID",
                    priority = "Low",
                    targetDate = "2025-07-20",
                    imageUrl = "https://images.unsplash.com/photo-1587829741301-dc798b83add3?w=400&q=80&fit=crop"
                ),

                // Fashion — Sepatu putih / sneakers
                // Photo: sepatu Nike putih di background bersih
                WishlistSeed(
                    userId = userId,
                    categoryId = catId("Fashion"),
                    itemName = "Nike Air Force 1 '07",
                    description = "Sepatu klasik putih all-match. Cocok untuk casual sehari-hari maupun outfit semi-formal.",
                    price = 1599000.0,
                    storeName = "Nike Official Store",
                    priority = "Medium",
                    targetDate = "2025-07-10",
                    imageUrl = "https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=400&q=80&fit=crop"
                ),

                // Fashion — Jaket denim
                // Photo: jaket denim di gantungan / dipakai model
                WishlistSeed(
                    userId = userId,
                    categoryId = catId("Fashion"),
                    itemName = "Jaket Denim Levis 501",
                    description = "Jaket denim original Levi's warna biru medium wash. Timeless dan bisa dipadupadankan dengan berbagai outfit.",
                    price = 1899000.0,
                    storeName = "Levi's Mall Olympic",
                    priority = "Low",
                    targetDate = "2025-09-01",
                    imageUrl = "https://images.unsplash.com/photo-1551537482-f2075a1d41f2?w=400&q=80&fit=crop"
                ),

                // Food & Beverage — Mesin kopi
                // Photo: mesin espresso / kopi di dapur
                WishlistSeed(
                    userId = userId,
                    categoryId = catId("Food"),
                    itemName = "Nespresso Vertuo Next",
                    description = "Mesin kopi kapsul untuk bikin espresso dan lungo di rumah. Hasilnya konsisten dan mudah dibersihkan.",
                    price = 2499000.0,
                    storeName = "Nespresso Boutique Surabaya",
                    priority = "High",
                    targetDate = "2025-07-25",
                    imageUrl = "https://images.unsplash.com/photo-1495474472287-4d71bcdd2085?w=400&q=80&fit=crop"
                ),

                // Food & Beverage — Madu / jar produk
                // Photo: jar madu dengan sendok kayu
                WishlistSeed(
                    userId = userId,
                    categoryId = catId("Food"),
                    itemName = "Madu Hutan Kalimantan 1kg",
                    description = "Madu asli hutan Kalimantan, tidak dicampur. Untuk konsumsi rutin dan menjaga imunitas.",
                    price = 185000.0,
                    storeName = "Shopee - MaduAlam",
                    priority = "Medium",
                    targetDate = "2025-07-05",
                    imageUrl = "https://images.unsplash.com/photo-1587049352846-4a222e784d38?w=400&q=80&fit=crop"
                ),

                // Books — Buku di tangan / di atas meja
                // Photo: buku dengan halaman terbuka / stack buku
                WishlistSeed(
                    userId = userId,
                    categoryId = catId("Books"),
                    itemName = "Atomic Habits - James Clear",
                    description = "Buku tentang membangun kebiasaan baik dan menghilangkan kebiasaan buruk secara sistematis. Wajib baca.",
                    price = 119000.0,
                    storeName = "Gramedia Malang",
                    priority = "High",
                    targetDate = "2025-06-30",
                    imageUrl = "https://images.unsplash.com/photo-1512820790803-83ca734da794?w=400&q=80&fit=crop"
                ),

                // Books — Buku programming / coding
                // Photo: buku programming dengan laptop di background
                WishlistSeed(
                    userId = userId,
                    categoryId = catId("Books"),
                    itemName = "Clean Code - Robert C. Martin",
                    description = "Panduan menulis kode yang bersih, mudah dibaca, dan mudah di-maintain. Referensi wajib programmer.",
                    price = 245000.0,
                    storeName = "Periplus Surabaya",
                    priority = "Medium",
                    targetDate = "2025-08-15",
                    imageUrl = "https://images.unsplash.com/photo-1526374965328-7f61d4dc18c5?w=400&q=80&fit=crop"
                ),

                // Sports — Sepatu lari
                // Photo: sepatu lari / running shoes di trek lari
                WishlistSeed(
                    userId = userId,
                    categoryId = catId("Sports"),
                    itemName = "Sepatu Lari Adidas Ultraboost 22",
                    description = "Sepatu lari dengan teknologi Boost untuk kenyamanan jarak jauh. Target untuk ikut lomba lari 10K.",
                    price = 2299000.0,
                    storeName = "Adidas Store Malang",
                    priority = "High",
                    targetDate = "2025-09-20",
                    imageUrl = "https://images.unsplash.com/photo-1608231387042-66d1773070a5?w=400&q=80&fit=crop"
                )
            )

            client.postgrest["wishlists"].insert(wishlists)
            Log.d("Seeder", "${wishlists.size} wishlist berhasil ditambahkan")

            Result.success("Seeder berhasil! ${categories.size} kategori + ${wishlists.size} wishlist ditambahkan.")

        } catch (e: Exception) {
            Log.e("Seeder", "Seeder gagal: ${e.message}", e)
            Result.failure(e)
        }
    }

    // Hapus semua wishlist milik user ini (untuk reset/tes ulang)
    suspend fun clearWishlists(): Result<String> {
        return try {
            val userId = repository.currentUserId()
                ?: return Result.failure(Exception("Harus login dulu"))
            client.postgrest["wishlists"].delete {
                filter { eq("user_id", userId) }
            }
            Result.success("Semua wishlist berhasil dihapus.")
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}