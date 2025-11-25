package ph.edu.comteq.thealphshotels

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.google.gson.Gson
import ph.edu.comteq.thealphshotels.ui.theme.ThealphshotelsTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ThealphshotelsTheme {
                AppNavigation()
            }
        }
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val bookings = remember { mutableStateOf(listOf<Booking>()) }
    
    NavHost(
        navController = navController,
        startDestination = "homepage"
    ) {
        composable("homepage") {
            Homepage(
                onHotelClick = { hotel ->
                    navController.navigate("hotel_detail/${hotel.hotel_id}/${hotel.hotel_name}")
                },
                onMyBookingsClick = {
                    navController.navigate("my_bookings")
                }
            )
        }
        composable("hotel_detail/{hotelId}/{hotelName}") { backStackEntry ->
            val hotelId = backStackEntry.arguments?.getString("hotelId")?.toIntOrNull() ?: 0
            val hotelName = backStackEntry.arguments?.getString("hotelName") ?: ""
            HotelDetailScreen(
                hotelId = hotelId,
                hotelName = hotelName,
                onBackClick = { navController.popBackStack() },
                onRoomClick = { room, hotelDetail ->
                    navController.navigate("booking_confirm/${hotelId}/${room.room_id}")
                }
            )
        }
        composable("booking_confirm/{hotelId}/{roomId}") { backStackEntry ->
            val hotelId = backStackEntry.arguments?.getString("hotelId")?.toIntOrNull() ?: 0
            val roomId = backStackEntry.arguments?.getString("roomId")?.toIntOrNull() ?: 0
            BookingConfirmWrapper(
                hotelId = hotelId,
                roomId = roomId,
                navController = navController,
                onBookingConfirmed = { booking ->
                    bookings.value = bookings.value + booking
                    // Navigate to My Bookings after successful booking
                    navController.navigate("my_bookings") {
                        // Clear back stack so user can't go back to booking confirm
                        popUpTo("homepage") { inclusive = false }
                    }
                }
            )
        }
        composable("my_bookings") {
            MyBookingsScreen(
                bookings = bookings.value,
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}

@Composable
fun Homepage(
    modifier: Modifier = Modifier,
    onHotelClick: (Hotel) -> Unit = {},
    onMyBookingsClick: () -> Unit = {}
) {
    val context = LocalContext.current
    var hotels by remember { mutableStateOf(emptyList<Hotel>()) }
    var searchText by remember { mutableStateOf("") }

    // Load json data
    LaunchedEffect(Unit) {
        try {
            val json = context.assets.open("hotels.json")
                .bufferedReader()
                .use { it.readText() }
            val gson = Gson()
            val hotelArray = gson.fromJson(json, Array<Hotel>::class.java)
            hotels = hotelArray.toList()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // Main container
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left side: title
            Text(
                text = "The Alp's Hotels",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
            Image(
                painter = painterResource(id = R.drawable.france_national_flag),
                contentDescription = "France Flag",
                modifier = Modifier.size(45.dp)
            )
            // Right side: user icon
            Spacer(modifier = Modifier.width(90.dp))
            Icon(
                imageVector = Icons.Outlined.Person,
                contentDescription = "User Icon",
                modifier = Modifier
                    .size(45.dp)
                    .clickable(onClick = onMyBookingsClick)
            )
        }

        // Search box
        OutlinedTextField(
            value = searchText,
            onValueChange = { searchText = it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            placeholder = { Text("Search...") },
            singleLine = true
        )

        // Hotel list
        LazyColumn(
            modifier = Modifier.fillMaxSize()
        ) {
            items(hotels) { hotel ->
                HotelCard(
                    hotel = hotel,
                    onClick = { onHotelClick(hotel) }
                )
            }
        }
    }
}

@Composable
fun HotelCard(
    hotel: Hotel,
    onClick: () -> Unit = {}
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Hotel Image
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data("file:///android_asset/${hotel.hotel_cover_image}")
                    .crossfade(true)
                    .build(),
                contentDescription = hotel.hotel_name,
                placeholder = painterResource(R.drawable.ic_launcher_background),
                modifier = Modifier
                    .size(120.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )
            // Hotel info
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 13.dp)
            ) {
                Text(
                    text = hotel.hotel_name,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "★".repeat(hotel.hotel_rating.toInt()),
                        fontSize = 16.sp,
                        color = Color(0xFFFFD700)
                    )
                }
                Text(
                    text = "${hotel.hotel_to_ski_distance} km from Alp's ski lift",
                    fontSize = 14.sp,
                    color = Color.Gray
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomepagePreview() {
    ThealphshotelsTheme {
        Homepage()
    }
}