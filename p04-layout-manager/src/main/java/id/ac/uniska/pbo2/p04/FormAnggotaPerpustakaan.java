/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package id.ac.uniska.pbo2.p04;

import com.formdev.flatlaf.FlatLightLaf;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.JTextComponent;
 
/**
 *
 * @author User
 */
public class FormAnggotaPerpustakaan extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(FormAnggotaPerpustakaan.class.getName());
 
    private static final Color MERAH = new Color(0xD32F2F);
    private static final String PILIH_PRODI = "Pilih program studi";
 
    // Label pesan kesalahan (muncul tepat di bawah isian)
    private final JLabel namaError = buatLabelError();
    private final JLabel npmError = buatLabelError();
    private final JLabel programError = buatLabelError();
    private final JLabel emailHpError = buatLabelError();
    private final JLabel alamatError = buatLabelError();
    private final JLabel setujuError = buatLabelError();
 
    // Ringkasan di bawah form: "N isian perlu diperbaiki"
    private final JLabel ringkasanLabel = new JLabel();
 
    private int baris = 0;
 
    private static JLabel buatLabelError() {
        JLabel l = new JLabel();
        l.setForeground(MERAH);
        l.setFont(l.getFont().deriveFont(Font.PLAIN, 11f));
        l.setVisible(false); // tersembunyi sampai ada kesalahan
        return l;
    }
 
    // ------------------------------------------------------------------
    // Susunan form: tiap isian diikuti satu baris GridBag untuk pesan error
    // ------------------------------------------------------------------
    private void susunUlangForm() {
        formPanel.removeAll();
        baris = 0;
 
        tambahIsian(namaLabel, namaField, namaError);
        tambahIsian(npmLabel, npmField, npmError);
        tambahIsian(programLabel, programCombo, programError);
 
        JPanel jenisPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        jenisPanel.setOpaque(false);
        jenisPanel.add(mahasiswaRadio);
        jenisPanel.add(dosenRadio);
        jenisPanel.add(umumRadio);
        tambahIsian(anggotaLabel, jenisPanel, null);
 
        tambahIsian(nohpEmailLabel, emailHpField, emailHpError);
        tambahIsian(alamatLabel, jScrollPane1, alamatError);
        tambahIsian(persetujuanLabel, setujuCheck, setujuError);
 
        // Ringkasan di kiri, tombol di kanan
        tombolPane.removeAll();
        tombolPane.setLayout(new BorderLayout());
        ringkasanLabel.setForeground(MERAH);
        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        kanan.setOpaque(false);
        kanan.add(daftarButton);
        kanan.add(batalButton);
        tombolPane.add(ringkasanLabel, BorderLayout.WEST);
        tombolPane.add(kanan, BorderLayout.EAST);
    }
 
    private void tambahIsian(JLabel label, JComponent isian, JLabel pesan) {
        int y = baris++;
 
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = y;
        c.anchor = (isian == jScrollPane1) ? GridBagConstraints.NORTHWEST : GridBagConstraints.WEST;
        c.insets = new Insets(8, 0, 0, 12);
        formPanel.add(label, c);
 
        c = new GridBagConstraints();
        c.gridx = 1;
        c.gridy = y;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.WEST;
        c.weightx = 1.0;
        c.insets = new Insets(8, 0, 0, 0);
        formPanel.add(isian, c);
 
        if (pesan != null) {
            c = new GridBagConstraints();
            c.gridx = 1;
            c.gridy = baris++;
            c.fill = GridBagConstraints.HORIZONTAL;
            c.anchor = GridBagConstraints.WEST;
            c.insets = new Insets(2, 0, 0, 0);
            formPanel.add(pesan, c);
        }
    }
 
    // ------------------------------------------------------------------
    // Pendengar: pesan hilang begitu pengguna mulai memperbaiki isian
    // ------------------------------------------------------------------
    private void pasangPendengar() {
        hapusErrorSaatDiubah(namaField, namaField, namaError);
        hapusErrorSaatDiubah(npmField, npmField, npmError);
        hapusErrorSaatDiubah(emailHpField, emailHpField, emailHpError);
        hapusErrorSaatDiubah(alamatArea, jScrollPane1, alamatError);
 
        programCombo.addActionListener(e -> {
            if (programCombo.getSelectedIndex() > 0) {
                tampilkanError(programCombo, programError, null);
                perbaruiRingkasan();
            }
        });
    }
 
    private void hapusErrorSaatDiubah(JTextComponent isian, JComponent kotak, JLabel pesan) {
        isian.getDocument().addDocumentListener(new DocumentListener() {
            private void bersih() {
                if (pesan.isVisible()) {
                    tampilkanError(kotak, pesan, null);
                    perbaruiRingkasan();
                }
            }
 
            @Override
            public void insertUpdate(DocumentEvent e) {
                bersih();
            }
 
            @Override
            public void removeUpdate(DocumentEvent e) {
                bersih();
            }
 
            @Override
            public void changedUpdate(DocumentEvent e) {
                bersih();
            }
        });
    }
 
    // ------------------------------------------------------------------
    // Validasi
    // ------------------------------------------------------------------
    private boolean validasiForm() {
        List<JComponent> salah = new ArrayList<>(); // urut dari atas ke bawah
 
        String nama = namaField.getText().trim();
        String npm = npmField.getText().trim();
        String kontak = emailHpField.getText().trim();
        String alamat = alamatArea.getText().trim();
        String prodi = String.valueOf(programCombo.getSelectedItem()).trim();
 
        // 1. WAJIB DIISI: nama
        cek(namaField, namaField, namaError,
                nama.isEmpty() ? "Nama lengkap wajib diisi" : null, salah);
 
        // 2. PANJANG: NPM tepat 10 digit angka
        cek(npmField, npmField, npmError,
                npm.matches("\\d{10}") ? null : "NPM harus berisi 10 digit angka", salah);
 
        // 3. PILIHAN: program studi
        cek(programCombo, programCombo, programError,
                (prodi.isEmpty() || prodi.startsWith("Pilih")) ? "Pilih salah satu program studi" : null, salah);
 
        // 4. FORMAT + RENTANG: email atau nomor HP
        String errKontak = null;
        if (kontak.isEmpty()) {
            errKontak = "Email atau nomor HP wajib diisi";
        } else if (kontak.contains("@")) {
            if (!kontak.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) {
                errKontak = "Format email belum benar, contoh: nama@contoh.com";
            }
        } else if (!kontak.matches("08\\d{8,11}")) {
            errKontak = "Nomor HP diawali 08 dan berisi 10 sampai 13 digit";
        }
        cek(emailHpField, emailHpField, emailHpError, errKontak, salah);
 
        // 5. WAJIB DIISI + RENTANG: alamat minimal 10 karakter
        String errAlamat = null;
        if (alamat.isEmpty()) {
            errAlamat = "Alamat wajib diisi";
        } else if (alamat.length() < 10) {
            errAlamat = "Alamat terlalu singkat, minimal 10 karakter";
        }
        cek(jScrollPane1, alamatArea, alamatError, errAlamat, salah);
 
        // 6. PILIHAN: persetujuan harus dicentang
        cek(setujuCheck, setujuCheck, setujuError,
                setujuCheck.isSelected() ? null : "Anda harus menyetujui tata tertib perpustakaan", salah);
 
        perbaruiRingkasan(salah.size());
        sesuaikanUkuran();
 
        if (!salah.isEmpty()) {
            salah.get(0).requestFocusInWindow(); // fokus ke kesalahan pertama
            return false;
        }
        return true;
    }
 
    private void cek(JComponent kotak, JComponent fokus, JLabel pesan, String error, List<JComponent> salah) {
        tampilkanError(kotak, pesan, error);
        if (error != null) {
            salah.add(fokus);
        }
    }
 
    /** Garis merah (FlatLaf "outline") + pesan tepat di bawah isian. */
    private void tampilkanError(JComponent kotak, JLabel pesan, String error) {
        if (error == null) {
            pesan.setVisible(false);
            kotak.putClientProperty("JComponent.outline", null);
        } else {
            pesan.setText(error);
            pesan.setVisible(true);
            kotak.putClientProperty("JComponent.outline", "error");
        }
        formPanel.revalidate();
        formPanel.repaint();
    }
 
    private void perbaruiRingkasan() {
        int n = 0;
        for (JLabel l : new JLabel[]{namaError, npmError, programError, emailHpError, alamatError, setujuError}) {
            if (l.isVisible()) {
                n++;
            }
        }
        perbaruiRingkasan(n);
    }
 
    private void perbaruiRingkasan(int jumlah) {
        ringkasanLabel.setText(jumlah == 0 ? "" : jumlah + " isian perlu diperbaiki");
    }
 
    /** Jendela hanya membesar (tidak pernah mengecil) agar pesan error tidak terpotong. */
    private void sesuaikanUkuran() {
        Dimension p = getPreferredSize();
        if (p.height > getHeight() || p.width > getWidth()) {
            setSize(Math.max(p.width, getWidth()), Math.max(p.height, getHeight()));
        }
    }
 
    private void resetForm() {
        namaField.setText("");
        npmField.setText("");
        emailHpField.setText("");
        alamatArea.setText("");
        programCombo.setSelectedIndex(0);
        mahasiswaRadio.setSelected(true);
        setujuCheck.setSelected(false);
        npmLabel.setText("NPM");
 
        tampilkanError(namaField, namaError, null);
        tampilkanError(npmField, npmError, null);
        tampilkanError(programCombo, programError, null);
        tampilkanError(emailHpField, emailHpError, null);
        tampilkanError(jScrollPane1, alamatError, null);
        tampilkanError(setujuCheck, setujuError, null);
        perbaruiRingkasan(0);
 
        namaField.requestFocus();
    }
    /**
     * Creates new form FormAnggotaPerpustakaan
     */
    public FormAnggotaPerpustakaan() {
        initComponents();
        
       namaField.putClientProperty("JTextField.placeholderText", "Masukkan nama lengkap");
    npmField.putClientProperty("JTextField.placeholderText", "Masukkan NPM");
    emailHpField.putClientProperty("JTextField.placeholderText", "Masukkan email atau no. HP");

    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        java.awt.GridBagConstraints gridBagConstraints;

        anggotaGroup = new javax.swing.ButtonGroup();
        tombolPane = new javax.swing.JPanel();
        daftarButton = new javax.swing.JButton();
        batalButton = new javax.swing.JButton();
        isiPane = new javax.swing.JPanel();
        formPanel = new javax.swing.JPanel();
        namaLabel = new javax.swing.JLabel();
        npmLabel = new javax.swing.JLabel();
        programLabel = new javax.swing.JLabel();
        anggotaLabel = new javax.swing.JLabel();
        nohpEmailLabel = new javax.swing.JLabel();
        alamatLabel = new javax.swing.JLabel();
        persetujuanLabel = new javax.swing.JLabel();
        namaField = new javax.swing.JTextField();
        npmField = new javax.swing.JTextField();
        programCombo = new javax.swing.JComboBox<>();
        mahasiswaRadio = new javax.swing.JRadioButton();
        dosenRadio = new javax.swing.JRadioButton();
        umumRadio = new javax.swing.JRadioButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        alamatArea = new javax.swing.JTextArea();
        setujuCheck = new javax.swing.JCheckBox();
        emailHpField = new javax.swing.JTextField();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Form Anggota Perpustakaan");
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowClosing(java.awt.event.WindowEvent evt) {
                formWindowClosing(evt);
            }
        });
        getContentPane().setLayout(new java.awt.BorderLayout(8, 8));

        tombolPane.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 16, 16, 16));
        tombolPane.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT));

        daftarButton.setText("Daftar");
        daftarButton.addActionListener(this::daftarButtonActionPerformed);
        tombolPane.add(daftarButton);

        batalButton.setText("Batal");
        batalButton.addActionListener(this::batalButtonActionPerformed);
        tombolPane.add(batalButton);

        getContentPane().add(tombolPane, java.awt.BorderLayout.PAGE_END);

        isiPane.setLayout(new java.awt.BorderLayout(8, 8));

        formPanel.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 16, 8, 16));
        formPanel.setLayout(new java.awt.GridBagLayout());

        namaLabel.setText("Nama Lengkap");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 6, 8);
        formPanel.add(namaLabel, gridBagConstraints);

        npmLabel.setText("NPM");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        formPanel.add(npmLabel, gridBagConstraints);

        programLabel.setText("Program Studi");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        formPanel.add(programLabel, gridBagConstraints);

        anggotaLabel.setText("Jenis Anggota");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        formPanel.add(anggotaLabel, gridBagConstraints);

        nohpEmailLabel.setText("Email/No.Hp");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 6;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        formPanel.add(nohpEmailLabel, gridBagConstraints);

        alamatLabel.setText("Alamat");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 7;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        formPanel.add(alamatLabel, gridBagConstraints);

        persetujuanLabel.setText("Persetujuan");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 8;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        formPanel.add(persetujuanLabel, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 6, 0);
        formPanel.add(namaField, gridBagConstraints);

        npmField.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                npmFieldKeyReleased(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 6, 0);
        formPanel.add(npmField, gridBagConstraints);

        programCombo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Teknik Informatika", "Manajemen Informatika", "Sistem Informasi", " " }));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 6, 0);
        formPanel.add(programCombo, gridBagConstraints);

        anggotaGroup.add(mahasiswaRadio);
        mahasiswaRadio.setSelected(true);
        mahasiswaRadio.setText("Mahasiswa");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 3;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 6, 0);
        formPanel.add(mahasiswaRadio, gridBagConstraints);

        anggotaGroup.add(dosenRadio);
        dosenRadio.setText("Dosen");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 6, 0);
        formPanel.add(dosenRadio, gridBagConstraints);

        anggotaGroup.add(umumRadio);
        umumRadio.setText("Umum");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 5;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 6, 0);
        formPanel.add(umumRadio, gridBagConstraints);

        alamatArea.setColumns(20);
        alamatArea.setRows(5);
        jScrollPane1.setViewportView(alamatArea);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 7;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 6, 0);
        formPanel.add(jScrollPane1, gridBagConstraints);

        setujuCheck.setText("Setuju dengan tata tertib perpustakaan");
        setujuCheck.addItemListener(this::setujuCheckItemStateChanged);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 8;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 6, 0);
        formPanel.add(setujuCheck, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 6;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 6, 0);
        formPanel.add(emailHpField, gridBagConstraints);

        isiPane.add(formPanel, java.awt.BorderLayout.CENTER);

        getContentPane().add(isiPane, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void setujuCheckItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_setujuCheckItemStateChanged
        // TODO add your handling code here:
         daftarButton.setEnabled(setujuCheck.isSelected());
    }//GEN-LAST:event_setujuCheckItemStateChanged

    private void batalButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_batalButtonActionPerformed
        // TODO add your handling code here:
         namaField.setText("");
    npmField.setText("");
    emailHpField.setText("");
    alamatArea.setText("");
    programCombo.setSelectedIndex(0);
    mahasiswaRadio.setSelected(true);
    setujuCheck.setSelected(false);   // otomatis menonaktifkan simpanButton
    npmLabel.setText("0 dari 10 digit");
    npmField.requestFocus();
     resetForm();
    }//GEN-LAST:event_batalButtonActionPerformed

    private void daftarButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_daftarButtonActionPerformed
     if (!validasiForm()) {
    return; // berhenti jika ada yang tidak valid
}

