/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package view;

import controller.BukuAlamatController;
import java.io.*;
import model.BukuAlamat;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.sql.SQLException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Pattern;
/**
 *
 * @author ASUS
 */
public class BukuAlamatFrame extends javax.swing.JFrame {
    
    private DefaultTableModel model; 
    private BukuAlamatController controller;
    
    // Pola regex sederhana untuk validasi email
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
        "^[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,6}$", Pattern.CASE_INSENSITIVE);

    /**
     * Creates new form PengelolaanKontakFrame
     */
    public BukuAlamatFrame() {
        initComponents();
        controller = new BukuAlamatController(); 
        
        model = new DefaultTableModel(new String[]
        {"ID", "Nama", "Alamat", "Email", "Nomor Telepon", "Kategori"}, 0);
        tblBukuAlamat.setModel(model); 
        
        // Sembunyikan kolom ID (untuk UI lebih bersih, tapi ID tetap ada di model)
        tblBukuAlamat.getColumnModel().getColumn(0).setMinWidth(0);
        tblBukuAlamat.getColumnModel().getColumn(0).setMaxWidth(0);
        tblBukuAlamat.getColumnModel().getColumn(0).setWidth(0);
        
        loadEntries();
}  

private void loadEntries() { 
    try {
        model.setRowCount(0);
        List<BukuAlamat> entries = controller.getAllEntries();
        for (BukuAlamat entry : entries) {
            model.addRow(new Object[]{
                entry.getId(), // ID disimpan di model tapi disembunyikan
                entry.getNama(),
                entry.getAlamat(),
                entry.getEmail(),
                entry.getNomorTelepon(),
                entry.getKategori()
            });
        }
    } catch (SQLException e) {
        showError(e.getMessage());
    }
} 
 
private void showError(String message) { 
    JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE); 
}

