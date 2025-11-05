package com.group8.appcarservice.data.local.db.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "conversations")
public class ConversationEntity {
    @PrimaryKey(autoGenerate = true)
    private long id;

    private long userOneId;

    private long userTwoId;

    private String lastMessageContent;

    private String lastMessageTimestamp;

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getUserOneId() {
        return userOneId;
    }

    public void setUserOneId(long userOneId) {
        this.userOneId = userOneId;
    }

    public long getUserTwoId() {
        return userTwoId;
    }

    public void setUserTwoId(long userTwoId) {
        this.userTwoId = userTwoId;
    }

    public String getLastMessageContent() {
        return lastMessageContent;
    }

    public void setLastMessageContent(String lastMessageContent) {
        this.lastMessageContent = lastMessageContent;
    }

    public String getLastMessageTimestamp() {
        return lastMessageTimestamp;
    }

    public void setLastMessageTimestamp(String lastMessageTimestamp) {
        this.lastMessageTimestamp = lastMessageTimestamp;
    }
}
