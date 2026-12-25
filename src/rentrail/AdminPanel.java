package rentrail;

import java.awt.BorderLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;

public class AdminPanel extends JPanel {

    private final MainMenu mainMenu;
    private final DataPeminjamanPanel dataPeminjamanPanel;
    private final PengembalianPanel pengembalianPanel;
    private final DataPeminjamPanel dataPeminjamPanel;
    private final DataBarangPanel dataBarangPanel;
    private final KategoriBarangPanel kategoriBarangPanel;
    private final LaporanPanel laporanPanel;

    public AdminPanel(MainMenu mainMenu) {
        this.mainMenu = mainMenu;
        this.dataPeminjamanPanel = new DataPeminjamanPanel();
        this.pengembalianPanel = new PengembalianPanel();
        this.dataPeminjamPanel = new DataPeminjamPanel();
        this.dataBarangPanel = new DataBarangPanel();
        this.kategoriBarangPanel = new KategoriBarangPanel();
        this.laporanPanel = new LaporanPanel();
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.add(new JLabel("RenTrail - Halaman Admin"), BorderLayout.WEST);
        JButton btnKembali = new JButton("Kembali ke Halaman Utama");
        btnKembali.addActionListener(e -> mainMenu.showHome());
        topBar.add(btnKembali, BorderLayout.EAST);
        add(topBar, BorderLayout.NORTH);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Data Peminjaman", dataPeminjamanPanel);
        tabbedPane.addTab("Pengembalian", pengembalianPanel);
        tabbedPane.addTab("Data Peminjam", dataPeminjamPanel);
        tabbedPane.addTab("Data Barang", dataBarangPanel);
        tabbedPane.addTab("Kategori Barang", kategoriBarangPanel);
        tabbedPane.addTab("Laporan", laporanPanel);

        tabbedPane.addChangeListener(e -> refreshTab(tabbedPane.getSelectedIndex()));
        add(tabbedPane, BorderLayout.CENTER);
    }

    public void refreshAll() {
        dataPeminjamanPanel.loadTable();
        pengembalianPanel.loadTransaksiBerjalan();
        dataPeminjamPanel.loadTable("");
        dataBarangPanel.loadKategoriOptions();
        dataBarangPanel.loadTable("");
        kategoriBarangPanel.loadTable("");
        laporanPanel.loadLaporan();
    }

    private void refreshTab(int index) {
        switch (index) {
            case 0 -> dataPeminjamanPanel.loadTable();
            case 1 -> pengembalianPanel.loadTransaksiBerjalan();
            case 2 -> dataPeminjamPanel.loadTable("");
            case 3 -> {
                dataBarangPanel.loadKategoriOptions();
                dataBarangPanel.loadTable("");
            }
            case 4 -> kategoriBarangPanel.loadTable("");
            case 5 -> laporanPanel.loadLaporan();
            default -> {
            }
        }
    }
}
