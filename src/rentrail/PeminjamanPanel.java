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
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import rentrail.Entity.barang_entity;
import rentrail.Entity.detail_peminjaman_entity;
import rentrail.Entity.pembayaran_entity;
import rentrail.Entity.peminjam_entity;
import rentrail.Entity.peminjaman_entity;
import rentrail.Imple.barang_imple;
import rentrail.Imple.peminjam_imple;
import rentrail.Imple.peminjaman_imple;
import rentrail.Interface.barang_interface;
import rentrail.Interface.peminjam_interface;
import rentrail.Interface.peminjaman_interface;

public class PeminjamanPanel extends JPanel {

    private final MainMenu mainMenu;
    private final peminjam_interface peminjamService = new peminjam_imple();
    private final barang_interface barangService = new barang_imple();
    private final peminjaman_interface peminjamanService = new peminjaman_imple();

    private JComboBox<peminjam_entity> cmbPeminjam;
    private JTextField txtTanggalPinjam;
    private JTextField txtTanggalKembali;
    private JTextField txtDurasi;
    private JTextArea txtCatatan;

    private JComboBox<barang_entity> cmbBarang;
    private JSpinner spnJumlah;
    private DefaultTableModel tableModel;
    private JTable tblDetail;

    private JLabel lblTotalItem;
    private JLabel lblTotalSewa;
    private JTextField txtPembayaranAwal;
    private JComboBox<String> cmbMetodePembayaran;
    private JLabel lblSisaTagihan;

    private final List<detail_peminjaman_entity> draftItems = new ArrayList<>();

