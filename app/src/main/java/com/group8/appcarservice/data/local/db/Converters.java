package com.group8.appcarservice.data.local.db;

import androidx.room.TypeConverter;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.Collections;
import java.util.List;

/**
 * Room type converters for non-primitive column types.
 */
public class Converters {
    private static final Gson gson = new Gson();
    private static final Type stringListType = new TypeToken<List<String>>() {}.getType();

    @TypeConverter
    public static List<String> fromStringList(String json) {
        if (json == null || json.isEmpty()) {
            return Collections.emptyList();
        }
        return gson.fromJson(json, stringListType);
    }

    @TypeConverter
    public static String toStringList(List<String> list) {
        if (list == null || list.isEmpty()) {
            return "";
        }
        return gson.toJson(list);
    }
}
