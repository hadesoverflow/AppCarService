package com.group8.appcarservice.data.local;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Transaction;

import com.group8.appcarservice.data.local.db.entity.BookingEntity;
import com.group8.appcarservice.data.local.db.projection.BookingDetail;

import java.util.List;

@Dao
public interface BookingDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(BookingEntity booking);

    @Query("SELECT * FROM bookings WHERE id = :bookingId LIMIT 1")
    BookingEntity getById(long bookingId);

    @Transaction
    @Query("SELECT " +
            "bookings.id AS booking_id, bookings.carId AS booking_carId, bookings.renterId AS booking_renterId, bookings.ownerId AS booking_ownerId, " +
            "bookings.startDate AS booking_startDate, bookings.endDate AS booking_endDate, bookings.totalPrice AS booking_totalPrice, " +
            "bookings.pickupLocation AS booking_pickupLocation, bookings.dropoffLocation AS booking_dropoffLocation, bookings.status AS booking_status, " +
            "bookings.cancelReason AS booking_cancelReason, bookings.insuranceSelected AS booking_insuranceSelected, bookings.deliverySelected AS booking_deliverySelected, " +
            "bookings.driverRequired AS booking_driverRequired, bookings.createdAt AS booking_createdAt, bookings.updatedAt AS booking_updatedAt, " +
            "cars.id AS car_id, cars.ownerId AS car_ownerId, cars.name AS car_name, cars.brand AS car_brand, cars.description AS car_description, " +
            "cars.gearType AS car_gearType, cars.seats AS car_seats, cars.fuelType AS car_fuelType, cars.energyConsumption AS car_energyConsumption, " +
            "cars.location AS car_location, cars.price AS car_price, cars.imageUrl AS car_imageUrl, cars.status AS car_status, cars.driverRequired AS car_driverRequired, " +
            "cars.avgRating AS car_avgRating, cars.tripCount AS car_tripCount, cars.createdAt AS car_createdAt, " +
            "renter.id AS renter_id, renter.username AS renter_username, renter.email AS renter_email, renter.password AS renter_password, " +
            "renter.name AS renter_name, renter.phone AS renter_phone, renter.address AS renter_address, renter.gender AS renter_gender, " +
            "renter.birthdate AS renter_birthdate, renter.imageUrl AS renter_imageUrl, renter.role AS renter_role, renter.createdAt AS renter_createdAt, " +
            "owner.id AS owner_id, owner.username AS owner_username, owner.email AS owner_email, owner.password AS owner_password, " +
            "owner.name AS owner_name, owner.phone AS owner_phone, owner.address AS owner_address, owner.gender AS owner_gender, " +
            "owner.birthdate AS owner_birthdate, owner.imageUrl AS owner_imageUrl, owner.role AS owner_role, owner.createdAt AS owner_createdAt, " +
            "review.id AS review_id, review.carId AS review_car_id, review.bookingId AS review_booking_id, review.reviewerId AS review_reviewer_id, " +
            "review.name AS review_name, review.imageUrl AS review_image_url, review.rating AS review_rating, review.comment AS review_comment, review.createdAt AS review_created_at " +
            "FROM bookings " +
            "LEFT JOIN cars ON bookings.carId = cars.id " +
            "LEFT JOIN users AS renter ON bookings.renterId = renter.id " +
            "LEFT JOIN users AS owner ON bookings.ownerId = owner.id " +
            "LEFT JOIN reviews AS review ON bookings.id = review.bookingId " +
            "WHERE bookings.id = :bookingId LIMIT 1")
    BookingDetail getBookingDetail(long bookingId);

    @Transaction
    @Query("SELECT " +
            "bookings.id AS booking_id, bookings.carId AS booking_carId, bookings.renterId AS booking_renterId, bookings.ownerId AS booking_ownerId, " +
            "bookings.startDate AS booking_startDate, bookings.endDate AS booking_endDate, bookings.totalPrice AS booking_totalPrice, " +
            "bookings.pickupLocation AS booking_pickupLocation, bookings.dropoffLocation AS booking_dropoffLocation, bookings.status AS booking_status, " +
            "bookings.cancelReason AS booking_cancelReason, bookings.insuranceSelected AS booking_insuranceSelected, bookings.deliverySelected AS booking_deliverySelected, " +
            "bookings.driverRequired AS booking_driverRequired, bookings.createdAt AS booking_createdAt, bookings.updatedAt AS booking_updatedAt, " +
            "cars.id AS car_id, cars.ownerId AS car_ownerId, cars.name AS car_name, cars.brand AS car_brand, cars.description AS car_description, " +
            "cars.gearType AS car_gearType, cars.seats AS car_seats, cars.fuelType AS car_fuelType, cars.energyConsumption AS car_energyConsumption, " +
            "cars.location AS car_location, cars.price AS car_price, cars.imageUrl AS car_imageUrl, cars.status AS car_status, cars.driverRequired AS car_driverRequired, " +
            "cars.avgRating AS car_avgRating, cars.tripCount AS car_tripCount, cars.createdAt AS car_createdAt, " +
            "renter.id AS renter_id, renter.username AS renter_username, renter.email AS renter_email, renter.password AS renter_password, " +
            "renter.name AS renter_name, renter.phone AS renter_phone, renter.address AS renter_address, renter.gender AS renter_gender, " +
            "renter.birthdate AS renter_birthdate, renter.imageUrl AS renter_imageUrl, renter.role AS renter_role, renter.createdAt AS renter_createdAt, " +
            "owner.id AS owner_id, owner.username AS owner_username, owner.email AS owner_email, owner.password AS owner_password, " +
            "owner.name AS owner_name, owner.phone AS owner_phone, owner.address AS owner_address, owner.gender AS owner_gender, " +
            "owner.birthdate AS owner_birthdate, owner.imageUrl AS owner_imageUrl, owner.role AS owner_role, owner.createdAt AS owner_createdAt, " +
            "review.id AS review_id, review.carId AS review_car_id, review.bookingId AS review_booking_id, review.reviewerId AS review_reviewer_id, " +
            "review.name AS review_name, review.imageUrl AS review_image_url, review.rating AS review_rating, review.comment AS review_comment, review.createdAt AS review_created_at " +
            "FROM bookings " +
            "LEFT JOIN cars ON bookings.carId = cars.id " +
            "LEFT JOIN users AS renter ON bookings.renterId = renter.id " +
            "LEFT JOIN users AS owner ON bookings.ownerId = owner.id " +
            "LEFT JOIN reviews AS review ON bookings.id = review.bookingId " +
            "WHERE bookings.renterId = :userId ORDER BY bookings.createdAt DESC")
    List<BookingDetail> getBookingsForRenter(long userId);

    @Transaction
    @Query("SELECT " +
            "bookings.id AS booking_id, bookings.carId AS booking_carId, bookings.renterId AS booking_renterId, bookings.ownerId AS booking_ownerId, " +
            "bookings.startDate AS booking_startDate, bookings.endDate AS booking_endDate, bookings.totalPrice AS booking_totalPrice, " +
            "bookings.pickupLocation AS booking_pickupLocation, bookings.dropoffLocation AS booking_dropoffLocation, bookings.status AS booking_status, " +
            "bookings.cancelReason AS booking_cancelReason, bookings.insuranceSelected AS booking_insuranceSelected, bookings.deliverySelected AS booking_deliverySelected, " +
            "bookings.driverRequired AS booking_driverRequired, bookings.createdAt AS booking_createdAt, bookings.updatedAt AS booking_updatedAt, " +
            "cars.id AS car_id, cars.ownerId AS car_ownerId, cars.name AS car_name, cars.brand AS car_brand, cars.description AS car_description, " +
            "cars.gearType AS car_gearType, cars.seats AS car_seats, cars.fuelType AS car_fuelType, cars.energyConsumption AS car_energyConsumption, " +
            "cars.location AS car_location, cars.price AS car_price, cars.imageUrl AS car_imageUrl, cars.status AS car_status, cars.driverRequired AS car_driverRequired, " +
            "cars.avgRating AS car_avgRating, cars.tripCount AS car_tripCount, cars.createdAt AS car_createdAt, " +
            "renter.id AS renter_id, renter.username AS renter_username, renter.email AS renter_email, renter.password AS renter_password, " +
            "renter.name AS renter_name, renter.phone AS renter_phone, renter.address AS renter_address, renter.gender AS renter_gender, " +
            "renter.birthdate AS renter_birthdate, renter.imageUrl AS renter_imageUrl, renter.role AS renter_role, renter.createdAt AS renter_createdAt, " +
            "owner.id AS owner_id, owner.username AS owner_username, owner.email AS owner_email, owner.password AS owner_password, " +
            "owner.name AS owner_name, owner.phone AS owner_phone, owner.address AS owner_address, owner.gender AS owner_gender, " +
            "owner.birthdate AS owner_birthdate, owner.imageUrl AS owner_imageUrl, owner.role AS owner_role, owner.createdAt AS owner_createdAt, " +
            "review.id AS review_id, review.carId AS review_car_id, review.bookingId AS review_booking_id, review.reviewerId AS review_reviewer_id, " +
            "review.name AS review_name, review.imageUrl AS review_image_url, review.rating AS review_rating, review.comment AS review_comment, review.createdAt AS review_created_at " +
            "FROM bookings " +
            "LEFT JOIN cars ON bookings.carId = cars.id " +
            "LEFT JOIN users AS renter ON bookings.renterId = renter.id " +
            "LEFT JOIN users AS owner ON bookings.ownerId = owner.id " +
            "LEFT JOIN reviews AS review ON bookings.id = review.bookingId " +
            "WHERE bookings.ownerId = :userId ORDER BY bookings.createdAt DESC")
    List<BookingDetail> getBookingsForOwner(long userId);

    @Query("UPDATE bookings SET status = :status, cancelReason = :reason, updatedAt = :updatedAt WHERE id = :bookingId")
    void updateStatus(long bookingId, String status, String reason, String updatedAt);

    @Query("SELECT COUNT(*) FROM bookings WHERE carId = :carId")
    int countBookingsForCar(long carId);
}
