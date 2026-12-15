package com.example.carcompare.ui.wishlist

import android.content.Intent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.carcompare.ui.theme.*
import com.example.carcompare.data.repository.PriceAlertRepository
import com.example.carcompare.data.repository.PriceDropEvent
import com.example.carcompare.data.repository.CarRepository
import com.example.carcompare.data.repository.CarShortlist
import com.example.carcompare.data.repository.ShortlistRepository
import com.example.carcompare.data.repository.ShowroomDealRepository
import java.util.Locale

@Composable
fun WishlistScreen(
    viewModel: WishlistViewModel,
    onNavigateToHome: () -> Unit,
    onNavigateToCompare: (List<Int>) -> Unit,
    onNavigateToDetail: (Int) -> Unit,
    onNavigateToDeals: (Int) -> Unit,
    onNavigateToDealsDirectory: () -> Unit,
    userId: String,
    onNavigateToAlerts: () -> Unit
) {
    val context = LocalContext.current
    PriceAlertRepository.initialize(context)
    val alertRevision by PriceAlertRepository.revision.collectAsState()
    val alertCount = remember(userId, alertRevision) { PriceAlertRepository.unreadCount(userId) }
    val uiState by viewModel.uiState.collectAsState()
    val scrollState = rememberScrollState()
    var activeTab by rememberSaveable { mutableStateOf("Wishlist") }
    val priceDrops = remember(userId, alertRevision) { PriceAlertRepository.events(userId) }
    var shortlists by remember(userId) { mutableStateOf(ShortlistRepository.load(context, userId)) }
    var openedShortlistId by rememberSaveable(userId) { mutableStateOf<String?>(null) }
    var showCreateShortlist by remember { mutableStateOf(false) }
    var editingShortlist by remember { mutableStateOf<CarShortlist?>(null) }
    var showAddCars by remember { mutableStateOf(false) }
    val openedShortlist = shortlists.firstOrNull { it.id == openedShortlistId }
    val savedCars = viewModel.getWishlistCars()
    val selectedIds = uiState.selectedForCompareIds

    LaunchedEffect(activeTab, userId) {
        if (activeTab == "Price Drops") PriceAlertRepository.markRead(userId)
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFFF9FAFB)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(bottom = 150.dp) // Space for bottom Launch Bar & Nav Bar
            ) {
                // Top Header (Saved & Tracked or a selected shortlist)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White)
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (openedShortlist != null) {
                        TextButton(onClick = { openedShortlistId = null }) { Text("‹ Shortlists", color = DarkHeader) }
                        Spacer(Modifier.weight(1f))
                        TextButton(onClick = {
                            val summary = buildString {
                                append(openedShortlist.name).append(" (").append(openedShortlist.carIds.size).append(" cars)")
                                if (openedShortlist.focus.isNotBlank()) append("\n").append(openedShortlist.focus)
                                openedShortlist.carIds.mapNotNull { CarRepository.getCarById(it) }.forEach { append("\n• ").append(it.brandName).append(" ").append(it.modelName) }
                            }
                            runCatching {
                                context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, summary)
                                }, "Share shortlist"))
                            }
                        }) { Text("Share", color = BlueAccent) }
                        TextButton(onClick = { editingShortlist = openedShortlist }) { Text("Edit", color = BlueAccent) }
                    } else {
                        Text("Saved & Tracked", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = DarkHeader, modifier = Modifier.weight(1f))
                        OutlinedButton(
                            onClick = { showCreateShortlist = true },
                            shape = RoundedCornerShape(16.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) { Text("+ Create Shortlist", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = DarkHeader) }
                    }
                }

                HorizontalDivider(color = BorderGray, thickness = 1.dp)

                // Sub-Tabs (Wishlist | Price Drops | Shortlists)
                if (openedShortlist == null) Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = Color.White
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Wishlist (${savedCars.size})", "Price Drops (${priceDrops.size})", "Shortlists (${shortlists.size})").forEach { tab ->
                            val tabName = tab.substringBefore(" (")
                            val isSelected = activeTab == tabName
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { activeTab = tabName },
                                shape = RoundedCornerShape(8.dp),
                                color = if (isSelected) Color(0xFFF3F4F6) else Color.White,
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    if (isSelected) DarkHeader else BorderGray
                                )
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = tab,
                                        fontSize = 12.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = DarkHeader
                                    )
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(color = BorderGray, thickness = 1.dp)

                if (openedShortlist != null) {
                    ShortlistDetail(
                        shortlist = openedShortlist,
                        onNavigateToDetail = onNavigateToDetail,
                        onNavigateToDeals = onNavigateToDeals,
                        onRemoveCar = { carId ->
                            val updated = openedShortlist.copy(carIds = openedShortlist.carIds - carId, updatedAt = System.currentTimeMillis())
                            shortlists = shortlists.map { if (it.id == updated.id) updated else it }
                            ShortlistRepository.save(context, userId, shortlists)
                        },
                        onCompare = { onNavigateToCompare(openedShortlist.carIds) },
                        onAddCars = { showAddCars = true }
                    )
                } else if (activeTab == "Price Drops") {
                    if (priceDrops.isEmpty()) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(40.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Default.Notifications, contentDescription = null, tint = TextGray, modifier = Modifier.size(56.dp))
                            Spacer(Modifier.height(12.dp))
                            Text("No price drops yet", fontWeight = FontWeight.Bold, color = DarkHeader)
                            Text("Price changes for cars you track will appear here.", color = TextGray)
                        }
                    } else {
                        Text(
                            text = "${priceDrops.size} Price Drop${if (priceDrops.size == 1) "" else "s"}",
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkHeader
                        )
                        priceDrops.forEach { event ->
                            PriceDropSavedCard(event, onClick = { onNavigateToDeals(event.carId) })
                        }
                    }
                } else if (activeTab == "Shortlists") {
                    ShortlistOverview(
                        shortlists = shortlists,
                        onOpen = { openedShortlistId = it.id },
                        onCreate = { showCreateShortlist = true }
                    )
                } else {
                // Sub-Header Toolbar (Saved Vehicles count, Sort, Select All)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "${savedCars.size} Saved Vehicles",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkHeader
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color.White,
                            border = androidx.compose.foundation.BorderStroke(1.dp, BorderGray)
                        ) {
                            Text(
                                text = "Sort: Recent ˅",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextGray,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { viewModel.toggleSelectAll() }
                    ) {
                        Checkbox(
                            checked = selectedIds.size == savedCars.size && savedCars.isNotEmpty(),
                            onCheckedChange = { viewModel.toggleSelectAll() },
                            modifier = Modifier.size(16.dp),
                            colors = CheckboxDefaults.colors(checkedColor = DarkHeader)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Select All",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkHeader
                        )
                    }
                }

                // EMPTY STATE IF WISHLIST IS EMPTY
                if (savedCars.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(40.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.FavoriteBorder,
                            contentDescription = "Empty Wishlist",
                            tint = TextGray,
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Your Wishlist is Empty",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkHeader
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Tap the heart icon on any vehicle to save it to your wishlist.",
                            fontSize = 12.sp,
                            color = TextGray,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        Button(
                            onClick = onNavigateToHome,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BlueAccent)
                        ) {
                            Text(
                                text = "Explore Vehicles →",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                } else {
                    // Saved Vehicle Cards List
                    savedCars.forEach { car ->
                        val isChecked = selectedIds.contains(car.id)
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 6.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onNavigateToDetail(car.id) },
                            shape = RoundedCornerShape(12.dp),
                            color = Color.White,
                            border = androidx.compose.foundation.BorderStroke(1.dp, BorderGray)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    // Selection Checkbox
                                    Checkbox(
                                        checked = isChecked,
                                        onCheckedChange = { viewModel.toggleSelectForCompare(car.id) },
                                        colors = CheckboxDefaults.colors(checkedColor = DarkHeader),
                                        modifier = Modifier.padding(end = 8.dp)
                                    )

                                    // Car Image Thumbnail
                                    Box(
                                        modifier = Modifier
                                            .size(80.dp, 60.dp)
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
                                                modifier = Modifier.size(32.dp)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.width(10.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "${car.brandName} ${car.modelName} ${car.variantName}",
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = DarkHeader,
                                                modifier = Modifier.weight(1f)
                                            )

                                            IconButton(
                                                onClick = { viewModel.removeFromWishlist(car.id, context) },
                                                modifier = Modifier.size(20.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Close,
                                                    contentDescription = "Remove",
                                                    tint = TextGray,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "Pearl White • 18,500 km • ${car.auctionGrade} • ${car.engineCc}cc",
                                            fontSize = 11.sp,
                                            color = TextGray
                                        )

                                        Spacer(modifier = Modifier.height(8.dp))

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column {
                                                Text(text = "Best Price", fontSize = 10.sp, color = TextGray)
                                                Text(
                                                    text = "৳${String.format(Locale.US, "%,.0f", car.lowestShowroomPriceBdt)}",
                                                    fontSize = 15.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = DarkHeader
                                                )
                                            }

                                            OutlinedButton(
                                                onClick = { onNavigateToDeals(car.id) },
                                                shape = RoundedCornerShape(8.dp),
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                                            ) {
                                                Text(
                                                    text = "View Deals (${com.example.carcompare.data.repository.ShowroomDealRepository.forCar(car.id).size}) →",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = DarkHeader
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                }
            }

            // Bottom Floating Launch Comparison Bar & Persistent Bottom Nav Bar
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
            ) {
                // Launch Comparison Bar
                if (openedShortlist == null && activeTab == "Wishlist" && selectedIds.isNotEmpty()) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFFF3F4F6),
                        border = androidx.compose.foundation.BorderStroke(1.dp, BorderGray)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "👥 ${selectedIds.size} of ${savedCars.size} selected to compare",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DarkHeader
                                )

                                Text(
                                    text = "Clear Selection",
                                    fontSize = 11.sp,
                                    color = BlueAccent,
                                    modifier = Modifier.clickable { viewModel.clearSelection() }
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Button(
                                onClick = { onNavigateToCompare(selectedIds.toList()) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = DarkHeader)
                            ) {
                                Text(
                                    text = "Launch Comparison for ${selectedIds.size} Saved →",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }

                // Bottom Navigation Bar (Home | Deals | Alerts | Account / Saved)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = Color.White,
                    shadowElevation = 8.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        NavItem(icon = Icons.Default.Home, label = "Home", isSelected = false, onClick = onNavigateToHome)
                        NavItem(icon = Icons.Default.LocalOffer, label = "Deals", isSelected = false, onClick = onNavigateToDealsDirectory)
                        NavItem(icon = Icons.Default.Notifications, label = if (alertCount > 0) "Alerts ($alertCount)" else "Alerts", isSelected = false, onClick = onNavigateToAlerts)
                        NavItem(icon = Icons.Default.Person, label = "Account / Saved", isSelected = true, onClick = {})
                    }
                }
            }
        }
    }

    if (showCreateShortlist) {
        ShortlistEditorDialog(
            title = "Create Shortlist",
            onDismiss = { showCreateShortlist = false },
            onSave = { name, focus, tag ->
                val item = CarShortlist(ShortlistRepository.newId(), name, focus, tag, emptyList(), System.currentTimeMillis())
                shortlists = shortlists + item
                ShortlistRepository.save(context, userId, shortlists)
                activeTab = "Shortlists"
                showCreateShortlist = false
            }
        )
    }
    editingShortlist?.let { item ->
        ShortlistEditorDialog(
            title = "Edit Shortlist",
            initial = item,
            onDismiss = { editingShortlist = null },
            onSave = { name, focus, tag ->
                val updated = item.copy(name = name, focus = focus, tag = tag, updatedAt = System.currentTimeMillis())
                shortlists = shortlists.map { if (it.id == item.id) updated else it }
                ShortlistRepository.save(context, userId, shortlists)
                editingShortlist = null
            },
            onDelete = {
                shortlists = shortlists.filterNot { it.id == item.id }
                ShortlistRepository.save(context, userId, shortlists)
                openedShortlistId = null
                editingShortlist = null
            }
        )
    }
    if (showAddCars && openedShortlist != null) {
        AddCarsDialog(
            alreadyAdded = openedShortlist.carIds.toSet(),
            onDismiss = { showAddCars = false },
            onAdd = { ids ->
                val updated = openedShortlist.copy(carIds = (openedShortlist.carIds + ids).distinct(), updatedAt = System.currentTimeMillis())
                shortlists = shortlists.map { if (it.id == updated.id) updated else it }
                ShortlistRepository.save(context, userId, shortlists)
                showAddCars = false
            }
        )
    }
}