private void addEntry() {       
    String nama = txtNama.getText().trim();
    String alamat = txtAlamat.getText().trim(); 
    String email = txtEmail.getText().trim(); 
    String nomorTelepon = txtNomorTelepon.getText().trim();
    String kategori = (String) cmbKategori.getSelectedItem();

    // Validasi
    if (nama.isEmpty() || alamat.isEmpty() || email.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Nama, Alamat, dan Email tidak boleh kosong.", "Kesalahan", JOptionPane.WARNING_MESSAGE);
        return;
    }
    if (!validatePhoneNumber(nomorTelepon)) {
        return; // Validasi nomor telepon gagal
    }
    if (!validateEmail(email)) {
        return; // Validasi email gagal
    }

    try {
        if (controller.isDuplicatePhoneNumber(nomorTelepon, null)) {
            JOptionPane.showMessageDialog(this, "Nomor telepon ini sudah ada.", "Kesalahan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (controller.isDuplicateEmail(email, null)) {
            JOptionPane.showMessageDialog(this, "Email ini sudah ada.", "Kesalahan", JOptionPane.WARNING_MESSAGE);
            return;
        }
            
        controller.addEntry(nama, alamat, email, nomorTelepon, kategori);
        loadEntries();
        JOptionPane.showMessageDialog(this, "Entri buku alamat berhasil ditambahkan!");
        clearInputFields();
    } catch (SQLException ex) {
        showError("Gagal menambahkan entri: " + ex.getMessage());
    }
} 
 
private boolean validatePhoneNumber(String phoneNumber) { 
    if (phoneNumber == null || phoneNumber.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Nomor telepon tidak boleh kosong.");
        return false;
    }
    if (!phoneNumber.matches("\\d+")) { // Hanya angka
        JOptionPane.showMessageDialog(this, "Nomor telepon hanya boleh berisi angka.");
        return false;
    }
    if (phoneNumber.length() < 8 || phoneNumber.length() > 15) { // Panjang 8-15
        JOptionPane.showMessageDialog(this, "Nomor telepon harus memiliki panjang antara 8 hingga 15 karakter.");
        return false;
    }
    return true; 
} 

private boolean validateEmail(String email) {
    if (email == null || email.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Email tidak boleh kosong.");
        return false;
    }
    if (!EMAIL_PATTERN.matcher(email).matches()) {
        JOptionPane.showMessageDialog(this, "Format email tidak valid.");
        return false;
    }
    return true;
}

 
private void clearInputFields() { 
    txtNama.setText("");
    txtAlamat.setText(""); // Baru
    txtEmail.setText(""); // Baru
    txtNomorTelepon.setText("");
    cmbKategori.setSelectedIndex(0);
}

private void editEntry() { 
    int selectedRow = tblBukuAlamat.getSelectedRow();
    if (selectedRow == -1) {
        JOptionPane.showMessageDialog(this, "Pilih entri yang ingin diperbarui.", "Kesalahan", JOptionPane.WARNING_MESSAGE);
        return;
    } 

    // Ambil ID dari model (kolom 0), bukan dari nomor baris
    int id = (int) model.getValueAt(selectedRow, 0);
    String nama = txtNama.getText().trim();
    String alamat = txtAlamat.getText().trim(); 
    String email = txtEmail.getText().trim(); 
    String nomorTelepon = txtNomorTelepon.getText().trim();
    String kategori = (String) cmbKategori.getSelectedItem();
 
    // Validasi
    if (nama.isEmpty() || alamat.isEmpty() || email.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Nama, Alamat, dan Email tidak boleh kosong.", "Kesalahan", JOptionPane.WARNING_MESSAGE);
        return;
    }
    if (!validatePhoneNumber(nomorTelepon)) {
        return;
    }
    if (!validateEmail(email)) {
        return;
    }

    try {
        // Cek duplikat, kecualikan ID saat ini
    if (controller.isDuplicatePhoneNumber(nomorTelepon, id)) {
        JOptionPane.showMessageDialog(this, "Nomor telepon ini sudah digunakan oleh entri lain.", "Kesalahan", JOptionPane.WARNING_MESSAGE);
        return;
    }
    if (controller.isDuplicateEmail(email, id)) {
        JOptionPane.showMessageDialog(this, "Email ini sudah digunakan oleh entri lain.", "Kesalahan", JOptionPane.WARNING_MESSAGE);
        return;
    }
    
    controller.updateEntry(id, nama, alamat, email, nomorTelepon, kategori);
    loadEntries();
    JOptionPane.showMessageDialog(this, "Entri berhasil diperbarui!");
    clearInputFields();
    } catch (SQLException ex) {
        showError("Gagal memperbarui entri: " + ex.getMessage());
    }
} 
 
private void populateInputFields(int selectedRow) { 
    // Ambil data dari JTable (sesuaikan indeks kolom)
    String nama = model.getValueAt(selectedRow, 1).toString();
    String alamat = model.getValueAt(selectedRow, 2).toString(); // Baru
    String email = model.getValueAt(selectedRow, 3).toString(); // Baru
    String nomorTelepon = model.getValueAt(selectedRow, 4).toString();
    String kategori = model.getValueAt(selectedRow, 5).toString();
 
    // Set data ke komponen input
    txtNama.setText(nama);
    txtAlamat.setText(alamat);
    txtEmail.setText(email); 
    txtNomorTelepon.setText(nomorTelepon);
    cmbKategori.setSelectedItem(kategori); 
}

private void deleteEntry() { 
    int selectedRow = tblBukuAlamat.getSelectedRow();
    if (selectedRow != -1) {
        // Ambil ID dari model (kolom 0)
        int id = (int) model.getValueAt(selectedRow, 0);
            
        int confirm = JOptionPane.showConfirmDialog(this, "Apakah Anda yakin ingin menghapus entri ini?", "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                controller.deleteEntry(id);
                loadEntries();
                JOptionPane.showMessageDialog(this, "Entri berhasil dihapus!");
                clearInputFields();
            } catch (SQLException e) {
                showError(e.getMessage());
            }
        }
    } else {
        JOptionPane.showMessageDialog(this, "Pilih entri yang ingin dihapus.", "Kesalahan", JOptionPane.WARNING_MESSAGE);
    }
}
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    
private void searchEntries() { 
    String keyword = txtPencarian.getText().trim();
    if (!keyword.isEmpty()) {
        try {
            List<BukuAlamat> entries = controller.searchEntries(keyword);
            model.setRowCount(0); // Bersihkan tabel
            for (BukuAlamat entry : entries) {
                model.addRow(new Object[]{
                    entry.getId(),
                    entry.getNama(),
                    entry.getAlamat(),
                    entry.getEmail(),
                    entry.getNomorTelepon(),
                    entry.getKategori()
                });
            }
            if (entries.isEmpty()) {
                // Tampilkan pesan jika mau, tapi tabel kosong sudah cukup jelas
            }
        } catch (SQLException ex) {
            showError(ex.getMessage());
        }
    } else {
        loadEntries(); // Kembalikan ke daftar penuh jika pencarian kosong
    } 
}

