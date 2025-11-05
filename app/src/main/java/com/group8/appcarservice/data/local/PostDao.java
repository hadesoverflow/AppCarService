package com.group8.appcarservice.data.local;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.group8.appcarservice.data.local.db.entity.PostEntity;

import java.util.List;

@Dao
public interface PostDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(PostEntity post);

    @Query("SELECT * FROM posts ORDER BY createdAt DESC")
    List<PostEntity> getAll();

    @Query("SELECT * FROM posts WHERE ownerId = :ownerId ORDER BY createdAt DESC")
    List<PostEntity> getByOwner(long ownerId);
}
