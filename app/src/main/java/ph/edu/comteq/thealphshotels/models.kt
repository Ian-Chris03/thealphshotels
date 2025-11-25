package ph.edu.comteq.thealphshotels

data class Room(
    val room_id: Int,
    val room_type: String,
    val room_bed_type: String,
    val room_total_number_of_guests: Int,
    val room_features: List<String>,
    val room_price_for_one_night: Int
)

data class HotelDetail(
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

data class Booking(
    val booking_id: String = "",
    val hotel_id: Int,
    val hotel_name: String,
    val room_id: Int,
    val room_type: String,
    val room_bed_type: String,
    val first_name: String,
    val last_name: String,
    val check_in_date: String,
    val check_out_date: String,
    val adults: Int,
    val children: Int,
    val rooms: Int,
    val travel_purpose: String, // "sightseeing" or "business"
    val payment_method: String, // "cash", "credit_card", "e_pay"
    val total_price: Double,
    val booking_date: String = ""
)

