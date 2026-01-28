/*
 * File: FileRepository.java
 * Purpose: Generic Data Access Object (DAO) for file-based persistence.
 * Implementation: Uses Gson for JSON serialization/deserialization. Reads/Writes data to files in
 *                 src/main/resources/data/. Includes type safety via Generics.
 */
package com.carrental.dao;

import com.carrental.util.LocalDateAdapter;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.*;
import java.lang.reflect.Type;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class FileRepository<T> {
    private final String filePath;
    private final Type type;
    private final Gson gson;

    public FileRepository(String fileName, Type type) {
        this.filePath = "src/main/resources/data/" + fileName;
        this.type = type;
        this.gson = new GsonBuilder()
                .setPrettyPrinting()
                .registerTypeAdapter(LocalDate.class, new LocalDateAdapter())
                .create();
        ensureFileExists();
    }

    private void ensureFileExists() {
        File file = new File(filePath);
        if (!file.exists()) {
            try {
                file.getParentFile().mkdirs();
                file.createNewFile();
                save(new ArrayList<>()); // Initialize with empty list
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public List<T> findAll() {
        try (Reader reader = new FileReader(filePath)) {
            List<T> items = gson.fromJson(reader, type);
            return items != null ? items : new ArrayList<>();
        } catch (IOException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    public void save(List<T> items) {
        try (Writer writer = new FileWriter(filePath)) {
            gson.toJson(items, writer);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
