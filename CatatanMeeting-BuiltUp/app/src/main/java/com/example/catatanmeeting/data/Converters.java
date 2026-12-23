package com.example.catatanmeeting.data;

import androidx.room.TypeConverter;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class Converters {
    private static final Gson gson = new Gson();

    @TypeConverter
    public static String fromActionItemList(List<ActionItem> list) {
        if (list == null) return "[]";
        return gson.toJson(list);
    }

    @TypeConverter
    public static List<ActionItem> toActionItemList(String data) {
        if (data == null || data.isEmpty()) return new ArrayList<>();
        Type type = new TypeToken<List<ActionItem>>() {}.getType();
        List<ActionItem> list = gson.fromJson(data, type);
        return list != null ? list : new ArrayList<>();
    }
}
