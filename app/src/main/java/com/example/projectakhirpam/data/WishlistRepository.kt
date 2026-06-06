package com.example.projectakhirpam.data

import android.content.Context
import android.net.Uri
import com.example.projectakhirpam.domain.model.Category
import com.example.projectakhirpam.domain.model.UserProfile
import com.example.projectakhirpam.domain.model.Wishlist
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.storage.storage
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.util.UUID

class WishlistRepository {

    private val client = SupabaseClient.client

    // ── Auth ──────────────────────────────────────────────────────────────────

    suspend fun signUp(email: String, password: String, fullName: String) {
        client.auth.signUpWith(Email) {
            this.email = email
            this.password = password
        }
        val userId = client.auth.currentUserOrNull()?.id ?: return
        client.postgrest["user_profiles"].insert(
            UserProfile(id = userId, fullName = fullName, email = email)
        )
    }

    suspend fun signIn(email: String, password: String) {
        client.auth.signInWith(Email) {
            this.email = email
            this.password = password
        }
    }

    suspend fun signOut() {
        client.auth.signOut()
    }

    fun currentUserId(): String? = client.auth.currentUserOrNull()?.id

    fun isLoggedIn(): Boolean = client.auth.currentUserOrNull() != null

    // ── User Profile ──────────────────────────────────────────────────────────

    suspend fun getUserProfile(): UserProfile? {
        val userId = currentUserId() ?: return null
        return client.postgrest["user_profiles"]
            .select { filter { eq("id", userId) } }
            .decodeSingleOrNull<UserProfile>()
    }

    // ── Categories ────────────────────────────────────────────────────────────

    suspend fun getCategories(): List<Category> {
        return client.postgrest["categories"]
            .select()
            .decodeList<Category>()
    }

    // ── Wishlists ─────────────────────────────────────────────────────────────

    suspend fun getWishlists(): List<Wishlist> {
        val userId = currentUserId() ?: return emptyList()
        // FIX: filter manual pakai userId agar tidak bergantung sepenuhnya pada RLS timing
        return client.postgrest["wishlists"]
            .select {
                filter { eq("user_id", userId) }
            }
            .decodeList<Wishlist>()
    }

    suspend fun getWishlistById(id: String): Wishlist? {
        return client.postgrest["wishlists"]
            .select { filter { eq("id", id) } }
            .decodeSingleOrNull<Wishlist>()
    }

    suspend fun insertWishlist(wishlist: Wishlist): Wishlist {
        val userId = currentUserId() ?: throw Exception("User not logged in")
        // FIX: buat UUID di sini, bukan di ViewModel
        val newId = UUID.randomUUID().toString()
        val newItem = wishlist.copy(
            id = newId,
            userId = userId
        )
        client.postgrest["wishlists"].insert(newItem)
        return newItem
    }

    suspend fun updateWishlist(wishlist: Wishlist) {
        val userId = currentUserId() ?: throw Exception("User not logged in")
        // FIX: pastikan userId selalu terisi saat update
        val updatedItem = wishlist.copy(userId = userId)
        client.postgrest["wishlists"].update(updatedItem) {
            filter { eq("id", wishlist.id) }
        }
    }

    suspend fun deleteWishlist(id: String) {
        client.postgrest["wishlists"].delete {
            filter { eq("id", id) }
        }
    }

    // ── Storage ───────────────────────────────────────────────────────────────

    suspend fun uploadImage(context: Context, uri: Uri): String {
        val bytes = context.contentResolver.openInputStream(uri)?.readBytes()
            ?: throw Exception("Cannot read image")
        val fileName = "wishlist_${UUID.randomUUID()}.jpg"
        client.storage["wishlist-images"].upload(fileName, bytes) {
            upsert = true
        }
        return client.storage["wishlist-images"].publicUrl(fileName)
    }
}