@Composable
private fun ShortlistOverview(
    shortlists: List<CarShortlist>,
    onOpen: (CarShortlist) -> Unit,
    onCreate: () -> Unit
) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("${shortlists.size} Custom Shortlist${if (shortlists.size == 1) "" else "s"} Created", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = DarkHeader)
            Text("Saved on this device", fontSize = 10.sp, color = TextGray)
        }
        Spacer(Modifier.height(12.dp))
        if (shortlists.isEmpty()) {
            Column(Modifier.fillMaxWidth().padding(vertical = 34.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.FolderOpen, null, tint = TextGray, modifier = Modifier.size(52.dp))
                Spacer(Modifier.height(10.dp))
                Text("No shortlists yet", fontWeight = FontWeight.Bold, color = DarkHeader)
                Text("Create a shortlist to group cars you want to compare.", color = TextGray, fontSize = 12.sp)
                Spacer(Modifier.height(14.dp))
                Button(onClick = onCreate) { Text("+ Create Shortlist") }
            }
        }
        shortlists.forEach { shortlist ->
            Surface(
                modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp).clickable { onOpen(shortlist) },
                shape = RoundedCornerShape(12.dp), color = Color.White,
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderGray)
            ) {
                Column(Modifier.padding(12.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Folder, null, tint = Color(0xFFD59A22), modifier = Modifier.size(22.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(shortlist.name, modifier = Modifier.weight(1f), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = DarkHeader)
                        if (shortlist.tag.isNotBlank()) TagPill(shortlist.tag)
                    }
                    Text("${shortlist.carIds.size} cars · Updated ${shortlist.updatedAt.toRelativeShortDate()}", modifier = Modifier.padding(start = 30.dp, top = 3.dp), color = TextGray, fontSize = 11.sp)
                    if (shortlist.carIds.isNotEmpty()) {
                        Row(Modifier.fillMaxWidth().padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                            shortlist.carIds.take(3).mapNotNull { CarRepository.getCarById(it) }.forEach { car ->
                                Box(Modifier.padding(end = 5.dp).size(42.dp, 30.dp).clip(RoundedCornerShape(5.dp)).background(Color(0xFFF3F4F6))) {
                                    if (car.imageUrl.isNotBlank()) AsyncImage(car.imageUrl, car.modelName, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                                    else Icon(Icons.Default.DirectionsCar, null, tint = TextGray, modifier = Modifier.align(Alignment.Center))
                                }
                            }
                            Text(shortlist.carIds.take(3).mapNotNull { CarRepository.getCarById(it) }.joinToString { it.modelName } + if (shortlist.carIds.size > 3) " + ${shortlist.carIds.size - 3} more" else "", fontSize = 10.sp, color = TextGray, maxLines = 1)
                            Spacer(Modifier.weight(1f))
                            Text("Open →", color = BlueAccent, fontWeight = FontWeight.SemiBold, fontSize = 11.sp)
                        }
                    }
                    if (shortlist.focus.isNotBlank()) {
                        Text(shortlist.focus, modifier = Modifier.fillMaxWidth().padding(top = 8.dp).background(Color(0xFFFFFBEF), RoundedCornerShape(5.dp)).padding(8.dp), fontSize = 11.sp, color = DarkHeader, maxLines = 2)
                    }
                }
            }
        }
    }
}

