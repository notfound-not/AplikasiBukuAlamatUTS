package model;

public class BukuAlamat {
    private int id;
    private String nama;
    private String alamat;
    private String email;
    private String nomorTelepon;
    private String kategori;

    public BukuAlamat(int id, String nama, String alamat, String email, String nomorTelepon, String kategori) {
        this.id = id;
        this.nama = nama;
        this.alamat = alamat;
        this.email = email;
        this.nomorTelepon = nomorTelepon;
        this.kategori = kategori;
    }

    // Getters dan Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public String getAlamat() {
        return alamat;
    }

    public void setAlamat(String alamat) {
        this.alamat = alamat;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getNomorTelepon() {
        return nomorTelepon;
    }

    public void setNomorTelepon(String nomorTelepon) {
        this.nomorTelepon = nomorTelepon;
    }

    public String getKategori() {
        return kategori;
    }

    public void setKategori(String kategori) {
        this.kategori = kategori;
    }
}