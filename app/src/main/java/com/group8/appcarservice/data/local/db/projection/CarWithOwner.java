package com.group8.appcarservice.data.local.db.projection;

import androidx.room.Embedded;

import com.group8.appcarservice.data.local.db.entity.CarEntity;
import com.group8.appcarservice.data.local.db.entity.UserEntity;

public class CarWithOwner {
    @Embedded
    private CarEntity car;
    @Embedded(prefix = "owner_")
    private UserEntity owner;
    private String ownerName;
    private String ownerImageUrl;

    public CarEntity getCar() {
        return car;
    }

    public void setCar(CarEntity car) {
        this.car = car;
    }

    public UserEntity getOwner() {
        return owner;
    }

    public void setOwner(UserEntity owner) {
        this.owner = owner;
    }

    public String getOwnerName() {
        if (owner != null) {
            return owner.getName();
        }
        return ownerName;
    }

    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
    }

    public String getOwnerImageUrl() {
        if (owner != null) {
            return owner.getImageUrl();
        }
        return ownerImageUrl;
    }

    public void setOwnerImageUrl(String ownerImageUrl) {
        this.ownerImageUrl = ownerImageUrl;
    }
}
