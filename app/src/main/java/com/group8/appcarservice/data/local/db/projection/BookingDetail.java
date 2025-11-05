package com.group8.appcarservice.data.local.db.projection;

import androidx.room.Embedded;

import com.group8.appcarservice.data.local.db.entity.BookingEntity;
import com.group8.appcarservice.data.local.db.entity.CarEntity;
import com.group8.appcarservice.data.local.db.entity.ReviewEntity;
import com.group8.appcarservice.data.local.db.entity.UserEntity;

public class BookingDetail {
    @Embedded(prefix = "booking_")
    private BookingEntity booking;
    @Embedded(prefix = "car_")
    private CarEntity car;
    @Embedded(prefix = "renter_")
    private UserEntity renter;
    @Embedded(prefix = "owner_")
    private UserEntity owner;
    @Embedded(prefix = "review_")
    private ReviewEntity review;

    public BookingEntity getBooking() {
        return booking;
    }
    public void setBooking(BookingEntity booking) {
        this.booking = booking;
    }
    public CarEntity getCar() {
        return car;
    }
    public void setCar(CarEntity car) {
        this.car = car;
    }
    public UserEntity getRenter() {
        return renter;
    }
    public void setRenter(UserEntity renter) {
        this.renter = renter;
    }
    public UserEntity getOwner() {
        return owner;
    }
    public void setOwner(UserEntity owner) {
        this.owner = owner;
    }
    public ReviewEntity getReview() {
        return review;
    }
    public void setReview(ReviewEntity review) {
        this.review = review;
    }
}
