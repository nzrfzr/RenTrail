package rentrail;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import rentrail.Entity.barang_entity;
import rentrail.Entity.kategori_barang_entity;
import rentrail.Imple.barang_imple;
import rentrail.Imple.kategori_barang_imple;
import rentrail.Interface.barang_interface;
import rentrail.Interface.kategori_barang_interface;

public class DataBarangPanel extends JPanel {

    private final barang_interface barangService = new barang_imple();
    private final kategori_barang_interface kategoriService = new kategori_barang_imple();

    private JTextField txtId;
    private JTextField txtKode;
    private JTextField txtNama;
    private JComboBox<kategori_barang_entity> cmbKategori;
    private JTextField txtHargaSewa;
    private JTextField txtDenda;
    private JTextField txtStokTotal;
    private JTextField txtStokTersedia;
    private JTextField txtStokPerawatan;
    private JTextField txtStokDipinjam;
    private JTextArea txtDeskripsi;
    private JCheckBox chkAktif;
    private JTextField txtCari;
    private DefaultTableModel tableModel;
    private JTable table;

    public DataBarangPanel() {
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Form Data Barang"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtId = new JTextField(6);
        txtId.setEditable(false);
        txtKode = new JTextField(12);
        txtNama = new JTextField(20);
        cmbKategori = new JComboBox<>();
        txtHargaSewa = new JTextField("0", 10);
        txtDenda = new JTextField("0", 10);
        txtStokTotal = new JTextField("0", 6);
        txtStokTersedia = new JTextField("0", 6);
        txtStokPerawatan = new JTextField("0", 6);
        txtStokDipinjam = new JTextField("0", 6);
        txtStokDipinjam.setEditable(false);
        txtDeskripsi = new JTextArea(2, 20);
        chkAktif = new JCheckBox("Aktif", true);

        gbc.gridx = 0; gbc.gridy = 0; formPanel.add(new JLabel("ID:"), gbc);
        gbc.gridx = 1; formPanel.add(txtId, gbc);
        gbc.gridx = 2; formPanel.add(new JLabel("Kode Barang:"), gbc);
        gbc.gridx = 3; formPanel.add(txtKode, gbc);
        gbc.gridx = 4; formPanel.add(new JLabel("Kategori:"), gbc);
        gbc.gridx = 5; gbc.weightx = 1; formPanel.add(cmbKategori, gbc);

        gbc.weightx = 0;
        gbc.gridx = 0; gbc.gridy = 1; formPanel.add(new JLabel("Nama Barang:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3; formPanel.add(txtNama, gbc);
        gbc.gridwidth = 1;
        gbc.gridx = 4; formPanel.add(new JLabel("Harga/Hari:"), gbc);
        gbc.gridx = 5; formPanel.add(txtHargaSewa, gbc);

        gbc.gridx = 0; gbc.gridy = 2; formPanel.add(new JLabel("Denda/Hari:"), gbc);
        gbc.gridx = 1; formPanel.add(txtDenda, gbc);
        gbc.gridx = 2; formPanel.add(new JLabel("Stok Total:"), gbc);
        gbc.gridx = 3; formPanel.add(txtStokTotal, gbc);
        gbc.gridx = 4; formPanel.add(new JLabel("Stok Tersedia:"), gbc);
        gbc.gridx = 5; formPanel.add(txtStokTersedia, gbc);

        gbc.gridx = 0; gbc.gridy = 3; formPanel.add(new JLabel("Stok Perawatan:"), gbc);
        gbc.gridx = 1; formPanel.add(txtStokPerawatan, gbc);
        gbc.gridx = 2; formPanel.add(new JLabel("Stok Dipinjam:"), gbc);
        gbc.gridx = 3; formPanel.add(txtStokDipinjam, gbc);
        gbc.gridx = 4; formPanel.add(new JLabel("Deskripsi:"), gbc);
        gbc.gridx = 5; formPanel.add(new JScrollPane(txtDeskripsi), gbc);

        gbc.gridx = 0; gbc.gridy = 4; formPanel.add(chkAktif, gbc);

        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        JButton btnTambah = new JButton("Tambah");
        JButton btnEdit = new JButton("Simpan Perubahan");
        JButton btnToggleAktif = new JButton("Aktif/Nonaktif");
        JButton btnReset = new JButton("Reset");

        btnTambah.addActionListener(e -> simpanBaru());
        btnEdit.addActionListener(e -> simpanEdit());
        btnToggleAktif.addActionListener(e -> toggleAktif());
        btnReset.addActionListener(e -> resetForm());

        btnBar.add(btnTambah);
        btnBar.add(btnEdit);
        btnBar.add(btnToggleAktif);
        btnBar.add(btnReset);

        JPanel northPanel = new JPanel(new BorderLayout());
        northPanel.add(formPanel, BorderLayout.CENTER);
        northPanel.add(btnBar, BorderLayout.SOUTH);
        add(northPanel, BorderLayout.NORTH);

        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        txtCari = new JTextField(20);
        JButton btnCari = new JButton("Cari");
        JButton btnSemua = new JButton("Tampilkan Semua");
        btnCari.addActionListener(e -> loadTable(txtCari.getText()));
        btnSemua.addActionListener(e -> {
            txtCari.setText("");
            loadTable("");
        });
        searchBar.add(new JLabel("Cari:"));
        searchBar.add(txtCari);
        searchBar.add(btnCari);
        searchBar.add(btnSemua);

        tableModel = new DefaultTableModel(
                new Object[]{"ID", "Kode", "Nama Barang", "Kategori", "Harga/Hari", "Denda/Hari",
                    "Total", "Tersedia", "Dipinjam", "Perawatan", "Status"},
                0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                fillFormFromSelectedRow();
            }
        });

        JPanel centerPanel = new JPanel(new BorderLayout(4, 4));
        centerPanel.add(searchBar, BorderLayout.NORTH);
        centerPanel.add(new JScrollPane(table), BorderLayout.CENTER);
        add(centerPanel, BorderLayout.CENTER);
    }

