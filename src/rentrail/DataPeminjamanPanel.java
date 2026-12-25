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
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import rentrail.Entity.detail_peminjaman_entity;
import rentrail.Entity.pembayaran_entity;
import rentrail.Entity.peminjaman_entity;
import rentrail.Entity.pengembalian_entity;
import rentrail.Imple.pembayaran_imple;
import rentrail.Imple.peminjaman_imple;
import rentrail.Imple.pengembalian_imple;
import rentrail.Interface.pembayaran_interface;
import rentrail.Interface.peminjaman_interface;
import rentrail.Interface.pengembalian_interface;

public class DataPeminjamanPanel extends JPanel {

    private final peminjaman_interface peminjamanService = new peminjaman_imple();
    private final pembayaran_interface pembayaranService = new pembayaran_imple();
    private final pengembalian_interface pengembalianService = new pengembalian_imple();

    private JTextField txtCari;
    private JComboBox<String> cmbStatus;
    private DefaultTableModel tableModel;
    private JTable table;

    public DataPeminjamanPanel() {
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        txtCari = new JTextField(20);
        cmbStatus = new JComboBox<>(new String[]{"SEMUA", "BERJALAN", "SELESAI", "DIBATALKAN"});
        JButton btnCari = new JButton("Cari");
        JButton btnRefresh = new JButton("Muat Ulang");
        btnCari.addActionListener(e -> loadTable());
        btnRefresh.addActionListener(e -> {
            txtCari.setText("");
            cmbStatus.setSelectedIndex(0);
            loadTable();
        });

        filterBar.add(new JLabel("Cari Kode/Peminjam:"));
        filterBar.add(txtCari);
        filterBar.add(new JLabel("Status:"));
        filterBar.add(cmbStatus);
        filterBar.add(btnCari);
        filterBar.add(btnRefresh);
        add(filterBar, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(
                new Object[]{"ID", "Kode", "Peminjam", "Tgl Pinjam", "Tgl Kembali",
                    "Total Sewa", "Total Denda", "Total Tagihan", "Dibayar", "Sisa",
                    "Status Bayar", "Status Transaksi"},
                0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel actionBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        JButton btnDetail = new JButton("Detail");
        JButton btnEdit = new JButton("Edit");
        JButton btnPembayaran = new JButton("Pembayaran / Refund");
        JButton btnBatalkan = new JButton("Batalkan Transaksi");

        btnDetail.addActionListener(e -> lihatDetail());
        btnEdit.addActionListener(e -> editTransaksi());
        btnPembayaran.addActionListener(e -> kelolaPembayaran());
        btnBatalkan.addActionListener(e -> batalkanTransaksi());

        actionBar.add(btnDetail);
        actionBar.add(btnEdit);
        actionBar.add(btnPembayaran);
        actionBar.add(btnBatalkan);
        add(actionBar, BorderLayout.SOUTH);
    }

    public void loadTable() {
        try {
            List<peminjaman_entity> list = peminjamanService.search(
                    txtCari.getText(),
                    (String) cmbStatus.getSelectedItem()
            );
            tableModel.setRowCount(0);
            for (peminjaman_entity p : list) {
                tableModel.addRow(new Object[]{
                    FormatId.format(FormatId.PREFIX_PEMINJAMAN, p.getIdPeminjaman()),
                    p.getKodePeminjaman(),
                    p.getNamaPeminjam(),
                    p.getTanggalPinjam(),
                    p.getTanggalKembaliRencana(),
                    p.getTotalSewa().toPlainString(),
                    p.getTotalDenda().toPlainString(),
                    p.getTotalTagihan().toPlainString(),
                    p.getPembayaranBersih().toPlainString(),
                    p.getSisaTagihan().toPlainString(),
                    p.getStatusPembayaran(),
                    p.getStatusTransaksi()
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat data peminjaman:\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private Long getSelectedId() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih transaksi terlebih dahulu.");
            return null;
        }
        return FormatId.parseLongId(String.valueOf(tableModel.getValueAt(row, 0)));
    }

    private void lihatDetail() {
        Long id = getSelectedId();
        if (id == null) {
            return;
        }
        try {
            peminjaman_entity p = peminjamanService.getById(id);
            if (p == null) {
                return;
            }
            List<pengembalian_entity> riwayatKembali = pengembalianService.getByPeminjaman(id);
            List<pembayaran_entity> riwayatBayar = pembayaranService.getByPeminjaman(id);

            StringBuilder sb = new StringBuilder();
            sb.append("Kode Transaksi: ").append(p.getKodePeminjaman()).append("\n");
            sb.append("Peminjam      : ").append(p.getNamaPeminjam()).append("\n");
            sb.append("Tanggal Pinjam: ").append(p.getTanggalPinjam()).append("\n");
            sb.append("Tgl Kembali   : ").append(p.getTanggalKembaliRencana()).append(" (").append(p.getLamaSewaHari()).append(" hari)\n");
            sb.append("Status        : ").append(p.getStatusTransaksi()).append(" | Bayar: ").append(p.getStatusPembayaran()).append("\n");
            sb.append("Total Sewa    : Rp ").append(p.getTotalSewa().toPlainString()).append("\n");
            sb.append("Total Denda   : Rp ").append(p.getTotalDenda().toPlainString()).append("\n");
            sb.append("Total Tagihan : Rp ").append(p.getTotalTagihan().toPlainString()).append("\n");
            sb.append("Bayar Bersih  : Rp ").append(p.getPembayaranBersih().toPlainString()).append("\n");
            sb.append("Sisa Tagihan  : Rp ").append(p.getSisaTagihan().toPlainString()).append("\n");
            sb.append("Catatan       : ").append(p.getCatatan() == null ? "-" : p.getCatatan()).append("\n\n");

            sb.append("=== Detail Barang ===\n");
            for (detail_peminjaman_entity d : p.getDetailList()) {
                sb.append("- ").append(d.getKodeBarang()).append(" ").append(d.getNamaBarang())
                        .append(" | Pinjam: ").append(d.getJumlahPinjam())
                        .append(" | Selesai: ").append(d.getJumlahDiselesaikan())
                        .append(" | Sisa: ").append(d.getSisaBelumDiselesaikan())
                        .append(" | Tarif: Rp ").append(d.getHargaSewaPerHari().toPlainString())
                        .append(" | Denda: Rp ").append(d.getDendaPerHari().toPlainString())
                        .append(" | Subtotal: Rp ").append(d.getSubtotalSewa().toPlainString())
                        .append("\n");
            }

            sb.append("\n=== Riwayat Pengembalian ===\n");
            if (riwayatKembali.isEmpty()) {
                sb.append("(Belum ada pengembalian)\n");
            } else {
                for (pengembalian_entity pg : riwayatKembali) {
                    sb.append("- ").append(pg.getKodePengembalian())
                            .append(" | Tgl: ").append(pg.getTanggalPengembalian()).append("\n");
                }
            }

            sb.append("\n=== Riwayat Pembayaran ===\n");
            if (riwayatBayar.isEmpty()) {
                sb.append("(Belum ada pembayaran)\n");
            } else {
                for (pembayaran_entity pb : riwayatBayar) {
                    sb.append("- ").append(pb.getKodePembayaran())
                            .append(" | ").append(pb.getJenisTransaksi())
                            .append(" | Rp ").append(pb.getJumlah().toPlainString())
                            .append(" | ").append(pb.getMetodePembayaran())
                            .append("\n");
                }
            }

            JTextArea area = new JTextArea(sb.toString(), 22, 65);
            area.setEditable(false);
            JOptionPane.showMessageDialog(this, new JScrollPane(area), "Detail Transaksi", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat detail:\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void editTransaksi() {
        Long id = getSelectedId();
        if (id == null) {
            return;
        }
        try {
            peminjaman_entity p = peminjamanService.getById(id);
            if (p == null) {
                return;
            }
            if (!peminjaman_entity.STATUS_BERJALAN.equals(p.getStatusTransaksi())) {
                JOptionPane.showMessageDialog(this, "Transaksi berstatus " + p.getStatusTransaksi() + " tidak dapat diedit.");
                return;
            }

            // Jika sudah ada pengembalian, hanya catatan yang boleh diedit
            if (p.isAdaPengembalian()) {
                JTextArea txtNote = new JTextArea(p.getCatatan() == null ? "" : p.getCatatan(), 4, 30);
                int ok = JOptionPane.showConfirmDialog(
                        this,
                        new Object[]{
                            "Transaksi sudah memiliki pengembalian.\nHanya catatan non-finansial yang dapat diubah:",
                            new JScrollPane(txtNote)
                        },
                        "Edit Catatan Transaksi",
                        JOptionPane.OK_CANCEL_OPTION
                );
                if (ok == JOptionPane.OK_OPTION) {
                    peminjamanService.updateCatatan(p.getIdPeminjaman(), txtNote.getText());
                    JOptionPane.showMessageDialog(this, "Catatan berhasil diperbarui.");
                    loadTable();
                }
                return;
            }

            // Edit tanggal kembali rencana, jumlah item, dan catatan
            JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this), "Edit Transaksi " + p.getKodePeminjaman());
            dialog.setModal(true);
            dialog.setSize(620, 400);
            dialog.setLocationRelativeTo(this);
            dialog.setLayout(new BorderLayout(8, 8));

            JPanel top = new JPanel(new GridBagLayout());
            GridBagConstraints g = new GridBagConstraints();
            g.insets = new Insets(4, 4, 4, 4);
            g.anchor = GridBagConstraints.WEST;
            g.fill = GridBagConstraints.HORIZONTAL;

            JTextField txtTglKembali = new JTextField(p.getTanggalKembaliRencana().toString(), 12);
            JTextArea txtCatatan = new JTextArea(p.getCatatan() == null ? "" : p.getCatatan(), 2, 30);

            g.gridx = 0; g.gridy = 0; top.add(new JLabel("Tanggal Pinjam:"), g);
            g.gridx = 1; top.add(new JLabel(p.getTanggalPinjam().toString()), g);
            g.gridx = 2; top.add(new JLabel("Tanggal Kembali Baru (YYYY-MM-DD):"), g);
            g.gridx = 3; top.add(txtTglKembali, g);

            g.gridx = 0; g.gridy = 1; top.add(new JLabel("Catatan:"), g);
            g.gridx = 1; g.gridwidth = 3; top.add(new JScrollPane(txtCatatan), g);
            dialog.add(top, BorderLayout.NORTH);

            DefaultTableModel editModel = new DefaultTableModel(
                    new Object[]{"ID Barang", "Kode", "Nama Barang", "Jumlah Pinjam (Edit)"},
                    0
            ) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return column == 3;
                }
            };
            for (detail_peminjaman_entity d : p.getDetailList()) {
                editModel.addRow(new Object[]{FormatId.format(FormatId.PREFIX_BARANG, d.getIdBarang()), d.getKodeBarang(), d.getNamaBarang(), d.getJumlahPinjam()});
            }
            JTable editTable = new JTable(editModel);
            dialog.add(new JScrollPane(editTable), BorderLayout.CENTER);

            JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            JButton btnSimpan = new JButton("Simpan Perubahan");
            JButton btnBatal = new JButton("Batal");
            btnBatal.addActionListener(e -> dialog.dispose());
            btnSimpan.addActionListener(e -> {
                if (editTable.isEditing()) {
                    editTable.getCellEditor().stopCellEditing();
                }
                try {
                    LocalDate tglBaru = LocalDate.parse(txtTglKembali.getText().trim());
                    p.setTanggalKembaliRencana(tglBaru);
                    p.setCatatan(txtCatatan.getText());
                    List<detail_peminjaman_entity> newDetails = new java.util.ArrayList<>();
                    for (int i = 0; i < editModel.getRowCount(); i++) {
                        int qty = Integer.parseInt(String.valueOf(editModel.getValueAt(i, 3)).trim());
                        if (qty > 0) {
                            detail_peminjaman_entity d = new detail_peminjaman_entity();
                            d.setIdBarang(FormatId.parseIntId(String.valueOf(editModel.getValueAt(i, 0))));
                            d.setJumlahPinjam(qty);
                            newDetails.add(d);
                        }
                    }
                    peminjamanService.updateTransaksi(p, newDetails);
                    JOptionPane.showMessageDialog(dialog, "Transaksi berhasil diperbarui.");
                    dialog.dispose();
                    loadTable();
                } catch (DateTimeParseException ex) {
                    JOptionPane.showMessageDialog(dialog, "Format tanggal harus YYYY-MM-DD.");
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(dialog, "Jumlah pinjam harus berupa angka.");
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(dialog, "Gagal memperbarui:\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            });
            btns.add(btnBatal);
            btns.add(btnSimpan);
            dialog.add(btns, BorderLayout.SOUTH);

            dialog.setVisible(true);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal membuka editor:\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void kelolaPembayaran() {
        Long id = getSelectedId();
        if (id == null) {
            return;
        }
        try {
            peminjaman_entity p = peminjamanService.getById(id);
            if (p == null) {
                return;
            }
            JComboBox<String> cmbJenis = new JComboBox<>(new String[]{
                pembayaran_entity.JENIS_PEMBAYARAN,
                pembayaran_entity.JENIS_REFUND
            });
            JTextField txtJumlah = new JTextField(12);
            JComboBox<String> cmbMetode = new JComboBox<>(new String[]{
                pembayaran_entity.METODE_TUNAI,
                pembayaran_entity.METODE_TRANSFER,
                pembayaran_entity.METODE_QRIS,
                pembayaran_entity.METODE_E_WALLET,
                pembayaran_entity.METODE_LAINNYA
            });
            JTextField txtCatatan = new JTextField(20);

            int ok = JOptionPane.showConfirmDialog(
                    this,
                    new Object[]{
                        "Kode: " + p.getKodePeminjaman()
                        + " | Total Tagihan: Rp " + p.getTotalTagihan().toPlainString()
                        + " | Dibayar Bersih: Rp " + p.getPembayaranBersih().toPlainString()
                        + " | Sisa: Rp " + p.getSisaTagihan().toPlainString(),
                        "Jenis Transaksi:", cmbJenis,
                        "Nominal (Rp):", txtJumlah,
                        "Metode:", cmbMetode,
                        "Catatan:", txtCatatan
                    },
                    "Catat Pembayaran / Refund",
                    JOptionPane.OK_CANCEL_OPTION
            );
            if (ok != JOptionPane.OK_OPTION) {
                return;
            }

            BigDecimal nominal = new BigDecimal(txtJumlah.getText().trim());
            pembayaran_entity data = new pembayaran_entity();
            data.setIdPeminjaman(p.getIdPeminjaman());
            data.setJumlah(nominal);
            data.setMetodePembayaran((String) cmbMetode.getSelectedItem());
            data.setCatatan(txtCatatan.getText());

            if (pembayaran_entity.JENIS_PEMBAYARAN.equals(cmbJenis.getSelectedItem())) {
                pembayaranService.insertPembayaran(data);
            } else {
                pembayaranService.insertRefund(data);
            }
            JOptionPane.showMessageDialog(this, "Data berhasil disimpan.");
            loadTable();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Nominal harus berupa angka yang valid.");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan pembayaran:\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void batalkanTransaksi() {
        Long id = getSelectedId();
        if (id == null) {
            return;
        }
        String alasan = JOptionPane.showInputDialog(this, "Alasan pembatalan (opsional):");
        if (alasan == null) {
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Yakin batalkan transaksi ini? Stok akan dikembalikan dan pembayaran bersih (jika ada) akan di-refund.",
                "Konfirmasi Pembatalan",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            peminjamanService.batalkan(id, pembayaran_entity.METODE_TUNAI, alasan);
            JOptionPane.showMessageDialog(this, "Transaksi berhasil dibatalkan.");
            loadTable();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal membatalkan transaksi:\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
