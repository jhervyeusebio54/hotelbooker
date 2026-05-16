import com.hotelbooker.HotelBookerApp;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {

    public static void main(String[] args) {
        // Global error handling for unexpected exceptions
        Thread.setDefaultUncaughtExceptionHandler((thread, throwable) -> {
            SwingUtilities.invokeLater(() -> {
                JOptionPane.showMessageDialog(null,
                        "An unexpected error occurred: " + throwable.getMessage(),
                        "Application Error",
                        JOptionPane.ERROR_MESSAGE);
                throwable.printStackTrace();
            });
        });

        try {
            UIManager.setLookAndFeel(
                    UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        SwingUtilities.invokeLater(() -> new HotelBookerApp().setVisible(true));
    }
}