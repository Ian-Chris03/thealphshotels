package ph.edu.comteq.thealphshotels

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.gson.Gson
import ph.edu.comteq.thealphshotels.ui.theme.ThealphshotelsTheme
import java.io.IOException

// ---------- Data Models ---------- //

data class HotelDetails(
    val hotel_id: Int,
    val hotel_name: String,
    val guest_reviews: GuestReviews,
    val rooms: List<Room>
)

data class GuestReviews(
    val ratings_categories: List<Map<String, Double>>,
    val reviews_objects: List<Review>
)

data class Review(
    val username: String,
    val country: String,
    val review_text: String
)

data class Room(
    val room_id: Int,
    val room_type: String,
    val room_bed_type: String,
    val room_total_number_of_guests: Int,
    val room_features: List<String>,
    val room_price_for_one_night: Int
)

// ---------- Activity ---------- //

class HotelDetailsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val hotelId = intent.getIntExtra("hotel_id", 0)

        setContent {
            ThealphshotelsTheme {
                HotelDetailsScreen(hotelId = hotelId, onBackClick = { finish() })
            }
        }
    }
}

// ---------- Main Screen ---------- //

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HotelDetailsScreen(hotelId: Int, onBackClick: () -> Unit) {
    val context = LocalContext.current
    var hotelDetails by remember { mutableStateOf<HotelDetails?>(null) }

    // Load details JSON dynamically
    LaunchedEffect(hotelId) {
        try {
            val fileName = "details_${hotelId}.json"
            val json = context.assets.open(fileName).bufferedReader().use { it.readText() }
            hotelDetails = Gson().fromJson(json, HotelDetails::class.java)
        } catch (e: IOException) {
            e.printStackTrace()
        }
    }

    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Guest Reviews", "Room Selection")

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = R.drawable.france_national_flag),
                            contentDescription = "Logo",
                            modifier = Modifier
                                .size(32.dp)
                                .padding(end = 8.dp)
                        )
                        Text(
                            text = "The Alp's Hotels",
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { onBackClick() }) {
                        Icon(
                            painter = painterResource(id = android.R.drawable.ic_media_previous),
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { padding ->
        hotelDetails?.let { hotel ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFFF5F5F5))
                    .padding(padding)
            ) {
                Text(
                    text = hotel.hotel_name,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(16.dp)
                )

                TabRow(selectedTabIndex = selectedTab) {
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            text = { Text(title) }
                        )
                    }
                }

                when (selectedTab) {
                    0 -> GuestReviewsTab(hotel.guest_reviews)
                    1 -> RoomSelectionTab(hotel.rooms)
                }
            }
        } ?: Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
    }
}

// ---------- Guest Reviews Tab ---------- //

@Composable
fun GuestReviewsTab(guestReviews: GuestReviews) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text("Ratings", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))

        guestReviews.ratings_categories.forEach { map ->
            val title = map.keys.first()
            val rating = map.values.first()
            RatingBar(title, rating)
        }

        Spacer(Modifier.height(16.dp))
        Text("Guest Reviews", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))

        LazyRow {
            items(guestReviews.reviews_objects) { review ->
                ReviewCard(review)
            }
        }
    }
}

@Composable
fun RatingBar(label: String, value: Double) {
    Column(Modifier.padding(vertical = 4.dp)) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(label)
            Text(value.toString(), fontWeight = FontWeight.Bold)
        }
        LinearProgressIndicator(
            progress = (value / 10).toFloat(),
            color = Color(0xFF1976D2),
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
        )
    }
}

@Composable
fun ReviewCard(review: Review) {
    Card(
        modifier = Modifier
            .width(280.dp)
            .padding(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(Modifier.padding(12.dp)) {
            // Avatar
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF1976D2)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = review.username.first().toString(),
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(review.username, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Text(review.country, color = Color.Gray, fontSize = 14.sp)
            Spacer(Modifier.height(8.dp))
            Text(review.review_text, fontSize = 15.sp)
        }
    }
}

// ---------- Room Selection Tab ---------- //

@Composable
fun RoomSelectionTab(rooms: List<Room>) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        items(rooms) { room ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column(Modifier.padding(12.dp)) {
                    Text(room.room_type, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    Text(room.room_bed_type, color = Color.Gray)
                    Text("Guests: ${room.room_total_number_of_guests}", color = Color.Gray)
                    Spacer(Modifier.height(6.dp))
                    Text("Features:", fontWeight = FontWeight.Bold)
                    room.room_features.forEach {
                        Text("• $it", fontSize = 14.sp)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "₱${room.room_price_for_one_night}/night",
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1976D2),
                        fontSize = 16.sp
                    )
                }
            }
        }
    }
}