@Composable
private fun ShortlistDetail(
    shortlist: CarShortlist,
    onNavigateToDetail: (Int) -> Unit,
    onNavigateToDeals: (Int) -> Unit,
    onRemoveCar: (Int) -> Unit,
    onCompare: () -> Unit,
    onAddCars: () -> Unit
) {
    val cars = shortlist.carIds.mapNotNull { CarRepository.getCarById(it) }
    Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp)) {
        Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp), color = Color(0xFFFFFBEF), border = androidx.compose.foundation.BorderStroke(1.dp, BorderGray)) {
            Column(Modifier.padding(12.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("CUSTOM SHORTLIST FOLDER", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = TextGray)
                        Text(shortlist.name, modifier = Modifier.padding(top = 3.dp), fontSize = 15.sp, fontWeight = FontWeight.Bold, color = DarkHeader)
                    }
                    if (shortlist.tag.isNotBlank()) TagPill(shortlist.tag)
                }
                if (shortlist.focus.isNotBlank()) Text(shortlist.focus, modifier = Modifier.padding(top = 7.dp), fontSize = 11.sp, color = TextGray)
            }
        }
        Spacer(Modifier.height(14.dp))
        if (cars.isEmpty()) {
            Text("This shortlist is empty. Add cars to start comparing.", modifier = Modifier.fillMaxWidth().padding(vertical = 22.dp), color = TextGray, fontSize = 13.sp)
        }
        cars.forEach { car ->
            val bestDeal = ShowroomDealRepository.forCar(car.id)
                .filter { PriceAlertRepository.currentPrice(it) != null }
                .minByOrNull { PriceAlertRepository.currentPrice(it) ?: Long.MAX_VALUE }
            val price = bestDeal?.let { PriceAlertRepository.currentPrice(it) }
            Surface(
                Modifier.fillMaxWidth().padding(vertical = 6.dp).clickable { onNavigateToDetail(car.id) },
                shape = RoundedCornerShape(10.dp), color = Color.White,
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderGray)
            ) {
                Column(Modifier.padding(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(58.dp, 46.dp).clip(RoundedCornerShape(6.dp)).background(Color(0xFFF3F4F6))) {
                            if (car.imageUrl.isNotBlank()) AsyncImage(car.imageUrl, car.modelName, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                            else Icon(Icons.Default.DirectionsCar, null, tint = TextGray, modifier = Modifier.align(Alignment.Center))
                        }
                        Spacer(Modifier.width(9.dp))
                        Column(Modifier.weight(1f)) {
                            Text("${car.brandName} ${car.modelName} ${car.variantName}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = DarkHeader, maxLines = 2)
                            Text("${price?.let { "৳${String.format(Locale.US, "%,d", it)}" } ?: "Price on request"}${bestDeal?.let { " · ${it.showroom}" }.orEmpty()}", modifier = Modifier.padding(top = 3.dp), fontSize = 10.sp, color = TextGray, maxLines = 1)
                        }
                        IconButton(onClick = { onRemoveCar(car.id) }, modifier = Modifier.size(26.dp)) { Icon(Icons.Default.Close, "Remove from shortlist", tint = TextGray, modifier = Modifier.size(16.dp)) }
                    }
                    val note = bestDeal?.details?.takeIf { it.isNotBlank() } ?: "${car.fuelType} · ${car.engineCc}cc · ${car.groundClearanceMm} mm ground clearance"
                    Text("Note: $note", modifier = Modifier.fillMaxWidth().padding(top = 8.dp).background(Color(0xFFF8FAFC), RoundedCornerShape(5.dp)).padding(7.dp), fontSize = 10.sp, color = TextGray, maxLines = 2)
                    TextButton(onClick = { onNavigateToDeals(car.id) }, modifier = Modifier.align(Alignment.End)) { Text("View Deals", fontSize = 11.sp) }
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Button(onClick = onCompare, enabled = cars.size >= 2, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = DarkHeader)) {
            Text("⇄ Compare All in this Shortlist (${cars.size})")
        }
        OutlinedButton(onClick = onAddCars, modifier = Modifier.fillMaxWidth().padding(top = 7.dp)) { Text("+ Add More Cars") }
    }
}

