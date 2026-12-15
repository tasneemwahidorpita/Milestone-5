package com.example.carcompare.ui.alerts

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.carcompare.data.model.CarVariantItem
import com.example.carcompare.data.repository.PriceAlertRepository
import com.example.carcompare.data.repository.PriceDropEvent
import com.example.carcompare.data.repository.CarRepository
import com.example.carcompare.ui.theme.*
import java.text.NumberFormat
import java.util.Locale

@Composable
fun PriceAlertsScreen(userId: String, onBack: () -> Unit) {
    PriceAlertRepository.initialize(LocalContext.current)
    val revision by PriceAlertRepository.revision.collectAsState()
    val events = remember(userId, revision) { PriceAlertRepository.events(userId) }
    LaunchedEffect(userId) { PriceAlertRepository.markRead(userId) }

    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
            Column(Modifier.weight(1f)) {
                Text("Price Drop Alerts", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = DarkHeader)
                Text("${events.size} price update${if (events.size == 1) "" else "s"}", fontSize = 13.sp, color = TextGray)
            }
        }
        HorizontalDivider(color = BorderGray)
        if (events.isEmpty()) {
            Column(Modifier.fillMaxSize().padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Icon(Icons.Default.Notifications, null, tint = TextGray, modifier = Modifier.size(42.dp))
                Spacer(Modifier.height(12.dp))
                Text("No price drops yet", fontWeight = FontWeight.Bold, color = DarkHeader)
                Text("Set a price alert on a car to get notified here.", color = TextGray)
            }
        } else {
            LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(events) { event ->
                    val car = CarRepository.getCarById(event.carId)
                    PriceDropCard(event, car)
                }
            }
        }
    }
}

@Composable
private fun PriceDropCard(event: PriceDropEvent, car: CarVariantItem?) {
    Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), color = Color.White, border = androidx.compose.foundation.BorderStroke(1.dp, BorderGray)) {
        Column(Modifier.padding(16.dp)) {
            Text("${car?.brandName.orEmpty()} ${car?.modelName.orEmpty()}", fontWeight = FontWeight.Bold, color = DarkHeader)
            Text("${event.showroom} · ${event.title}", modifier = Modifier.padding(top = 4.dp), color = TextGray, fontSize = 13.sp)
            Row(Modifier.fillMaxWidth().padding(top = 12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("৳${format(event.oldPriceBdt)}", color = TextGray, style = MaterialTheme.typography.bodyMedium)
                Text("→", color = TextGray)
                Text("৳${format(event.newPriceBdt)}", color = Color(0xFFDC2626), fontWeight = FontWeight.Bold)
            }
        }
    }
}

private fun format(value: Long) = NumberFormat.getNumberInstance(Locale.US).format(value)
