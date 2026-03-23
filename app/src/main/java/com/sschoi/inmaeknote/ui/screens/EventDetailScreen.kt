package com.sschoi.inmaeknote.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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
fun EventDetailScreen(
    eventId: Long?,
    viewModel: MainViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val events by viewModel.allEvents.collectAsState()
    val event = remember(events, eventId) { events.find { it.id == eventId } }

    LaunchedEffect(event) {
        if (event == null) {
            onBack()
        }
    }

    if (event == null) return

    var name by remember(event) { mutableStateOf(event.name) }
    var relation by remember(event) { mutableStateOf(event.relation ?: "") }
    var eventType by remember(event) { mutableStateOf(event.eventType) }
    var date by remember(event) { mutableLongStateOf(event.date) }
    var location by remember(event) { mutableStateOf(event.location ?: "") }
    var amount by remember(event) { mutableStateOf(event.amount.toString()) }
    var memo by remember(event) { mutableStateOf(event.memo ?: "") }

    var showDatePicker by remember { mutableStateOf(false) }
    var showTypeMenu by remember { mutableStateOf(false) }

    val eventTypes = listOf("결혼", "출산", "부고", "생일", "회갑", "승진", "개업", "기타")

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("경조사 상세", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        viewModel.deleteEvent(context, event)
                    }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // Photo Header
            if (event.imagePath != null) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                        .height(220.dp),
                    shape = RoundedCornerShape(20.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Image(
                        painter = rememberAsyncImagePainter(File(event.imagePath)),
                        contentDescription = "Event Image",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
            } else {
                Spacer(modifier = Modifier.height(12.dp))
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
                    EventDetailSectionHeader(Icons.Outlined.Info, "기본 정보")
                    EventDetailField(label = "이름", value = name, onValueChange = { name = it })
                    EventDetailField(label = "관계", value = relation, onValueChange = { relation = it })

                    Spacer(modifier = Modifier.height(24.dp))

                    EventDetailSectionHeader(Icons.Outlined.Category, "상세 정보")
                    EventDetailSelector(label = "종류", value = eventType, onClick = { showTypeMenu = true })
                    EventDetailSelector(
                        label = "날짜", 
                        value = SimpleDateFormat("yyyy년 MM월 dd일", Locale.getDefault()).format(Date(date)), 
                        onClick = { showDatePicker = true }
                    )
                    EventDetailField(label = "장소", value = location, onValueChange = { location = it })

                    Spacer(modifier = Modifier.height(24.dp))

                    EventDetailSectionHeader(Icons.Outlined.Payments, "기록")
                    EventDetailField(
                        label = "금액", 
                        value = amount, 
                        onValueChange = { if (it.all { c -> c.isDigit() }) amount = it },
                        keyboardType = KeyboardType.Number,
                        suffix = "원"
                    )
                    EventDetailField(
                        label = "메모", 
                        value = memo, 
                        onValueChange = { memo = it },
                        singleLine = false,
                        modifier = Modifier.heightIn(min = 100.dp)
                    )

                    Spacer(modifier = Modifier.height(32.dp))

                    Button(
                        onClick = {
                            viewModel.updateEvent(
                                context,
                                event.copy(
                                    name = name,
                                    relation = relation,
                                    eventType = eventType,
                                    date = date,
                                    location = location,
                                    amount = amount.toLongOrNull() ?: 0L,
                                    memo = memo
                                )
                            )
                            onBack()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(16.dp),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
                    ) {
                        Text("저장하기", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    
                    Spacer(modifier = Modifier.height(40.dp))
                }
            }
        }
    }

    // Dialogs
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
}

@Composable
fun EventDetailSectionHeader(icon: ImageVector, title: String) {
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventDetailField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    singleLine: Boolean = true,
    keyboardType: KeyboardType = KeyboardType.Text,
    suffix: String? = null,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        TextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                disabledContainerColor = Color.Transparent,
                focusedIndicatorColor = MaterialTheme.colorScheme.primary,
                unfocusedIndicatorColor = MaterialTheme.colorScheme.outlineVariant
            ),
            singleLine = singleLine,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            textStyle = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
            suffix = suffix?.let { { Text(it) } }
        )
    }
}

@Composable
fun EventDetailSelector(label: String, value: String, onClick: () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth().clickable { onClick() }.padding(vertical = 4.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = value,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.outline)
        }
        Divider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
    }
}
