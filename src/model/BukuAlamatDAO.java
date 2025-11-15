package model;

import database.DatabaseConnection; 
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BukuAlamatDAO {

    private final String NAMA_TABEL = "buku_alamat";

    // Method untuk mengambil semua data
    public List<BukuAlamat> getAllEntries() throws SQLException {
        List<BukuAlamat> entries = new ArrayList<>();
        String sql = "SELECT * FROM " + NAMA_TABEL;
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                BukuAlamat entry = new BukuAlamat(
                        rs.getInt("id"),
                        rs.getString("nama"),
                        rs.getString("alamat"),
                        rs.getString("email"),
                        rs.getString("nomor_telepon"),
                        rs.getString("kategori"));
                entries.add(entry);
            }
        }
        return entries;
    }

    // Method untuk menambahkan data
    public void addEntry(BukuAlamat entry) throws SQLException {
        String sql = "INSERT INTO " + NAMA_TABEL + " (nama, alamat, email, nomor_telepon, kategori) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, entry.getNama());
            pstmt.setString(2, entry.getAlamat());
            pstmt.setString(3, entry.getEmail());
            pstmt.setString(4, entry.getNomorTelepon());
            pstmt.setString(5, entry.getKategori());
            pstmt.executeUpdate();
        }
    }

    // Method untuk mengupdate data
    public void updateEntry(BukuAlamat entry) throws SQLException {
        String sql = "UPDATE " + NAMA_TABEL + " SET nama = ?, alamat = ?, email = ?, nomor_telepon = ?, kategori = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, entry.getNama());
            pstmt.setString(2, entry.getAlamat());
            pstmt.setString(3, entry.getEmail());
            pstmt.setString(4, entry.getNomorTelepon());
            pstmt.setString(5, entry.getKategori());
            pstmt.setInt(6, entry.getId());
            pstmt.executeUpdate();
        }
    }

    // Method untuk menghapus data
    public void deleteEntry(int entryId) throws SQLException {
        String sql = "DELETE FROM " + NAMA_TABEL + " WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, entryId);
            pstmt.executeUpdate();
        }
    }

    // Method untuk mencari data
    public List<BukuAlamat> searchEntries(String keyword) throws SQLException {
        List<BukuAlamat> entries = new ArrayList<>();
        // Pencarian diperluas ke alamat dan email
        String sql = "SELECT * FROM " + NAMA_TABEL + " WHERE nama LIKE ? OR alamat LIKE ? OR email LIKE ? OR nomor_telepon LIKE ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            String likeKeyword = "%" + keyword + "%";
            pstmt.setString(1, likeKeyword);
            pstmt.setString(2, likeKeyword);
            pstmt.setString(3, likeKeyword);
            pstmt.setString(4, likeKeyword);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                BukuAlamat entry = new BukuAlamat(
                        rs.getInt("id"),
                        rs.getString("nama"),
                        rs.getString("alamat"),
                        rs.getString("email"),
                        rs.getString("nomor_telepon"),
                        rs.getString("kategori"));
                entries.add(entry);
            }
        }
        return entries;
    }

    // Method untuk memeriksa nomor telepon duplikat
    public boolean isDuplicatePhoneNumber(String nomorTelepon, Integer excludeId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM " + NAMA_TABEL + " WHERE nomor_telepon = ?" +
                     (excludeId != null ? " AND id != ?" : "");
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, nomorTelepon);
            if (excludeId != null) {
                pstmt.setInt(2, excludeId);
            }
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        }
        return false;
    }
    
    // Method untuk memeriksa email duplikat
    public boolean isDuplicateEmail(String email, Integer excludeId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM " + NAMA_TABEL + " WHERE email = ?" +
                     (excludeId != null ? " AND id != ?" : "");
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, email);
            if (excludeId != null) {
                pstmt.setInt(2, excludeId);
            }
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        }
        return false;
    }
}