package com.cekdapur.app.ui.pengingat

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import com.cekdapur.app.R
import com.cekdapur.app.data.model.FoodItem
import com.cekdapur.app.data.remote.AnonymousAuth
import com.cekdapur.app.data.repository.FoodRepository

import kotlinx.coroutines.launch

// COLORS
private val Orange = Color(0xFFE04A1F)
private val OrangeLight = Color(0xFFF47729)
private val PageBackground = Color(0xFFFAF8F6)
private val DarkText = Color(0xFF1F1A17)
private val GreyText = Color(0xFF858585)
private val BorderGrey = Color(0xFFE5E2DF)
private val DividerColor = Color(0xFFF1EFED)
private val UrgentTitle = Color(0xFFDC2626)
private val SoftTitle = Color(0xFFB23A12)
private val UrgentBadgeBg = Color(0xFFFFE1E1)
private val UrgentBadgeText = Color(0xFFD32F2F)
private val SoftBadgeBg = Color(0xFFFFF1C2)
private val SoftBadgeText = Color(0xFFA16207)
private val NavActive = Color(0xFFC23A18)
private val ActionRed = Color(0xFFC23A18)

// MODEL
data class ReminderItem(
    val id: String,
    val userId: String,
    val name: String,
    val quantity: String,
    val expiryDate: String,
    val remainingDays: Int,
    val emoji: String
)

private data class ReminderGroup(
    val title: String,
    val isUrgent: Boolean,
    val items: List<ReminderItem>
)

// SUPABASE DATA CONVERTER
private fun FoodItem.toReminderItem(): ReminderItem? {

    val today = LocalDate.now()

    val snoozeDate = snoozedUntil?.let { value ->
        runCatching {
            java.time.OffsetDateTime.parse(value)
                .toLocalDate()
        }.getOrElse {
            runCatching {
                LocalDate.parse(value.take(10))
            }.getOrNull()
        }
    }

    if (snoozeDate != null && LocalDate.now().isBefore(snoozeDate)) {
        return null
    }

    val expiry = try {
        LocalDate.parse(expiryDate)
    } catch (e: Exception) {
        return null
    }

    val remainingDays = ChronoUnit.DAYS
        .between(today, expiry)
        .toInt()

    val formattedDate = expiry.format(
        DateTimeFormatter.ofPattern(
            "dd MMM yyyy",
            Locale("id", "ID")
        )
    )

    val formattedQuantity = if (quantity % 1.0 == 0.0) {
        quantity.toInt().toString()
    } else {
        quantity.toString()
    }

    val emoji = when (category?.lowercase()) {
        "minuman" -> "🥛"
        "buah" -> "🍎"
        "sayur" -> "🥬"
        "daging" -> "🥩"
        "makanan" -> "🍱"
        "roti" -> "🍞"
        "telur" -> "🥚"
        else -> "🍽️"
    }

    return ReminderItem(
        id = id,
        userId = userId,
        name = name,
        quantity = "$formattedQuantity $unit",
        expiryDate = formattedDate,
        remainingDays = remainingDays,
        emoji = emoji
    )
}

// GROUPING
private fun List<ReminderItem>.toGroups(): List<ReminderGroup> {

    return listOf(
        ReminderGroup(
            "SUDAH KEDALUWARSA",
            true,
            filter { it.remainingDays < 0 }
        ),
        ReminderGroup(
            "HARI INI",
            true,
            filter { it.remainingDays == 0 }
        ),
        ReminderGroup(
            "BESOK",
            true,
            filter { it.remainingDays == 1 }
        ),
        ReminderGroup(
            "3 HARI LAGI",
            false,
            filter { it.remainingDays in 2..3 }
        ),
        ReminderGroup(
            "MINGGU INI",
            false,
            filter { it.remainingDays > 3 }
        )
    ).filter { it.items.isNotEmpty() }
}

