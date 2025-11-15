// lib sqlite-jdbc: https://github.com/xerial/sqlite-jdbc/ 
package database;

import java.sql.Connection; 
import java.sql.Statement; 
import java.sql.SQLException; 
public class DatabaseSetup {
    public static void main(String[] args) { 
        String sql = "CREATE TABLE IF NOT EXISTS buku_alamat (" 
                + "id INTEGER PRIMARY KEY AUTOINCREMENT," 
                + "nama TEXT NOT NULL," 
                + "alamat TEXT NOT NULL,"
                + "email TEXT NOT NULL UNIQUE," 
                + "nomor_telepon TEXT NOT NULL UNIQUE,"
                + "kategori TEXT" 
                + ");"; 
        try (Connection conn = DatabaseConnection.getConnection(); 
                Statement stmt = conn.createStatement()) { 
            stmt.execute(sql); 
            System.out.println("Tabel 'buku_alamat' berhasil dibuat atau sudah ada."); 
        } catch (SQLException e) { 
            System.out.println("Error: " + e.getMessage()); 
        } 
    } 
}
