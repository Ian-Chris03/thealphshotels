package ph.edu.comteq.thealphshotels

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.foundation.clickable
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingConfirmScreen(
    hotelDetail: HotelDetail,
    room: Room,
    onBackClick: () -> Unit,
    onBookingConfirmed: (Booking) -> Unit
) {
    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var checkInDate by remember { mutableStateOf("") }
    var checkOutDate by remember { mutableStateOf("") }
    var adults by remember { mutableStateOf("2") }
    var children by remember { mutableStateOf("0") }
    var travelPurpose by remember { mutableStateOf("sightseeing") }
    var paymentMethod by remember { mutableStateOf("cash") }
    
    var showErrorDialog by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var showConfirmDialog by remember { mutableStateOf(false) }
    var showCheckInDatePicker by remember { mutableStateOf(false) }
    var showCheckOutDatePicker by remember { mutableStateOf(false) }
    
    val today = System.currentTimeMillis()
    val checkInDatePickerState = rememberDatePickerState(
        initialSelectedDateMillis = today
    )
    val checkOutDatePickerState = rememberDatePickerState(
        initialSelectedDateMillis = today
    )
    
    // Auto-calculate rooms based on guests
    val adultsInt = adults.toIntOrNull() ?: 0
    val childrenInt = children.toIntOrNull() ?: 0
    val rooms = BookingUtils.calculateRooms(adultsInt, childrenInt, room.room_total_number_of_guests)
    
    // Auto-calculate price
    val nights = DateUtils.calculateDaysBetween(checkInDate, checkOutDate)
    val isBusiness = travelPurpose == "business"
    val totalPrice = if (nights > 0 && checkInDate.isNotEmpty() && checkOutDate.isNotEmpty()) {
        BookingUtils.calculateTotalPrice(
            room.room_price_for_one_night,
            rooms,
            nights,
            isBusiness
        )
    } else {
        0.0
    }
    

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Booking Confirm") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Text(
                text = "You are going to reserve:",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 16.dp)
            )
            
            // Hotel name
            Text(
                text = hotelDetail.hotel_name,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 12.dp)
            )
            
            // Room details card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                shape = RoundedCornerShape(8.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Text(
                        text = room.room_type,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    Text(
                        text = "Bed: ${room.room_bed_type}",
                        fontSize = 14.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                    Text(
                        text = "Total number of guests: ${room.room_total_number_of_guests}",
                        fontSize = 14.sp,
                        color = Color.Gray
                    )
                }
            }
            
            // Price per night
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.End
            ) {
                Text(
                    text = "€ ${room.room_price_for_one_night}",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            
            // Form section
            Text(
                text = "Form",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 12.dp)
            )
            
            // Name inputs
            OutlinedTextField(
                value = firstName,
                onValueChange = { firstName = it },
                label = { Text("First Name") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                singleLine = true
            )
            
            OutlinedTextField(
                value = lastName,
                onValueChange = { lastName = it },
                label = { Text("Last Name") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                singleLine = true
            )
            
            // Date inputs
            OutlinedTextField(
                value = checkInDate,
                onValueChange = { },
                label = { Text("Check-in date") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
                    .clickable { showCheckInDatePicker = true },
                singleLine = true,
                readOnly = true,
                placeholder = { Text("Click to select date") }
            )
            
            OutlinedTextField(
                value = checkOutDate,
                onValueChange = { },
                label = { Text("Check-out date") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
                    .clickable { showCheckOutDatePicker = true },
                singleLine = true,
                readOnly = true,
                placeholder = { Text("Click to select date") }
            )
            
            // Room type display
            Text(
                text = "Room type: ${room.room_type}",
                fontSize = 14.sp,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            
            // Occupancy inputs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween
            ) {
                OutlinedTextField(
                    value = adults,
                    onValueChange = { adults = it },
                    label = { Text("Adults") },
                    modifier = Modifier.width(100.dp),
                    singleLine = true
                )
                OutlinedTextField(
                    value = children,
                    onValueChange = { children = it },
                    label = { Text("Children") },
                    modifier = Modifier.width(100.dp),
                    singleLine = true
                )
                OutlinedTextField(
                    value = rooms.toString(),
                    onValueChange = { },
                    label = { Text("Room") },
                    modifier = Modifier.width(100.dp),
                    singleLine = true,
                    enabled = false,
                    readOnly = true
                )
            }
            
            // Travel purpose
            Text(
                text = "Travel for business?",
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 4.dp)
            ) {
                RadioButton(
                    selected = travelPurpose == "sightseeing",
                    onClick = { travelPurpose = "sightseeing" },
                    colors = RadioButtonDefaults.colors(
                        selectedColor = MaterialTheme.colorScheme.primary
                    )
                )
                Text("For sightseeing")
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 16.dp)
            ) {
                RadioButton(
                    selected = travelPurpose == "business",
                    onClick = { travelPurpose = "business" },
                    colors = RadioButtonDefaults.colors(
                        selectedColor = MaterialTheme.colorScheme.primary
                    )
                )
                Text("For business with a meeting room")
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "+ € 150",
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }
            
            // Payment method
            Text(
                text = "Which way to pay?",
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 4.dp)
            ) {
                RadioButton(
                    selected = paymentMethod == "cash",
                    onClick = { paymentMethod = "cash" },
                    colors = RadioButtonDefaults.colors(
                        selectedColor = MaterialTheme.colorScheme.primary
                    )
                )
                Text("Cash")
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 4.dp)
            ) {
                RadioButton(
                    selected = paymentMethod == "credit_card",
                    onClick = { paymentMethod = "credit_card" },
                    colors = RadioButtonDefaults.colors(
                        selectedColor = MaterialTheme.colorScheme.primary
                    )
                )
                Text("Credit card")
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 24.dp)
            ) {
                RadioButton(
                    selected = paymentMethod == "e_pay",
                    onClick = { paymentMethod = "e_pay" },
                    colors = RadioButtonDefaults.colors(
                        selectedColor = MaterialTheme.colorScheme.primary
                    )
                )
                Text("E-Pay")
            }
            
            // Total price
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.End
            ) {
                Text(
                    text = "€ ${String.format("%.2f", totalPrice)}",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            
            // Book now button
            Button(
                onClick = {
                    // Validate inputs
                    when {
                        firstName.isBlank() -> {
                            errorMessage = "Please enter your first name"
                            showErrorDialog = true
                        }
                        lastName.isBlank() -> {
                            errorMessage = "Please enter your last name"
                            showErrorDialog = true
                        }
                        checkInDate.isBlank() || !DateUtils.isValidDate(checkInDate) -> {
                            errorMessage = "Please select a check-in date"
                            showErrorDialog = true
                        }
                        checkOutDate.isBlank() || !DateUtils.isValidDate(checkOutDate) -> {
                            errorMessage = "Please select a check-out date"
                            showErrorDialog = true
                        }
                        nights <= 0 -> {
                            errorMessage = "Check-out date must be after check-in date"
                            showErrorDialog = true
                        }
                        adultsInt <= 0 -> {
                            errorMessage = "Please enter at least 1 adult"
                            showErrorDialog = true
                        }
                        childrenInt < 0 -> {
                            errorMessage = "Number of children cannot be negative"
                            showErrorDialog = true
                        }
                        totalPrice <= 0 -> {
                            errorMessage = "Invalid booking details"
                            showErrorDialog = true
                        }
                        else -> {
                            showConfirmDialog = true
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = "Book now",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
    
    // Error dialog
    if (showErrorDialog) {
        AlertDialog(
            onDismissRequest = { showErrorDialog = false },
            title = { Text("Error") },
            text = { Text(errorMessage) },
            confirmButton = {
                TextButton(onClick = { showErrorDialog = false }) {
                    Text("OK")
                }
            }
        )
    }
    
    // Confirmation dialog
    if (showConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showConfirmDialog = false },
            title = { Text("Confirm Booking") },
            text = { Text("Are you going to book this room?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showConfirmDialog = false
                        val booking = Booking(
                            booking_id = UUID.randomUUID().toString(),
                            hotel_id = hotelDetail.hotel_id,
                            hotel_name = hotelDetail.hotel_name,
                            room_id = room.room_id,
                            room_type = room.room_type,
                            room_bed_type = room.room_bed_type,
                            first_name = firstName,
                            last_name = lastName,
                            check_in_date = checkInDate,
                            check_out_date = checkOutDate,
                            adults = adultsInt,
                            children = childrenInt,
                            rooms = rooms,
                            travel_purpose = travelPurpose,
                            payment_method = paymentMethod,
                            total_price = totalPrice,
                            booking_date = DateUtils.getCurrentDateString()
                        )
                        onBookingConfirmed(booking)
                    }
                ) {
                    Text("Yes")
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmDialog = false }) {
                    Text("No")
                }
            }
        )
    }
    
    // Check-in date picker
    if (showCheckInDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showCheckInDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        checkInDatePickerState.selectedDateMillis?.let { millis ->
                            // Validate that date is not in the past
                            if (millis >= today) {
                                val dateFormat = SimpleDateFormat("EEE, MMM dd, yyyy", Locale.ENGLISH)
                                checkInDate = dateFormat.format(Date(millis))
                                // Reset check-out date if it's before the new check-in date
                                if (checkOutDate.isNotEmpty()) {
                                    try {
                                        val outFormat = SimpleDateFormat("EEE, MMM dd, yyyy", Locale.ENGLISH)
                                        val outDate = outFormat.parse(checkOutDate)
                                        if (outDate != null && outDate.time < millis) {
                                            checkOutDate = ""
                                        }
                                    } catch (e: Exception) {
                                        // Ignore
                                    }
                                }
                                showCheckInDatePicker = false
                            } else {
                                errorMessage = "Check-in date cannot be in the past"
                                showErrorDialog = true
                            }
                        } ?: run {
                            errorMessage = "Please select a check-in date"
                            showErrorDialog = true
                        }
                    }
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCheckInDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = checkInDatePickerState)
        }
    }
    
    // Check-out date picker
    if (showCheckOutDatePicker) {
        // Set minimum date to check-in date if available, otherwise today
        val minDate = if (checkInDate.isNotEmpty()) {
            try {
                val dateFormat = SimpleDateFormat("EEE, MMM dd, yyyy", Locale.ENGLISH)
                dateFormat.parse(checkInDate)?.time ?: today
            } catch (e: Exception) {
                today
            }
        } else {
            today
        }
        
        DatePickerDialog(
            onDismissRequest = { showCheckOutDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        checkOutDatePickerState.selectedDateMillis?.let { millis ->
                            // Validate that check-out date is after check-in date
                            if (checkInDate.isNotEmpty()) {
                                try {
                                    val dateFormat = SimpleDateFormat("EEE, MMM dd, yyyy", Locale.ENGLISH)
                                    val checkInMillis = dateFormat.parse(checkInDate)?.time
                                    if (checkInMillis != null && millis > checkInMillis) {
                                        checkOutDate = dateFormat.format(Date(millis))
                                        showCheckOutDatePicker = false
                                    } else {
                                        errorMessage = "Check-out date must be after check-in date"
                                        showErrorDialog = true
                                    }
                                } catch (e: Exception) {
                                    errorMessage = "Invalid date format"
                                    showErrorDialog = true
                                }
                            } else {
                                // If no check-in date, just validate it's not in the past
                                if (millis >= today) {
                                    val dateFormat = SimpleDateFormat("EEE, MMM dd, yyyy", Locale.ENGLISH)
                                    checkOutDate = dateFormat.format(Date(millis))
                                    showCheckOutDatePicker = false
                                } else {
                                    errorMessage = "Check-out date cannot be in the past"
                                    showErrorDialog = true
                                }
                            }
                        } ?: run {
                            errorMessage = "Please select a check-out date"
                            showErrorDialog = true
                        }
                    }
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCheckOutDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = checkOutDatePickerState)
        }
    }
}

