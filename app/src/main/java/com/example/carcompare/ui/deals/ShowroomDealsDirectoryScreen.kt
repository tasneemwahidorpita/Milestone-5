package com.example.carcompare.ui.deals

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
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
import com.example.carcompare.data.repository.CarRepository
import com.example.carcompare.data.repository.PriceAlertRepository
import com.example.carcompare.data.repository.ShowroomDealRepository
import com.example.carcompare.ui.theme.*
import java.text.NumberFormat
import java.util.Locale

@Composable
fun ShowroomDealsDirectoryScreen(onBack: () -> Unit, onSelectCar: (Int) -> Unit) {
    PriceAlertRepository.initialize(LocalContext.current)
    val revision by PriceAlertRepository.revision.collectAsState()
    var query by remember { mutableStateOf("") }
    val cars = remember(query, revision) {
        CarRepository.sampleCars.filter {
            "${it.brandName} ${it.modelName} ${it.variantName}".contains(query.trim(), ignoreCase = true)
        }
    }

    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
            Column {
                Text("Compare Showroom Prices", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = DarkHeader)
                Text("Choose a car to compare its available deals", fontSize = 12.sp, color = TextGray)
            }
        }
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Search cars") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp)
        )
        LazyColumn(contentPadding = PaddingValues(vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            items(cars, key = { it.id }) { car ->
                DirectoryCarCard(car, onSelect = { onSelectCar(car.id) })
            }
        }
    }
}

@Composable
private fun DirectoryCarCard(car: CarVariantItem, onSelect: () -> Unit) {
    val deals = remember(car.id) { ShowroomDealRepository.forCar(car.id) }
    val prices = deals.mapNotNull { PriceAlertRepository.currentPrice(it) }
    Surface(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onSelect),
        shape = RoundedCornerShape(12.dp),
        color = Color.White,
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderGray)
    ) {
        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("${car.brandName} ${car.modelName}", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = DarkHeader)
                Text("${car.variantName} · ${car.year} · ${car.condition.lowercase().replaceFirstChar { it.uppercase() }}", modifier = Modifier.padding(top = 3.dp), fontSize = 11.sp, color = TextGray)
                Text(
                    text = prices.minOrNull()?.let { "From ৳${NumberFormat.getNumberInstance(Locale.US).format(it)}" } ?: "Contact showrooms for prices",
                    modifier = Modifier.padding(top = 7.dp), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = BlueAccent
                )
                Text("${deals.size} showroom deal${if (deals.size == 1) "" else "s"}", modifier = Modifier.padding(top = 2.dp), fontSize = 11.sp, color = TextGray)
            }
            Text("Compare →", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = BlueAccent)
        }
    }
}