@Composable
private fun ShortlistEditorDialog(
    title: String,
    initial: CarShortlist? = null,
    onDismiss: () -> Unit,
    onSave: (String, String, String) -> Unit,
    onDelete: (() -> Unit)? = null
) {
    var name by remember(initial?.id) { mutableStateOf(initial?.name.orEmpty()) }
    var focus by remember(initial?.id) { mutableStateOf(initial?.focus.orEmpty()) }
    var tag by remember(initial?.id) { mutableStateOf(initial?.tag.orEmpty()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("Shortlist name") }, singleLine = true)
                OutlinedTextField(focus, { focus = it }, label = { Text("Focus / description") }, minLines = 2)
                OutlinedTextField(tag, { tag = it }, label = { Text("Tag (e.g. Hybrid / 5-Seater)") }, singleLine = true)
            }
        },
        confirmButton = { TextButton(onClick = { if (name.isNotBlank()) onSave(name.trim(), focus.trim(), tag.trim()) }, enabled = name.isNotBlank()) { Text("Save") } },
        dismissButton = {
            Row {
                if (onDelete != null) TextButton(onClick = onDelete) { Text("Delete", color = Color(0xFFDC2626)) }
                TextButton(onClick = onDismiss) { Text("Cancel") }
            }
        }
    )
}

