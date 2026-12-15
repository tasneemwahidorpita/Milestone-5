package com.example.carcompare.ui.compare

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.carcompare.data.model.CarVariantItem
import com.example.carcompare.data.repository.CarRepository
import com.example.carcompare.data.repository.PriceAlertRepository
import com.example.carcompare.ui.theme.*
import java.util.Locale

@Composable
fun CompareScreen(
    viewModel: CompareViewModel,
    onBackClick: () -> Unit,
    onNavigateToDeals: (Int) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val scrollState = rememberScrollState()
    val cars = uiState.selectedCars.take(2) // STRICTLY 2 CARS
    PriceAlertRepository.initialize(LocalContext.current)
    val priceRevision by PriceAlertRepository.revision.collectAsState()
    val lowestPrices = remember(cars, priceRevision) {
        cars.associate { it.id to PriceAlertRepository.lowestPrice(it.id, it.lowestShowroomPriceBdt) }
    }
    var swapIndex by remember { mutableStateOf<Int?>(null) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFFF9FAFB)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Top Bar Navigation
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { onBackClick() }
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = DarkHeader,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Back",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = DarkHeader
                    )
                }

                Text(
                    text = "Compare Cars (2 Cars)",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkHeader
                )

            }

            HorizontalDivider(color = BorderGray, thickness = 1.dp)

            // Scrollable Content
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(scrollState)
                    .padding(16.dp)
            ) {
                // Vehicle Header Cards with REAL CAR PHOTOS (STRICTLY 2 CARS SIDE-BY-SIDE)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    cars.forEachIndexed { index, car ->
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White)
                                .border(1.dp, BorderGray, RoundedCornerShape(12.dp))
                                .padding(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(90.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFFF3F4F6)),
                                contentAlignment = Alignment.Center
                            ) {
                                if (car.imageUrl.isNotEmpty()) {
                                    AsyncImage(
                                        model = car.imageUrl,
                                        contentDescription = car.modelName,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize(),
                                        error = painterResource(id = if (car.drawableResId != 0) car.drawableResId else com.example.carcompare.R.drawable.img_corolla_cross),
                                        placeholder = painterResource(id = if (car.drawableResId != 0) car.drawableResId else com.example.carcompare.R.drawable.img_corolla_cross)
                                    )
                                } else if (car.drawableResId != 0) {
                                    Image(
                                        painter = painterResource(id = car.drawableResId),
                                        contentDescription = car.modelName,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.DirectionsCar,
                                        contentDescription = "Car",
                                        tint = TextGray,
                                        modifier = Modifier.size(36.dp)
                                    )
                                }

                                Surface(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(4.dp)
                                        .clickable { swapIndex = index },
                                    shape = RoundedCornerShape(10.dp),
                                    color = DarkHeader
                                ) {
                                    Text(
                                        text = "Swap ⇄",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "${car.brandName} ${car.modelName} ${car.variantName}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = DarkHeader,
                                maxLines = 2
                            )
                            Text(
                                text = "${car.year} • ${car.fuelType}",
                                fontSize = 11.sp,
                                color = TextGray
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "৳${String.format(Locale.US, "%.1f", lowestPrices[car.id]!! / 100000.0)}L",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = BlueAccent
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Comparison Matrix Sections
                val allFeatureKeys = cars.flatMap { it.features.keys }.distinct()

                // 1. Pricing & Availability Section
                SpecSectionHeader("Pricing & Availability")
                CompareSpecRow(
                    label = "Lowest Price",
                    cars = cars,
                    getValue = { "৳${String.format(Locale.US, "%.1f", lowestPrices[it.id]!! / 100000.0)} Lakh" }
                )
                CompareSpecRow(
                    label = "Showroom Units",
                    cars = cars,
                    getValue = { "${com.example.carcompare.data.repository.ShowroomDealRepository.forCar(it.id).size} Showroom Units" }
                )

                // 2. Powertrain & Economy Section
                SpecSectionHeader("Powertrain & Economy")
                CompareSpecRow(
                    label = "Displacement",
                    cars = cars,
                    getValue = { if (it.engineCc > 0) "${it.engineCc} cc" else "Electric (0 cc)" }
                )
                CompareSpecRow(
                    label = "Power Output",
                    cars = cars,
                    getValue = { "${it.horsepowerPs.toInt()} PS ${it.fuelType}" }
                )
                CompareSpecRow(
                    label = "Fuel Economy (Mileage)",
                    cars = cars,
                    getValue = { if (it.mileageKmpl > 0) "${it.mileageKmpl} km/L" else "420 km EV Range" }
                )

                // 3. Dimensions & Utility Section
                SpecSectionHeader("Dimensions & Utility")
                CompareSpecRow(
                    label = "Boot Space",
                    cars = cars,
                    getValue = { "${it.bootSpaceL} Liters" }
                )
                CompareSpecRow(
                    label = "Ground Clearance",
                    cars = cars,
                    getValue = { "${it.groundClearanceMm} mm" }
                )

                // 4. Safety & Features Section
                SpecSectionHeader("Safety & Features")
                CompareSpecRow(
                    label = "Airbags Count",
                    cars = cars,
                    getValue = { "${it.airbagsCount} Airbags" }
                )

                // Render Feature Rows with ✅ / ❌ Logic
                allFeatureKeys.forEach { featureKey ->
                    Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 2.dp),
                            shape = RoundedCornerShape(8.dp),
                            color = Color.White
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = featureKey,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TextGray
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    cars.forEach { car ->
                                        val featureVal = car.features[featureKey] ?: "Not Available"
                                        val hasFeature = isFeatureAvailable(featureVal)

                                        Row(
                                            modifier = Modifier.weight(1f),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            if (hasFeature) {
                                                Text(text = "✅ ", fontSize = 12.sp)
                                                Text(
                                                    text = featureVal,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = TagGreenText
                                                )
                                            } else {
                                                Text(text = "❌ ", fontSize = 12.sp)
                                                Text(
                                                    text = featureVal,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Normal,
                                                    color = Color(0xFFDC2626)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Expandable Review Text Section (>= 150 Words per Car)
                SpecSectionHeader("Expert Reviews (>150 Words)")
                cars.forEach { car ->
                    val isExpanded = uiState.expandedReviewCarId == car.id
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { viewModel.toggleReviewExpand(car.id) },
                        shape = RoundedCornerShape(10.dp),
                        color = Color.White,
                        border = androidx.compose.foundation.BorderStroke(1.dp, BorderGray)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "📖 Review: ${car.brandName} ${car.modelName} ${car.variantName}",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DarkHeader
                                )
                                Icon(
                                    imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                    contentDescription = "Expand",
                                    tint = TextGray
                                )
                            }

                            AnimatedVisibility(visible = isExpanded) {
                                Column(modifier = Modifier.padding(top = 10.dp)) {
                                    HorizontalDivider(color = BorderGray, thickness = 1.dp)
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = car.reviewText,
                                        fontSize = 13.sp,
                                        lineHeight = 20.sp,
                                        color = DarkHeader
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Bottom Deals Buttons (Kept, No-op click)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    cars.forEach { car ->
                        Button(
                            onClick = { onNavigateToDeals(car.id) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = DarkHeader)
                        ) {
                            Text(
                                text = "Show ${com.example.carcompare.data.repository.ShowroomDealRepository.forCar(car.id).size} Deals",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }

    // SWAP VEHICLE DIALOG
    swapIndex?.let { index ->
        AlertDialog(
            onDismissRequest = { swapIndex = null },
            title = {
                Text(
                    text = "Select Vehicle to Swap Column ${index + 1}",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkHeader
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 480.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CarRepository.sampleCars
                        .filter { candidate -> candidate.id == cars.getOrNull(index)?.id || cars.indices.none { it != index && cars[it].id == candidate.id } }
                        .forEach { car ->
                        val isCurrentCar = cars.getOrNull(index)?.id == car.id
                        val candidatePrice = PriceAlertRepository.lowestPrice(car.id, car.lowestShowroomPriceBdt)
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    viewModel.swapCarAt(index, car)
                                    swapIndex = null
                                },
                            shape = RoundedCornerShape(8.dp),
                            color = if (isCurrentCar) Color(0xFFF3F4F6) else Color.White,
                            border = androidx.compose.foundation.BorderStroke(1.dp, BorderGray)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${car.brandName} ${car.modelName} ${car.variantName}",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = DarkHeader
                                    )
                                    Text(
                                        text = "৳${String.format(Locale.US, "%.1f", candidatePrice / 100000.0)}L • ${car.fuelType}",
                                        fontSize = 11.sp,
                                        color = TextGray
                                    )
                                }

                                Text(
                                    text = if (isCurrentCar) "Current" else "Swap →",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = BlueAccent
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { swapIndex = null }) {
                    Text(text = "Close", fontSize = 13.sp, color = DarkHeader)
                }
            }
        )
    }
}

private fun isFeatureAvailable(value: String): Boolean {
    val normalized = value.trim()
    return !normalized.startsWith("Not Available", ignoreCase = true) &&
        !normalized.startsWith("N/A", ignoreCase = true) &&
        !normalized.startsWith("Unavailable", ignoreCase = true)
}

@Composable
private fun SpecSectionHeader(title: String) {
    Text(
        text = title,
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
        color = DarkHeader,
        modifier = Modifier.padding(top = 12.dp, bottom = 6.dp)
    )
}

@Composable
private fun CompareSpecRow(
    label: String,
    cars: List<CarVariantItem>,
    getValue: (CarVariantItem) -> String
) {
    Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 2.dp),
            shape = RoundedCornerShape(8.dp),
            color = Color.White
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = label,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextGray
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    cars.forEach { car ->
                        Text(
                            text = getValue(car),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkHeader,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
    }
}
