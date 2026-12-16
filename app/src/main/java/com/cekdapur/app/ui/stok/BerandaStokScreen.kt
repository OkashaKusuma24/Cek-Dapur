package com.cekdapur.app.ui.stok

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Kitchen
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Fastfood
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.cekdapur.app.data.model.FoodItem
import com.cekdapur.app.ui.components.CekDapurBottomBar
import com.cekdapur.app.ui.components.CekDapurGradient
import com.cekdapur.app.ui.components.StatusPill
import com.cekdapur.app.ui.components.StorageBadgePill
import com.cekdapur.app.ui.components.TabUtama
import com.cekdapur.app.ui.theme.CekDapurColors
import com.cekdapur.app.ui.theme.CekDapurText
import com.cekdapur.app.ui.theme.CekDapurTheme
import com.cekdapur.app.util.ExpiryHelper
import java.math.BigDecimal

/**
 * Frame 3: Beranda / Daftar Stok.
 */
@Composable
fun BerandaStokScreen(
    viewModel: StokViewModel,
    onAddClick: () -> Unit,
    onItemClick: (FoodItem) -> Unit,
    onTabClick: (TabUtama) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val listState = rememberLazyListState()

    LaunchedEffect(uiState.errorMessage, uiState.successMessage) {
        val message = uiState.errorMessage ?: uiState.successMessage
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            viewModel.clearMessages()
        }
    }

    Scaffold(
        containerColor = CekDapurColors.Background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            CekDapurBottomBar(
                selected = TabUtama.STOK,
                onTabClick = onTabClick
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddClick,
                shape = CircleShape,
                containerColor = Color.Transparent,
                elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(CekDapurGradient),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = "Tambah barang baru",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            BerandaTopBar()

            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 88.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item(key = "search_bar") {
                    SearchBarField(
                        query = uiState.searchQuery,
                        onQueryChange = viewModel::onSearchQueryChange
                    )
                }

                item(key = "filter_chips") {
                    StorageFilterRow(
                        selected = uiState.selectedLocation,
                        onSelect = viewModel::onLocationFilterChange
                    )
                }

                item(key = "hero_banner") {
                    HeroBannerCard(
                        expiringCount = uiState.expiringSoonCount,
                        isUrgentOnly = uiState.showUrgentOnly,
                        onLihatSekarang = {
                            viewModel.onShowUrgentOnly(!uiState.showUrgentOnly)
                        }
                    )
                }

                item(key = "section_header") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (uiState.showUrgentOnly) "HAMPIR KEDALUWARSA" else "PALING MENDESAK",
                            style = CekDapurText.LabelSm,
                            color = CekDapurColors.PrimaryHover
                        )
                        Text(
                            text = if (uiState.showUrgentOnly) "Lihat Semua" else "Segarkan",
                            style = CekDapurText.LabelMd,
                            color = CekDapurColors.PrimaryHover,
                            modifier = Modifier.clickable {
                                if (uiState.showUrgentOnly) {
                                    viewModel.onShowUrgentOnly(false)
                                } else {
                                    viewModel.loadItems()
                                }
                            }
                        )
                    }
                }

                when {
                    uiState.isLoading && uiState.items.isEmpty() -> {
                        item(key = "loading") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 48.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = CekDapurColors.Primary)
                            }
                        }
                    }

                    uiState.filteredItems.isEmpty() -> {
                        item(key = "empty") {
                            EmptyStockCard(
                                hasFilter = uiState.searchQuery.isNotBlank() ||
                                    uiState.selectedLocation != StorageFilter.SEMUA ||
                                    uiState.showUrgentOnly
                            )
                        }
                    }

                    else -> {
                        items(
                            items = uiState.filteredItems,
                            key = { it.id }
                        ) { item ->
                            FoodItemCard(
                                item = item,
                                imageUrl = item.imagePath?.let { uiState.imageUrls[it] },
                                onClick = { onItemClick(item) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BerandaTopBar() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(CekDapurColors.Background)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(CekDapurGradient),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Kitchen,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = "CekDapur",
                style = CekDapurText.TitleLg,
                color = CekDapurColors.TextPrimary
            )
        }

        Surface(
            shape = CircleShape,
            color = CekDapurColors.Surface,
            border = BorderStroke(1.dp, CekDapurColors.OutlineVariant),
            shadowElevation = 1.dp
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.LocationOn,
                    contentDescription = null,
                    tint = CekDapurColors.Primary,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = "Kamar 12 - Kos Melati",
                    style = CekDapurText.LabelMd,
                    color = CekDapurColors.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Surface(
            modifier = Modifier.size(36.dp),
            shape = CircleShape,
            color = CekDapurColors.Surface,
            border = BorderStroke(1.dp, CekDapurColors.OutlineVariant)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Filled.Person,
                    contentDescription = "Profil",
                    tint = CekDapurColors.TextSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun SearchBarField(
    query: String,
    onQueryChange: (String) -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(47.dp),
        shape = CircleShape,
        color = CekDapurColors.Surface,
        border = BorderStroke(1.dp, CekDapurColors.OutlineVariant),
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.Search,
                contentDescription = null,
                tint = CekDapurColors.TextMuted,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Box(modifier = Modifier.weight(1f)) {
                if (query.isEmpty()) {
                    Text(
                        text = "Cari bahan makanan...",
                        style = CekDapurText.BodyMd,
                        color = CekDapurColors.TextMuted
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = CekDapurText.BodyMd.copy(color = CekDapurColors.TextPrimary),
                    cursorBrush = SolidColor(CekDapurColors.Primary),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun StorageFilterRow(
    selected: StorageFilter,
    onSelect: (StorageFilter) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        StorageFilter.entries.forEach { filter ->
            val isSelected = filter == selected
            Surface(
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable { onSelect(filter) },
                shape = CircleShape,
                color = if (isSelected) CekDapurColors.Primary else CekDapurColors.Surface,
                border = if (isSelected) null else BorderStroke(1.dp, CekDapurColors.OutlineVariant),
                shadowElevation = if (isSelected) 1.dp else 0.dp
            ) {
                Text(
                    text = filter.label,
                    style = CekDapurText.LabelMd,
                    color = if (isSelected) Color.White else CekDapurColors.TextSecondary,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun HeroBannerCard(
    expiringCount: Int,
    isUrgentOnly: Boolean,
    onLihatSekarang: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(CekDapurColors.Primary, CekDapurColors.Secondary)
                )
            )
            .padding(20.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "PERINGATAN HARI INI",
                    style = CekDapurText.LabelSm,
                    color = Color.White.copy(alpha = 0.9f)
                )
                Text(
                    text = if (expiringCount > 0) {
                        "$expiringCount barang hampir kedaluwarsa"
                    } else {
                        "Semua stok masih aman"
                    },
                    style = CekDapurText.HeadlineMd,
                    color = Color.White
                )
                Text(
                    text = if (expiringCount > 0) {
                        "Habiskan sebelum terbuang"
                    } else {
                        "Pantau terus tanggal kedaluwarsa stokmu"
                    },
                    style = CekDapurText.BodySm,
                    color = Color.White.copy(alpha = 0.9f)
                )
            }

            Surface(
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(onClick = onLihatSekarang),
                shape = CircleShape,
                color = Color.White,
                shadowElevation = 1.dp
            ) {
                Text(
                    text = if (isUrgentOnly) "Tampilkan Semua" else "Lihat Sekarang",
                    style = CekDapurText.LabelMd,
                    color = CekDapurColors.PrimaryHover,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
fun FoodItemCard(
    item: FoodItem,
    imageUrl: String? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val badge = ExpiryHelper.getBadgeInfo(item.expiryDate)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = CekDapurColors.Surface,
        border = BorderStroke(1.dp, CekDapurColors.OutlineVariant),
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier.padding(13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(CekDapurColors.Background),
                contentAlignment = Alignment.Center
            ) {
                if (!imageUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = imageUrl,
                        contentDescription = item.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        imageVector = Icons.Outlined.Fastfood,
                        contentDescription = null,
                        tint = CekDapurColors.TextMuted,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = item.name,
                        style = CekDapurText.TitleMd,
                        color = CekDapurColors.TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp)
                    )
                    StatusPill(
                        text = badge.label,
                        containerColor = badge.containerColor,
                        contentColor = badge.contentColor
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = ExpiryHelper.formatQuantity(item.quantity, item.unit),
                        style = CekDapurText.BodySm,
                        color = CekDapurColors.TextSecondary
                    )
                    StorageBadgePill(location = item.storageLocation)
                }

                Text(
                    text = "Kedaluwarsa: ${ExpiryHelper.formatDisplayDate(item.expiryDate)}",
                    style = CekDapurText.BodySm,
                    color = CekDapurColors.TextSecondary
                )
            }
        }
    }
}

@Composable
private fun EmptyStockCard(hasFilter: Boolean) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = CekDapurColors.Surface,
        border = BorderStroke(1.dp, CekDapurColors.OutlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Fastfood,
                contentDescription = null,
                tint = CekDapurColors.TextMuted,
                modifier = Modifier.size(36.dp)
            )
            Text(
                text = if (hasFilter) "Tidak ada barang yang cocok" else "Stok masih kosong",
                style = CekDapurText.TitleMd,
                color = CekDapurColors.TextPrimary
            )
            Text(
                text = if (hasFilter) {
                    "Coba ubah kata kunci pencarian atau filter lokasi"
                } else {
                    "Tekan tombol + di kanan bawah untuk mencatat bahan makanan"
                },
                style = CekDapurText.BodySm,
                color = CekDapurColors.TextSecondary
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun FoodItemCardPreview() {
    CekDapurTheme {
        Box(
            modifier = Modifier
                .background(CekDapurColors.Background)
                .padding(16.dp)
        ) {
            FoodItemCard(
                item = FoodItem(
                    id = "1",
                    userId = "u1",
                    name = "Susu UHT",
                    quantity = BigDecimal("2"),
                    unit = "pcs",
                    expiryDate = java.time.LocalDate.now().plusDays(2).toString(),
                    storageLocation = "Kulkas",
                    createdAt = "",
                    updatedAt = ""
                ),
                onClick = {}
            )
        }
    }
}