String jenis = mahasiswaRadio.isSelected() ? "Mahasiswa"
        : dosenRadio.isSelected() ? "Dosen" : "Umum";

JOptionPane.showMessageDialog(this,
        "Pendaftaran berhasil!\n\n"
        + "Nama    : " + namaField.getText().trim() + "\n"
        + "NPM     : " + npmField.getText().trim() + "\n"
        + "Prodi   : " + programCombo.getSelectedItem() + "\n"
        + "Jenis   : " + jenis + "\n"
        + "Kontak  : " + emailHpField.getText().trim() + "\n"
        + "Alamat  : " + alamatArea.getText().trim(),
        "Sukses", JOptionPane.INFORMATION_MESSAGE);

resetForm();
    }//GEN-LAST:event_daftarButtonActionPerformed

    private void npmFieldKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_npmFieldKeyReleased
        // TODO add your handling code here:
        int jumlah = npmField.getText().length();
    npmLabel.setText(jumlah + " dari 10 digit");
    }//GEN-LAST:event_npmFieldKeyReleased

    private void formWindowClosing(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_formWindowClosing
          int pilihan = JOptionPane.showConfirmDialog(
                this, "Yakin ingin menutup aplikasi?", "Konfirmasi",
                JOptionPane.YES_NO_OPTION);
        if (pilihan == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    
    }//GEN-LAST:event_formWindowClosing

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
      FlatLightLaf.setup();
      
        java.awt.EventQueue.invokeLater(() -> new FormAnggotaPerpustakaan().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JTextArea alamatArea;
    private javax.swing.JLabel alamatLabel;
    private javax.swing.ButtonGroup anggotaGroup;
    private javax.swing.JLabel anggotaLabel;
    private javax.swing.JButton batalButton;
    private javax.swing.JButton daftarButton;
    private javax.swing.JRadioButton dosenRadio;
    private javax.swing.JTextField emailHpField;
    private javax.swing.JPanel formPanel;
    private javax.swing.JPanel isiPane;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JRadioButton mahasiswaRadio;
    private javax.swing.JTextField namaField;
    private javax.swing.JLabel namaLabel;
    private javax.swing.JLabel nohpEmailLabel;
    private javax.swing.JTextField npmField;
    private javax.swing.JLabel npmLabel;
    private javax.swing.JLabel persetujuanLabel;
    private javax.swing.JComboBox<String> programCombo;
    private javax.swing.JLabel programLabel;
    private javax.swing.JCheckBox setujuCheck;
    private javax.swing.JPanel tombolPane;
    private javax.swing.JRadioButton umumRadio;
    // End of variables declaration//GEN-END:variables
}