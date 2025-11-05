package com.group8.appcarservice.data.local;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Transaction;
import androidx.room.Update;

import com.group8.appcarservice.data.local.db.entity.CarEntity;
import com.group8.appcarservice.data.local.db.projection.CarWithOwner;

import java.util.List;

@Dao
public interface CarDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(CarEntity car);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    List<Long> insertAll(List<CarEntity> cars);

    @Update
    void update(CarEntity car);

    @Query("SELECT * FROM cars WHERE id = :carId LIMIT 1")
    CarEntity getById(long carId);

    @Query("SELECT * FROM cars ORDER BY createdAt DESC")
    List<CarEntity> getAll();

    @Query("SELECT * FROM cars WHERE ownerId = :ownerId ORDER BY createdAt DESC")
    List<CarEntity> getByOwner(long ownerId);

    @Transaction
    @Query("SELECT cars.*, users.name AS ownerName, users.imageUrl AS ownerImageUrl " +
            "FROM cars LEFT JOIN users ON cars.ownerId = users.id " +
            "WHERE cars.id = :carId LIMIT 1")
    CarWithOwner getCarWithOwner(long carId);

    @Query("SELECT * FROM cars WHERE " +
            "(:location IS NULL OR location LIKE '%' || :location || '%') AND " +
            "(:brand IS NULL OR brand = :brand) AND " +
            "(:seats IS NULL OR seats = :seats) AND " +
            "(:gearType IS NULL OR gearType = :gearType) AND " +
            "(:fuelType IS NULL OR fuelType = :fuelType) AND " +
            "(:driverRequired IS NULL OR driverRequired = :driverRequired) AND " +
            "(:priceFrom IS NULL OR price >= :priceFrom) AND " +
            "(:priceTo IS NULL OR price <= :priceTo)")
    List<CarEntity> search(String location,
                           String brand,
                           Integer seats,
                           String gearType,
                           String fuelType,
                           Boolean driverRequired,
                           Double priceFrom,
                           Double priceTo);
}
