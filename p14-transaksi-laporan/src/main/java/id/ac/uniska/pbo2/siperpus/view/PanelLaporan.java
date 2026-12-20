package id.ac.uniska.pbo2.siperpus.view;

import id.ac.uniska.pbo2.siperpus.model.BarisLaporan;
import id.ac.uniska.pbo2.siperpus.model.RekapBuku;
import id.ac.uniska.pbo2.siperpus.model.StatusPeminjaman;
import java.awt.print.PrinterException;
import java.io.File;
import java.nio.file.Path;
import java.text.MessageFormat;
import java.time.LocalDate;
import java.util.List;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.TableModel;

/**
 * Halaman laporan: daftar peminjaman dan rekap per buku, dengan penyaring,
 * ekspor CSV, dan cetak.
 */
public class PanelLaporan extends javax.swing.JPanel {

    // Dibuat sebelum initComponents() karena dipakai sebagai model kedua JTable
    private final BarisLaporanTableModel peminjamanModel = new BarisLaporanTableModel();
    private final RekapBukuTableModel rekapModel = new RekapBukuTableModel();

    /** Membuat panel baru. */
    public PanelLaporan() {
        initComponents();
        // Kode tambahan yang tidak tersedia di jendela Properties
        dariField.putClientProperty("JTextField.placeholderText", "dd/mm/yyyy");
        sampaiField.putClientProperty("JTextField.placeholderText", "dd/mm/yyyy");
        peminjamanTable.setDefaultRenderer(Long.class, new RupiahRenderer());
        peminjamanTable.getColumnModel().getColumn(0).setPreferredWidth(40);
        peminjamanTable.getColumnModel().getColumn(4).setPreferredWidth(200);
        rekapTable.setDefaultRenderer(Long.class, new RupiahRenderer());
        rekapTable.getColumnModel().getColumn(1).setPreferredWidth(280);
    }

    public void setRentang(String dari, String sampai) {
        dariField.setText(dari);
        sampaiField.setText(sampai);
    }

    public String getDari() {
        return dariField.getText();
    }

    public String getSampai() {
        return sampaiField.getText();
    }

    public StatusPeminjaman getStatus() {
        return (StatusPeminjaman) statusCombo.getSelectedItem();
    }

    public javax.swing.JButton getTampilkanButton() {
        return tampilkanButton;
    }

    public javax.swing.JButton getEksporButton() {
        return eksporButton;
    }

    public javax.swing.JButton getCetakButton() {
        return cetakButton;
    }

    public void tampilkanLaporan(List<BarisLaporan> peminjaman, List<RekapBuku> rekap,
            LocalDate acuan) {
        peminjamanModel.setBaris(peminjaman, acuan);
        rekapModel.setData(rekap); // sesuaikan dengan nama method di RekapBukuTableModel
    }

    public void tampilkanRingkasan(String teks) {
        ringkasanLabel.setText(teks);
    }

