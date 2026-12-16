package com.cekdapur.app.ui.pengingat

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cekdapur.app.R

// ---------- COLORS ----------

private val Orange = Color(0xFFE04A1F)
private val OrangeLight = Color(0xFFF47729)
private val AccentRed = Color(0xFFC23A18)
private val PageBackground = Color(0xFFFAF8F6)
private val DarkText = Color(0xFF1F1A17)
private val GreyText = Color(0xFF858585)
private val DividerColor = Color(0xFFEFEBE8)
private val SoftButtonBg = Color(0xFFFFE5DF)
private val TimeRowBg = Color(0xFFF8F4F1)
private val SwitchOffTrack = Color(0xFFD9D4D0)
private val InfoBackground = Color(0xFFFFF3E8)
private val InfoText = Color(0xFF92501D)

// ---------- CONSTANTS ----------

private const val MIN_DAYS = 1
private const val MAX_DAYS = 7

private val timeOptions = listOf(
    "06.00",
    "07.00",
    "08.00",
    "09.00",
    "12.00",
    "18.00",
    "20.00"
)

// ---------- SCREEN ----------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReminderSettingsScreen(
    previewItemCount: Int = 3,
    initialEnabled: Boolean = true,
    initialDaysBefore: Int = 3,
    initialTime: String = "08.00",
    onBackClick: () -> Unit = {},
    onSaveClick: (enabled: Boolean, daysBefore: Int, time: String) -> Unit =
        { _, _, _ -> }
) {

    var autoEnabled by rememberSaveable(initialEnabled) {
        mutableStateOf(initialEnabled)
    }

    var daysBefore by rememberSaveable(initialDaysBefore) {
        mutableStateOf(initialDaysBefore.coerceIn(MIN_DAYS, MAX_DAYS))
    }

    var time by rememberSaveable(initialTime) {
        mutableStateOf(initialTime)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PageBackground)
    ) {

        // ---------- TOP BAR ----------

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .height(42.dp)
        ) {

            Surface(
                onClick = onBackClick,
                shape = CircleShape,
                color = Color.White,
                shadowElevation = 1.dp,
                modifier = Modifier
                    .size(42.dp)
                    .align(Alignment.CenterStart)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        painter = painterResource(R.drawable.ic_arrow_back),
                        contentDescription = "Kembali",
                        tint = DarkText,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Text(
                text = "Pengaturan Pengingat",
                modifier = Modifier.align(Alignment.Center),
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = DarkText,
                textAlign = TextAlign.Center
            )
        }

        // ---------- CONTENT ----------

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // ---------- TOGGLE CARD ----------

            SettingsCard {

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.Top
                ) {

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {

                        Text(
                            text = "Notifikasi otomatis",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = DarkText
                        )

                        Text(
                            text = "Kamu akan diingatkan sebelum makanan kedaluwarsa tanpa perlu mengatur satu per satu.",
                            fontSize = 13.sp,
                            lineHeight = 19.sp,
                            color = GreyText
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Switch(
                        checked = autoEnabled,
                        onCheckedChange = {
                            autoEnabled = it
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = Orange,
                            checkedBorderColor = Color.Transparent,
                            uncheckedThumbColor = Color.White,
                            uncheckedTrackColor = SwitchOffTrack,
                            uncheckedBorderColor = Color.Transparent
                        )
                    )
                }
            }

            // ---------- WHEN TO REMIND ----------

            Column(
                modifier = Modifier.alpha(
                    if (autoEnabled) 1f else 0.5f
                ),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                SectionTitle("KAPAN DIINGATKAN")

                SettingsCard {

                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {

                                Text(
                                    text = "Mulai ingatkan",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = DarkText
                                )

                                Text(
                                    text = "$daysBefore hari sebelum kedaluwarsa",
                                    fontSize = 13.sp,
                                    color = GreyText
                                )
                            }

                            RoundIconButton(
                                iconRes = R.drawable.ic_remove,
                                contentDescription = "Kurangi hari",
                                background = SoftButtonBg,
                                tint = AccentRed,
                                enabled = autoEnabled && daysBefore > MIN_DAYS,
                                onClick = {
                                    daysBefore = (daysBefore - 1)
                                        .coerceAtLeast(MIN_DAYS)
                                }
                            )

                            Text(
                                text = "$daysBefore",
                                modifier = Modifier.width(36.dp),
                                textAlign = TextAlign.Center,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = DarkText
                            )

                            RoundIconButton(
                                iconRes = R.drawable.ic_add,
                                contentDescription = "Tambah hari",
                                background = Orange,
                                tint = Color.White,
                                enabled = autoEnabled && daysBefore < MAX_DAYS,
                                onClick = {
                                    daysBefore = (daysBefore + 1)
                                        .coerceAtMost(MAX_DAYS)
                                }
                            )
                        }

                        // ---------- INFO TANGGAL TERLEWAT ----------

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    InfoBackground,
                                    RoundedCornerShape(12.dp)
                                )
                                .padding(12.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {

                            Icon(
                                painter = painterResource(
                                    R.drawable.ic_clock
                                ),
                                contentDescription = null,
                                tint = InfoText,
                                modifier = Modifier.size(18.dp)
                            )

                            Text(
                                text = "Beberapa barang mungkin sudah melewati tanggal pengingat berdasarkan tanggal kedaluwarsanya. Barang tersebut tidak akan menerima notifikasi yang terlambat.",
                                fontSize = 12.sp,
                                lineHeight = 18.sp,
                                color = InfoText
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        HorizontalDivider(
                            thickness = 1.dp,
                            color = DividerColor
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        TimePickerRow(
                            time = time,
                            enabled = autoEnabled,
                            onTimeSelected = {
                                time = it
                            }
                        )
                    }
                }
            }

            // ---------- NOTIFICATION PREVIEW ----------

            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                SectionTitle("PRATINJAU NOTIFIKASI")

                NotificationPreviewCard(
                    count = previewItemCount,
                    time = time
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
        }

        // ---------- BOTTOM SAVE BAR ----------

        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = PageBackground,
            shadowElevation = 0.dp
        ) {

            Column {

                HorizontalDivider(
                    thickness = 1.dp,
                    color = DividerColor
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(
                            horizontal = 16.dp,
                            vertical = 14.dp
                        )
                ) {

                    Surface(
                        onClick = {
                            onSaveClick(
                                autoEnabled,
                                daysBefore,
                                time
                            )
                        },
                        shape = RoundedCornerShape(50),
                        color = Color.Transparent,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                            .background(
                                brush = Brush.horizontalGradient(
                                    listOf(Orange, OrangeLight)
                                ),
                                shape = RoundedCornerShape(50)
                            )
                    ) {

                        Box(contentAlignment = Alignment.Center) {

                            Text(
                                text = "Simpan Pengaturan",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

// ---------- COMPONENTS ----------

@Composable
private fun SectionTitle(title: String) {

    Text(
        text = title,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        color = AccentRed,
        letterSpacing = 0.8.sp
    )
}

@Composable
private fun SettingsCard(
    content: @Composable () -> Unit
) {

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 1.dp
        )
    ) {
        content()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RoundIconButton(
    iconRes: Int,
    contentDescription: String,
    background: Color,
    tint: Color,
    enabled: Boolean,
    onClick: () -> Unit
) {

    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = CircleShape,
        color = background,
        modifier = Modifier
            .size(36.dp)
            .alpha(if (enabled) 1f else 0.45f)
    ) {

        Box(contentAlignment = Alignment.Center) {

            Icon(
                painter = painterResource(iconRes),
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TimePickerRow(
    time: String,
    enabled: Boolean,
    onTimeSelected: (String) -> Unit
) {

    var expanded by rememberSaveable {
        mutableStateOf(false)
    }

    Box {

        Surface(
            onClick = {
                expanded = true
            },
            enabled = enabled,
            shape = RoundedCornerShape(12.dp),
            color = TimeRowBg,
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
        ) {

            Row(
                modifier = Modifier.padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Icon(
                    painter = painterResource(R.drawable.ic_clock),
                    contentDescription = null,
                    tint = AccentRed,
                    modifier = Modifier.size(18.dp)
                )

                Spacer(modifier = Modifier.width(10.dp))

                Text(
                    text = "Jam notifikasi: $time",
                    modifier = Modifier.weight(1f),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = DarkText
                )

                Icon(
                    painter = painterResource(R.drawable.ic_expand_more),
                    contentDescription = "Pilih jam",
                    tint = GreyText,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = {
                expanded = false
            },
            containerColor = Color.White
        ) {

            timeOptions.forEach { option ->

                DropdownMenuItem(
                    text = {

                        Text(
                            text = option,
                            fontSize = 14.sp,
                            fontWeight = if (option == time) {
                                FontWeight.SemiBold
                            } else {
                                FontWeight.Normal
                            },
                            color = if (option == time) {
                                AccentRed
                            } else {
                                DarkText
                            }
                        )
                    },
                    onClick = {
                        onTimeSelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun NotificationPreviewCard(
    count: Int,
    time: String
) {

    SettingsCard {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {

            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        brush = Brush.linearGradient(
                            listOf(Orange, OrangeLight)
                        ),
                        shape = RoundedCornerShape(10.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {

                Icon(
                    painter = painterResource(R.drawable.ic_fridge),
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(
                        width = 14.dp,
                        height = 18.dp
                    )
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Text(
                        text = "CekDapur",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = DarkText
                    )

                    Text(
                        text = time,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = GreyText
                    )
                }

                Text(
                    text = "$count barang hampir kedaluwarsa. Cek stokmu sekarang!",
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    color = GreyText
                )
            }
        }
    }
}