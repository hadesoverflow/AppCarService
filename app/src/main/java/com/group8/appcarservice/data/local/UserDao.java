package com.group8.appcarservice.data.local;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.group8.appcarservice.data.local.db.entity.UserEntity;

@Dao
public interface UserDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    long insert(UserEntity user);

    @Update
    void update(UserEntity user);

    @Query("SELECT * FROM users WHERE username = :username LIMIT 1")
    UserEntity findByUsername(String username);

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    UserEntity findByEmail(String email);

    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    UserEntity getById(long userId);

    @Query("SELECT COUNT(*) FROM users")
    int countUsers();

    @Query("SELECT * FROM users WHERE " +
            "(LOWER(name) LIKE '%' || LOWER(:keyword) || '%' OR " +
            "LOWER(username) LIKE '%' || LOWER(:keyword) || '%' OR " +
            "LOWER(email) LIKE '%' || LOWER(:keyword) || '%') AND id != :excludeUserId " +
            "ORDER BY name ASC")
    java.util.List<UserEntity> searchUsers(String keyword, long excludeUserId);
}