    public void tampilkanInfo(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Informasi",
                JOptionPane.INFORMATION_MESSAGE);
    }

    public void tampilkanPeringatan(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Peringatan",
                JOptionPane.WARNING_MESSAGE);
    }

    public void tampilkanKesalahan(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Kesalahan",
                JOptionPane.ERROR_MESSAGE);
    }

    /** Judul tab yang sedang terbuka: "Daftar Peminjaman" atau "Rekap per Buku". */
    public String getJudulLaporanAktif() {
        return jenisLaporanTab.getTitleAt(jenisLaporanTab.getSelectedIndex());
    }

    private JTable getTabelAktif() {
        return jenisLaporanTab.getSelectedIndex() == 0 ? peminjamanTable : rekapTable;
    }

    public TableModel getModelAktif() {
        return getTabelAktif().getModel();
    }

    /** Dialog simpan file. Mengembalikan null jika dibatalkan. */
    public Path pilihFileCsv(String namaAwal) {
        JFileChooser pemilih = new JFileChooser();
        pemilih.setDialogTitle("Simpan laporan");
        pemilih.setFileFilter(new FileNameExtensionFilter("File CSV (*.csv)", "csv"));
        pemilih.setSelectedFile(new File(namaAwal));
        if (pemilih.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return null;
        }
        File file = pemilih.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".csv")) {
            file = new File(file.getParentFile(), file.getName() + ".csv");
        }
        if (file.exists() && JOptionPane.showConfirmDialog(this,
                file.getName() + " sudah ada. Timpa?", "Konfirmasi",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return null;
        }
        return file.toPath();
    }

    /** Mencetak tabel aktif. Mengembalikan false jika pengguna membatalkan. */
    public boolean cetakTabelAktif(String judul) throws PrinterException {
        return getTabelAktif().print(JTable.PrintMode.FIT_WIDTH,
                new MessageFormat(judul), new MessageFormat("Halaman {0}"));
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        penyaringPanel = new javax.swing.JPanel();
        dariLabel = new javax.swing.JLabel();
        dariField = new javax.swing.JTextField();
        sampaiLabel = new javax.swing.JLabel();
        sampaiField = new javax.swing.JTextField();
        statusLabel = new javax.swing.JLabel();
        statusCombo = new javax.swing.JComboBox<>();
        tampilkanButton = new javax.swing.JButton();
        jenisLaporanTab = new javax.swing.JTabbedPane();
        peminjamanScroll = new javax.swing.JScrollPane();
        peminjamanTable = new javax.swing.JTable();
        rekapScroll = new javax.swing.JScrollPane();
        rekapTable = new javax.swing.JTable();
        bawahPanel = new javax.swing.JPanel();
        ringkasanLabel = new javax.swing.JLabel();
        tombolPanel = new javax.swing.JPanel();
        eksporButton = new javax.swing.JButton();
        cetakButton = new javax.swing.JButton();

        setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 12, 12, 12));
        setLayout(new java.awt.BorderLayout());

        penyaringPanel.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));

        dariLabel.setText("Tanggal pinjam dari");
        penyaringPanel.add(dariLabel);

        dariField.setColumns(9);
        penyaringPanel.add(dariField);

        sampaiLabel.setText("sampai");
        penyaringPanel.add(sampaiLabel);

        sampaiField.setColumns(9);
        penyaringPanel.add(sampaiField);

        statusLabel.setText("Status");
        penyaringPanel.add(statusLabel);

        statusCombo.setModel(new javax.swing.DefaultComboBoxModel<>(id.ac.uniska.pbo2.siperpus.model.StatusPeminjaman.values()));
        penyaringPanel.add(statusCombo);

        tampilkanButton.setText("Tampilkan");
        penyaringPanel.add(tampilkanButton);

        add(penyaringPanel);

        peminjamanTable.setModel(peminjamanModel);
        peminjamanScroll.setViewportView(peminjamanTable);

        jenisLaporanTab.addTab("tab1", peminjamanScroll);

        rekapTable.setModel(rekapModel);
        rekapScroll.setViewportView(rekapTable);

        jenisLaporanTab.addTab("tab2", rekapScroll);

        add(jenisLaporanTab);

        bawahPanel.setLayout(new java.awt.BorderLayout());

        ringkasanLabel.setText(" ");
        bawahPanel.add(ringkasanLabel);

        tombolPanel.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT));

        eksporButton.setText("Ekspor CSV");
        tombolPanel.add(eksporButton);

        cetakButton.setText("Cetak");
        tombolPanel.add(cetakButton);

        bawahPanel.add(tombolPanel);

        add(bawahPanel);
    }// </editor-fold>//GEN-END:initComponents


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel bawahPanel;
    private javax.swing.JButton cetakButton;
    private javax.swing.JTextField dariField;
    private javax.swing.JLabel dariLabel;
    private javax.swing.JButton eksporButton;
    private javax.swing.JTabbedPane jenisLaporanTab;
    private javax.swing.JScrollPane peminjamanScroll;
    private javax.swing.JTable peminjamanTable;
    private javax.swing.JPanel penyaringPanel;
    private javax.swing.JScrollPane rekapScroll;
    private javax.swing.JTable rekapTable;
    private javax.swing.JLabel ringkasanLabel;
    private javax.swing.JTextField sampaiField;
    private javax.swing.JLabel sampaiLabel;
    private javax.swing.JComboBox<id.ac.uniska.pbo2.siperpus.model.StatusPeminjaman> statusCombo;
    private javax.swing.JLabel statusLabel;
    private javax.swing.JButton tampilkanButton;
    private javax.swing.JPanel tombolPanel;
    // End of variables declaration//GEN-END:variables
}
