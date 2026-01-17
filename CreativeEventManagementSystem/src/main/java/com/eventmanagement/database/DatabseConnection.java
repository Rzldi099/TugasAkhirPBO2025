package com.eventmanagement.database;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Simulasi koneksi database (in-memory database)
 */
public class DatabseConnection {
    // Simulasi tabel database menggunakan Map
    private Map<String, List<Object>> database;

    public DatabseConnection() {
        database = new HashMap<>();
        initializeTables();
    }

    // Method untuk inisialisasi tabel
    private void initializeTables() {
        database.put("users", new ArrayList<>());
        database.put("events", new ArrayList<>());
        database.put("tickets", new ArrayList<>());
        database.put("payments", new ArrayList<>());
        System.out.println("✅ Database in-memory berhasil diinisialisasi.");
    }

    // Method untuk insert data
    public boolean insert(String tableName, Object data) {
        if (database.containsKey(tableName)) {
            database.get(tableName).add(data);
            System.out.println("Data berhasil dimasukkan ke tabel " + tableName);
            return true;
        }
        System.out.println("Tabel " + tableName + " tidak ditemukan.");
        return false;
    }

    // Method untuk select semua data
    public List<Object> selectAll(String tableName) {
        if (database.containsKey(tableName)) {
            return new ArrayList<>(database.get(tableName));
        }
        System.out.println("Tabel " + tableName + " tidak ditemukan.");
        return new ArrayList<>();
    }

    // Method untuk delete data
    public boolean delete(String tableName, Object data) {
        if (database.containsKey(tableName)) {
            boolean removed = database.get(tableName).remove(data);
            if (removed) {
                System.out.println("Data berhasil dihapus dari tabel " + tableName);
            } else {
                System.out.println("Data tidak ditemukan di tabel " + tableName);
            }
            return removed;
        }
        System.out.println("Tabel " + tableName + " tidak ditemukan.");
        return false;
    }

    // Method untuk update data
    public boolean update(String tableName, Object oldData, Object newData) {
        if (database.containsKey(tableName)) {
            List<Object> table = database.get(tableName);
            int index = table.indexOf(oldData);
            if (index != -1) {
                table.set(index, newData);
                System.out.println("Data berhasil diupdate di tabel " + tableName);
                return true;
            }
            System.out.println("Data lama tidak ditemukan di tabel " + tableName);
            return false;
        }
        System.out.println("Tabel " + tableName + " tidak ditemukan.");
        return false;
    }

    // Method untuk mendapatkan jumlah data di tabel
    public int getCount(String tableName) {
        if (database.containsKey(tableName)) {
            return database.get(tableName).size();
        }
        return 0;
    }

    // Method untuk menghapus semua data di tabel
    public void clearTable(String tableName) {
        if (database.containsKey(tableName)) {
            database.get(tableName).clear();
            System.out.println("Tabel " + tableName + " berhasil dikosongkan.");
        }
    }

    // Method untuk mendapatkan statistik database
    public String getDatabaseStats() {
        StringBuilder stats = new StringBuilder();
        stats.append("=== STATISTIK DATABASE ===\n");

        for (String table : database.keySet()) {
            stats.append(table).append(": ").append(database.get(table).size())
                    .append(" records\n");
        }

        int totalRecords = database.values().stream().mapToInt(List::size).sum();
        stats.append("Total Records: ").append(totalRecords);

        return stats.toString();
    }
}
