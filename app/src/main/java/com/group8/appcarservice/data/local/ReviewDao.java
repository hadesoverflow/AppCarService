package com.group8.appcarservice.data.local;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.group8.appcarservice.data.local.db.entity.ReviewEntity;

import java.util.List;

@Dao
public interface ReviewDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(ReviewEntity review);

    @Update
    void update(ReviewEntity review);

    @Delete
    void delete(ReviewEntity review);

    @Query("SELECT * FROM reviews WHERE carId = :carId ORDER BY createdAt DESC")
    List<ReviewEntity> getReviewsForCar(long carId);

    @Query("SELECT * FROM reviews WHERE bookingId = :bookingId LIMIT 1")
    ReviewEntity getByBooking(long bookingId);

    @Query("SELECT * FROM reviews WHERE id = :reviewId LIMIT 1")
    ReviewEntity getById(long reviewId);
}
