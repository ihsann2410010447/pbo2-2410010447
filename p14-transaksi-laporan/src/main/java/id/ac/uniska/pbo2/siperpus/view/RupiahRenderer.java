package id.ac.uniska.pbo2.siperpus.view;

import id.ac.uniska.pbo2.siperpus.util.Format;
import java.awt.Component;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;

/**
 * Menampilkan angka bertipe Long sebagai rupiah (contoh: 3000 menjadi Rp3.000),
 * rata kanan.
 */
public class RupiahRenderer extends DefaultTableCellRenderer {

    public RupiahRenderer() {
        setHorizontalAlignment(SwingConstants.RIGHT);
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object nilai,
            boolean dipilih, boolean fokus, int baris, int kolom) {
        Object tampil = nilai instanceof Number angka ? Format.rupiah(angka.longValue()) : nilai;
        return super.getTableCellRendererComponent(table, tampil, dipilih, fokus, baris, kolom);
    }
}
