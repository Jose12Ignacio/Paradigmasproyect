package vista;

import java.awt.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import modelo.BloqueHorario;
import modelo.CombinacionHorario;
import modelo.curso;

public class VentanaPrincipal extends JFrame {

    private static final String[] COLUMNAS = {
        "Hora", "Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado"
    };
    private static final int HORA_INICIO = 7;
    private static final int HORA_FIN = 21;

    private final List<CombinacionHorario> combinaciones;
    private final DefaultListModel<CombinacionHorario> modeloLista;
    private final JList<CombinacionHorario> listaCombinaciones;
    private final JComboBox<String> comboOrden;
    private final DefaultTableModel modeloHorario;
    private final JTable tablaHorario;
    private final JLabel barraEstado;
    private final JLabel lblDetalleSeleccion;
    private final Map<String, Color> coloresCursos = new HashMap<>();
    private EstrategiaOrdenamiento estrategiaActual;

    public VentanaPrincipal(List<CombinacionHorario> combinacionesIniciales) {
        this.combinaciones = new ArrayList<>();
        if (combinacionesIniciales != null) {
            for (CombinacionHorario comb : combinacionesIniciales) {
                if (comb != null) {
                    this.combinaciones.add(comb);
                }
            }
        }

        setTitle("CEmestre - Constructor de Horarios");
        setSize(1280, 820);
        setMinimumSize(new Dimension(1100, 720));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JPanel panelIzquierdo = new JPanel(new BorderLayout(5, 5));
        panelIzquierdo.setPreferredSize(new Dimension(420, 0));
        panelIzquierdo.setBorder(BorderFactory.createEmptyBorder(10, 10, 5, 5));

        JPanel panelOrden = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelOrden.add(new JLabel("Ordenar por:"));
        String[] criterios = {
            "Menos días en el TEC",
            "Menos huecos",
            "Hora promedio de inicio",
            "Criterio del Grupo"
        };
        comboOrden = new JComboBox<>(criterios);
        estrategiaActual = EstrategiaOrdenamiento.desdeNombre((String) comboOrden.getSelectedItem());
        comboOrden.addActionListener(e -> aplicarOrdenamiento());
        panelOrden.add(comboOrden);
        panelIzquierdo.add(panelOrden, BorderLayout.NORTH);

        modeloLista = new DefaultListModel<>();
        combinaciones.forEach(modeloLista::addElement);

        listaCombinaciones = new JList<>(modeloLista);
        listaCombinaciones.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listaCombinaciones.setCellRenderer(new CombinacionCellRenderer());
        listaCombinaciones.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                mostrarHorario(listaCombinaciones.getSelectedValue());
            }
        });

        JScrollPane scrollLista = new JScrollPane(listaCombinaciones);
        scrollLista.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(),
                "Combinaciones (Válidas y Rechazadas)",
                TitledBorder.LEFT,
                TitledBorder.TOP
        ));
        panelIzquierdo.add(scrollLista, BorderLayout.CENTER);
        add(panelIzquierdo, BorderLayout.WEST);

        JPanel panelHorario = new JPanel(new BorderLayout(6, 6));
        panelHorario.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(10, 0, 5, 10),
                BorderFactory.createTitledBorder(
                        BorderFactory.createEtchedBorder(),
                        "Horario Semanal",
                        TitledBorder.LEFT,
                        TitledBorder.TOP
                )
        ));

        lblDetalleSeleccion = new JLabel("Seleccione una combinación para ver el horario", SwingConstants.CENTER);
        lblDetalleSeleccion.setFont(new Font("Arial", Font.BOLD, 14));
        lblDetalleSeleccion.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        panelHorario.add(lblDetalleSeleccion, BorderLayout.NORTH);

        modeloHorario = new DefaultTableModel(COLUMNAS, HORA_FIN - HORA_INICIO) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        for (int h = HORA_INICIO; h < HORA_FIN; h++) {
            modeloHorario.setValueAt(String.format("%02d:00 - %02d:00", h, h + 1), h - HORA_INICIO, 0);
        }

        tablaHorario = new JTable(modeloHorario);
        tablaHorario.setRowHeight(65);
        tablaHorario.getTableHeader().setReorderingAllowed(false);
        tablaHorario.getColumnModel().getColumn(0).setPreferredWidth(95);

        for (int col = 1; col < COLUMNAS.length; col++) {
            tablaHorario.getColumnModel().getColumn(col).setPreferredWidth(145);
            tablaHorario.getColumnModel().getColumn(col).setCellRenderer(new BloqueCellRenderer());
        }

        panelHorario.add(new JScrollPane(tablaHorario), BorderLayout.CENTER);
        add(panelHorario, BorderLayout.CENTER);

        barraEstado = new JLabel(" Listo. " + combinaciones.size() + " combinaciones cargadas.");
        barraEstado.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEtchedBorder(),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));
        add(barraEstado, BorderLayout.SOUTH);

        if (!combinaciones.isEmpty()) {
            listaCombinaciones.setSelectedIndex(0);
        }
    }

    public void actualizarCombinaciones(List<CombinacionHorario> nuevasCombinaciones) {
        combinaciones.clear();
        if (nuevasCombinaciones != null) {
            for (CombinacionHorario comb : nuevasCombinaciones) {
                if (comb != null) {
                    combinaciones.add(comb);
                }
            }
        }
        refrescarVistaLista(false);
        barraEstado.setText(" Mostrando " + combinaciones.size() + " combinaciones.");
    }

    public void establecerYOrdenarCombinaciones(List<CombinacionHorario> nuevasCombinaciones) {
        combinaciones.clear();
        if (nuevasCombinaciones != null) {
            for (CombinacionHorario comb : nuevasCombinaciones) {
                if (comb != null) {
                    combinaciones.add(comb);
                }
            }
        }
        String criterio = (String) comboOrden.getSelectedItem();
        estrategiaActual = EstrategiaOrdenamiento.desdeNombre(criterio);
        refrescarVistaLista(true);
        barraEstado.setText(" Ordenado por: " + criterio + " (" + combinaciones.size() + " combinaciones).");
    }

    private void refrescarVistaLista(boolean mantenerOrdenActual) {
        if (mantenerOrdenActual && estrategiaActual != null) {
            combinaciones.sort(estrategiaActual.comparador());
        }
        modeloLista.clear();
        combinaciones.forEach(modeloLista::addElement);

        if (!combinaciones.isEmpty()) {
            listaCombinaciones.setSelectedIndex(0);
            mostrarHorario(listaCombinaciones.getSelectedValue());
        } else {
            listaCombinaciones.clearSelection();
            mostrarHorario(null);
        }
    }

    private void mostrarHorario(CombinacionHorario combinacion) {
        limpiarTabla();

        if (combinacion == null) {
            lblDetalleSeleccion.setText("Seleccione una combinación para ver el horario");
            lblDetalleSeleccion.setForeground(Color.DARK_GRAY);
            return;
        }

        lblDetalleSeleccion.setText(combinacion.Id() + " — " + combinacion.getEstadoDetalle());
        lblDetalleSeleccion.setForeground(
                combinacion.esValida() ? new Color(22, 101, 52) : new Color(153, 27, 27)
        );

        for (curso itemCurso : combinacion.Cursos()) {
            String codigo = itemCurso.Codigo();
            String nombre = itemCurso.Nombre();
            int numGrupo = itemCurso.Grupo();

            asignarColorCurso(codigo);

            String contenidoCelda = String.format(
                    "<html><div style='text-align:center;'><b>%s</b> (G%d)<br>%s</div></html>",
                    codigo, numGrupo, nombre
            );

            for (BloqueHorario bloque : itemCurso.Horario()) {
                int col = indiceDia(bloque.getDia());
                if (col == -1) {
                    continue;
                }
                
                // Convertimos los minutos a horas enteras para la grilla
                int horaInicio = bloque.getHoraInicio() / 60;
                int horaFin = bloque.getHoraFin() / 60;
                // Si tiene minutos (ej. 9:20), lo redondeamos hacia arriba para que pinte el bloque completo
                if (bloque.getHoraFin() % 60 != 0) {
                    horaFin++;
                }

                for (int hora = horaInicio; hora < horaFin; hora++) {
                    int fila = hora - HORA_INICIO;
                    if (fila >= 0 && fila < modeloHorario.getRowCount()) {
                        modeloHorario.setValueAt(contenidoCelda, fila, col);
                    }
                }
            }
        }
    }

    private void limpiarTabla() {
        for (int fila = 0; fila < modeloHorario.getRowCount(); fila++) {
            for (int col = 1; col < COLUMNAS.length; col++) {
                modeloHorario.setValueAt("", fila, col);
            }
        }
    }

    private int indiceDia(String dia) {
        if (dia == null) {
            return -1;
        }
        String normalizado = dia.trim().toLowerCase()
                .replace("á", "a")
                .replace("é", "e")
                .replace("í", "i")
                .replace("ó", "o")
                .replace("ú", "u");

        return switch (normalizado) {
            case "lunes" -> 1;
            case "martes" -> 2;
            case "miercoles" -> 3;
            case "jueves" -> 4;
            case "viernes" -> 5;
            case "sabado" -> 6;
            default -> -1;
        };
    }

    private void asignarColorCurso(String codigoCurso) {
        coloresCursos.computeIfAbsent(codigoCurso, k -> {
            Color[] colores = {
                new Color(219, 234, 254),
                new Color(220, 252, 231),
                new Color(254, 243, 199),
                new Color(243, 232, 255),
                new Color(255, 228, 230),
                new Color(204, 251, 241)
            };
            return colores[coloresCursos.size() % colores.length];
        });
    }

    private void aplicarOrdenamiento() {
        String criterio = (String) comboOrden.getSelectedItem();
        estrategiaActual = EstrategiaOrdenamiento.desdeNombre(criterio);
        refrescarVistaLista(true);
        barraEstado.setText(" Ordenado por: " + criterio + " (" + combinaciones.size() + " combinaciones).");
    }

    private static class CombinacionCellRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(
                JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
            super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            if (value instanceof CombinacionHorario comb && !isSelected) {
                setForeground(comb.esValida() ? new Color(22, 101, 52) : new Color(185, 28, 28));
            }
            setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
            return this;
        }
    }

    private class BloqueCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            Component comp = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            String texto = value == null ? "" : value.toString();

            if (texto.isEmpty()) {
                comp.setBackground(Color.WHITE);
                comp.setForeground(Color.DARK_GRAY);
            } else {
                String sinHtml = texto.replaceAll("<[^>]*>", " ").trim();
                String codigo = sinHtml.split("\\s+")[0];
                comp.setBackground(coloresCursos.getOrDefault(codigo, new Color(226, 232, 240)));
                comp.setForeground(new Color(15, 23, 42));
            }
            return comp;
        }
    }
}