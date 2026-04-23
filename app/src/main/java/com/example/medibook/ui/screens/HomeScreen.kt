package com.example.medibook.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.medibook.R
import com.example.medibook.data.Doctor
import com.example.medibook.data.MockData
import com.example.medibook.ui.components.DoctorImage
import com.example.medibook.ui.components.DoctorCard
import com.example.medibook.ui.components.ServiceCard
import com.example.medibook.ui.theme.CardBackground
import com.example.medibook.ui.theme.PrimaryBlue
import com.example.medibook.ui.theme.ScreenBackground
import com.example.medibook.ui.theme.TextPrimary
import com.example.medibook.ui.theme.TextSecondary

@Composable
fun HomeScreen(
    doctors: List<Doctor>,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    onFilterClick: () -> Unit,
    onDoctorClick: (Doctor) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ScreenBackground)
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                DoctorImage(
                    imageRes = R.drawable.hamza,
                    modifier = Modifier.size(48.dp)
                )
                Spacer(modifier = Modifier.weight(1f))
                CircleIconButton(iconRes = R.drawable.bell, size = 22.dp)
            }
        }

        item {
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = "Hello ",
                    color = TextPrimary,
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Hamza !",
                    color = TextSecondary,
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Light
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SearchBar(
                    query = searchQuery,
                    onQueryChange = onSearchChange,
                    modifier = Modifier.weight(1f)
                )
                CircleIconButton(
                    iconRes = R.drawable.filters,
                    size = 28.dp,
                    onClick = onFilterClick
                )
            }
        }

        item {
            SectionTitle(title = "Services", action = "See all")
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MockData.services.forEach { service ->
                    ServiceCard(
                        item = service,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        item {
            SectionTitle(title = "Top Doctors")
        }

        if (doctors.isEmpty()) {
            item {
                EmptyDoctorsState()
            }
        } else {
            items(doctors) { doctor ->
                DoctorCard(doctor = doctor, onClick = { onDoctorClick(doctor) })
            }
        }

        item {
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun SectionTitle(
    title: String,
    action: String? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
            Text(
                text = title,
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 26.sp
            )
        if (action != null) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(PrimaryBlue)
                    .padding(start = 14.dp, end = 10.dp, top = 6.dp, bottom = 6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = action, color = CardBackground, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.size(3.dp))
                    Image(
                        painter = painterResource(R.drawable.corner_right),
                        contentDescription = null,
                        modifier = Modifier.size(13.dp),
                        colorFilter = ColorFilter.tint(CardBackground)
                    )
                }
            }
        }
    }
}

@Composable
private fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(R.drawable.loupe),
                contentDescription = null
            )
            Spacer(modifier = Modifier.size(12.dp))
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                textStyle = androidx.compose.ui.text.TextStyle(
                    color = TextPrimary,
                    fontSize = 15.sp
                ),
                cursorBrush = SolidColor(TextPrimary),
                decorationBox = { innerTextField ->
                    if (query.isBlank()) {
                        Text(text = "Search", color = TextSecondary, fontSize = 15.sp)
                    }
                    innerTextField()
                }
            )
        }
    }
}

@Composable
private fun CircleIconButton(
    iconRes: Int,
    size: androidx.compose.ui.unit.Dp,
    onClick: (() -> Unit)? = null
) {
    Box(
        modifier = Modifier
            .size(42.dp)
            .clip(CircleShape)
            .background(CardBackground)
            .then(
                if (onClick != null) {
                    Modifier.clickable(onClick = onClick)
                } else {
                    Modifier
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(iconRes),
            contentDescription = null,
            modifier = Modifier.size(size)
        )
    }
}

@Composable
private fun EmptyDoctorsState() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "No doctors found",
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Try another search or filter.",
                color = TextSecondary,
                fontSize = 14.sp
            )
        }
    }
}
