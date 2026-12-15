package com.example.carcompare.ui.admin

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.carcompare.data.model.CarVariantItem
import com.example.carcompare.data.model.ShowroomDeal
import com.example.carcompare.data.repository.CarRepository
import com.example.carcompare.data.repository.PriceAlertRepository
import com.example.carcompare.data.repository.ShowroomDealRepository
import com.example.carcompare.ui.theme.*
import java.text.NumberFormat
import java.util.Locale

@Composable
fun AdminPricesScreen(onBack: () -> Unit, onLogout: () -> Unit) {
    PriceAlertRepository.initialize(LocalContext.current)
    val revision by PriceAlertRepository.revision.collectAsState()
    var notice by remember { mutableStateOf<String?>(null) }
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(notice) { notice?.let { snackbar.showSnackbar(it); notice = null } }

    Scaffold(snackbarHost = { SnackbarHost(snackbar) }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
                Column(Modifier.weight(1f)) {
                    Text("Admin · Orpita", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = DarkHeader)
                    Text("${CarRepository.sampleCars.size} cars · listed showroom prices", fontSize = 13.sp, color = TextGray)
                }
                TextButton(onClick = onLogout) { Text("Log Out") }
            }
            HorizontalDivider(color = BorderGray)
            OutlinedButton(
                onClick = {
                    val restored = PriceAlertRepository.restoreAllPrices()
                    notice = "Restored $restored changed listing price${if (restored == 1) "" else "s"}"
                },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Restore, null)
                Spacer(Modifier.width(8.dp))
                Text("Restore All Previous Prices", fontWeight = FontWeight.Bold)
            }
            LazyColumn(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(CarRepository.sampleCars) { car ->
                    AdminCarGroup(car, revision) { deal, newPrice ->
                        val sent = PriceAlertRepository.dropPrice(deal, newPrice)
                        notice = if (sent > 0) "Price dropped; alert created for $sent subscribed user${if (sent == 1) "" else "s"}." else "Price dropped. No users have this car alert enabled."
                    }
                }
                item { Spacer(Modifier.height(20.dp)) }
            }
        }
    }
}

@Composable
private fun AdminCarGroup(car: CarVariantItem, revision: Int, onDrop: (ShowroomDeal, Long) -> Unit) {
    val deals = remember(car.id) { ShowroomDealRepository.forCar(car.id) }
    Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), color = Color(0xFFF3F6FA), border = androidx.compose.foundation.BorderStroke(1.dp, BorderGray)) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("${car.brandName} ${car.modelName} ${car.variantName}", fontWeight = FontWeight.Bold, color = DarkHeader)
            if (deals.isEmpty()) Text("No priced showroom listings", fontSize = 13.sp, color = TextGray)
            deals.forEach { deal -> AdminDealPriceCard(deal, revision, onDrop) }
        }
    }
}

@Composable
private fun AdminDealPriceCard(deal: ShowroomDeal, revision: Int, onDrop: (ShowroomDeal, Long) -> Unit) {
    val currentPrice = remember(deal.url, revision) { PriceAlertRepository.currentPrice(deal) }
    var input by remember(deal.url, currentPrice) { mutableStateOf(currentPrice?.toString().orEmpty()) }
    var error by remember(deal.url) { mutableStateOf<String?>(null) }
    Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp), color = Color.White) {
        Column(Modifier.padding(10.dp)) {
            Text(deal.showroom, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = BlueAccent)
            Text(deal.title, modifier = Modifier.padding(top = 2.dp), fontSize = 13.sp, fontWeight = FontWeight.Medium, color = DarkHeader)
            if (currentPrice == null) {
                Text("Price not published by seller", modifier = Modifier.padding(top = 8.dp), color = TextGray, fontSize = 12.sp)
            } else {
                Text("Current: ৳${format(currentPrice)}", modifier = Modifier.padding(top = 8.dp), fontWeight = FontWeight.Bold, color = DarkHeader)
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = input,
                        onValueChange = { value -> input = value.filter { it.isDigit() }; error = null },
                        modifier = Modifier.weight(1f),
                        label = { Text("New lower price (BDT)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        isError = error != null
                    )
                    Button(onClick = {
                        val value = input.toLongOrNull()
                        if (value == null || value <= 0 || value >= currentPrice) error = "Enter a lower price"
                        else { onDrop(deal, value); input = value.toString() }
                    }) { Text("Drop") }
                }
                error?.let { Text(it, color = Color(0xFFDC2626), fontSize = 12.sp) }
            }
        }
    }
}

private fun format(value: Long) = NumberFormat.getNumberInstance(Locale.US).format(value)
