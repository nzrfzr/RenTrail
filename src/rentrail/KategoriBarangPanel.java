package rentrail;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import rentrail.Entity.kategori_barang_entity;
import rentrail.Imple.kategori_barang_imple;
import rentrail.Interface.kategori_barang_interface;

public class KategoriBarangPanel extends JPanel {

    private final kategori_barang_interface service = new kategori_barang_imple();

    private JTextField txtId;
    private JTextField txtNama;
    private JTextArea txtDeskripsi;
    private JCheckBox chkAktif;
    private JTextField txtCari;
    private DefaultTableModel tableModel;
    private JTable table;

    public KategoriBarangPanel() {
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Form Kategori Barang"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtId = new JTextField(8);
        txtId.setEditable(false);
        txtNama = new JTextField(25);
        txtDeskripsi = new JTextArea(2, 25);
        chkAktif = new JCheckBox("Aktif", true);

        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("ID:"), gbc);
        gbc.gridx = 1;
        formPanel.add(txtId, gbc);

        gbc.gridx = 2;
        formPanel.add(new JLabel("Nama Kategori:"), gbc);
        gbc.gridx = 3;
        gbc.weightx = 1;
        formPanel.add(txtNama, gbc);

        gbc.weightx = 0;
        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(new JLabel("Deskripsi:"), gbc);
        gbc.gridx = 1;
        gbc.gridwidth = 2;
        formPanel.add(new JScrollPane(txtDeskripsi), gbc);

        gbc.gridwidth = 1;
        gbc.gridx = 3;
        formPanel.add(chkAktif, gbc);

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
        JButton btnTampilSemua = new JButton("Tampilkan Semua");
        btnCari.addActionListener(e -> loadTable(txtCari.getText()));
        btnTampilSemua.addActionListener(e -> {
            txtCari.setText("");
            loadTable("");
        });
        searchBar.add(new JLabel("Cari:"));
        searchBar.add(txtCari);
        searchBar.add(btnCari);
        searchBar.add(btnTampilSemua);

        tableModel = new DefaultTableModel(
                new Object[]{"ID", "Nama Kategori", "Deskripsi", "Status"},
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

    public void loadTable(String keyword) {
        try {
            List<kategori_barang_entity> list = (keyword == null || keyword.isBlank())
                    ? service.getAll()
                    : service.search(keyword);
            tableModel.setRowCount(0);
            for (kategori_barang_entity k : list) {
                tableModel.addRow(new Object[]{
                    FormatId.format(FormatId.PREFIX_KATEGORI, k.getIdKategori()),
                    k.getNamaKategori(),
                    k.getDeskripsi() == null ? "" : k.getDeskripsi(),
                    k.isStatusAktif() ? "Aktif" : "Nonaktif"
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat kategori:\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void fillFormFromSelectedRow() {
        int row = table.getSelectedRow();
        if (row < 0) {
            return;
        }
        txtId.setText(String.valueOf(tableModel.getValueAt(row, 0)));
        txtNama.setText(String.valueOf(tableModel.getValueAt(row, 1)));
        txtDeskripsi.setText(String.valueOf(tableModel.getValueAt(row, 2)));
        chkAktif.setSelected("Aktif".equals(tableModel.getValueAt(row, 3)));
    }

    private void simpanBaru() {
        kategori_barang_entity data = new kategori_barang_entity();
        data.setNamaKategori(txtNama.getText());
        data.setDeskripsi(txtDeskripsi.getText());
        data.setStatusAktif(chkAktif.isSelected());
        try {
            service.insert(data);
            JOptionPane.showMessageDialog(this, "Data berhasil disimpan.");
            resetForm();
            loadTable(txtCari.getText());
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal menambah kategori:\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void simpanEdit() {
        if (txtId.getText().isBlank()) {
            JOptionPane.showMessageDialog(this, "Pilih kategori dari tabel terlebih dahulu.");
            return;
        }
        kategori_barang_entity data = new kategori_barang_entity();
        data.setIdKategori(FormatId.parseIntId(txtId.getText()));
        data.setNamaKategori(txtNama.getText());
        data.setDeskripsi(txtDeskripsi.getText());
        data.setStatusAktif(chkAktif.isSelected());
        try {
            service.update(data);
            JOptionPane.showMessageDialog(this, "Data berhasil diperbarui.");
            resetForm();
            loadTable(txtCari.getText());
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal mengubah kategori:\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void toggleAktif() {
        if (txtId.getText().isBlank()) {
            JOptionPane.showMessageDialog(this, "Pilih kategori dari tabel terlebih dahulu.");
            return;
        }
        int id = FormatId.parseIntId(txtId.getText());
        boolean statusBaru = !chkAktif.isSelected();
        try {
            service.setAktif(id, statusBaru);
            JOptionPane.showMessageDialog(this, "Status kategori diperbarui.");
            resetForm();
            loadTable(txtCari.getText());
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal mengubah status:\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void resetForm() {
        txtId.setText("");
        txtNama.setText("");
        txtDeskripsi.setText("");
        chkAktif.setSelected(true);
        table.clearSelection();
    }
}
