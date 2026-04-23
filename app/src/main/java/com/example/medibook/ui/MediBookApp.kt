package com.example.medibook.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.medibook.R
import com.example.medibook.data.Doctor
import com.example.medibook.data.MockData
import com.example.medibook.ui.components.DoctorCard
import com.example.medibook.ui.components.MediBookBottomBar
import com.example.medibook.ui.navigation.AppDestinations
import com.example.medibook.ui.screens.BookScreen
import com.example.medibook.ui.screens.DoctorProfileScreen
import com.example.medibook.ui.screens.HomeScreen
import com.example.medibook.ui.theme.BorderColor
import com.example.medibook.ui.theme.CardBackground
import com.example.medibook.ui.theme.PrimaryBlue
import com.example.medibook.ui.theme.ScreenBackground
import com.example.medibook.ui.theme.TextPrimary
import com.example.medibook.ui.theme.TextSecondary
import kotlinx.coroutines.launch

private data class ConfirmedAppointment(
    val doctor: Doctor,
    val dateLabel: String,
    val timeLabel: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MediBookApp(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: AppDestinations.Home
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var selectedDoctor by remember { mutableStateOf(MockData.doctors.first()) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedFilter by rememberSaveable { mutableStateOf(MockData.FilterAll) }
    var showFilterSheet by rememberSaveable { mutableStateOf(false) }
    var favoriteDoctorIds by rememberSaveable { mutableStateOf(setOf<String>()) }
    var selectedBookDateIndex by rememberSaveable { mutableStateOf(2) }
    var selectedBookTimeIndex by rememberSaveable { mutableStateOf(0) }
    var bookedAppointment by remember { mutableStateOf<ConfirmedAppointment?>(null) }

    val selectedBookDate = MockData.bookDates[selectedBookDateIndex]
    val selectedBookTime = MockData.timeSlots[selectedBookTimeIndex]
    fun matchesSearch(doctor: Doctor): Boolean {
        if (searchQuery.isBlank()) return true
        val normalizedQuery = searchQuery.trim().lowercase()
        return doctor.name.lowercase().contains(normalizedQuery) ||
            doctor.title.lowercase().contains(normalizedQuery)
    }

    fun matchesFilter(doctor: Doctor): Boolean {
        return selectedFilter == MockData.FilterAll || doctor.category == selectedFilter
    }

    val filteredHomeDoctors = remember(searchQuery, selectedFilter) {
        MockData.doctors.filter { doctor ->
            matchesSearch(doctor) && matchesFilter(doctor)
        }
    }
    val favoriteDoctors = remember(favoriteDoctorIds) {
        MockData.doctors.filter { it.id in favoriteDoctorIds }
    }

    val selectedBottomRoute = when (currentRoute) {
        AppDestinations.Home,
        AppDestinations.Calendar,
        AppDestinations.Favorite,
        AppDestinations.Profile -> currentRoute
        else -> AppDestinations.Home
    }

    if (showFilterSheet) {
        ModalBottomSheet(
            onDismissRequest = { showFilterSheet = false },
            sheetState = sheetState,
            containerColor = CardBackground,
            dragHandle = null
        ) {
            FilterSheet(
                selectedFilter = selectedFilter,
                onFilterSelected = { filter ->
                    selectedFilter = filter
                    showFilterSheet = false
                }
            )
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = ScreenBackground,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            MediBookBottomBar(
                selectedTab = selectedBottomRoute,
                onTabSelected = { route ->
                    if (route != selectedBottomRoute || currentRoute != route) {
                        navController.navigate(route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = AppDestinations.Home,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(AppDestinations.Home) {
                HomeScreen(
                    doctors = filteredHomeDoctors,
                    searchQuery = searchQuery,
                    onSearchChange = { searchQuery = it },
                    onFilterClick = { showFilterSheet = true },
                    onDoctorClick = { doctor ->
                        selectedDoctor = doctor
                        navController.navigate(AppDestinations.DoctorProfile)
                    }
                )
            }
            composable(AppDestinations.Favorite) {
                FavoriteScreen(
                    doctors = favoriteDoctors,
                    onDoctorClick = { doctor ->
                        selectedDoctor = doctor
                        navController.navigate(AppDestinations.DoctorProfile)
                    }
                )
            }
            composable(AppDestinations.Calendar) {
                CalendarScreen(
                    appointment = bookedAppointment
                )
            }
            composable(AppDestinations.Profile) {
                ProfileScreen()
            }
            composable(AppDestinations.DoctorProfile) {
                DoctorProfileScreen(
                    doctor = selectedDoctor,
                    isFavorite = selectedDoctor.id in favoriteDoctorIds,
                    onFavoriteToggle = {
                        favoriteDoctorIds = favoriteDoctorIds.toggle(selectedDoctor.id)
                    },
                    onBackClick = { navController.popBackStack() },
                    onBookClick = { navController.navigate(AppDestinations.Book) }
                )
            }
            composable(AppDestinations.Book) {
                BookScreen(
                    doctor = selectedDoctor,
                    selectedDateIndex = selectedBookDateIndex,
                    selectedTimeIndex = selectedBookTimeIndex,
                    onDateSelected = { selectedBookDateIndex = it },
                    onTimeSelected = { selectedBookTimeIndex = it },
                    onBackClick = { navController.popBackStack() },
                    onConfirm = {
                        bookedAppointment = ConfirmedAppointment(
                            doctor = selectedDoctor,
                            dateLabel = "${selectedBookDate.dayName}, ${selectedBookDate.dayNumber}",
                            timeLabel = selectedBookTime
                        )
                        scope.launch {
                            snackbarHostState.showSnackbar("Appointment confirmed")
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun FavoriteScreen(
    doctors: List<Doctor>,
    onDoctorClick: (Doctor) -> Unit
) {
    if (doctors.isEmpty()) {
        EmptyFavoriteScreen()
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ScreenBackground)
            .padding(horizontal = 20.dp),
        contentPadding = PaddingValues(top = 24.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Favorite Doctors",
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Doctors you saved for quick access.",
                color = TextSecondary,
                fontSize = 15.sp
            )
        }
        items(doctors) { doctor ->
            DoctorCard(
                doctor = doctor,
                onClick = { onDoctorClick(doctor) }
            )
        }
    }
}

@Composable
private fun EmptyFavoriteScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ScreenBackground)
            .padding(horizontal = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = PrimaryBlue.copy(alpha = 0.10f)
        ) {
            Box(
                modifier = Modifier.padding(18.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.favourite_fill),
                    contentDescription = null,
                    modifier = Modifier.size(30.dp),
                    colorFilter = ColorFilter.tint(PrimaryBlue)
                )
            }
        }
        Spacer(modifier = Modifier.height(18.dp))
        Text(
            text = "No favorites yet",
            color = TextPrimary,
            fontWeight = FontWeight.Bold,
            fontSize = 24.sp
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Open a doctor profile and tap the heart to save it here.",
            color = TextSecondary,
            fontSize = 15.sp
        )
    }
}

@Composable
private fun CalendarScreen(
    appointment: ConfirmedAppointment?
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ScreenBackground)
            .padding(horizontal = 20.dp),
        contentPadding = PaddingValues(top = 24.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "My Calendar",
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Upcoming visits and time slots for this week.",
                color = TextSecondary,
                fontSize = 15.sp
            )
        }
        if (appointment == null) {
            item {
                InfoCard(
                    title = "No appointments yet",
                    subtitle = "Choose a doctor and confirm a booking to see it here."
                )
            }
        } else {
            item {
                InfoCard(
                    title = "Next Appointment",
                    subtitle = "${appointment.doctor.name} • ${appointment.timeLabel}",
                    trailing = appointment.dateLabel
                )
            }
        }
    }
}

@Composable
private fun ProfileScreen() {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ScreenBackground)
            .padding(horizontal = 20.dp),
        contentPadding = PaddingValues(top = 24.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = CardBackground,
                shadowElevation = 8.dp
            ) {
                Column(
                    modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(
                        painter = painterResource(R.drawable.hamza),
                        contentDescription = null,
                        modifier = Modifier
                            .size(92.dp)
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop,
                        alignment = Alignment.TopCenter
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Hamza Tariq",
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "hamza.tariq@medibook.app",
                        color = TextSecondary,
                        fontSize = 15.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Student demo account",
                        color = TextSecondary,
                        fontSize = 14.sp
                    )
                }
            }
        }
        items(
            listOf(
                "My Appointments" to "Review your booked visits and schedule changes.",
                "Notifications" to "Manage reminders and doctor updates.",
                "Settings" to "Adjust theme, privacy and app preferences."
            )
        ) { entry ->
            InfoCard(
                title = entry.first,
                subtitle = entry.second
            )
        }
    }
}

@Composable
private fun FilterSheet(
    selectedFilter: String,
    onFilterSelected: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Text(
            text = "Filter Doctors",
            color = TextPrimary,
            fontWeight = FontWeight.Bold,
            fontSize = 24.sp
        )
        Spacer(modifier = Modifier.height(18.dp))
        MockData.filters.forEach { filter ->
            val selected = filter == selectedFilter
            val background by animateColorAsState(
                targetValue = if (selected) PrimaryBlue else CardBackground,
                label = "filter_bg"
            )
            val textColor by animateColorAsState(
                targetValue = if (selected) CardBackground else TextPrimary,
                label = "filter_text"
            )

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp)
                    .clickable { onFilterSelected(filter) },
                shape = RoundedCornerShape(18.dp),
                color = background,
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    if (selected) PrimaryBlue else BorderColor
                ),
                shadowElevation = if (selected) 4.dp else 0.dp
            ) {
                Text(
                    text = filter,
                    color = textColor,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
    }
}

@Composable
private fun InfoCard(
    title: String,
    subtitle: String,
    trailing: String? = null
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = CardBackground,
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = subtitle,
                    color = TextSecondary,
                    fontSize = 14.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (trailing != null) {
                Spacer(modifier = Modifier.size(10.dp))
                Text(
                    text = trailing,
                    color = PrimaryBlue,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp
                )
            }
        }
    }
}

private fun Set<String>.toggle(id: String): Set<String> {
    return if (id in this) this - id else this + id
}
