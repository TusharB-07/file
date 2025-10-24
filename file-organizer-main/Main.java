import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            FileOrganizerUI ui = new FileOrganizerUI();
            ui.setVisible(true);
        });
    }
}
