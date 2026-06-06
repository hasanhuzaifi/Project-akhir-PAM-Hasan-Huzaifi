package com.example.projectakhirpam.ui.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Store
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.projectakhirpam.data.WishlistRepository
import com.example.projectakhirpam.ui.home.PriorityBadge
import com.example.projectakhirpam.ui.theme.Background
import com.example.projectakhirpam.ui.theme.PriorityHigh
import com.example.projectakhirpam.ui.theme.PrimaryContainer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    wishlistId: String,
    repository: WishlistRepository,
    onBack: () -> Unit,
    onEdit: (String) -> Unit,
    onDeleted: () -> Unit
) {
    val viewModel = remember { DetailViewModel(repository) }
    val uiState by viewModel.uiState.collectAsState()
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(wishlistId) { viewModel.loadWishlist(wishlistId) }
    LaunchedEffect(uiState.isDeleted) { if (uiState.isDeleted) onDeleted() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detail", color = Color.White, fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PrimaryContainer)
            )
        },
        containerColor = Background
    ) { paddingValues ->
        when {
            uiState.isLoading -> Box(
                Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center
            ) { CircularProgressIndicator(color = PrimaryContainer) }

            uiState.wishlist == null -> Box(
                Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center
            ) { Text("Item not found") }

            else -> {
                val item = uiState.wishlist!!
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .verticalScroll(rememberScrollState())
                ) {
                    Box(
                        modifier = Modifier.fillMaxWidth().height(220.dp).background(Color(0xFFEEEEEE)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (!item.imageUrl.isNullOrEmpty()) {
                            AsyncImage(
                                model = item.imageUrl,
                                contentDescription = item.itemName,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Text("🛍️", fontSize = 72.sp)
                        }
                    }

                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(item.itemName, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)

                        item.price?.let {
                            Text(
                                text = "Rp ${String.format("%,.0f", it)}",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryContainer,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        item.storeName?.let { store ->
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 8.dp)) {
                                Icon(Icons.Default.Store, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(store, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }

                        item.targetDate?.let { date ->
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 8.dp)) {
                                Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Target: $date", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }

                        PriorityBadge(priority = item.priority ?: "Medium")

                        item.description?.let { desc ->
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("Description", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(desc, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }

                        Spacer(modifier = Modifier.height(32.dp))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            OutlinedButton(
                                onClick = { onEdit(item.id) },
                                modifier = Modifier.weight(1f).height(48.dp),
                                shape = RoundedCornerShape(24.dp),
                                border = ButtonDefaults.outlinedButtonBorder.copy(brush = SolidColor(PrimaryContainer))
                            ) {
                                Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp), tint = PrimaryContainer)
                                Spacer(Modifier.width(6.dp))
                                Text("Edit", color = PrimaryContainer, fontWeight = FontWeight.SemiBold)
                            }

                            Button(
                                onClick = { showDeleteDialog = true },
                                modifier = Modifier.weight(1f).height(48.dp),
                                shape = RoundedCornerShape(24.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = PriorityHigh)
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Delete", fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }

                if (showDeleteDialog) {
                    AlertDialog(
                        onDismissRequest = { showDeleteDialog = false },
                        title = { Text("Delete Item", fontWeight = FontWeight.Bold) },
                        text = { Text("Are you sure you want to delete \"${uiState.wishlist?.itemName}\"?") },
                        confirmButton = {
                            Button(onClick = { showDeleteDialog = false; viewModel.deleteWishlist(wishlistId) },
                                colors = ButtonDefaults.buttonColors(containerColor = PriorityHigh)
                            ) { Text("Delete") }
                        },
                        dismissButton = {
                            OutlinedButton(onClick = { showDeleteDialog = false }) { Text("Cancel") }
                        }
                    )
                }
            }
        }
    }
}