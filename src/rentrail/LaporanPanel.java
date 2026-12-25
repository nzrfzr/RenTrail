package rentrail;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.print.PrinterException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import rentrail.Imple.laporan_imple;
import rentrail.Interface.laporan_interface;

public class LaporanPanel extends JPanel {

    private static final String LAP_PEMINJAMAN = "Riwayat Penyewaan";
    private static final String LAP_PENGEMBALIAN = "Riwayat Pengembalian";
    private static final String LAP_STOK = "Rekap Stok Barang";
    private static final String LAP_PEMBAYARAN = "Pembayaran & Piutang";
    private static final String LAP_KETERLAMBATAN = "Barang Dipinjam / Terlambat";

    private final laporan_interface service = new laporan_imple();

    private JComboBox<String> cmbJenis;
    private JTextField txtDari;
    private JTextField txtSampai;
    private JComboBox<String> cmbStatus;
    private JTextField txtKeyword;
    private DefaultTableModel tableModel;
    private JTable table;

    public LaporanPanel() {
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        filterPanel.setBorder(BorderFactory.createTitledBorder("Filter Laporan"));

        cmbJenis = new JComboBox<>(new String[]{
            LAP_PEMINJAMAN,
            LAP_PENGEMBALIAN,
            LAP_STOK,
            LAP_PEMBAYARAN,
            LAP_KETERLAMBATAN
        });
        txtDari = new JTextField(10);
        txtSampai = new JTextField(10);
        cmbStatus = new JComboBox<>(new String[]{"SEMUA", "BERJALAN", "SELESAI", "DIBATALKAN"});
        txtKeyword = new JTextField(12);

        JButton btnTampilkan = new JButton("Tampilkan/Cari");
        JButton btnReset = new JButton("Reset Filter");
        JButton btnCetak = new JButton("Cetak");

        btnTampilkan.addActionListener(e -> loadLaporan());
        btnReset.addActionListener(e -> {
            txtDari.setText("");
            txtSampai.setText("");
            cmbStatus.setSelectedIndex(0);
            txtKeyword.setText("");
            loadLaporan();
        });
        btnCetak.addActionListener(e -> cetakTabel());

        filterPanel.add(new JLabel("Jenis:"));
        filterPanel.add(cmbJenis);
        filterPanel.add(new JLabel("Dari (YYYY-MM-DD):"));
        filterPanel.add(txtDari);
        filterPanel.add(new JLabel("Sampai:"));
        filterPanel.add(txtSampai);
        filterPanel.add(new JLabel("Status:"));
        filterPanel.add(cmbStatus);
        filterPanel.add(new JLabel("Kata Kunci:"));
        filterPanel.add(txtKeyword);
        filterPanel.add(btnTampilkan);
        filterPanel.add(btnReset);
        filterPanel.add(btnCetak);

        add(filterPanel, BorderLayout.NORTH);

        tableModel = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    public void loadLaporan() {
        String jenis = (String) cmbJenis.getSelectedItem();
        LocalDate dari = parseDateOptional(txtDari.getText());
        LocalDate sampai = parseDateOptional(txtSampai.getText());
        if ((txtDari.getText() != null && !txtDari.getText().isBlank() && dari == null)
                || (txtSampai.getText() != null && !txtSampai.getText().isBlank() && sampai == null)) {
            JOptionPane.showMessageDialog(this, "Format tanggal filter harus YYYY-MM-DD.");
            return;
        }

        try {
            tableModel.setRowCount(0);
            if (LAP_PEMINJAMAN.equals(jenis)) {
                tableModel.setColumnIdentifiers(new Object[]{
                    "Kode", "Peminjam", "Tgl Pinjam", "Tgl Kembali", "Hari",
                    "Total Sewa", "Total Denda", "Total Tagihan", "Status"
                });
                fillRows(service.getLaporanPeminjaman(dari, sampai, (String) cmbStatus.getSelectedItem()));
            } else if (LAP_PENGEMBALIAN.equals(jenis)) {
                tableModel.setColumnIdentifiers(new Object[]{
                    "Kode Kembali", "Kode Pinjam", "Peminjam", "Tgl Aktual", "Barang",
                    "Baik", "Rusak", "Hilang", "Terlambat (Hari)", "Denda"
                });
                fillRows(service.getLaporanPengembalian(dari, sampai));
            } else if (LAP_STOK.equals(jenis)) {
                tableModel.setColumnIdentifiers(new Object[]{
                    "Kode Barang", "Nama Barang", "Stok Total", "Tersedia", "Dipinjam", "Perawatan"
                });
                fillRows(service.getLaporanStok(txtKeyword.getText()));
            } else if (LAP_PEMBAYARAN.equals(jenis)) {
                tableModel.setColumnIdentifiers(new Object[]{
                    "Kode", "Peminjam", "Tgl Pinjam", "Total Tagihan",
                    "Total Bayar", "Total Refund", "Pembayaran Bersih", "Sisa Tagihan", "Status Bayar"
                });
                fillRows(service.getLaporanPembayaran(dari, sampai));
            } else if (LAP_KETERLAMBATAN.equals(jenis)) {
                tableModel.setColumnIdentifiers(new Object[]{
                    "Kode", "Peminjam", "Tgl Pinjam", "Jatuh Tempo",
                    "Terlambat (Hari)", "Barang", "Sisa Unit", "Denda/Hari", "Estimasi Denda"
                });
                fillRows(service.getLaporanKeterlambatan());
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat laporan:\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void fillRows(List<Object[]> rows) {
        for (Object[] row : rows) {
            tableModel.addRow(row);
        }
    }

    private LocalDate parseDateOptional(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(raw.trim());
        } catch (DateTimeParseException ex) {
            return null;
        }
    }

    private void cetakTabel() {
        try {
            boolean done = table.print();
            if (!done) {
                JOptionPane.showMessageDialog(this, "Pencetakan dibatalkan.");
            }
        } catch (PrinterException ex) {
            JOptionPane.showMessageDialog(this, "Gagal mencetak tabel:\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