    public PeminjamanPanel(MainMenu mainMenu) {
        this.mainMenu = mainMenu;
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Header dengan judul dan tombol Admin
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.add(new JLabel("RenTrail - Input Transaksi Penyewaan Baru"), BorderLayout.WEST);
        JButton btnAdmin = new JButton("Admin");
        btnAdmin.addActionListener(e -> mainMenu.showAdmin());
        topBar.add(btnAdmin, BorderLayout.EAST);
        add(topBar, BorderLayout.NORTH);

        // Panel tengah berisi form info transaksi + daftar barang
        JPanel centerPanel = new JPanel(new BorderLayout(8, 8));

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Informasi Transaksi"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        cmbPeminjam = new JComboBox<>();
        txtTanggalPinjam = new JTextField(LocalDate.now().toString(), 12);
        txtTanggalKembali = new JTextField(LocalDate.now().plusDays(1).toString(), 12);
        txtDurasi = new JTextField("1", 6);
        txtDurasi.setEditable(false);
        txtCatatan = new JTextArea(2, 30);

        DocumentListener dateListener = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                hitungUlangRingkasan();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                hitungUlangRingkasan();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                hitungUlangRingkasan();
            }
        };
        txtTanggalPinjam.getDocument().addDocumentListener(dateListener);
        txtTanggalKembali.getDocument().addDocumentListener(dateListener);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0;
        formPanel.add(new JLabel("Peminjam:"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        gbc.gridwidth = 3;
        formPanel.add(cmbPeminjam, gbc);

        gbc.gridwidth = 1;
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        formPanel.add(new JLabel("Tanggal Pinjam (YYYY-MM-DD):"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 0.4;
        formPanel.add(txtTanggalPinjam, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0;
        formPanel.add(new JLabel("Tanggal Kembali (YYYY-MM-DD):"), gbc);
        gbc.gridx = 3;
        gbc.weightx = 0.4;
        formPanel.add(txtTanggalKembali, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0;
        formPanel.add(new JLabel("Durasi (hari):"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 0.2;
        formPanel.add(txtDurasi, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0;
        formPanel.add(new JLabel("Catatan:"), gbc);
        gbc.gridx = 3;
        gbc.weightx = 1;
        formPanel.add(new JScrollPane(txtCatatan), gbc);

        centerPanel.add(formPanel, BorderLayout.NORTH);

        // Panel daftar barang
        JPanel itemPanel = new JPanel(new BorderLayout(6, 6));
        itemPanel.setBorder(BorderFactory.createTitledBorder("Daftar Barang yang Disewa"));

        JPanel addItemBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        cmbBarang = new JComboBox<>();
        spnJumlah = new JSpinner(new SpinnerNumberModel(1, 1, 9999, 1));
        JButton btnTambahItem = new JButton("Tambah Barang");
        JButton btnHapusItem = new JButton("Hapus Item");
        JButton btnMuatUlang = new JButton("Muat Ulang Data");

        btnTambahItem.addActionListener(e -> tambahBarang());
        btnHapusItem.addActionListener(e -> hapusItem());
        btnMuatUlang.addActionListener(e -> loadMasterOptions());

        addItemBar.add(new JLabel("Barang:"));
        addItemBar.add(cmbBarang);
        addItemBar.add(new JLabel("Jumlah:"));
        addItemBar.add(spnJumlah);
        addItemBar.add(btnTambahItem);
        addItemBar.add(btnHapusItem);
        addItemBar.add(btnMuatUlang);

        itemPanel.add(addItemBar, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(
                new Object[]{"Kode", "Nama Barang", "Harga/Hari", "Denda/Hari", "Stok", "Jumlah", "Subtotal"},
                0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblDetail = new JTable(tableModel);
        itemPanel.add(new JScrollPane(tblDetail), BorderLayout.CENTER);

        centerPanel.add(itemPanel, BorderLayout.CENTER);
        add(centerPanel, BorderLayout.CENTER);

        // Panel ringkasan biaya + tombol utama
        JPanel bottomPanel = new JPanel(new BorderLayout(8, 8));
        JPanel summaryPanel = new JPanel(new GridBagLayout());
        summaryPanel.setBorder(BorderFactory.createTitledBorder("Ringkasan Biaya & Pembayaran Awal"));
        GridBagConstraints sg = new GridBagConstraints();
        sg.insets = new Insets(4, 6, 4, 6);
        sg.anchor = GridBagConstraints.WEST;

        lblTotalItem = new JLabel("0");
        lblTotalSewa = new JLabel("Rp 0");
        txtPembayaranAwal = new JTextField("0", 12);
        cmbMetodePembayaran = new JComboBox<>(new String[]{
            pembayaran_entity.METODE_TUNAI,
            pembayaran_entity.METODE_TRANSFER,
            pembayaran_entity.METODE_QRIS,
            pembayaran_entity.METODE_E_WALLET,
            pembayaran_entity.METODE_LAINNYA
        });
        lblSisaTagihan = new JLabel("Rp 0");

        txtPembayaranAwal.getDocument().addDocumentListener(dateListener);

        sg.gridx = 0;
        sg.gridy = 0;
        summaryPanel.add(new JLabel("Total Item:"), sg);
        sg.gridx = 1;
        summaryPanel.add(lblTotalItem, sg);

        sg.gridx = 2;
        summaryPanel.add(new JLabel("Total Biaya Sewa:"), sg);
        sg.gridx = 3;
        summaryPanel.add(lblTotalSewa, sg);

        sg.gridx = 0;
        sg.gridy = 1;
        summaryPanel.add(new JLabel("Pembayaran Awal (Rp):"), sg);
        sg.gridx = 1;
        summaryPanel.add(txtPembayaranAwal, sg);

        sg.gridx = 2;
        summaryPanel.add(new JLabel("Metode:"), sg);
        sg.gridx = 3;
        summaryPanel.add(cmbMetodePembayaran, sg);

        sg.gridx = 4;
        summaryPanel.add(new JLabel("Sisa Tagihan:"), sg);
        sg.gridx = 5;
        summaryPanel.add(lblSisaTagihan, sg);

        bottomPanel.add(summaryPanel, BorderLayout.CENTER);

        JPanel actionBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        JButton btnReset = new JButton("Reset");
        JButton btnSimpan = new JButton("Simpan Peminjaman");
        btnReset.addActionListener(e -> resetForm(true));
        btnSimpan.addActionListener(e -> simpanTransaksi());
        actionBar.add(btnReset);
        actionBar.add(btnSimpan);
        bottomPanel.add(actionBar, BorderLayout.SOUTH);

        add(bottomPanel, BorderLayout.SOUTH);
    }

    public void loadMasterOptions() {
        try {
            cmbPeminjam.removeAllItems();
            for (peminjam_entity p : peminjamService.getAktif()) {
                cmbPeminjam.addItem(p);
            }
            cmbBarang.removeAllItems();
            for (barang_entity b : barangService.getAktifTersedia()) {
                cmbBarang.addItem(b);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Gagal memuat data peminjam/barang:\n" + ex.getMessage(),
                    "Error Database",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void tambahBarang() {
        barang_entity selected = (barang_entity) cmbBarang.getSelectedItem();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Pilih barang terlebih dahulu.");
            return;
        }
        int jumlah = (Integer) spnJumlah.getValue();
        if (jumlah <= 0) {
            JOptionPane.showMessageDialog(this, "Jumlah sewa harus lebih dari nol.");
            return;
        }

        detail_peminjaman_entity existing = null;
        for (detail_peminjaman_entity d : draftItems) {
            if (d.getIdBarang() == selected.getIdBarang()) {
                existing = d;
                break;
            }
        }

        int totalJumlah = (existing == null ? 0 : existing.getJumlahPinjam()) + jumlah;
        if (totalJumlah > selected.getStokTersedia()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Jumlah sewa melebihi stok tersedia (" + selected.getStokTersedia() + ")."
            );
            return;
        }

        if (existing != null) {
            existing.setJumlahPinjam(totalJumlah);
        } else {
            detail_peminjaman_entity d = new detail_peminjaman_entity();
            d.setIdBarang(selected.getIdBarang());
            d.setKodeBarang(selected.getKodeBarang());
            d.setNamaBarang(selected.getNamaBarang());
            d.setStokTersedia(selected.getStokTersedia());
            d.setJumlahPinjam(jumlah);
            d.setHargaSewaPerHari(selected.getHargaSewaPerHari());
            d.setDendaPerHari(selected.getDendaPerHari());
            draftItems.add(d);
        }

        spnJumlah.setValue(1);
        hitungUlangRingkasan();
    }

    private void hapusItem() {
        int row = tblDetail.getSelectedRow();
        if (row < 0 || row >= draftItems.size()) {
            JOptionPane.showMessageDialog(this, "Pilih baris barang yang akan dihapus.");
            return;
        }
        draftItems.remove(row);
        hitungUlangRingkasan();
    }

    private long getDurasiHari() {
        try {
            LocalDate pinjam = LocalDate.parse(txtTanggalPinjam.getText().trim());
            LocalDate kembali = LocalDate.parse(txtTanggalKembali.getText().trim());
            return ChronoUnit.DAYS.between(pinjam, kembali);
        } catch (DateTimeParseException ex) {
            return -1;
        }
    }

    private void hitungUlangRingkasan() {
        long durasi = getDurasiHari();
        txtDurasi.setText(durasi >= 1 ? String.valueOf(durasi) : "-");
        long durasiCalc = Math.max(0, durasi);

        tableModel.setRowCount(0);
        int totalUnit = 0;
        BigDecimal totalSewa = BigDecimal.ZERO;

        for (detail_peminjaman_entity d : draftItems) {
            BigDecimal subtotal = d.getHargaSewaPerHari()
                    .multiply(BigDecimal.valueOf(d.getJumlahPinjam()))
                    .multiply(BigDecimal.valueOf(durasiCalc));
            d.setSubtotalSewa(subtotal);
            totalUnit += d.getJumlahPinjam();
            totalSewa = totalSewa.add(subtotal);

            tableModel.addRow(new Object[]{
                d.getKodeBarang(),
                d.getNamaBarang(),
                d.getHargaSewaPerHari().toPlainString(),
                d.getDendaPerHari().toPlainString(),
                d.getStokTersedia(),
                d.getJumlahPinjam(),
                subtotal.toPlainString()
            });
        }

        BigDecimal bayarAwal = parseBigDecimalSafe(txtPembayaranAwal.getText());
        BigDecimal sisa = totalSewa.subtract(bayarAwal);

        lblTotalItem.setText(String.valueOf(totalUnit));
        lblTotalSewa.setText("Rp " + totalSewa.toPlainString());
        lblSisaTagihan.setText("Rp " + sisa.toPlainString());
    }

    private void simpanTransaksi() {
        peminjam_entity peminjam = (peminjam_entity) cmbPeminjam.getSelectedItem();
        if (peminjam == null) {
            JOptionPane.showMessageDialog(this, "Pilih peminjam terlebih dahulu.");
            return;
        }

        LocalDate tanggalPinjam;
        LocalDate tanggalKembali;
        try {
            tanggalPinjam = LocalDate.parse(txtTanggalPinjam.getText().trim());
            tanggalKembali = LocalDate.parse(txtTanggalKembali.getText().trim());
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Format tanggal harus YYYY-MM-DD.");
            return;
        }

        if (!tanggalKembali.isAfter(tanggalPinjam)) {
            JOptionPane.showMessageDialog(this, "Tanggal kembali harus setelah tanggal pinjam.");
            return;
        }

        if (draftItems.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Tambahkan minimal satu barang.");
            return;
        }

        BigDecimal bayarAwal;
        try {
            String raw = txtPembayaranAwal.getText().trim();
            bayarAwal = raw.isEmpty() ? BigDecimal.ZERO : new BigDecimal(raw);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Nominal pembayaran awal tidak valid.");
            return;
        }

        peminjaman_entity header = new peminjaman_entity();
        header.setIdPeminjam(peminjam.getIdPeminjam());
        header.setTanggalPinjam(tanggalPinjam);
        header.setTanggalKembaliRencana(tanggalKembali);
        header.setCatatan(txtCatatan.getText());

        String metode = (String) cmbMetodePembayaran.getSelectedItem();

        try {
            peminjaman_entity saved = peminjamanService.insertTransaksi(header, draftItems, bayarAwal, metode);
            JOptionPane.showMessageDialog(
                    this,
                    "Data berhasil disimpan.\nKode Transaksi: " + saved.getKodePeminjaman()
                    + "\nTotal Tagihan: Rp " + saved.getTotalTagihan().toPlainString()
            );
            resetForm(false);
            loadMasterOptions();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Gagal menyimpan transaksi:\n" + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void resetForm(boolean confirm) {
        if (confirm && (!draftItems.isEmpty() || !txtCatatan.getText().isBlank())) {
            int ok = JOptionPane.showConfirmDialog(
                    this,
                    "Kosongkan draft transaksi saat ini?",
                    "Konfirmasi Reset",
                    JOptionPane.YES_NO_OPTION
            );
            if (ok != JOptionPane.YES_OPTION) {
                return;
            }
        }
        txtTanggalPinjam.setText(LocalDate.now().toString());
        txtTanggalKembali.setText(LocalDate.now().plusDays(1).toString());
        txtCatatan.setText("");
        txtPembayaranAwal.setText("0");
        cmbMetodePembayaran.setSelectedIndex(0);
        spnJumlah.setValue(1);
        draftItems.clear();
        hitungUlangRingkasan();
    }

    private BigDecimal parseBigDecimalSafe(String text) {
        try {
            String raw = text == null ? "" : text.trim();
            return raw.isEmpty() ? BigDecimal.ZERO : new BigDecimal(raw);
        } catch (NumberFormatException ex) {
            return BigDecimal.ZERO;
        }
    }
}
