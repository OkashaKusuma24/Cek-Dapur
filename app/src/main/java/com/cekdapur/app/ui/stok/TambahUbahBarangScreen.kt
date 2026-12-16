package com.cekdapur.app.ui.stok

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.cekdapur.app.data.model.FoodItem
import com.cekdapur.app.ui.components.GradientPillButton
import com.cekdapur.app.ui.components.StepperCircleButton
import com.cekdapur.app.ui.components.SubScreenTopBar
import com.cekdapur.app.ui.components.storageIconFor
import com.cekdapur.app.ui.theme.CekDapurColors
import com.cekdapur.app.ui.theme.CekDapurText
import com.cekdapur.app.util.ExpiryHelper
import java.math.BigDecimal
import java.time.Instant
import java.time.ZoneOffset

private val unitOptions = listOf("pcs", "bungkus", "butir", "pack", "botol", "gram")
private val storageOptions = listOf("Kulkas", "Freezer", "Rak")

/**
 * Frames 4 & 6: Tambah Barang / Ubah Barang.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TambahUbahBarangScreen(
    viewModel: StokViewModel,
    existingItem: FoodItem? = null,
    onBackClick: () -> Unit,
    onSaved: () -> Unit
) {
    val isEditMode = existingItem != null
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var name by rememberSaveable(existingItem?.id) {
        mutableStateOf(existingItem?.name.orEmpty())
    }
    var quantityInt by rememberSaveable(existingItem?.id) {
        mutableIntStateOf(existingItem?.quantity?.toInt()?.coerceAtLeast(1) ?: 1)
    }
    var unit by rememberSaveable(existingItem?.id) {
        mutableStateOf(existingItem?.unit ?: "pcs")
    }
    var expiryDateIso by rememberSaveable(existingItem?.id) {
        mutableStateOf(existingItem?.expiryDate.orEmpty())
    }
    var storageLocation by rememberSaveable(existingItem?.id) {
        mutableStateOf(existingItem?.storageLocation ?: "Kulkas")
    }
    var notes by rememberSaveable(existingItem?.id) {
        mutableStateOf(existingItem?.notes.orEmpty())
    }
    var pickedLocalUri by rememberSaveable(existingItem?.id) {
        mutableStateOf("")
    }
    var showDatePicker by remember { mutableStateOf(false) }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            pickedLocalUri = uri.toString()
        }
    }

    val displayImageModel: String? = pickedLocalUri.takeIf { it.isNotBlank() }
        ?: existingItem?.imagePath?.let { uiState.imageUrls[it] }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessages()
        }
    }

    if (showDatePicker) {
        val initialMillis = ExpiryHelper.parseIsoDate(expiryDateIso)
            ?.atStartOfDay(ZoneOffset.UTC)
            ?.toInstant()
            ?.toEpochMilli()
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)

        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            expiryDateIso = Instant.ofEpochMilli(millis)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()
                                .toString()
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("Pilih", color = CekDapurColors.Primary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Batal", color = CekDapurColors.TextSecondary)
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    Scaffold(
        containerColor = CekDapurColors.Background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            SubScreenTopBar(
                title = if (isEditMode) "Ubah Barang" else "Tambah Barang",
                onBackClick = onBackClick
            )
        },
        bottomBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CekDapurColors.Background)
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                GradientPillButton(
                    text = if (isEditMode) "Simpan Perubahan" else "Simpan",
                    enabled = name.isNotBlank(),
                    isLoading = uiState.isSubmitting,
                    onClick = {
                        val qty = BigDecimal(quantityInt.coerceAtLeast(1))
                        val localUri = pickedLocalUri.takeIf { it.isNotBlank() }?.let(Uri::parse)
                        if (existingItem != null) {
                            viewModel.updateItem(
                                context = context,
                                existingItem = existingItem,
                                name = name,
                                quantity = qty,
                                unit = unit,
                                expiryDate = expiryDateIso.ifBlank { null },
                                storageLocation = storageLocation,
                                notes = notes,
                                newLocalImageUri = localUri,
                                onSuccess = onSaved
                            )
                        } else {
                            viewModel.createItem(
                                context = context,
                                name = name,
                                quantity = qty,
                                unit = unit,
                                expiryDate = expiryDateIso.ifBlank { null },
                                storageLocation = storageLocation,
                                notes = notes,
                                localImageUri = localUri,
                                onSuccess = onSaved
                            )
                        }
                    }
                )
            }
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
            PhotoPickerCard(
                imageUri = displayImageModel.orEmpty(),
                isEditMode = isEditMode,
                onClick = { imagePickerLauncher.launch("image/*") }
            )

            Text(
                text = "INFO BARANG",
                style = CekDapurText.LabelSm,
                color = CekDapurColors.PrimaryHover
            )

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = CekDapurColors.Surface,
                border = BorderStroke(1.dp, CekDapurColors.OutlineVariant),
                shadowElevation = 1.dp
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Nama barang",
                            style = CekDapurText.LabelMd,
                            color = CekDapurColors.TextPrimary
                        )
                        SoftInputBox(
                            value = name,
                            onValueChange = { name = it },
                            placeholder = "Contoh: Susu UHT, Roti Tawar"
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Jumlah",
                            style = CekDapurText.LabelMd,
                            color = CekDapurColors.TextPrimary
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            StepperCircleButton(
                                icon = Icons.Filled.Remove,
                                contentDescription = "Kurangi jumlah",
                                enabled = quantityInt > 1,
                                onClick = { if (quantityInt > 1) quantityInt-- }
                            )
                            Text(
                                text = quantityInt.toString(),
                                style = CekDapurText.TitleLg,
                                color = CekDapurColors.TextPrimary
                            )
                            StepperCircleButton(
                                icon = Icons.Filled.Add,
                                contentDescription = "Tambah jumlah",
                                onClick = { quantityInt++ }
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        unitOptions.forEach { option ->
                            val selected = unit.equals(option, ignoreCase = true)
                            Surface(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable { unit = option },
                                shape = CircleShape,
                                color = if (selected) CekDapurColors.PrimaryContainer else CekDapurColors.Background,
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) CekDapurColors.Primary else CekDapurColors.OutlineVariant
                                )
                            ) {
                                Text(
                                    text = option,
                                    style = CekDapurText.LabelMd,
                                    color = if (selected) CekDapurColors.Primary else CekDapurColors.TextSecondary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Tanggal kedaluwarsa",
                            style = CekDapurText.LabelMd,
                            color = CekDapurColors.TextPrimary
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(CekDapurColors.Background)
                                .clickable { showDatePicker = true }
                                .padding(horizontal = 14.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CalendarToday,
                                contentDescription = null,
                                tint = CekDapurColors.Primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = if (expiryDateIso.isNotBlank()) {
                                    ExpiryHelper.formatDisplayDate(expiryDateIso)
                                } else {
                                    "Pilih tanggal (mis. 15 Des 2026)"
                                },
                                style = CekDapurText.BodyMd,
                                color = if (expiryDateIso.isNotBlank()) {
                                    CekDapurColors.TextPrimary
                                } else {
                                    CekDapurColors.TextMuted
                                }
                            )
                        }
                    }
                }
            }

            Text(
                text = "PENYIMPANAN",
                style = CekDapurText.LabelSm,
                color = CekDapurColors.PrimaryHover
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                storageOptions.forEach { option ->
                    val isSelected = storageLocation.equals(option, ignoreCase = true)
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { storageLocation = option },
                        shape = RoundedCornerShape(16.dp),
                        color = if (isSelected) CekDapurColors.PrimaryContainer else CekDapurColors.Surface,
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) CekDapurColors.Primary else CekDapurColors.OutlineVariant
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = storageIconFor(option),
                                contentDescription = null,
                                tint = if (isSelected) CekDapurColors.Primary else CekDapurColors.TextSecondary,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = option,
                                style = CekDapurText.LabelMd,
                                color = if (isSelected) CekDapurColors.Primary else CekDapurColors.TextSecondary
                            )
                        }
                    }
                }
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
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Catatan (Opsional)",
                        style = CekDapurText.LabelMd,
                        color = CekDapurColors.TextPrimary
                    )
                    SoftInputBox(
                        value = notes,
                        onValueChange = { notes = it },
                        placeholder = "Tambahkan catatan, mis. sudah dibuka...",
                        singleLine = false,
                        minHeightDp = 76
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun PhotoPickerCard(
    imageUri: String,
    isEditMode: Boolean,
    onClick: () -> Unit
) {
    if (imageUri.isNotBlank()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(176.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(CekDapurColors.Surface)
                .clickable(onClick = onClick)
        ) {
            AsyncImage(
                model = imageUri,
                contentDescription = "Foto barang",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(12.dp),
                shape = CircleShape,
                color = CekDapurColors.Surface,
                shadowElevation = 3.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.CameraAlt,
                        contentDescription = null,
                        tint = CekDapurColors.Primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Ganti foto",
                        style = CekDapurText.LabelMd,
                        color = CekDapurColors.TextPrimary
                    )
                }
            }
        }
    } else {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(152.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(CekDapurColors.Surface)
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawRoundRect(
                    color = CekDapurColors.Border,
                    cornerRadius = CornerRadius(16.dp.toPx(), 16.dp.toPx()),
                    style = Stroke(
                        width = 1.5.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
                    )
                )
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(CekDapurColors.PrimaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.CameraAlt,
                        contentDescription = null,
                        tint = CekDapurColors.Primary,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Text(
                    text = if (isEditMode) "Ganti atau tambah foto" else "Ambil atau pilih foto",
                    style = CekDapurText.LabelLg,
                    color = CekDapurColors.TextSecondary
                )
            }
        }
    }
}

@Composable
private fun SoftInputBox(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    singleLine: Boolean = true,
    minHeightDp: Int = 48
) {
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(CekDapurColors.Background)
            .padding(horizontal = 14.dp, vertical = 13.dp)
            .let { mod ->
                if (singleLine) mod.heightIn(min = 22.dp) else mod.heightIn(min = minHeightDp.dp)
            },
        contentAlignment = if (singleLine) Alignment.CenterStart else Alignment.TopStart
    ) {
        if (value.isEmpty()) {
            Text(
                text = placeholder,
                style = CekDapurText.BodyMd,
                color = CekDapurColors.TextMuted
            )
        }
        BasicTextField(
            value = value,
            onValueChange = { newText ->
                onValueChange(if (singleLine) newText.replace("\n", "") else newText)
            },
            singleLine = singleLine,
            textStyle = CekDapurText.BodyMd.copy(color = CekDapurColors.TextPrimary),
            cursorBrush = SolidColor(CekDapurColors.Primary),
            keyboardOptions = KeyboardOptions(
                capitalization = if (singleLine) KeyboardCapitalization.Words else KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(
                onDone = {
                    focusManager.clearFocus()
                    keyboardController?.hide()
                }
            ),
            modifier = Modifier
                .fillMaxWidth()
                .onPreviewKeyEvent { event ->
                    if (singleLine && (event.key == Key.Enter || event.key == Key.NumPadEnter)) {
                        if (event.type == KeyEventType.KeyUp) {
                            focusManager.clearFocus()
                            keyboardController?.hide()
                        }
                        true
                    } else {
                        false
                    }
                }
        )
    }
}
