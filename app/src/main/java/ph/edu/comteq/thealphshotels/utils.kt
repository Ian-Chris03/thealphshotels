package ph.edu.comteq.thealphshotels

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object DateUtils {
    private val displayFormat = SimpleDateFormat("EEE, MMM dd, yyyy", Locale.ENGLISH)
    private val slashFormat = SimpleDateFormat("MM/dd/yyyy", Locale.ENGLISH)
    private val dashFormat = SimpleDateFormat("MM-dd-yyyy", Locale.ENGLISH)
    private val monthFormat = SimpleDateFormat("MMM dd yyyy", Locale.ENGLISH)

    fun parseDate(input: String): String? {
        return try {
            val date = when {
                input.contains("/") -> slashFormat.parse(input)
                input.contains("-") -> dashFormat.parse(input)
                else -> monthFormat.parse(input)
            }
            date?.let { displayFormat.format(it) }
        } catch (e: Exception) {
            null
        }
    }

    fun calculateDaysBetween(checkIn: String, checkOut: String): Int {
        return try {
            val inDate = displayFormat.parse(checkIn)
            val outDate = displayFormat.parse(checkOut)
            if (inDate != null && outDate != null) {
                val diff = outDate.time - inDate.time
                (diff / (1000 * 60 * 60 * 24)).toInt()
            } else {
                0
            }
        } catch (e: Exception) {
            0
        }
    }

    fun isValidDate(dateString: String): Boolean {
        if (dateString.isBlank()) return false
        
        // First check if it's already in display format (from date picker)
        try {
            val parsed = displayFormat.parse(dateString)
            if (parsed != null) return true
        } catch (e: Exception) {
            // Continue to try other formats
        }
        
        // Try parsing other formats (09/10/2024, 09-10-2024, Sep 10 2024)
        return parseDate(dateString) != null
    }

    fun getCurrentDateString(): String {
        return displayFormat.format(Date())
    }
}

object BookingUtils {
    fun calculateRooms(adults: Int, children: Int, maxGuestsPerRoom: Int): Int {
        val totalGuests = adults + children
        return if (totalGuests <= 0) 1 else (totalGuests + maxGuestsPerRoom - 1) / maxGuestsPerRoom
    }

    fun calculateTotalPrice(
        roomPricePerNight: Int,
        numberOfRooms: Int,
        numberOfNights: Int,
        isBusiness: Boolean
    ): Double {
        val basePrice = roomPricePerNight * numberOfRooms * numberOfNights
        val businessFee = if (isBusiness) 150.0 else 0.0
        return basePrice + businessFee
    }
}

