package com.dotech.intenciondevoto.utils;

import android.util.Log;

import androidx.annotation.NonNull;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import org.jetbrains.annotations.Contract;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class JsonUtils {
    private static final String TAG = "JsonUtils";
    private static final Gson gson = new Gson();

    /**
     * Convierte un JSON String en una lista genérica de objetos.
     * @param json El string con el array JSON.
     * @param clazz La clase del objeto contenido en la lista (ej. Partido.class).
     * @param <T> El tipo de la entidad.
     * @return Una lista de tipo T, o una lista vacía si hay error.
     */
    @NonNull
    @Contract("null, _ -> new")
    public static <T> List<T> fromJsonList(String json, Class<T> clazz) {
        if (json == null || json.trim().isEmpty()) {
            return new ArrayList<>();
        }

        try {
            // Esta es la clave para listas genéricas en GSON:
            Type listType = TypeToken.getParameterized(List.class, clazz).getType();
            List<T> list = gson.fromJson(json, listType);
            return (list != null) ? list : new ArrayList<>();
        } catch (Exception e) {
            Common.logError(TAG, "Error parseando lista de " + clazz.getSimpleName() + ": " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public static <T> T fromJson(String json, Class<T> clazz) {
        if (json == null || json.trim().isEmpty()) {
            return null;
        }
        try {
            return gson.fromJson(json, clazz);
        } catch (Exception e) {
            Common.logError(TAG, "Error parseando lista de " + clazz.getSimpleName() + ": " + e.getMessage());
            return null;
        }
    }
}