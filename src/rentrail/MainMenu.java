package rentrail;

import java.awt.CardLayout;
import javax.swing.JFrame;
import javax.swing.JPanel;

public class MainMenu extends JFrame {

    public static final String CARD_HOME = "HOME";
    public static final String CARD_ADMIN = "ADMIN";

    private final CardLayout cardLayout;
    private final JPanel container;

    public MainMenu() {
        setTitle("RenTrail - Penyewaan Barang Outdoor");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1024, 680);
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        container = new JPanel(cardLayout);

        setContentPane(container);
    }

    public void showCard(String name) {
        cardLayout.show(container, name);
    }

    public JPanel getContainer() {
        return container;
    }
}
