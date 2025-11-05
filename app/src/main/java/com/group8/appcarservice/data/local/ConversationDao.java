package com.group8.appcarservice.data.local;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.group8.appcarservice.data.local.db.entity.ConversationEntity;

import java.util.List;

@Dao
public interface ConversationDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(ConversationEntity conversation);

    @Query("SELECT * FROM conversations WHERE id = :conversationId LIMIT 1")
    ConversationEntity getById(long conversationId);

    @Query("SELECT * FROM conversations WHERE userOneId = :userId OR userTwoId = :userId ORDER BY lastMessageTimestamp DESC")
    List<ConversationEntity> getForUser(long userId);
}
