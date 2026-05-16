package com.hotelbooker.util;

import java.io.*;
import java.nio.file.*;
import java.util.*;

/**
 * FileHandler utility for managing structured text file operations.
 * 
 * Handles CRUD operations for both Master Files (Guests.txt, Rooms.txt)
 * and Transaction Files (BK001.txt, PAY001.txt, etc.)
 * 
 * All files are stored in the "data/" folder.
 */
public class FileHandler {
    private static final String DATA_DIR = "data";

    static {
        try {
            Files.createDirectories(Paths.get(DATA_DIR));
        } catch (IOException e) {
            System.err.println("Failed to create data directory: " + e.getMessage());
        }
    }

    /**
     * Get full file path for a given filename
     */
    private static String getFilePath(String filename) {
        return Paths.get(DATA_DIR, filename).toString();
    }

    /**
     * Append a record to a file (CREATE operation)
     */
    public static void appendRecord(String filename, String record) throws IOException {
        String filepath = getFilePath(filename);
        try (FileWriter fw = new FileWriter(filepath, true)) {
            fw.write(record + "\n");
        }
    }

    /**
     * Read all records from a file (READ operation)
     */
    public static List<String> readAllRecords(String filename) throws IOException {
        String filepath = getFilePath(filename);
        File file = new File(filepath);
        if (!file.exists()) {
            return new ArrayList<>();
        }
        return Files.readAllLines(Paths.get(filepath));
    }

    /**
     * Read a specific record by ID from a file
     */
    public static String readRecord(String filename, String id, int idFieldIndex) throws IOException {
        List<String> records = readAllRecords(filename);
        for (String record : records) {
            String[] fields = record.split(",\\s*");
            if (fields.length > idFieldIndex && fields[idFieldIndex].equals(id)) {
                return record;
            }
        }
        return null;
    }

    /**
     * Update a record by ID (UPDATE operation)
     */
    public static void updateRecord(String filename, String id, String newRecord, int idFieldIndex) throws IOException {
        List<String> records = readAllRecords(filename);
        List<String> updatedRecords = new ArrayList<>();
        boolean found = false;

        for (String record : records) {
            String[] fields = record.split(",\\s*");
            if (fields.length > idFieldIndex && fields[idFieldIndex].equals(id)) {
                updatedRecords.add(newRecord);
                found = true;
            } else {
                updatedRecords.add(record);
            }
        }

        if (found) {
            String filepath = getFilePath(filename);
            Files.write(Paths.get(filepath), updatedRecords);
        }
    }

    /**
     * Delete a record by ID (DELETE operation)
     */
    public static void deleteRecord(String filename, String id, int idFieldIndex) throws IOException {
        List<String> records = readAllRecords(filename);
        List<String> updatedRecords = new ArrayList<>();

        for (String record : records) {
            String[] fields = record.split(",\\s*");
            if (!(fields.length > idFieldIndex && fields[idFieldIndex].equals(id))) {
                updatedRecords.add(record);
            }
        }

        String filepath = getFilePath(filename);
        Files.write(Paths.get(filepath), updatedRecords);
    }

    /**
     * Clear all records from a file (for testing/resetting)
     */
    public static void clearFile(String filename) throws IOException {
        String filepath = getFilePath(filename);
        Files.write(Paths.get(filepath), new byte[0]);
    }

    /**
     * Check if a file exists
     */
    public static boolean fileExists(String filename) {
        String filepath = getFilePath(filename);
        return Files.exists(Paths.get(filepath));
    }
}
