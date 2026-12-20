package id.ac.uniska.pbo2.siperpus.view;

import id.ac.uniska.pbo2.siperpus.model.BarisLaporan;
import id.ac.uniska.pbo2.siperpus.util.Format;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.table.AbstractTableModel;

/**
 * Model tabel untuk daftar peminjaman (halaman Peminjaman dan tab Daftar
 * Peminjaman).
 */
public class BarisLaporanTableModel extends AbstractTableModel {

    private static final String[] KOLOM = {"No", "NPM", "Nama", "Kode", "Judul",
        "Tgl Pinjam", "Jatuh Tempo", "Tgl Kembali", "Denda", "Status"};

    private List<BarisLaporan> data = new ArrayList<>();
    private LocalDate acuan = LocalDate.now();

    /**
     * Mengganti seluruh isi tabel. Tanggal acuan dipakai untuk menentukan
     * status.
     */
    public void setBaris(List<BarisLaporan> baru, LocalDate acuanBaru) {
        this.data = new ArrayList<>(baru);
        this.acuan = acuanBaru;
        fireTableDataChanged();
    }

    public BarisLaporan getBaris(int indeks) {
        return data.get(indeks);
    }

    @Override
    public int getRowCount() {
        return data.size();
    }

    @Override
    public int getColumnCount() {
        return KOLOM.length;
    }

    @Override
    public String getColumnName(int kolom) {
        return KOLOM[kolom];
    }

    /**
     * Kolom Denda bertipe Long agar RupiahRenderer dan ekspor CSV memakai
     * angka.
     */
    @Override
    public Class<?> getColumnClass(int kolom) {
        return switch (kolom) {
            case 0 ->
                Integer.class;
            case 8 ->
                Long.class;
            default ->
                String.class;
        };
    }

    @Override
    public Object getValueAt(int baris, int kolom) {
        BarisLaporan b = data.get(baris);
        return switch (kolom) {
            case 0 ->
                baris + 1;
            case 1 ->
                b.npm();
            case 2 ->
                b.namaAnggota();
            case 3 ->
                b.kodeBuku();
            case 4 ->
                b.judulBuku();
            case 5 ->
                Format.tanggal(b.tanggalPinjam());
            case 6 ->
                Format.tanggal(b.jatuhTempo());
            case 7 ->
                Format.tanggal(b.tanggalKembali());
            case 8 ->
                b.denda();
            default ->
                b.status(acuan);
        };
    }
}
