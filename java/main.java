import javax.swing.SwingUtilities;
import java.util.ArrayList;
import modelo.CombinacionHorario;
import vista.VentanaPrincipal;

public class main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            // Le pasamos una lista vacía por ahora para que compile
            VentanaPrincipal ventana = new VentanaPrincipal(new ArrayList<CombinacionHorario>());
            ventana.setVisible(true);
        });
    }
}