@Composable
private fun AddCarsDialog(alreadyAdded: Set<Int>, onDismiss: () -> Unit, onAdd: (List<Int>) -> Unit) {
    val available = remember(alreadyAdded) { CarRepository.sampleCars.filter { it.id !in alreadyAdded } }
    var selected by remember { mutableStateOf(emptySet<Int>()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Cars to Shortlist") },
        text = {
            Column(Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState())) {
                available.forEach { car ->
                    Row(Modifier.fillMaxWidth().clickable { selected = if (car.id in selected) selected - car.id else selected + car.id }.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = car.id in selected, onCheckedChange = { selected = if (it) selected + car.id else selected - car.id })
                        Text("${car.brandName} ${car.modelName} ${car.variantName}", fontSize = 12.sp)
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = { onAdd(selected.toList()) }, enabled = selected.isNotEmpty()) { Text("Add ${selected.size} Cars") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun TagPill(text: String) {
    Surface(shape = RoundedCornerShape(18.dp), color = Color.White, border = androidx.compose.foundation.BorderStroke(1.dp, BorderGray)) {
        Text(text, modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp), color = DarkHeader, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
    }
}

private fun Long.toRelativeShortDate(): String {
    if (this <= 0L) return "recently"
    val days = ((System.currentTimeMillis() - this).coerceAtLeast(0L) / 86_400_000L).toInt()
    return when (days) { 0 -> "today"; 1 -> "1 day ago"; else -> "$days days ago" }
}

@Composable
private fun PriceDropSavedCard(event: PriceDropEvent, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 6.dp).clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = Color.White,
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderGray)
    ) {
        Column(Modifier.padding(14.dp)) {
            Text("${com.example.carcompare.data.repository.CarRepository.getCarById(event.carId)?.brandName.orEmpty()} ${com.example.carcompare.data.repository.CarRepository.getCarById(event.carId)?.modelName.orEmpty()}", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = DarkHeader)
            Text("${event.showroom} · ${event.title}", modifier = Modifier.padding(top = 4.dp), fontSize = 12.sp, color = TextGray)
            Row(Modifier.fillMaxWidth().padding(top = 10.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("৳${String.format(Locale.US, "%,d", event.oldPriceBdt)}", color = TextGray, fontSize = 13.sp)
                Text("→", color = TextGray)
                Text("৳${String.format(Locale.US, "%,d", event.newPriceBdt)}", color = Color(0xFFDC2626), fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
            Text("View current listings →", modifier = Modifier.align(Alignment.End).padding(top = 6.dp), color = BlueAccent, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun NavItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (isSelected) BlueAccent else TextGray,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            color = if (isSelected) BlueAccent else TextGray
        )
    }
}
