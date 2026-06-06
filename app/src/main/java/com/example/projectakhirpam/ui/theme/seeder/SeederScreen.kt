package com.example.projectakhirpam.ui.theme.seeder

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.projectakhirpam.data.DatabaseSeeder
import com.example.projectakhirpam.data.WishlistRepository
import com.example.projectakhirpam.ui.theme.PrimaryContainer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

// ── ViewModel ─────────────────────────────────────────────────────────────────

data class SeederUiState(
    val isLoading: Boolean = false,
    val message: String? = null,
    val isError: Boolean = false
)

class SeederViewModel(repository: WishlistRepository) : ViewModel() {
    private val seeder = DatabaseSeeder(repository)

    private val _uiState = MutableStateFlow(SeederUiState())
    val uiState: StateFlow<SeederUiState> = _uiState

    fun runSeeder() {
        viewModelScope.launch {
            _uiState.value = SeederUiState(isLoading = true)
            val result = seeder.seedAll()
            result.fold(
                onSuccess = { msg ->
                    _uiState.value = SeederUiState(message = msg, isError = false)
                },
                onFailure = { err ->
                    _uiState.value = SeederUiState(message = "Error: ${err.message}", isError = true)
                }
            )
        }
    }

    fun clearData() {
        viewModelScope.launch {
            _uiState.value = SeederUiState(isLoading = true)
            val result = seeder.clearWishlists()
            result.fold(
                onSuccess = { msg ->
                    _uiState.value = SeederUiState(message = msg, isError = false)
                },
                onFailure = { err ->
                    _uiState.value = SeederUiState(message = "Error: ${err.message}", isError = true)
                }
            )
        }
    }

    fun clearMessage() {
        _uiState.value = SeederUiState()
    }
}

// ── Screen ────────────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SeederScreen(
    repository: WishlistRepository,
    onBack: () -> Unit
) {
    val viewModel = remember { SeederViewModel(repository) }
    val uiState by viewModel.uiState.collectAsState()
    var showClearDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Dev Tools - Seeder", color = Color.White, fontWeight = FontWeight.SemiBold)
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PrimaryContainer)
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Info card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE8EAF6))
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        "📦 Data Seeder",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Akan menambahkan data fiktif berikut ke Supabase:",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("• 5 Kategori (Electronics, Fashion, Food, Books, Sports)")
                    Text("• 10 Item Wishlist dengan gambar & detail lengkap")
                    Text("• Semua data dimiliki oleh akun yang sedang login")
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "⚠️ Jalankan hanya sekali. Jika sudah ada kategori, kategori tidak akan digandakan.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Result message
            uiState.message?.let { msg ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (uiState.isError) Color(0xFFFFEBEE) else Color(0xFFE8F5E9)
                    )
                ) {
                    Text(
                        text = msg,
                        modifier = Modifier.padding(16.dp),
                        color = if (uiState.isError) Color(0xFFC62828) else Color(0xFF2E7D32),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Tombol Run Seeder
            Button(
                onClick = { viewModel.runSeeder() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(26.dp),
                enabled = !uiState.isLoading,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryContainer)
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Jalankan Seeder", fontWeight = FontWeight.SemiBold)
                }
            }

            // Tombol Clear Data
            OutlinedButton(
                onClick = { showClearDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(26.dp),
                enabled = !uiState.isLoading,
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                ),
                border = ButtonDefaults.outlinedButtonBorder.copy(
                    brush = androidx.compose.ui.graphics.SolidColor(
                        MaterialTheme.colorScheme.error
                    )
                )
            ) {
                Icon(Icons.Default.Delete, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Hapus Semua Wishlist Saya", fontWeight = FontWeight.SemiBold)
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    // Dialog konfirmasi clear
    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text("Konfirmasi Hapus", fontWeight = FontWeight.Bold) },
            text = { Text("Semua wishlist milik akun ini akan dihapus permanen. Lanjutkan?") },
            confirmButton = {
                Button(
                    onClick = { showClearDialog = false; viewModel.clearData() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) { Text("Hapus") }
            },
            dismissButton = {
                OutlinedButton(onClick = { showClearDialog = false }) { Text("Batal") }
            }
        )
    }
}