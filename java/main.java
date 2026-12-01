import javax.swing.SwingUtilities;
import java.util.List;
import modelo.CombinacionHorario;
import modelo.LectorProlog;
import vista.VentanaPrincipal;

public class main {
    public static void main(String[] args) {
        String rutaResultadoProlog = "../Prolog/resultado.json";
        String rutaCatalogoC = "../c/output/catalogo_CE.json"; 

        System.out.println("Cargando datos desde JSON...");
        List<CombinacionHorario> combinaciones = LectorProlog.cargarDatos(rutaResultadoProlog, rutaCatalogoC);
        System.out.println("Combinaciones cargadas: " + combinaciones.size());

        SwingUtilities.invokeLater(() -> {
            VentanaPrincipal ventana = new VentanaPrincipal(combinaciones);
            ventana.setVisible(true);
        });
    }
}