package rentrail;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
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
import rentrail.Entity.detail_peminjaman_entity;
import rentrail.Entity.detail_pengembalian_entity;
import rentrail.Entity.peminjaman_entity;
import rentrail.Entity.pengembalian_entity;
import rentrail.Imple.peminjaman_imple;
import rentrail.Imple.pengembalian_imple;
import rentrail.Interface.peminjaman_interface;
import rentrail.Interface.pengembalian_interface;

public class PengembalianPanel extends JPanel {

    private final peminjaman_interface peminjamanService = new peminjaman_imple();
    private final pengembalian_interface pengembalianService = new pengembalian_imple();

    private JComboBox<peminjaman_entity> cmbTransaksi;
    private JTextField txtTanggalKembaliAktual;
    private JTextField txtCatatan;
    private JLabel lblInfoTransaksi;
    private JLabel lblEstimasiDenda;
    private DefaultTableModel tableModel;
    private JTable table;

    private peminjaman_entity currentTransaksi;

    public PengembalianPanel() {
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel topPanel = new JPanel(new GridBagLayout());
        topPanel.setBorder(BorderFactory.createTitledBorder("Proses Pengembalian Barang"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        cmbTransaksi = new JComboBox<>();
        cmbTransaksi.addActionListener(e -> loadSelectedTransaksi());
        txtTanggalKembaliAktual = new JTextField(LocalDate.now().toString(), 12);
        txtCatatan = new JTextField(25);
        lblInfoTransaksi = new JLabel("-");
        JButton btnMuat = new JButton("Muat Ulang Transaksi");
        btnMuat.addActionListener(e -> loadTransaksiBerjalan());

        gbc.gridx = 0; gbc.gridy = 0; topPanel.add(new JLabel("Transaksi Berjalan:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1; topPanel.add(cmbTransaksi, gbc);
        gbc.gridx = 2; gbc.weightx = 0; topPanel.add(btnMuat, gbc);

        gbc.gridx = 0; gbc.gridy = 1; topPanel.add(new JLabel("Tanggal Pengembalian (YYYY-MM-DD):"), gbc);
        gbc.gridx = 1; topPanel.add(txtTanggalKembaliAktual, gbc);
        gbc.gridx = 2; topPanel.add(lblInfoTransaksi, gbc);

        gbc.gridx = 0; gbc.gridy = 2; topPanel.add(new JLabel("Catatan Pengembalian:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 2; topPanel.add(txtCatatan, gbc);
        add(topPanel, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(
                new Object[]{"ID Detail", "Kode", "Nama Barang", "Pinjam", "Selesai", "Sisa",
                    "Denda/Hari", "Baik", "Rusak", "Hilang"},
                0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 7 || column == 8 || column == 9;
            }
        };
        table = new JTable(tableModel);
        tableModel.addTableModelListener(e -> hitungEstimasiDenda());
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        lblEstimasiDenda = new JLabel("Total Denda Baru: Rp 0");
        bottomPanel.add(lblEstimasiDenda, BorderLayout.WEST);

        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        JButton btnHitung = new JButton("Hitung Denda");
        JButton btnSimpan = new JButton("Simpan Pengembalian");
        btnHitung.addActionListener(e -> hitungEstimasiDenda());
        btnSimpan.addActionListener(e -> simpanPengembalian());
        btnBar.add(btnHitung);
        btnBar.add(btnSimpan);
        bottomPanel.add(btnBar, BorderLayout.EAST);

        add(bottomPanel, BorderLayout.SOUTH);
    }

    public void loadTransaksiBerjalan() {
        try {
            cmbTransaksi.removeAllItems();
            List<peminjaman_entity> list = peminjamanService.getBerjalan();
            for (peminjaman_entity p : list) {
                cmbTransaksi.addItem(p);
            }
            if (list.isEmpty()) {
                currentTransaksi = null;
                tableModel.setRowCount(0);
                lblInfoTransaksi.setText("Tidak ada transaksi berjalan.");
                lblEstimasiDenda.setText("Total Denda Baru: Rp 0");
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat transaksi berjalan:\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadSelectedTransaksi() {
        peminjaman_entity selected = (peminjaman_entity) cmbTransaksi.getSelectedItem();
        if (selected == null) {
            currentTransaksi = null;
            tableModel.setRowCount(0);
            return;
        }
        try {
            currentTransaksi = peminjamanService.getById(selected.getIdPeminjaman());
            if (currentTransaksi == null) {
                return;
            }
            lblInfoTransaksi.setText("Pinjam: " + currentTransaksi.getTanggalPinjam()
                    + " | Jatuh Tempo: " + currentTransaksi.getTanggalKembaliRencana());
            tableModel.setRowCount(0);
            for (detail_peminjaman_entity d : currentTransaksi.getDetailList()) {
                if (d.getSisaBelumDiselesaikan() > 0) {
                    tableModel.addRow(new Object[]{
                        FormatId.format(FormatId.PREFIX_DETAIL, d.getIdDetail()),
                        d.getKodeBarang(),
                        d.getNamaBarang(),
                        d.getJumlahPinjam(),
                        d.getJumlahDiselesaikan(),
                        d.getSisaBelumDiselesaikan(),
                        d.getDendaPerHari().toPlainString(),
                        0,
                        0,
                        0
                    });
                }
            }
            hitungEstimasiDenda();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat detail transaksi:\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void hitungEstimasiDenda() {
        if (currentTransaksi == null) {
            lblEstimasiDenda.setText("Total Denda Baru: Rp 0");
            return;
        }
        LocalDate tglAktual;
        try {
            tglAktual = LocalDate.parse(txtTanggalKembaliAktual.getText().trim());
        } catch (DateTimeParseException ex) {
            lblEstimasiDenda.setText("Format tanggal tidak valid.");
            return;
        }
        long hariTerlambat = Math.max(0, ChronoUnit.DAYS.between(currentTransaksi.getTanggalKembaliRencana(), tglAktual));
        BigDecimal totalDenda = BigDecimal.ZERO;

        for (int i = 0; i < tableModel.getRowCount(); i++) {
            int baik = parseIntSafe(tableModel.getValueAt(i, 7));
            int rusak = parseIntSafe(tableModel.getValueAt(i, 8));
            int hilang = parseIntSafe(tableModel.getValueAt(i, 9));
            int unit = baik + rusak + hilang;
            if (unit > 0) {
                BigDecimal dendaPerHari = new BigDecimal(String.valueOf(tableModel.getValueAt(i, 6)));
                totalDenda = totalDenda.add(dendaPerHari
                        .multiply(BigDecimal.valueOf(unit))
                        .multiply(BigDecimal.valueOf(hariTerlambat)));
            }
        }
        lblEstimasiDenda.setText("Terlambat: " + hariTerlambat + " hari | Total Denda Baru: Rp " + totalDenda.toPlainString());
    }

    private void simpanPengembalian() {
        if (table.isEditing()) {
            table.getCellEditor().stopCellEditing();
        }
        if (currentTransaksi == null) {
            JOptionPane.showMessageDialog(this, "Pilih transaksi berjalan terlebih dahulu.");
            return;
        }
        LocalDate tglAktual;
        try {
            tglAktual = LocalDate.parse(txtTanggalKembaliAktual.getText().trim());
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Format tanggal pengembalian harus YYYY-MM-DD.");
            return;
        }

        List<detail_pengembalian_entity> items = new ArrayList<>();
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            int baik = parseIntSafe(tableModel.getValueAt(i, 7));
            int rusak = parseIntSafe(tableModel.getValueAt(i, 8));
            int hilang = parseIntSafe(tableModel.getValueAt(i, 9));
            if (baik + rusak + hilang > 0) {
                detail_pengembalian_entity d = new detail_pengembalian_entity();
                d.setIdDetailPeminjaman(FormatId.parseLongId(String.valueOf(tableModel.getValueAt(i, 0))));
                d.setJumlahBaik(baik);
                d.setJumlahRusak(rusak);
                d.setJumlahHilang(hilang);
                items.add(d);
            }
        }

        if (items.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Masukkan minimal satu jumlah barang (Baik/Rusak/Hilang).");
            return;
        }

        pengembalian_entity header = new pengembalian_entity();
        header.setIdPeminjaman(currentTransaksi.getIdPeminjaman());
        header.setTanggalPengembalian(tglAktual);
        header.setCatatan(txtCatatan.getText());

        try {
            pengembalian_entity saved = pengembalianService.insertPengembalian(header, items);
            BigDecimal totalDendaBaru = BigDecimal.ZERO;
            for (detail_pengembalian_entity d : saved.getDetailList()) {
                totalDendaBaru = totalDendaBaru.add(d.getDendaKeterlambatan());
            }
            JOptionPane.showMessageDialog(
                    this,
                    "Pengembalian berhasil disimpan.\nKode: " + saved.getKodePengembalian()
                    + "\nTotal Denda Baru: Rp " + totalDendaBaru.toPlainString()
            );
            txtCatatan.setText("");
            loadTransaksiBerjalan();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan pengembalian:\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private int parseIntSafe(Object val) {
        if (val == null) {
            return 0;
        }
        try {
            return Integer.parseInt(String.valueOf(val).trim());
        } catch (NumberFormatException ex) {
            return 0;
        }
    }
}