private void exportToCSV() { 
    JFileChooser fileChooser = new JFileChooser();
    fileChooser.setDialogTitle("Simpan File CSV");
    int userSelection = fileChooser.showSaveDialog(this);
    if (userSelection == JFileChooser.APPROVE_OPTION) {
        File fileToSave = fileChooser.getSelectedFile();
        
        if (!fileToSave.getAbsolutePath().endsWith(".csv")) {
            fileToSave = new File(fileToSave.getAbsolutePath() + ".csv");
        }
        
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileToSave))) {
        // Header CSV baru
        writer.write("ID,Nama,Alamat,Email,Nomor Telepon,Kategori\n");
        for (int i = 0; i < model.getRowCount(); i++) {
            writer.write(
                    model.getValueAt(i, 0) + "," +
                    model.getValueAt(i, 1) + "," +
                    model.getValueAt(i, 2) + "," +
                    model.getValueAt(i, 3) + "," +
                    model.getValueAt(i, 4) + "," +
                    model.getValueAt(i, 5) + "\n"
            );
        }
        JOptionPane.showMessageDialog(this, "Data berhasil diekspor ke " + fileToSave.getAbsolutePath());
        } catch (IOException ex) {
            showError("Gagal menulis file: " + ex.getMessage());
        }
    }
} 
 
private void importFromCSV() { 
    showCSVGuide();

    int confirm = JOptionPane.showConfirmDialog(
            this,
            "Apakah Anda yakin file CSV yang dipilih sudah sesuai dengan format?",
            "Konfirmasi Impor CSV",
            JOptionPane.YES_NO_OPTION
    );

    if (confirm == JOptionPane.YES_OPTION) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Pilih File CSV");
        int userSelection = fileChooser.showOpenDialog(this);
        
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToOpen = fileChooser.getSelectedFile();
            
            try (BufferedReader reader = new BufferedReader(new FileReader(fileToOpen))) {
                String line = reader.readLine(); // Baca header
                if (!validateCSVHeader(line)) {
                    JOptionPane.showMessageDialog(this, "Format header CSV tidak valid. Pastikan header adalah: ID,Nama,Alamat,Email,Nomor Telepon,Kategori",
                            "Kesalahan CSV", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                int rowCount = 0;
                int errorCount = 0;
                int duplicateCount = 0;
                StringBuilder errorLog = new StringBuilder("Baris dengan kesalahan atau duplikat:\n");
                
                while ((line = reader.readLine()) != null) {
                    rowCount++;
                    String[] data = line.split(",");
                    
                    if (data.length != 6) { // Harus 6 kolom
                        errorCount++;
                        errorLog.append("Baris ").append(rowCount +
                                1).append(": Format kolom tidak sesuai (harus 6 kolom).\n");
                        continue;
                    }
                    
                    String nama = data[1].trim();
                    String alamat = data[2].trim();
                    String email = data[3].trim();
                    String nomorTelepon = data[4].trim();
                    String kategori = data[5].trim();

                    if (nama.isEmpty() || alamat.isEmpty() || email.isEmpty() || nomorTelepon.isEmpty()) {
                        errorCount++;
                        errorLog.append("Baris ").append(rowCount +
                                1).append(": Nama, Alamat, Email, atau Nomor Telepon kosong.\n");
                        continue;
                    }
                    
                    if (!validatePhoneNumber(nomorTelepon)) {
                        errorCount++;
                        errorLog.append("Baris ").append(rowCount +
                                1).append(": Nomor Telepon tidak valid.\n");
                        continue;
                    }
                        
                    if (!validateEmail(email)) {
                        errorCount++;
                        errorLog.append("Baris ").append(rowCount +
                                 1).append(": Email tidak valid.\n");
                        continue;
                    }
                    
                    try {
                        if (controller.isDuplicatePhoneNumber(nomorTelepon, null) || controller.isDuplicateEmail(email, null)) {
                            duplicateCount++;
                            errorLog.append("Baris ").append(rowCount +
                                    1).append(": Data (Email/Telepon) sudah ada.\n");
                            continue;
                        }
                    } catch (SQLException ex) {
                        Logger.getLogger(BukuAlamatFrame.class.getName()).log(Level.SEVERE, null, ex);
                    }
                    
                    try {
                        controller.addEntry(nama, alamat, email, nomorTelepon, kategori);
                    } catch (SQLException ex) {
                        errorCount++;
                        errorLog.append("Baris ").append(rowCount +
                                1).append(": Gagal menyimpan ke database - ").append(ex.getMessage()).append("\n");
                    }
                }
                
                loadEntries();
                
                if (errorCount > 0 || duplicateCount > 0) {
                    errorLog.append("\nTotal baris berhasil diproses: ").append(rowCount - errorCount - duplicateCount).append("\n");
                    errorLog.append("Total baris dengan kesalahan: ").append(errorCount).append("\n");
                    errorLog.append("Total baris duplikat: ").append(duplicateCount).append("\n");
                        
                // Tampilkan log di area teks agar bisa di-scroll
                JTextArea textArea = new JTextArea(errorLog.toString());
                JScrollPane scrollPane = new JScrollPane(textArea);
                textArea.setLineWrap(true);
                textArea.setWrapStyleWord(true);
                scrollPane.setPreferredSize(new java.awt.Dimension(500, 300));
                JOptionPane.showMessageDialog(this, scrollPane, "Laporan Impor", JOptionPane.WARNING_MESSAGE);
                
                } else {
                    JOptionPane.showMessageDialog(this, "Semua data (" + rowCount + " baris) berhasil diimpor.");
                }
            } catch (IOException ex) {
                showError("Gagal membaca file: " + ex.getMessage());
            }
        }
    } 
} 
 
