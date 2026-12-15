package com.example.carcompare.ui.deals

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.carcompare.data.model.CarVariantItem
import com.example.carcompare.data.model.DealCondition
import com.example.carcompare.data.model.ShowroomDeal
import com.example.carcompare.data.repository.ShowroomDealRepository
import com.example.carcompare.data.repository.PriceAlertRepository
import com.example.carcompare.ui.theme.*
import java.text.NumberFormat
import java.util.Locale

@Composable
fun ShowroomPricesScreen(car: CarVariantItem, userId: String, onBack: () -> Unit) {
    PriceAlertRepository.initialize(LocalContext.current)
    val revision by PriceAlertRepository.revision.collectAsState()
    val alertEnabled = remember(userId, car.id, revision) { PriceAlertRepository.isSubscribed(userId, car.id) }
    val uriHandler = LocalUriHandler.current
    val listings = ShowroomDealRepository.forCar(car.id)
    val brandNew = listings.filter { it.condition == DealCondition.BRAND_NEW }
    val reconditioned = listings.filter { it.condition == DealCondition.RECONDITIONED }
    val localUsed = listings.filter { it.condition == DealCondition.LOCAL_USED }
    val orderedGroups = if (car.condition.equals("BRAND NEW", true)) {
        listOf("Brand-New Showroom Options" to brandNew, "Reconditioned Alternatives" to reconditioned, "Local Used Alternatives" to localUsed)
    } else {
        listOf("Reconditioned Showroom Options" to reconditioned, "Brand-New Showroom Options" to brandNew, "Local Used Alternatives" to localUsed)
    }

    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", Modifier.clickable(onClick = onBack))
            Spacer(Modifier.width(12.dp))
            Column {
                Text("${car.brandName} ${car.modelName}", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = DarkHeader)
                Text("${listings.size} model-specific ${if (listings.size == 1) "listing" else "listings"}", fontSize = 13.sp, color = TextGray)
            }
        }
        HorizontalDivider(color = BorderGray)
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                val prices = listings.mapNotNull { PriceAlertRepository.currentPrice(it) }
                Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), color = Color.White, border = androidx.compose.foundation.BorderStroke(1.dp, BorderGray)) {
                    Column(Modifier.padding(16.dp)) {
                        Text("Lowest listed price", fontSize = 13.sp, color = TextGray)
                        Text(if (prices.isEmpty()) "Contact showrooms for current prices" else "৳${formatBdt(prices.minOrNull()!!)}", fontSize = 21.sp, fontWeight = FontWeight.Bold, color = DarkHeader)
                        Text("${listings.size} model-specific listing${if (listings.size == 1) "" else "s"} found", fontSize = 12.sp, color = TextGray)
                        Spacer(Modifier.height(12.dp))
                        OutlinedButton(
                            onClick = { PriceAlertRepository.toggleSubscription(userId, car.id) },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = if (alertEnabled) BlueAccent else DarkHeader)
                        ) {
                            Icon(Icons.Default.NotificationsActive, null, Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (alertEnabled) "Price Alert Set" else "Set Price Alert", fontWeight = FontWeight.SemiBold)
                        }
                        Text(
                            if (alertEnabled) "We'll show price drops for this car in Alerts." else "Get an in-app alert when a listed price drops.",
                            modifier = Modifier.padding(top = 2.dp), fontSize = 12.sp, color = TextGray
                        )
                    }
                }
            }
            orderedGroups.forEach { (title, group) ->
                if (group.isNotEmpty()) {
                    item { SectionTitle(title) }
                    items(group) { DealCard(it) { uriHandler.openUri(it.url) } }
                }
            }
            if (listings.isEmpty()) {
                item {
                    Text("No model-specific listings have been verified for this car yet.", modifier = Modifier.padding(vertical = 20.dp), color = TextGray)
                }
            }
            ShowroomDealRepository.additionalListingsUrl(car.id)?.let { moreUrl ->
                item {
                    TextButton(
                        onClick = { uriHandler.openUri(moreUrl) },
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                    ) {
                        Text("See more ${car.brandName} ${car.modelName} listings on Bikroy", fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.width(4.dp))
                        Icon(Icons.Default.OpenInNew, null, Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}

@Composable private fun SectionTitle(title: String) {
    Text(title, modifier = Modifier.padding(top = 4.dp), fontSize = 15.sp, fontWeight = FontWeight.Bold, color = DarkHeader)
}

@Composable private fun DealCard(deal: ShowroomDeal, onClick: () -> Unit) {
    Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), color = Color.White, border = androidx.compose.foundation.BorderStroke(1.dp, BorderGray)) {
        Column(Modifier.padding(14.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                Column(Modifier.weight(1f)) {
                    Text(deal.showroom, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = DarkHeader)
                    Text(deal.title, modifier = Modifier.padding(top = 5.dp), fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = DarkHeader)
                }
                Surface(shape = RoundedCornerShape(20.dp), color = if (deal.condition == DealCondition.BRAND_NEW) Color(0xFFEFF6FF) else Color(0xFFF3F4F6)) {
                    Text(when (deal.condition) { DealCondition.BRAND_NEW -> "Brand New"; DealCondition.RECONDITIONED -> "Recond."; DealCondition.LOCAL_USED -> "Local Used" }, modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp), fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = BlueAccent)
                }
            }
            if (deal.details.isNotBlank()) Text(deal.details, modifier = Modifier.padding(top = 8.dp), fontSize = 12.sp, color = TextGray)
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(PriceAlertRepository.currentPrice(deal)?.let { "৳${formatBdt(it)}" } ?: "Contact for price", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = DarkHeader)
                TextButton(onClick = onClick) {
                    Text("View Deal", fontWeight = FontWeight.Bold, color = BlueAccent)
                    Spacer(Modifier.width(3.dp))
                    Icon(Icons.Default.OpenInNew, null, Modifier.size(16.dp), tint = BlueAccent)
                }
            }
        }
    }
}

private fun formatBdt(value: Long): String = NumberFormat.getNumberInstance(Locale.US).format(value)