    public void loadKategoriOptions() {
        try {
            cmbKategori.removeAllItems();
            for (kategori_barang_entity k : kategoriService.getAktif()) {
                cmbKategori.addItem(k);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat kategori:\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void loadTable(String keyword) {
        try {
            List<barang_entity> list = (keyword == null || keyword.isBlank())
                    ? barangService.getAll()
                    : barangService.search(keyword);
            tableModel.setRowCount(0);
            for (barang_entity b : list) {
                tableModel.addRow(new Object[]{
                    FormatId.format(FormatId.PREFIX_BARANG, b.getIdBarang()),
                    b.getKodeBarang(),
                    b.getNamaBarang(),
                    b.getNamaKategori(),
                    b.getHargaSewaPerHari().toPlainString(),
                    b.getDendaPerHari().toPlainString(),
                    b.getStokTotal(),
                    b.getStokTersedia(),
                    b.getStokDipinjam(),
                    b.getStokPerawatan(),
                    b.isStatusAktif() ? "Aktif" : "Nonaktif"
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat data barang:\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void fillFormFromSelectedRow() {
        int row = table.getSelectedRow();
        if (row < 0) {
            return;
        }
        int id = FormatId.parseIntId(String.valueOf(tableModel.getValueAt(row, 0)));
        try {
            barang_entity b = barangService.getById(id);
            if (b == null) {
                return;
            }
            txtId.setText(FormatId.format(FormatId.PREFIX_BARANG, b.getIdBarang()));
            txtKode.setText(b.getKodeBarang());
            txtNama.setText(b.getNamaBarang());
            txtHargaSewa.setText(b.getHargaSewaPerHari().toPlainString());
            txtDenda.setText(b.getDendaPerHari().toPlainString());
            txtStokTotal.setText(String.valueOf(b.getStokTotal()));
            txtStokTersedia.setText(String.valueOf(b.getStokTersedia()));
            txtStokPerawatan.setText(String.valueOf(b.getStokPerawatan()));
            txtStokDipinjam.setText(String.valueOf(b.getStokDipinjam()));
            txtDeskripsi.setText(b.getDeskripsi() == null ? "" : b.getDeskripsi());
            chkAktif.setSelected(b.isStatusAktif());

            for (int i = 0; i < cmbKategori.getItemCount(); i++) {
                if (cmbKategori.getItemAt(i).getIdKategori() == b.getIdKategori()) {
                    cmbKategori.setSelectedIndex(i);
                    break;
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal membaca detail barang:\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private barang_entity buildFromForm(boolean isUpdate) {
        kategori_barang_entity kat = (kategori_barang_entity) cmbKategori.getSelectedItem();
        if (kat == null) {
            JOptionPane.showMessageDialog(this, "Pilih kategori barang terlebih dahulu.");
            return null;
        }
        try {
            barang_entity b = new barang_entity();
            if (isUpdate) {
                b.setIdBarang(FormatId.parseIntId(txtId.getText()));
            }
            b.setKodeBarang(txtKode.getText());
            b.setNamaBarang(txtNama.getText());
            b.setIdKategori(kat.getIdKategori());
            b.setHargaSewaPerHari(new BigDecimal(txtHargaSewa.getText().trim()));
            b.setDendaPerHari(new BigDecimal(txtDenda.getText().trim()));
            b.setStokTotal(Integer.parseInt(txtStokTotal.getText().trim()));
            b.setStokTersedia(Integer.parseInt(txtStokTersedia.getText().trim()));
            b.setStokPerawatan(Integer.parseInt(txtStokPerawatan.getText().trim()));
            b.setDeskripsi(txtDeskripsi.getText());
            b.setStatusAktif(chkAktif.isSelected());
            return b;
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Harga, denda, dan stok harus berupa angka yang valid.");
            return null;
        }
    }

    private void simpanBaru() {
        barang_entity data = buildFromForm(false);
        if (data == null) {
            return;
        }
        try {
            barangService.insert(data);
            JOptionPane.showMessageDialog(this, "Data berhasil disimpan.");
            resetForm();
            loadTable(txtCari.getText());
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal menambah barang:\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void simpanEdit() {
        if (txtId.getText().isBlank()) {
            JOptionPane.showMessageDialog(this, "Pilih barang dari tabel terlebih dahulu.");
            return;
        }
        barang_entity data = buildFromForm(true);
        if (data == null) {
            return;
        }
        try {
            barangService.update(data);
            JOptionPane.showMessageDialog(this, "Data berhasil diperbarui.");
            resetForm();
            loadTable(txtCari.getText());
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal mengubah barang:\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void toggleAktif() {
        if (txtId.getText().isBlank()) {
            JOptionPane.showMessageDialog(this, "Pilih barang dari tabel terlebih dahulu.");
            return;
        }
        int id = FormatId.parseIntId(txtId.getText());
        boolean statusBaru = !chkAktif.isSelected();
        try {
            barangService.setAktif(id, statusBaru);
            JOptionPane.showMessageDialog(this, "Status barang diperbarui.");
            resetForm();
            loadTable(txtCari.getText());
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal mengubah status:\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void resetForm() {
        txtId.setText("");
        txtKode.setText("");
        txtNama.setText("");
        txtHargaSewa.setText("0");
        txtDenda.setText("0");
        txtStokTotal.setText("0");
        txtStokTersedia.setText("0");
        txtStokPerawatan.setText("0");
        txtStokDipinjam.setText("0");
        txtDeskripsi.setText("");
        chkAktif.setSelected(true);
        table.clearSelection();
    }
}