// SCREEN
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReminderScreen(
    onSettingsClick: () -> Unit = {},
    onSnoozeConfirm: (ReminderItem, Int) -> Unit = { _, _ -> },
    onMarkFinishedClick: (ReminderItem) -> Unit = {}
) {

    var foodItems by remember {
        mutableStateOf<List<FoodItem>>(emptyList())
    }

    var isLoading by remember {
        mutableStateOf(true)
    }

    var isUpdating by remember {
        mutableStateOf(false)
    }

    var loadError by remember {
        mutableStateOf<String?>(null)
    }

    var snoozeTarget by remember {
        mutableStateOf<ReminderItem?>(null)
    }

    val scope = rememberCoroutineScope()

    // LOAD DATA FROM SUPABASE
    LaunchedEffect(Unit) {
        try {
            isLoading = true
            loadError = null

            val userId = AnonymousAuth.ensureAnonymousUser()
            foodItems = FoodRepository.getFoodItems(userId)

        } catch (e: Exception) {
            loadError = e.message ?: "Gagal mengambil data makanan"
        } finally {
            isLoading = false
        }
    }

    // CONVERT DATA
    val reminderItems = foodItems.mapNotNull {
        it.toReminderItem()
    }

    val groups = reminderItems.toGroups()

    val urgentCount = reminderItems.count {
        it.remainingDays in 0..3
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PageBackground)
    ) {

        // HEADER
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(
                    start = 16.dp,
                    end = 16.dp,
                    top = 18.dp,
                    bottom = 12.dp
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {

            Text(
                text = "Pengingat",
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold,
                color = DarkText
            )

            Surface(
                onClick = onSettingsClick,
                shape = CircleShape,
                color = Color.White,
                shadowElevation = 1.dp,
                modifier = Modifier.size(42.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_settings),
                        contentDescription = "Pengaturan",
                        tint = DarkText
                    )
                }
            }
        }

        // CONTENT
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 8.dp,
                bottom = 20.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            item {
                ReminderSummaryCard(count = urgentCount)
            }

            if (isLoading) {

                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = Orange)
                    }
                }

            } else if (loadError != null) {

                item {
                    Text(
                        text = "Gagal memuat data: $loadError",
                        color = Color.Red,
                        modifier = Modifier.padding(16.dp)
                    )
                }

            } else if (groups.isEmpty()) {

                item {
                    Text(
                        text = "Belum ada makanan yang perlu diingatkan.",
                        color = GreyText,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp)
                    )
                }

            } else {

                groups.forEach { group ->

                    item {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {

                            ReminderSectionTitle(
                                title = group.title,
                                color = if (group.isUrgent) {
                                    UrgentTitle
                                } else {
                                    SoftTitle
                                }
                            )

                            Column(
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {

                                group.items.forEach { reminder ->

                                    ReminderCard(
                                        item = reminder,
                                        isUpdating = isUpdating,

                                        onSnoozeClick = {
                                            snoozeTarget = reminder
                                        },

                                        onMarkFinishedClick = {

                                            if (!isUpdating) {
                                                scope.launch {
                                                    try {
                                                        isUpdating = true
                                                        loadError = null

                                                        FoodRepository.updateFoodStatus(
                                                            foodId = reminder.id,
                                                            userId = reminder.userId,
                                                            newStatus = "consumed"
                                                        )

                                                        foodItems =
                                                            FoodRepository.getFoodItems(
                                                                reminder.userId
                                                            )

                                                        onMarkFinishedClick(reminder)

                                                    } catch (e: Exception) {
                                                        loadError =
                                                            e.message
                                                                ?: "Gagal memperbarui status makanan"
                                                    } finally {
                                                        isUpdating = false
                                                    }
                                                }
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // BOTTOM NAVIGATION
        ReminderBottomNavigation()

        // SNOOZE BOTTOM SHEET
        snoozeTarget?.let { target ->

            SnoozeBottomSheet(
                itemName = target.name,

                onDismiss = {
                    snoozeTarget = null
                },

                onConfirm = { days ->

                    if (!isUpdating) {
                        scope.launch {
                            try {
                                isUpdating = true
                                loadError = null

                                val snoozedUntil = LocalDate.now()
                                    .plusDays(days.toLong())
                                    .atStartOfDay(java.time.ZoneId.systemDefault())
                                    .toInstant()
                                    .toString()

                                FoodRepository.snoozeFoodItem(
                                    foodId = target.id,
                                    userId = target.userId,
                                    snoozedUntil = snoozedUntil
                                )

                                foodItems = FoodRepository.getFoodItems(
                                    target.userId
                                )

                                onSnoozeConfirm(target, days)
                                snoozeTarget = null

                            } catch (e: Exception) {
                                loadError = e.message
                                    ?: "Gagal menunda pengingat"
                            } finally {
                                isUpdating = false
                            }
                        }
                    }
                }
            )
        }
    }
}

// SUMMARY CARD
@Composable
private fun ReminderSummaryCard(count: Int) {

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(Orange, OrangeLight),
                    start = Offset(0f, 0f),
                    end = Offset(
                        Float.POSITIVE_INFINITY,
                        Float.POSITIVE_INFINITY
                    )
                ),
                shape = RoundedCornerShape(18.dp)
            )
            .padding(
                horizontal = 16.dp,
                vertical = 16.dp
            )
    ) {

        Column(
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {

            Text(
                text = "OTOMATIS",
                color = Color.White.copy(alpha = 0.9f),
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.8.sp
            )

            Text(
                text = "$count barang perlu segera dihabiskan",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Text(
                text = "Pengingat dibuat otomatis dari tanggal kedaluwarsa",
                fontSize = 12.sp,
                color = Color.White.copy(alpha = 0.9f)
            )
        }
    }
}

// SECTION TITLE
@Composable
private fun ReminderSectionTitle(
    title: String,
    color: Color
) {

    Text(
        text = title,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        color = color,
        letterSpacing = 0.8.sp
    )
}

// REMINDER CARD
@Composable
private fun ReminderCard(
    item: ReminderItem,
    isUpdating: Boolean,
    onSnoozeClick: () -> Unit,
    onMarkFinishedClick: () -> Unit
) {

    val isUrgent = item.remainingDays <= 1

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

        Column(
            modifier = Modifier.padding(14.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {

                Surface(
                    modifier = Modifier.size(64.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFFFF3EC)
                ) {
                    Box(
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = item.emoji,
                            fontSize = 30.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {

                    Text(
                        text = item.name,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = DarkText
                    )

                    Text(
                        text = item.quantity,
                        fontSize = 12.sp,
                        color = GreyText
                    )

                    Text(
                        text = "Kedaluwarsa: ${item.expiryDate}",
                        fontSize = 12.sp,
                        color = GreyText
                    )
                }

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (isUrgent) {
                        UrgentBadgeBg
                    } else {
                        SoftBadgeBg
                    }
                ) {

                    Text(
                        text = when {
                            item.remainingDays < 0 ->
                                "Terlambat ${-item.remainingDays} hari"

                            item.remainingDays == 0 ->
                                "Hari ini"

                            else ->
                                "${item.remainingDays} hari lagi"
                        },
                        modifier = Modifier.padding(
                            horizontal = 10.dp,
                            vertical = 4.dp
                        ),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (isUrgent) {
                            UrgentBadgeText
                        } else {
                            SoftBadgeText
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 4.dp),
                thickness = 1.dp,
                color = DividerColor
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {

                OutlinedButton(
                    onClick = onSnoozeClick,
                    enabled = !isUpdating,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, BorderGrey),
                    contentPadding = PaddingValues(
                        horizontal = 18.dp,
                        vertical = 0.dp
                    ),
                    modifier = Modifier.height(34.dp)
                ) {
                    Text(
                        text = "Tunda",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = DarkText
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                TextButton(
                    onClick = onMarkFinishedClick,
                    enabled = !isUpdating,
                    contentPadding = PaddingValues(
                        horizontal = 8.dp,
                        vertical = 0.dp
                    ),
                    modifier = Modifier.height(34.dp)
                ) {

                    if (isUpdating) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(14.dp),
                            strokeWidth = 2.dp,
                            color = ActionRed
                        )
                    } else {
                        Text(
                            text = "Tandai Habis",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = ActionRed
                        )
                    }
                }
            }
        }
    }
}

// BOTTOM NAVIGATION
@Composable
private fun ReminderBottomNavigation(
    onStockClick: () -> Unit = {},
    onReminderClick: () -> Unit = {},
    onHistoryClick: () -> Unit = {}
) {

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color.White,
        shadowElevation = 8.dp
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .height(66.dp)
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {

            BottomNavItem(
                label = "Stok",
                icon = R.drawable.ic_fridge,
                selected = false,
                onClick = onStockClick
            )

            BottomNavItem(
                label = "Pengingat",
                icon = R.drawable.ic_bell,
                selected = true,
                onClick = onReminderClick
            )

            BottomNavItem(
                label = "Riwayat",
                icon = R.drawable.ic_history,
                selected = false,
                onClick = onHistoryClick
            )
        }
    }
}

// BOTTOM NAV ITEM
@Composable
private fun BottomNavItem(
    label: String,
    @DrawableRes icon: Int,
    selected: Boolean,
    onClick: () -> Unit = {}
) {

    val color = if (selected) {
        NavActive
    } else {
        GreyText
    }

    Column(
        modifier = Modifier
            .width(90.dp)
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Box(
            modifier = Modifier.size(24.dp),
            contentAlignment = Alignment.Center
        ) {

            Icon(
                painter = painterResource(icon),
                contentDescription = label,
                tint = color
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = if (selected) {
                FontWeight.Bold
            } else {
                FontWeight.Normal
            },
            color = color
        )
    }
}