private void showCSVGuide() { 
    String guideMessage = "Format CSV untuk impor data:\n" +
            "- Header wajib: ID,Nama,Alamat,Email,Nomor Telepon,Kategori\n" +
            "- ID dapat kosong (akan diisi otomatis oleh DB)\n" +
            "- Nama, Alamat, Email, dan Nomor Telepon wajib diisi\n" +
            "- Contoh isi file CSV:\n" +
            "  1,Andi,Jl. Mawar No. 1,andi@mail.com,08123456789,Teman\n" +
            "  ,Budi,Jl. Melati No. 2,budi@mail.com,08567890123,Keluarga\n\n" +
            "Pastikan file CSV sesuai format sebelum melakukan impor.";
    JOptionPane.showMessageDialog(this, guideMessage, "Panduan Format CSV", JOptionPane.INFORMATION_MESSAGE);
} 
 
private boolean validateCSVHeader(String header) { 
    return header != null &&
            header.trim().equalsIgnoreCase("ID,Nama,Alamat,Email,Nomor Telepon,Kategori");
}
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        lblJudul = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        txtNama = new javax.swing.JTextField();
        jScrollPane1 = new javax.swing.JScrollPane();
        txtAlamat = new javax.swing.JTextArea();
        txtNomorTelepon = new javax.swing.JTextField();
        txtEmail = new javax.swing.JTextField();
        cmbKategori = new javax.swing.JComboBox<>();
        btnTambah = new javax.swing.JButton();
        btnEdit = new javax.swing.JButton();
        Hapus = new javax.swing.JButton();
        txtPencarian = new javax.swing.JTextField();
        btnExport = new javax.swing.JButton();
        btnImport = new javax.swing.JButton();
        btnClear = new javax.swing.JButton();
        jScrollPane3 = new javax.swing.JScrollPane();
        tblBukuAlamat = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        lblJudul.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        lblJudul.setText("APLIKASI BUKU ALAMAT");
        jPanel1.add(lblJudul);

        jLabel1.setText("Nama Lengkap ");

        jLabel2.setText("Nomor Telepon");

        jLabel3.setText("Kategori");

        jLabel4.setText("Pencarian");

        jLabel5.setText("Alamat");

        jLabel6.setText("Email");

        txtAlamat.setColumns(20);
        txtAlamat.setRows(5);
        jScrollPane1.setViewportView(txtAlamat);

        cmbKategori.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Keluarga", "Teman", "Kantor" }));

        btnTambah.setText("Tambah");
        btnTambah.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTambahActionPerformed(evt);
            }
        });

        btnEdit.setText("Edit");
        btnEdit.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEditActionPerformed(evt);
            }
        });

        Hapus.setText("Hapus");
        Hapus.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                HapusActionPerformed(evt);
            }
        });

        txtPencarian.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtPencarianKeyReleased(evt);
            }
        });

        btnExport.setText("Export");
        btnExport.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnExportActionPerformed(evt);
            }
        });

        btnImport.setText("Import");
        btnImport.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnImportActionPerformed(evt);
            }
        });

        btnClear.setText("Clear");
        btnClear.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnClearActionPerformed(evt);
            }
        });

        tblBukuAlamat.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4", "Title 5", "Title 6"
            }
        ));
        tblBukuAlamat.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblBukuAlamatMouseClicked(evt);
            }
        });
        jScrollPane3.setViewportView(tblBukuAlamat);

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel1)
                            .addComponent(jLabel2)
                            .addComponent(jLabel6))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 210, Short.MAX_VALUE)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel5)
                            .addComponent(jLabel3))
                        .addContainerGap(238, Short.MAX_VALUE))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addComponent(btnExport)
                                .addGap(40, 40, 40)
                                .addComponent(btnImport)
                                .addGap(127, 127, 127)
                                .addComponent(btnClear))
                            .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addGroup(jPanel2Layout.createSequentialGroup()
                                    .addComponent(jLabel4)
                                    .addGap(18, 18, 18)
                                    .addComponent(txtPencarian))
                                .addGroup(jPanel2Layout.createSequentialGroup()
                                    .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                        .addComponent(txtNama)
                                        .addComponent(txtNomorTelepon, javax.swing.GroupLayout.DEFAULT_SIZE, 274, Short.MAX_VALUE))
                                    .addGap(18, 18, 18)
                                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 255, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGroup(jPanel2Layout.createSequentialGroup()
                                    .addComponent(txtEmail, javax.swing.GroupLayout.PREFERRED_SIZE, 274, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGap(18, 18, 18)
                                    .addComponent(cmbKategori, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                .addComponent(jScrollPane3, javax.swing.GroupLayout.DEFAULT_SIZE, 547, Short.MAX_VALUE)))
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(131, 131, 131)
                .addComponent(btnTambah)
                .addGap(28, 28, 28)
                .addComponent(btnEdit)
                .addGap(18, 18, 18)
                .addComponent(Hapus)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(29, 29, 29)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(jLabel5))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(txtNama, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(12, 12, 12)
                        .addComponent(jLabel2)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtNomorTelepon, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(7, 7, 7)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(jLabel6))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtEmail, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbKategori, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnTambah)
                    .addComponent(btnEdit)
                    .addComponent(Hapus))
                .addGap(14, 14, 14)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4)
                    .addComponent(txtPencarian, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 202, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(21, 21, 21)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnExport)
                    .addComponent(btnImport)
                    .addComponent(btnClear))
                .addContainerGap(49, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 590, Short.MAX_VALUE)
            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(layout.createSequentialGroup()
                    .addGap(0, 0, Short.MAX_VALUE)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, 590, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGap(0, 0, Short.MAX_VALUE)))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 649, Short.MAX_VALUE)
            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(layout.createSequentialGroup()
                    .addGap(0, 0, Short.MAX_VALUE)
                    .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                    .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(0, 33, Short.MAX_VALUE)))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnTambahActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTambahActionPerformed
        addEntry(); 
    }//GEN-LAST:event_btnTambahActionPerformed

    private void btnEditActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditActionPerformed
        editEntry();
    }//GEN-LAST:event_btnEditActionPerformed

    private void HapusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_HapusActionPerformed
        deleteEntry();
    }//GEN-LAST:event_HapusActionPerformed

    private void btnExportActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExportActionPerformed
        exportToCSV();
    }//GEN-LAST:event_btnExportActionPerformed

    private void btnImportActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnImportActionPerformed
        importFromCSV();
    }//GEN-LAST:event_btnImportActionPerformed

    private void btnClearActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnClearActionPerformed
        clearInputFields();
    }//GEN-LAST:event_btnClearActionPerformed

    private void txtPencarianKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtPencarianKeyReleased
        searchEntries();
    }//GEN-LAST:event_txtPencarianKeyReleased

    private void tblBukuAlamatMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblBukuAlamatMouseClicked
        int selectedRow = tblBukuAlamat.getSelectedRow();
        if (selectedRow != -1) {
            populateInputFields(selectedRow);
        }
    }//GEN-LAST:event_tblBukuAlamatMouseClicked

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(BukuAlamatFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(BukuAlamatFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(BukuAlamatFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(BukuAlamatFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new BukuAlamatFrame().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton Hapus;
    private javax.swing.JButton btnClear;
    private javax.swing.JButton btnEdit;
    private javax.swing.JButton btnExport;
    private javax.swing.JButton btnImport;
    private javax.swing.JButton btnTambah;
    private javax.swing.JComboBox<String> cmbKategori;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JLabel lblJudul;
    private javax.swing.JTable tblBukuAlamat;
    private javax.swing.JTextArea txtAlamat;
    private javax.swing.JTextField txtEmail;
    private javax.swing.JTextField txtNama;
    private javax.swing.JTextField txtNomorTelepon;
    private javax.swing.JTextField txtPencarian;
    // End of variables declaration//GEN-END:variables
}
