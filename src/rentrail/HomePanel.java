package rentrail;

import java.awt.BorderLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;

public class HomePanel extends JPanel {

    private final MainMenu mainMenu;
    private final PeminjamanPanel peminjamanPanel;
    private final PengembalianPanel pengembalianPanel;
    private final DataPeminjamPanel dataPeminjamPanel;

    public HomePanel(MainMenu mainMenu) {
        this.mainMenu = mainMenu;
        this.peminjamanPanel = new PeminjamanPanel();
        this.pengembalianPanel = new PengembalianPanel();
        this.dataPeminjamPanel = new DataPeminjamPanel();
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.add(new JLabel("RenTrail - Halaman Utama"), BorderLayout.WEST);
        JButton btnAdmin = new JButton("Admin");
        btnAdmin.addActionListener(e -> mainMenu.showAdmin());
        topBar.add(btnAdmin, BorderLayout.EAST);
        add(topBar, BorderLayout.NORTH);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Peminjaman", peminjamanPanel);
        tabbedPane.addTab("Pengembalian", pengembalianPanel);
        tabbedPane.addTab("Data Peminjam", dataPeminjamPanel);

        tabbedPane.addChangeListener(e -> refreshTab(tabbedPane.getSelectedIndex()));
        add(tabbedPane, BorderLayout.CENTER);
    }

    public void refreshAll() {
        peminjamanPanel.loadMasterOptions();
        pengembalianPanel.loadTransaksiBerjalan();
        dataPeminjamPanel.loadTable("");
    }

    private void refreshTab(int index) {
        switch (index) {
            case 0 -> peminjamanPanel.loadMasterOptions();
            case 1 -> pengembalianPanel.loadTransaksiBerjalan();
            case 2 -> dataPeminjamPanel.loadTable("");
            default -> {
            }
        }
    }
}
