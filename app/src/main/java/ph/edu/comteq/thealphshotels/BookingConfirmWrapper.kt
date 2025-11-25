package ph.edu.comteq.thealphshotels

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.google.gson.Gson

@Composable
fun BookingConfirmWrapper(
    hotelId: Int,
    roomId: Int,
    navController: androidx.navigation.NavHostController,
    onBookingConfirmed: (Booking) -> Unit
) {
    val context = LocalContext.current
    var hotelDetail by remember { mutableStateOf<HotelDetail?>(null) }
    var room by remember { mutableStateOf<Room?>(null) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(hotelId, roomId) {
        try {
            val fileName = "hotels_details.$hotelId.json"
            val json = context.assets.open(fileName)
                .bufferedReader()
                .use { it.readText() }
            val gson = Gson()
            hotelDetail = gson.fromJson(json, HotelDetail::class.java)
            // Find the specific room by room_id
            room = hotelDetail?.rooms?.find { it.room_id == roomId }
            isLoading = false
        } catch (e: Exception) {
            e.printStackTrace()
            isLoading = false
        }
    }

    if (isLoading || hotelDetail == null || room == null) {
        // Show loading or error
        return
    }

    BookingConfirmScreen(
        hotelDetail = hotelDetail!!,
        room = room!!,
        onBackClick = { navController.popBackStack() },
        onBookingConfirmed = onBookingConfirmed
    )
}

