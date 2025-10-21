package ph.edu.comteq.thealphshotels

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.android.volley.toolbox.ImageRequest
import com.google.gson.Gson
import ph.edu.comteq.thealphshotels.ui.theme.ThealphshotelsTheme

// -------------------------
// Data Class
// -------------------------
data class Hotel(
    val hotel_id: Int,
    val hotel_name: String,
    val hotel_rating: Double,
    val hotel_to_ski_distance: Double,
    val hotel_cover_image: String
)

// -------------------------
// Main Activity
// -------------------------
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ThealphshotelsTheme {
                Surface(color = Color(0xFFF8F8F8)) {
                    Homepage()
                }
            }
        }
    }
}

// -------------------------
// Home Page Layout
// -------------------------
@Composable
fun Homepage() {
    val context = LocalContext.current
    var hotels by remember { mutableStateOf(emptyList<Hotel>()) }
    var searchText by remember { mutableStateOf("") }

    // Load hotels.json
    LaunchedEffect(Unit) {
        try {
            val json = context.assets.open("hotels.json").bufferedReader().use { it.readText() }
            hotels = Gson().fromJson(json, Array<Hotel>::class.java).toList()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    val filteredHotels = hotels.filter {
        it.hotel_name.contains(searchText, ignoreCase = true)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F6FA))
            .padding(16.dp)
    ) {
        // ---------- Header ----------
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Alps Hotel",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                Spacer(modifier = Modifier.width(8.dp))
                Image(
                    painter = painterResource(id = R.drawable.france_national_flag),
                    contentDescription = "France Flag",
                    modifier = Modifier.size(36.dp)
                )
            }

            Icon(
                imageVector = Icons.Outlined.Person,
                contentDescription = "Account",
                modifier = Modifier
                    .size(32.dp)
                    .clickable {
                        val intent = Intent(context, AboutActivity::class.java)
                        context.startActivity(intent)
                    }
            )
        }

        // ---------- Search Bar ----------
        OutlinedTextField(
            value = searchText,
            onValueChange = { searchText = it },
            placeholder = { Text("Search...") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            singleLine = true
        )

        // ---------- Hotel List ----------
        LazyColumn(
            modifier = Modifier.fillMaxSize()
        ) {
            items(filteredHotels) { hotel ->
                HotelCard(hotel)
            }
        }
    }
}

// -------------------------
// Hotel Card
// -------------------------
@Composable
fun HotelCard(hotel: Hotel) {
    val context = LocalContext.current

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clickable {
                val intent = Intent(context, HotelDetailsActivity::class.java)
                intent.putExtra("hotel_id", hotel.hotel_id)
                context.startActivity(intent)
            },
        colors = CardDefaults.cardColors(containerColor = Color(0xFFEFF1F5)),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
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
                    .size(90.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )

            // Hotel Details
            Column(
                modifier = Modifier
                    .padding(start = 12.dp)
                    .weight(1f)
            ) {
                Text(
                    text = hotel.hotel_name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = Color(0xFF1C1C1C),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = "${hotel.hotel_rating} ★★★★★".take(8),
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF1C1C1C),
                    fontSize = 15.sp
                )

                Text(
                    text = "${hotel.hotel_to_ski_distance} km to ski lift",
                    fontSize = 14.sp,
                    color = Color.Gray
                )
            }
        }
    }
}

@Composable
fun AsyncImage(
    model: build,
    contentDescription: String,
    placeholder: Painter,
    modifier: Modifier,
    contentScale: ContentScale
) {
    TODO("Not yet implemented")
}
