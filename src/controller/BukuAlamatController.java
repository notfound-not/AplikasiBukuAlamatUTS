package controller;

import model.BukuAlamat;
import model.BukuAlamatDAO;
import java.sql.SQLException;
import java.util.List;

public class BukuAlamatController {
    private BukuAlamatDAO bukuAlamatDAO;

    public BukuAlamatController() {
        bukuAlamatDAO = new BukuAlamatDAO();
    }

    // Method mengambil semua data
    public List<BukuAlamat> getAllEntries() throws SQLException {
        return bukuAlamatDAO.getAllEntries();
    }

    // Method menambah data
    public void addEntry(String nama, String alamat, String email, String nomorTelepon, String kategori)
            throws SQLException {
        BukuAlamat entry = new BukuAlamat(0, nama, alamat, email, nomorTelepon, kategori);
        bukuAlamatDAO.addEntry(entry);
    }

    // Method mengupdate data
    public void updateEntry(int id, String nama, String alamat, String email, String nomorTelepon,
                           String kategori) throws SQLException {
        BukuAlamat entry = new BukuAlamat(id, nama, alamat, email, nomorTelepon, kategori);
        bukuAlamatDAO.updateEntry(entry);
    }

    // Method menghapus data
    public void deleteEntry(int id) throws SQLException {
        bukuAlamatDAO.deleteEntry(id);
    }

    // Method pencarian data
    public List<BukuAlamat> searchEntries(String keyword) throws SQLException {
        return bukuAlamatDAO.searchEntries(keyword);
    }

    // Method cek duplikat nomor telepon
    public boolean isDuplicatePhoneNumber(String nomorTelepon, Integer excludeId) throws SQLException {
        return bukuAlamatDAO.isDuplicatePhoneNumber(nomorTelepon, excludeId);
    }
    
    // Method cek duplikat email
    public boolean isDuplicateEmail(String email, Integer excludeId) throws SQLException {
        return bukuAlamatDAO.isDuplicateEmail(email, excludeId);
    }
}