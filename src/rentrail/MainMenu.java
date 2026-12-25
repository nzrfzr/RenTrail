package rentrail;

import java.awt.CardLayout;
import javax.swing.JFrame;
import javax.swing.JPanel;

public class MainMenu extends JFrame {

    public static final String CARD_HOME = "HOME";
    public static final String CARD_ADMIN = "ADMIN";

    private final CardLayout cardLayout;
    private final JPanel container;
    private final PeminjamanPanel peminjamanPanel;
    private final AdminPanel adminPanel;

    public MainMenu() {
        setTitle("RenTrail - Penyewaan Barang Outdoor");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1024, 680);
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        container = new JPanel(cardLayout);

        peminjamanPanel = new PeminjamanPanel(this);
        adminPanel = new AdminPanel(this);

        container.add(peminjamanPanel, CARD_HOME);
        container.add(adminPanel, CARD_ADMIN);

        setContentPane(container);
        showHome();
    }

    public void showHome() {
        peminjamanPanel.loadMasterOptions();
        cardLayout.show(container, CARD_HOME);
    }

    public void showAdmin() {
        adminPanel.refreshAll();
        cardLayout.show(container, CARD_ADMIN);
    }
}
