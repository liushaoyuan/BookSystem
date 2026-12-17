import view.LoginFrame;
import javax.swing.SwingUtilities;

public class Main2 {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);
        });
    }
}