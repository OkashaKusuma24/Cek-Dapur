package com.cekdapur.app.ui.stok

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Fastfood
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.cekdapur.app.data.model.FoodItem
import com.cekdapur.app.ui.components.CircularHeaderButton
import com.cekdapur.app.ui.components.GradientPillButton
import com.cekdapur.app.ui.components.StatusPill
import com.cekdapur.app.ui.components.StepperCircleButton
import com.cekdapur.app.ui.components.SubScreenTopBar
import com.cekdapur.app.ui.components.storageIconFor
import com.cekdapur.app.ui.theme.CekDapurColors
import com.cekdapur.app.ui.theme.CekDapurText
import com.cekdapur.app.util.ExpiryHelper
import java.math.BigDecimal

/**
 * Frames 5 (Revisi), 5a (Revisi), & 6a: Detail Barang, Catat Pemakaian sheet, & Hapus Barang sheet.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailBarangScreen(
    itemId: String,
    viewModel: StokViewModel,
    onBackClick: () -> Unit,
    onEditClick: (FoodItem) -> Unit,
    onOpenReminderClick: (FoodItem) -> Unit,
    onOpenHistoryClick: () -> Unit,
    onDeleted: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val item = uiState.items.firstOrNull { it.id == itemId }
    val snackbarHostState = remember { SnackbarHostState() }

    var showUsageSheet by remember { mutableStateOf(false) }
    var showDeleteSheet by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.errorMessage, uiState.successMessage) {
        val msg = uiState.errorMessage ?: uiState.successMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessages()
        }
    }

    if (item == null) {
        Scaffold(
            containerColor = CekDapurColors.Background,
            topBar = {
                SubScreenTopBar(title = "Detail Barang", onBackClick = onBackClick)
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Barang tidak ditemukan",
                    style = CekDapurText.BodyMd,
                    color = CekDapurColors.TextSecondary
                )
            }
        }
        return
    }

    val badge = ExpiryHelper.getBadgeInfo(item.expiryDate)

    if (showUsageSheet) {
        CatatPemakaianSheet(
            item = item,
            isSubmitting = uiState.isSubmitting,
            onDismiss = { showUsageSheet = false },
            onSave = { usedQty, isWasted, note ->
                viewModel.recordUsage(
                    item = item,
                    usedQuantity = usedQty,
                    isWasted = isWasted,
                    notes = note
                ) { deleted ->
                    showUsageSheet = false
                    if (deleted) onDeleted()
                }
            }
        )
    }

    if (showDeleteSheet) {
        HapusBarangSheet(
            isSubmitting = uiState.isSubmitting,
            onDismiss = { showDeleteSheet = false },
            onConfirmDelete = {
                viewModel.deleteItem(item.id) {
                    showDeleteSheet = false
                    onDeleted()
                }
            }
        )
    }

    Scaffold(
        containerColor = CekDapurColors.Background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            SubScreenTopBar(
                title = "Detail Barang",
                onBackClick = onBackClick,
                trailingAction = {
                    CircularHeaderButton(
                        icon = Icons.Filled.MoreVert,
                        contentDescription = "Opsi lainnya",
                        onClick = { onEditClick(item) }
                    )
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(208.dp),
                shape = RoundedCornerShape(16.dp),
                color = CekDapurColors.Surface,
                border = BorderStroke(1.dp, CekDapurColors.OutlineVariant),
                shadowElevation = 1.dp
            ) {
                val imageUrl = item.imagePath?.let { uiState.imageUrls[it] }
                if (!imageUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = imageUrl,
                        contentDescription = item.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Fastfood,
                            contentDescription = null,
                            tint = CekDapurColors.TextMuted,
                            modifier = Modifier.size(48.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.name,
                    style = CekDapurText.HeadlineLg,
                    color = CekDapurColors.TextPrimary,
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

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = CekDapurColors.Surface,
                border = BorderStroke(1.dp, CekDapurColors.OutlineVariant),
                shadowElevation = 1.dp
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    InfoRow(
                        label = "Jumlah",
                        value = ExpiryHelper.formatQuantity(item.quantity, item.unit)
                    )
                    HorizontalDivider(color = CekDapurColors.OutlineVariant)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Lokasi",
                            style = CekDapurText.BodyMd,
                            color = CekDapurColors.TextSecondary
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = storageIconFor(item.storageLocation),
                                contentDescription = null,
                                tint = CekDapurColors.Primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = item.storageLocation ?: "Kulkas",
                                style = CekDapurText.LabelLg,
                                color = CekDapurColors.TextPrimary
                            )
                        }
                    }
                    HorizontalDivider(color = CekDapurColors.OutlineVariant)
                    InfoRow(
                        label = "Kedaluwarsa",
                        value = ExpiryHelper.formatDisplayDate(item.expiryDate)
                    )
                    if (!item.notes.isNullOrBlank()) {
                        HorizontalDivider(color = CekDapurColors.OutlineVariant)
                        InfoRow(
                            label = "Catatan",
                            value = item.notes
                        )
                    }
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = CekDapurColors.SecondaryContainer
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Lightbulb,
                            contentDescription = null,
                            tint = CekDapurColors.OnSecondaryContainer,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "TAHUKAH KAMU?",
                            style = CekDapurText.LabelSm,
                            color = CekDapurColors.OnSecondaryContainer
                        )
                    }
                    Text(
                        text = ExpiryHelper.getFunFact(item.name, item.storageLocation),
                        style = CekDapurText.BodySm,
                        color = CekDapurColors.OnSecondaryContainer
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "RIWAYAT BARANG INI",
                        style = CekDapurText.LabelSm,
                        color = CekDapurColors.PrimaryHover
                    )
                    Text(
                        text = "Lihat semua",
                        style = CekDapurText.LabelMd,
                        color = CekDapurColors.PrimaryHover,
                        modifier = Modifier.clickable(onClick = onOpenHistoryClick)
                    )
                }

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = CekDapurColors.Surface,
                    border = BorderStroke(1.dp, CekDapurColors.OutlineVariant),
                    shadowElevation = 1.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(15.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(CekDapurColors.InfoContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Add,
                                    contentDescription = null,
                                    tint = CekDapurColors.OnInfoContainer,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Text(
                                text = "Tercatat di stok (${ExpiryHelper.formatQuantity(item.quantity, item.unit)})",
                                style = CekDapurText.LabelMd,
                                color = CekDapurColors.TextPrimary
                            )
                        }
                        Text(
                            text = ExpiryHelper.formatDisplayDate(item.createdAt),
                            style = CekDapurText.BodySm,
                            color = CekDapurColors.TextSecondary
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.padding(top = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GradientPillButton(
                        text = "Catat Pemakaian",
                        onClick = { showUsageSheet = true },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedButton(
                        onClick = { onOpenReminderClick(item) },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        shape = CircleShape,
                        border = BorderStroke(1.dp, CekDapurColors.Border),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = CekDapurColors.Surface,
                            contentColor = CekDapurColors.TextPrimary
                        ),
                        contentPadding = PaddingValues(horizontal = 10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Notifications,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(
                            text = "Atur Pengingat",
                            style = CekDapurText.LabelMd,
                            maxLines = 1
                        )
                    }
                }

                OutlinedButton(
                    onClick = { onEditClick(item) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = CircleShape,
                    border = BorderStroke(1.dp, CekDapurColors.Border),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = CekDapurColors.Surface,
                        contentColor = CekDapurColors.TextPrimary
                    )
                ) {
                    Text(
                        text = "Ubah",
                        style = CekDapurText.LabelLg
                    )
                }

                TextButton(
                    onClick = { showDeleteSheet = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Hapus",
                        style = CekDapurText.LabelLg,
                        color = CekDapurColors.Error
                    )
                }
            }
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = CekDapurText.BodyMd,
            color = CekDapurColors.TextSecondary
        )
        Text(
            text = value,
            style = CekDapurText.LabelLg,
            color = CekDapurColors.TextPrimary
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CatatPemakaianSheet(
    item: FoodItem,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSave: (usedQty: BigDecimal, isWasted: Boolean, notes: String?) -> Unit
) {
    val maxQty = item.quantity.toInt().coerceAtLeast(1)
    var isWasted by remember { mutableStateOf(false) }
    var usedQtyInt by remember { mutableIntStateOf(1) }
    var note by remember { mutableStateOf("") }
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = CekDapurColors.Surface,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Catat pemakaian",
                    style = CekDapurText.HeadlineMd,
                    color = CekDapurColors.TextPrimary
                )
                Text(
                    text = "${item.name} • Stok saat ini: ${ExpiryHelper.formatQuantity(item.quantity, item.unit)}",
                    style = CekDapurText.BodySm,
                    color = CekDapurColors.TextSecondary
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                UsageTypeCard(
                    title = "Dipakai",
                    icon = Icons.Filled.Check,
                    selected = !isWasted,
                    activeColor = CekDapurColors.Success,
                    activeContainer = CekDapurColors.SuccessContainer,
                    onClick = { isWasted = false },
                    modifier = Modifier.weight(1f)
                )
                UsageTypeCard(
                    title = "Dibuang",
                    icon = Icons.Outlined.DeleteOutline,
                    selected = isWasted,
                    activeColor = CekDapurColors.Error,
                    activeContainer = CekDapurColors.ErrorContainer,
                    onClick = { isWasted = true },
                    modifier = Modifier.weight(1f)
                )
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = CekDapurColors.Background
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Jumlah",
                            style = CekDapurText.LabelLg,
                            color = CekDapurColors.TextPrimary
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            StepperCircleButton(
                                icon = Icons.Filled.Remove,
                                contentDescription = "Kurangi",
                                enabled = usedQtyInt > 1,
                                onClick = { if (usedQtyInt > 1) usedQtyInt-- }
                            )
                            Text(
                                text = "$usedQtyInt ${item.unit}",
                                style = CekDapurText.LabelLg,
                                color = CekDapurColors.TextPrimary
                            )
                            StepperCircleButton(
                                icon = Icons.Filled.Add,
                                contentDescription = "Tambah",
                                enabled = usedQtyInt < maxQty,
                                onClick = { if (usedQtyInt < maxQty) usedQtyInt++ }
                            )
                        }
                    }
                    val remaining = item.quantity.subtract(BigDecimal(usedQtyInt)).max(BigDecimal.ZERO)
                    Text(
                        text = "Sisa stok: ${ExpiryHelper.formatQuantity(remaining, item.unit)}",
                        style = CekDapurText.BodySm,
                        color = CekDapurColors.TextSecondary
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Catatan (opsional)",
                    style = CekDapurText.LabelMd,
                    color = CekDapurColors.TextPrimary
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(CekDapurColors.Background)
                        .padding(horizontal = 14.dp, vertical = 14.dp)
                ) {
                    if (note.isEmpty()) {
                        Text(
                            text = "Contoh: Dipakai untuk sarapan",
                            style = CekDapurText.BodyMd,
                            color = CekDapurColors.TextMuted
                        )
                    }
                    BasicTextField(
                        value = note,
                        onValueChange = { note = it.replace("\n", "") },
                        singleLine = true,
                        textStyle = CekDapurText.BodyMd.copy(color = CekDapurColors.TextPrimary),
                        cursorBrush = SolidColor(CekDapurColors.Primary),
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Sentences,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                focusManager.clearFocus()
                                keyboardController?.hide()
                            }
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            GradientPillButton(
                text = "Simpan ke Riwayat",
                isLoading = isSubmitting,
                onClick = { onSave(BigDecimal(usedQtyInt), isWasted, note) }
            )
        }
    }
}

@Composable
private fun UsageTypeCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    activeColor: Color,
    activeContainer: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = CekDapurColors.Surface,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) activeColor else CekDapurColors.OutlineVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(if (selected) activeColor else activeContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) Color.White else activeColor,
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = title,
                style = CekDapurText.LabelLg,
                color = CekDapurColors.TextPrimary
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HapusBarangSheet(
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onConfirmDelete: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = CekDapurColors.Surface,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(CekDapurColors.ErrorContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Warning,
                    contentDescription = null,
                    tint = CekDapurColors.Error,
                    modifier = Modifier.size(28.dp)
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Hapus barang ini?",
                    style = CekDapurText.HeadlineMd,
                    color = CekDapurColors.TextPrimary,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Barang akan dihapus dari daftar stok",
                    style = CekDapurText.BodyMd,
                    color = CekDapurColors.TextSecondary,
                    textAlign = TextAlign.Center
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    enabled = !isSubmitting,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = CircleShape,
                    border = BorderStroke(1.dp, CekDapurColors.Border),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = CekDapurColors.Surface,
                        contentColor = CekDapurColors.TextPrimary
                    )
                ) {
                    Text(text = "Batal", style = CekDapurText.LabelLg)
                }

                Button(
                    onClick = onConfirmDelete,
                    enabled = !isSubmitting,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CekDapurColors.Error,
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = "Hapus",
                        style = CekDapurText.LabelLg.copy(fontWeight = FontWeight.SemiBold)
                    )
                }
            }
        }
    }
}
