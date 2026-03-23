package com.sschoi.inmaeknote.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Notes
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import com.sschoi.inmaeknote.data.model.EventRecord
import com.sschoi.inmaeknote.ui.MainViewModel
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEventScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit,
    onScanClick: () -> Unit,
    initialScannedData: Map<String, String>? = null
) {
    val context = LocalContext.current
    var name by remember { mutableStateOf(initialScannedData?.get("name") ?: "") }
    var relation by remember { mutableStateOf(initialScannedData?.get("relation") ?: "") }
    var eventType by remember { mutableStateOf(initialScannedData?.get("eventType") ?: "결혼") }
    var date by remember { mutableLongStateOf(initialScannedData?.get("date")?.toLongOrNull() ?: System.currentTimeMillis()) }
    var location by remember { mutableStateOf(initialScannedData?.get("location") ?: "") }
    var amount by remember { mutableStateOf(initialScannedData?.get("amount") ?: "") }
    var memo by remember { mutableStateOf(initialScannedData?.get("memo") ?: "") }
    var imagePath by remember { mutableStateOf(initialScannedData?.get("imagePath")) }
    
    var isReminderEnabled by remember { mutableStateOf(false) }
    var reminderTime by remember { mutableLongStateOf(date - (24 * 60 * 60 * 1000)) }

    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var showTypeMenu by remember { mutableStateOf(false) }
    var showReminderDialog by remember { mutableStateOf(false) }
    
    val eventTypes = listOf("결혼", "출산", "부고", "생일", "회갑", "승진", "개업", "기타")

    LaunchedEffect(initialScannedData) {
        initialScannedData?.let { data ->
            name = data["name"] ?: name
            relation = data["relation"] ?: relation
            eventType = data["eventType"] ?: eventType
            location = data["location"] ?: location
            amount = data["amount"] ?: amount
            memo = data["memo"] ?: memo
            imagePath = data["imagePath"] ?: imagePath
            data["date"]?.toLongOrNull()?.let { 
                date = it 
                reminderTime = it - (24 * 60 * 60 * 1000)
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("경조사 등록", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    TextButton(
                        onClick = {
                            if (name.isNotBlank()) {
                                viewModel.insertEvent(
                                    context,
                                    EventRecord(
                                        name = name,
                                        relation = relation,
                                        eventType = eventType,
                                        date = date,
                                        location = location,
                                        amount = amount.toLongOrNull() ?: 0L,
                                        memo = memo,
                                        imagePath = imagePath,
                                        reminderTime = if (isReminderEnabled) reminderTime else null
                                    )
                                )
                                onBack()
                            }
                        },
                        enabled = name.isNotBlank()
                    ) {
                        Text(
                            "등록", 
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (name.isNotBlank()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // Header Card / Photo Scan
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
                    .height(160.dp)
                    .clickable { onScanClick() },
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f))
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                    if (imagePath != null) {
                        Image(
                            painter = rememberAsyncImagePainter(File(imagePath!!)),
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                        Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.2f)))
                        Icon(Icons.Default.AddAPhoto, contentDescription = null, tint = Color.White, modifier = Modifier.size(32.dp))
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Default.AddAPhoto, 
                                contentDescription = null, 
                                modifier = Modifier.size(32.dp), 
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                "청첩장/영수증 촬영하여 자동 입력", 
                                color = MaterialTheme.colorScheme.onPrimaryContainer, 
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
            ) {
                Column(
                    modifier = Modifier
                        .padding(24.dp)
                        .fillMaxWidth()
                ) {
                    AddEventSectionHeader(Icons.Outlined.Info, "기본 정보")
                    AddEventTextField(label = "이름", value = name, placeholder = "누구의 경조사인가요?", onValueChange = { name = it })
                    AddEventTextField(label = "관계", value = relation, placeholder = "친구, 거래처, 친척 등", onValueChange = { relation = it })

                    Spacer(modifier = Modifier.height(24.dp))

                    AddEventSectionHeader(Icons.Outlined.Category, "상세 정보")
                    AddEventSelector(label = "종류", value = eventType, onClick = { showTypeMenu = true })
                    AddEventSelector(
                        label = "날짜", 
                        value = SimpleDateFormat("yyyy년 MM월 dd일", Locale.getDefault()).format(Date(date)), 
                        onClick = { showDatePicker = true }
                    )
                    AddEventTextField(label = "장소", value = location, placeholder = "예식장, 식당 등", onValueChange = { location = it })
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    AddEventSectionHeader(Icons.Outlined.Payments, "금액 및 메모")
                    AddEventTextField(
                        label = "금액", 
                        value = amount, 
                        placeholder = "0", 
                        suffix = "원", 
                        onValueChange = { if (it.all { c -> c.isDigit() }) amount = it }, 
                        keyboardType = KeyboardType.Number
                    )
                    AddEventTextField(
                        label = "메모", 
                        value = memo, 
                        placeholder = "특이사항을 적어주세요", 
                        onValueChange = { memo = it }, 
                        singleLine = false
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    AddEventSectionHeader(Icons.Default.Notifications, "알림")
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "미리 알림 받기", 
                            modifier = Modifier.weight(1f), 
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium
                        )
                        Switch(
                            checked = isReminderEnabled, 
                            onCheckedChange = { isReminderEnabled = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = MaterialTheme.colorScheme.surface,
                                checkedTrackColor = MaterialTheme.colorScheme.primary
                            )
                        )
                    }
                    if (isReminderEnabled) {
                        val reminderDate = Date(reminderTime)
                        val reminderFormat = SimpleDateFormat("M월 d일 HH:mm", Locale.getDefault())
                        AddEventSelector(
                            label = "알림 시점", 
                            value = reminderFormat.format(reminderDate),
                            onClick = { showReminderDialog = true }
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(40.dp))
                }
            }
        }
    }

    // Dialogs remain largely the same but with styled shapes
    if (showTypeMenu) {
        AlertDialog(
            onDismissRequest = { showTypeMenu = false },
            title = { Text("경조사 종류", fontWeight = FontWeight.Bold) },
            shape = RoundedCornerShape(20.dp),
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    eventTypes.forEach { type ->
                        TextButton(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { eventType = type; showTypeMenu = false }
                        ) {
                            Text(
                                type, 
                                color = MaterialTheme.colorScheme.onSurface, 
                                modifier = Modifier.fillMaxWidth(),
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showTypeMenu = false }) { Text("취소") }
            }
        )
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = date)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            shape = RoundedCornerShape(28.dp),
            confirmButton = {
                TextButton(onClick = { 
                    date = datePickerState.selectedDateMillis ?: date
                    val cal = Calendar.getInstance().apply {
                        val currentReminder = Calendar.getInstance().apply { timeInMillis = reminderTime }
                        timeInMillis = date
                        set(Calendar.HOUR_OF_DAY, currentReminder.get(Calendar.HOUR_OF_DAY))
                        set(Calendar.MINUTE, currentReminder.get(Calendar.MINUTE))
                    }
                    reminderTime = cal.timeInMillis
                    showDatePicker = false 
                }) { Text("확인", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("취소") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showReminderDialog) {
        val options = listOf("당일" to 0, "1일 전" to 1, "2일 전" to 2, "3일 전" to 3, "1주일 전" to 7)
        AlertDialog(
            onDismissRequest = { showReminderDialog = false },
            shape = RoundedCornerShape(20.dp),
            title = { Text("알림 날짜", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    options.forEach { (label, days) ->
                        TextButton(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                val cal = Calendar.getInstance().apply {
                                    val currentReminder = Calendar.getInstance().apply { timeInMillis = reminderTime }
                                    timeInMillis = date - (days * 24 * 60 * 60 * 1000L)
                                    set(Calendar.HOUR_OF_DAY, currentReminder.get(Calendar.HOUR_OF_DAY))
                                    set(Calendar.MINUTE, currentReminder.get(Calendar.MINUTE))
                                }
                                reminderTime = cal.timeInMillis
                                showReminderDialog = false
                                showTimePicker = true
                            }
                        ) {
                            Text(label, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.fillMaxWidth(), style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showReminderDialog = false }) { Text("취소") }
            }
        )
    }

    if (showTimePicker) {
        val calendar = Calendar.getInstance().apply { timeInMillis = reminderTime }
        val timePickerState = rememberTimePickerState(
            initialHour = calendar.get(Calendar.HOUR_OF_DAY),
            initialMinute = calendar.get(Calendar.MINUTE)
        )
        
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            shape = RoundedCornerShape(28.dp),
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("알림 시간", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 16.dp))
                    TimePicker(state = timePickerState)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val cal = Calendar.getInstance().apply {
                        timeInMillis = reminderTime
                        set(Calendar.HOUR_OF_DAY, timePickerState.hour)
                        set(Calendar.MINUTE, timePickerState.minute)
                        set(Calendar.SECOND, 0)
                        set(Calendar.MILLISECOND, 0)
                    }
                    reminderTime = cal.timeInMillis
                    showTimePicker = false
                }) { Text("확인", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) { Text("취소") }
            }
        )
    }
}

@Composable
fun AddEventSectionHeader(icon: ImageVector, title: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(bottom = 12.dp)
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
fun AddEventTextField(
    label: String,
    value: String,
    placeholder: String,
    onValueChange: (String) -> Unit,
    singleLine: Boolean = true,
    suffix: String? = null,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.weight(1f)) {
                if (value.isEmpty()) {
                    Text(
                        text = placeholder, 
                        color = MaterialTheme.colorScheme.outline, 
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Medium
                    ),
                    singleLine = singleLine,
                    keyboardOptions = KeyboardOptions(keyboardType = keyboardType)
                )
            }
            if (suffix != null) {
                Text(
                    text = suffix, 
                    style = MaterialTheme.typography.bodyLarge, 
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Medium
                )
            }
        }
        Divider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
    }
}

@Composable
fun AddEventSelector(label: String, value: String, onClick: () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth().clickable { onClick() }.padding(vertical = 8.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = value, 
                modifier = Modifier.weight(1f), 
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Icon(Icons.Default.ChevronRight, contentDescription = null, modifier = Modifier.size(20.dp), tint = MaterialTheme.colorScheme.outline)
        }
        Divider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
    }
}
