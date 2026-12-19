import controller.KontrolAutentikasi;
import exception.KeuanganException;
import view.Gaya;
import view.JendelaLogin;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public class AplikasiSIPENA {
    public static void main(String[] args) {
        Gaya.pasang();
        SwingUtilities.invokeLater(() -> {
            try {
                new JendelaLogin(new KontrolAutentikasi()).setVisible(true);
            } catch (KeuanganException e) {
                JOptionPane.showMessageDialog(null, e.getMessage(),
                        "Aplikasi tidak dapat dimulai", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}