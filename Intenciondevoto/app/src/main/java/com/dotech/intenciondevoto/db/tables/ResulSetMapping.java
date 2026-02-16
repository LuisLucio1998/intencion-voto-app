package com.dotech.intenciondevoto.db.tables;

import android.util.Log;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

class ResulSetMapping<T> {
    public static final String TAG = ResulSetMapping.class.getName();

    public ResulSetMapping() {

    }
    @SuppressWarnings("unchecked")
    public List<T> resulsetConvert(T value, ResultSet resultSet) {
        List<T> lista = new ArrayList<>();
        try {
            // si no hay nada en el cursor, mandas null porque no tiene respuestas
            if (!resultSet.isBeforeFirst()) {
                return lista;
            }
            Field[] allFields = value.getClass().getDeclaredFields();
            List<MappingClass> fieldMapping = new ArrayList<>();
            for (Field field : allFields) {
                if (Modifier.isPrivate(field.getModifiers())) {
                    fieldMapping.add(new MappingClass(field.getName(), field.getType().getSimpleName().toLowerCase(), field));
                    field.setAccessible(true);
                }
            }
            while (resultSet.next()) {
                // instanciamos el parametro para que los valores sean por defecto
                value = (T)value.getClass().newInstance();
                // aqui se hace la asignacion de valores
                for (MappingClass fi : fieldMapping) {
                    Field field = fi.getField();
                    switch (fi.getType()) {
                        case "string":
                            field.set(value, resultSet.getString(fi.getName()));
                            break;
                        case "boolean":
                            field.set(value, resultSet.getBoolean(fi.getName()));
                            break;
                        case "double":
                            field.set(value, resultSet.getDouble(fi.getName()));
                            break;
                        case "int":
                            field.set(value, resultSet.getInt(fi.getName()));
                            break;
                        case "date":
                            String d = resultSet.getString(fi.getName());
                            if (d != null && !d.isEmpty()) {
                                Date date = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).parse(d);
                                field.set(value, date);
                            } else {
                                field.set(value, null);
                            }
                            break;
                        default:
                            Log.d(TAG, "resulsetToUsuario: not founde");
                            break;
                    }
                }
                lista.add(value);
            }
            for (Field field : allFields) {
                if (Modifier.isPrivate(field.getModifiers())) {
                    field.setAccessible(false);
                }
            }
            return lista;
        } catch (Exception e) {
            System.out.println("resulsetToUsuario " + e);
        }
        return null;
    }
}
class MappingClass {
    private final String name;
    private final String type;
    private final Field field;

    public MappingClass(String name, String type, Field field) {
        this.name = name;
        this.type = type;
        this.field = field;
    }

    public String getType() {
        return type;
    }

    public String getName() {
        return name;
    }

    public Field getField() {
        return field;
    }
}

