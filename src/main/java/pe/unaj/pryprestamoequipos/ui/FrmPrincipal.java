package pe.unaj.pryprestamoequipos.ui;

import pe.unaj.pryprestamoequipos.model.Equipo;
import pe.unaj.pryprestamoequipos.model.OrdenMantenimiento;
import pe.unaj.pryprestamoequipos.model.Prestamo;
import pe.unaj.pryprestamoequipos.model.SolicitudPrestamo;
import pe.unaj.pryprestamoequipos.service.GestorPrestamos;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.util.List;

@SuppressWarnings("serial")
public final class FrmPrincipal extends JPanel {
    private static final Color FONDO = new Color(0xEDF2F8);
    private static final Color BLANCO = Color.WHITE;
    private static final Color TEXTO = new Color(0x172940);
    private static final Color SECUNDARIO = new Color(0x465872);
    private static final Color BORDE = new Color(0xCED8E6);
    private static final Color BORDE_CAMPO = new Color(0x8798AD);
    private static final Color AZUL = new Color(0x174C9F);
    private static final Color AZUL_OSCURO = new Color(0x163051);
    private static final Color VERDE = new Color(0x176342);
    private static final Color OCRE = new Color(0x864408);
    private static final Color MORADO = new Color(0x633992);
    private static final Color ROJO = new Color(0xA12B31);

    private final GestorPrestamos gestor = new GestorPrestamos();
    private final JLabel lblTotal = etiqueta("0", 23, Font.BOLD, AZUL);
    private final JLabel lblDisponibles = etiqueta("0", 23, Font.BOLD, VERDE);
    private final JLabel lblPrestados = etiqueta("0", 23, Font.BOLD, OCRE);
    private final JLabel lblMantenimiento = etiqueta("0", 23, Font.BOLD, MORADO);
    private final JLabel lblActivos = etiqueta("Préstamos activos", 16, Font.BOLD, TEXTO);
    private final JLabel lblEspera = etiqueta("Fila de espera", 16, Font.BOLD, TEXTO);
    private final JLabel lblSiguiente = etiqueta("", 13, Font.BOLD, SECUNDARIO);
    private final JTextArea aviso = new JTextArea(1, 1);

    private final GridLayout distribucionIndicadores = new GridLayout(0, 4, 9, 7);
    private final GridLayout distribucionPrestamo = new GridLayout(0, 3, 11, 7);
    private final GridLayout distribucionReparacion = new GridLayout(0, 3, 11, 7);
    private final JPanel indicadores = new JPanel(distribucionIndicadores);
    private final JPanel camposPrestamo = new JPanel(distribucionPrestamo);
    private final JPanel camposReparacion = new JPanel(distribucionReparacion);
    private final JPanel panelPrestamos = new JPanel(new GridBagLayout());
    private final JPanel panelHistorial = new JPanel(new GridBagLayout());
    private final JPanel tarjetaActivos = tarjeta(lblActivos);
    private final JPanel tarjetaEspera = tarjeta(lblEspera);
    private final JPanel tarjetaHistorial = tarjeta("Historial de préstamos");
    private final JPanel tarjetaEstudiantes = tarjeta("Estudiantes registrados");
    private boolean prestamosEnColumnas;
    private boolean historialEnColumnas;

    private final JTextField txtCodigoEstudiante = campo(12);
    private final JTextField txtNombreEstudiante = campo(15);
    private final JComboBox<String> comboCategoria = crearCombo();
    private final JTextField txtCodigoMantenimiento = campo(12);
    private final JTextField txtDescripcionMantenimiento = campo(18);
    private final JComboBox<String> comboPrioridad = crearCombo("Alta", "Media", "Baja");

    private final DefaultTableModel modeloInventario = modelo("Código", "Nombre del equipo", "Categoría", "Estado");
    private final DefaultTableModel modeloActivos = modelo("Préstamo", "Cód. est.", "Estudiante", "Cód. equipo",
            "Equipo", "Fecha de préstamo");
    private final DefaultTableModel modeloEspera = modelo("Solicitud", "Cód. est.", "Estudiante", "Categoría");
    private final DefaultTableModel modeloMantenimiento = modelo("Orden", "Cód. equipo", "Equipo", "Problema", "Prioridad");
    private final DefaultTableModel modeloHistorial = modelo("Préstamo", "Cód. est.", "Estudiante", "Equipo",
            "Fecha préstamo", "Fecha devolución", "Estado");

    private final JTable tablaInventario = tabla(modeloInventario, new int[]{84, 166, 100, 128}, 6, 3);
    private final JTable tablaActivos = tabla(modeloActivos, new int[]{77, 85, 109, 88, 146, 132}, 4, -1);
    private final JTable tablaEspera = tabla(modeloEspera, new int[]{77, 85, 109, 82}, 4, -1);
    private final JTable tablaMantenimiento = tabla(modeloMantenimiento, new int[]{84, 90, 143, 151, 78}, 5, 4);
    private final JTable tablaHistorial = tabla(modeloHistorial, new int[]{78, 85, 112, 87, 133, 143, 87}, 6, 6);
    private final DefaultListModel<String> modeloEstudiantes = new DefaultListModel<>();
    private final JButton btnDevolver = boton("Devolver seleccionado", true);
    private final JButton btnFinalizar = boton("Finalizar siguiente", true);
    private List<OrdenMantenimiento> reparaciones = List.of();

    public FrmPrincipal() {
        super(new BorderLayout());
        setBackground(FONDO);

        JLabel cabecera = etiqueta("Préstamo de equipos", 25, Font.BOLD, BLANCO);
        cabecera.setOpaque(true);
        cabecera.setBackground(AZUL_OSCURO);
        cabecera.setBorder(new EmptyBorder(11, 18, 11, 18));
        add(cabecera, BorderLayout.NORTH);

        JPanel contenido = new JPanel(new BorderLayout(0, 8));
        contenido.setOpaque(false);
        contenido.setBorder(new EmptyBorder(10, 14, 8, 14));
        contenido.add(construirIndicadores(), BorderLayout.NORTH);

        JTabbedPane pestanas = new JTabbedPane();
        pestanas.setFont(fuente(14, Font.BOLD));
        pestanas.setForeground(TEXTO);
        pestanas.setBackground(FONDO);
        pestanas.addTab("Inventario", vistaDesplazable(construirInventario()));
        pestanas.addTab("Préstamos", vistaDesplazable(construirPrestamos()));
        pestanas.addTab("Mantenimiento", vistaDesplazable(construirMantenimiento()));
        pestanas.addTab("Historial", vistaDesplazable(construirHistorial()));
        contenido.add(pestanas, BorderLayout.CENTER);
        add(contenido, BorderLayout.CENTER);
        add(construirAvisos(), BorderLayout.SOUTH);

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent evento) {
                ajustarDistribucion(getWidth());
            }
        });
        actualizarTodo();
    }

    private JPanel construirIndicadores() {
        indicadores.setOpaque(false);
        agregarIndicador("Equipos", lblTotal);
        agregarIndicador("Disponibles", lblDisponibles);
        agregarIndicador("Prestados", lblPrestados);
        agregarIndicador("En mantenimiento", lblMantenimiento);
        return indicadores;
    }

    private void agregarIndicador(String texto, JLabel numero) {
        JPanel tarjeta = new JPanel(new BorderLayout(6, 0));
        tarjeta.setBackground(BLANCO);
        tarjeta.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDE),
                new EmptyBorder(3, 9, 3, 9)));
        tarjeta.add(etiqueta(texto, 13, Font.BOLD, SECUNDARIO), BorderLayout.CENTER);
        tarjeta.add(numero, BorderLayout.EAST);
        indicadores.add(tarjeta);
    }

    private JPanel construirInventario() {
        JPanel panel = new Contenido();
        JPanel inventario = tarjeta("Inventario de equipos");
        inventario.add(contenedorTabla(tablaInventario), BorderLayout.CENTER);

        JButton agregar = boton("Agregar equipo", true);
        agregar.addActionListener(e -> agregarEquipo());
        JButton restaurar = boton("Restaurar ejemplo", false);
        restaurar.addActionListener(e -> restaurarEjemplo());
        inventario.add(acciones(restaurar, agregar), BorderLayout.SOUTH);
        panel.add(inventario, BorderLayout.CENTER);
        return panel;
    }

    private JPanel construirPrestamos() {
        JPanel panel = new Contenido();
        JPanel solicitud = tarjeta("Solicitar préstamo");
        camposPrestamo.setOpaque(false);
        camposPrestamo.add(campoEtiquetado("Código del estudiante", txtCodigoEstudiante));
        camposPrestamo.add(campoEtiquetado("Nombre del estudiante", txtNombreEstudiante));
        camposPrestamo.add(campoEtiquetado("Categoría", comboCategoria));
        solicitud.add(camposPrestamo, BorderLayout.CENTER);
        JButton solicitar = boton("Solicitar equipo", true);
        solicitar.addActionListener(e -> solicitarPrestamo());
        solicitud.add(acciones(solicitar), BorderLayout.SOUTH);
        panel.add(solicitud, BorderLayout.NORTH);

        tarjetaActivos.add(contenedorTabla(tablaActivos), BorderLayout.CENTER);
        btnDevolver.setEnabled(false);
        tablaActivos.getSelectionModel().addListSelectionListener(e ->
                btnDevolver.setEnabled(tablaActivos.getSelectedRow() >= 0));
        btnDevolver.addActionListener(e -> devolverSeleccionado());
        tarjetaActivos.add(acciones(btnDevolver), BorderLayout.SOUTH);
        tarjetaEspera.add(contenedorTabla(tablaEspera), BorderLayout.CENTER);

        panelPrestamos.setOpaque(false);
        acomodarTarjetas(panelPrestamos, tarjetaActivos, tarjetaEspera, false);
        panel.add(panelPrestamos, BorderLayout.CENTER);
        return panel;
    }

    private JPanel construirMantenimiento() {
        JPanel panel = new Contenido();
        JPanel registro = tarjeta("Reportar una falla");
        camposReparacion.setOpaque(false);
        camposReparacion.add(campoEtiquetado("Código del equipo", txtCodigoMantenimiento));
        camposReparacion.add(campoEtiquetado("Descripción de la falla", txtDescripcionMantenimiento));
        camposReparacion.add(campoEtiquetado("Prioridad", comboPrioridad));
        registro.add(camposReparacion, BorderLayout.CENTER);
        JButton reportar = boton("Registrar reparación", true);
        reportar.addActionListener(e -> reportarMantenimiento());
        registro.add(acciones(reportar), BorderLayout.SOUTH);
        panel.add(registro, BorderLayout.NORTH);

        JPanel encabezado = new JPanel(new BorderLayout(0, 3));
        encabezado.setOpaque(false);
        encabezado.add(etiqueta("Reparaciones pendientes", 16, Font.BOLD, TEXTO), BorderLayout.NORTH);
        encabezado.add(lblSiguiente, BorderLayout.SOUTH);
        JPanel cola = tarjeta(encabezado);
        cola.add(contenedorTabla(tablaMantenimiento), BorderLayout.CENTER);

        JButton detalle = boton("Ver falla", false);
        detalle.setEnabled(false);
        tablaMantenimiento.getSelectionModel().addListSelectionListener(e ->
                detalle.setEnabled(tablaMantenimiento.getSelectedRow() >= 0));
        detalle.addActionListener(e -> verFallaSeleccionada());
        btnFinalizar.addActionListener(e -> finalizarMantenimiento());
        cola.add(acciones(detalle, btnFinalizar), BorderLayout.SOUTH);
        panel.add(cola, BorderLayout.CENTER);
        return panel;
    }

    private JPanel construirHistorial() {
        JPanel panel = new Contenido();
        tarjetaHistorial.add(contenedorTabla(tablaHistorial), BorderLayout.CENTER);

        JList<String> estudiantes = new JList<>(modeloEstudiantes);
        estudiantes.setFont(fuente(13, Font.PLAIN));
        estudiantes.setForeground(TEXTO);
        estudiantes.setFixedCellHeight(24);
        estudiantes.setVisibleRowCount(3);
        estudiantes.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        estudiantes.setBorder(new EmptyBorder(2, 6, 2, 6));
        estudiantes.getAccessibleContext().setAccessibleName("Códigos de estudiantes en orden de registro");
        JScrollPane lista = new JScrollPane(estudiantes);
        lista.setBorder(BorderFactory.createLineBorder(BORDE));
        lista.setPreferredSize(new Dimension(172, 79));
        tarjetaEstudiantes.add(lista, BorderLayout.CENTER);

        panelHistorial.setOpaque(false);
        acomodarTarjetas(panelHistorial, tarjetaHistorial, tarjetaEstudiantes, false);
        panel.add(panelHistorial, BorderLayout.CENTER);
        return panel;
    }

    private JScrollPane construirAvisos() {
        aviso.setFont(fuente(13, Font.PLAIN));
        aviso.setForeground(SECUNDARIO);
        aviso.setEditable(false);
        aviso.setLineWrap(true);
        aviso.setWrapStyleWord(true);
        aviso.setBorder(new EmptyBorder(4, 14, 4, 14));
        aviso.getAccessibleContext().setAccessibleName("Resultado de la última operación");
        aviso.setText("Los cambios duran hasta que cierres la aplicación.");
        JScrollPane barra = new JScrollPane(aviso, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        barra.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, BORDE));
        return barra;
    }

    private void ajustarDistribucion(int ancho) {
        distribucionIndicadores.setColumns(ancho < 760 ? 2 : 4);
        int columnasCampos = ancho < 670 ? 2 : 3;
        distribucionPrestamo.setColumns(columnasCampos);
        distribucionReparacion.setColumns(columnasCampos);

        boolean distribuirPrestamos = ancho >= 1120;
        if (distribuirPrestamos != prestamosEnColumnas) {
            acomodarTarjetas(panelPrestamos, tarjetaActivos, tarjetaEspera, distribuirPrestamos);
            prestamosEnColumnas = distribuirPrestamos;
        }
        boolean distribuirHistorial = ancho >= 1030;
        if (distribuirHistorial != historialEnColumnas) {
            acomodarTarjetas(panelHistorial, tarjetaHistorial, tarjetaEstudiantes, distribuirHistorial);
            historialEnColumnas = distribuirHistorial;
        }
        indicadores.revalidate();
        camposPrestamo.revalidate();
        camposReparacion.revalidate();
        ajustarLineasAviso();
    }

    /** Los mismos paneles quedan en columnas o uno debajo del otro según el ancho. */
    private static void acomodarTarjetas(JPanel panel, JPanel primera, JPanel segunda, boolean enColumnas) {
        panel.removeAll();
        GridBagConstraints lugar = new GridBagConstraints();
        lugar.gridx = 0;
        lugar.gridy = 0;
        lugar.fill = GridBagConstraints.BOTH;
        lugar.weightx = enColumnas ? 0.7 : 1;
        lugar.weighty = 1;
        lugar.insets = enColumnas ? new Insets(0, 0, 0, 8) : new Insets(0, 0, 8, 0);
        panel.add(primera, lugar);

        lugar.gridx = enColumnas ? 1 : 0;
        lugar.gridy = enColumnas ? 0 : 1;
        lugar.weightx = enColumnas ? 0.3 : 1;
        lugar.weighty = enColumnas ? 1 : 0.5;
        lugar.insets = new Insets(0, 0, 0, 0);
        panel.add(segunda, lugar);
        panel.revalidate();
        panel.repaint();
    }

    private void agregarEquipo() {
        JTextField codigo = campo(15);
        JTextField nombre = campo(15);
        JComboBox<String> categoria = crearCombo("Laptop", "Proyector", "Tablet", "Otro");
        JPanel formulario = new JPanel(new GridLayout(0, 1, 0, 7));
        formulario.add(campoEtiquetado("Código", codigo));
        formulario.add(campoEtiquetado("Nombre", nombre));
        formulario.add(campoEtiquetado("Categoría", categoria));

        while (JOptionPane.showConfirmDialog(this, formulario, "Agregar equipo",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            String tipo = (String) categoria.getSelectedItem();
            try {
                gestor.registrarEquipo(codigo.getText(), nombre.getText(), tipo);
                actualizarInventario();
                actualizarCategorias();
                boolean hayEspera = gestor.haySolicitudesEnEspera(tipo);
                mostrarAviso(hayEspera
                        ? "Equipo agregado. Quedan solicitudes de " + tipo + " en espera."
                        : "El equipo se agregó al inventario.", hayEspera ? OCRE : VERDE);
                return;
            } catch (IllegalArgumentException error) {
                mostrarError(error.getMessage());
            }
        }
    }

    private void solicitarPrestamo() {
        try {
            int prestadosAntes = gestor.getCantidadPrestados();
            String mensaje = gestor.solicitarPrestamo(txtCodigoEstudiante.getText(), txtNombreEstudiante.getText(),
                    (String) comboCategoria.getSelectedItem());
            boolean asignado = gestor.getCantidadPrestados() > prestadosAntes;
            if (asignado) {
                actualizarInventario();
                actualizarPrestamos();
            } else {
                actualizarEspera();
            }
            actualizarEstudiantes();
            mostrarAviso(mensaje, asignado ? VERDE : OCRE);
            txtCodigoEstudiante.setText("");
            txtNombreEstudiante.setText("");
            txtCodigoEstudiante.requestFocusInWindow();
        } catch (IllegalArgumentException error) {
            mostrarError(error.getMessage());
        }
    }

    private void devolverSeleccionado() {
        int fila = tablaActivos.getSelectedRow();
        if (fila < 0) {
            return;
        }
        int filaModelo = tablaActivos.convertRowIndexToModel(fila);
        String codigo = (String) modeloActivos.getValueAt(filaModelo, 3);
        try {
            String resultado = gestor.devolverEquipo(codigo);
            actualizarInventario();
            actualizarPrestamos();
            actualizarEspera();
            mostrarAviso(resultado, VERDE);
        } catch (IllegalArgumentException error) {
            mostrarError(error.getMessage());
        }
    }

    private void reportarMantenimiento() {
        try {
            OrdenMantenimiento orden = gestor.reportarMantenimiento(txtCodigoMantenimiento.getText(),
                    txtDescripcionMantenimiento.getText(), comboPrioridad.getSelectedIndex() + 1);
            actualizarInventario();
            actualizarMantenimiento();
            mostrarAviso("Se registró " + orden.getCodigoOrden() + " para " + orden.getCodigoEquipo() + ".", VERDE);
            txtCodigoMantenimiento.setText("");
            txtDescripcionMantenimiento.setText("");
        } catch (IllegalArgumentException error) {
            mostrarError(error.getMessage());
        }
    }

    private void finalizarMantenimiento() {
        int prestadosAntes = gestor.getCantidadPrestados();
        OrdenMantenimiento orden = gestor.finalizarSiguienteMantenimiento();
        if (orden == null) {
            return;
        }
        actualizarInventario();
        actualizarMantenimiento();
        if (gestor.getCantidadPrestados() > prestadosAntes) {
            actualizarPrestamos();
            actualizarEspera();
        }
        mostrarAviso("Se finalizó " + orden.getCodigoOrden() + ". " + orden.getResultado(), VERDE);
    }

    private void verFallaSeleccionada() {
        int fila = tablaMantenimiento.getSelectedRow();
        if (fila < 0) {
            return;
        }
        OrdenMantenimiento orden = reparaciones.get(tablaMantenimiento.convertRowIndexToModel(fila));
        JTextArea detalle = new JTextArea("Equipo: " + orden.getCodigoEquipo() + " · " + orden.getNombreEquipo()
                + "\nPrioridad: " + orden.getTextoPrioridad() + "\n\n" + orden.getDescripcion(), 7, 27);
        detalle.setEditable(false);
        detalle.setFont(fuente(14, Font.PLAIN));
        detalle.setForeground(TEXTO);
        detalle.setLineWrap(true);
        detalle.setWrapStyleWord(true);
        detalle.setBorder(new EmptyBorder(7, 8, 7, 8));
        detalle.setCaretPosition(0);
        JOptionPane.showMessageDialog(this, new JScrollPane(detalle), "Reparación " + orden.getCodigoOrden(),
                JOptionPane.PLAIN_MESSAGE);
    }

    private void restaurarEjemplo() {
        int respuesta = JOptionPane.showConfirmDialog(this,
                "Se borrarán los cambios de esta sesión y se cargarán los seis equipos originales.",
                "Restaurar ejemplo", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (respuesta == JOptionPane.YES_OPTION) {
            gestor.restaurarDatosDeEjemplo();
            actualizarTodo();
            mostrarAviso("Se restauraron los seis equipos de ejemplo.", VERDE);
        }
    }

    private void actualizarTodo() {
        actualizarInventario();
        actualizarPrestamos();
        actualizarEspera();
        actualizarMantenimiento();
        actualizarEstudiantes();
        actualizarCategorias();
    }

    private void actualizarInventario() {
        lblTotal.setText(String.valueOf(gestor.getCantidadEquipos()));
        lblDisponibles.setText(String.valueOf(gestor.getCantidadDisponibles()));
        lblPrestados.setText(String.valueOf(gestor.getCantidadPrestados()));
        lblMantenimiento.setText(String.valueOf(gestor.getCantidadEnMantenimiento()));
        modeloInventario.setRowCount(0);
        for (Equipo equipo : gestor.obtenerInventario()) {
            modeloInventario.addRow(new Object[]{equipo.getCodigo(), equipo.getNombre(),
                    equipo.getCategoria(), equipo.getEstado()});
        }
    }

    private void actualizarPrestamos() {
        modeloActivos.setRowCount(0);
        modeloHistorial.setRowCount(0);
        // Un solo recorrido actualiza el historial y la tabla de préstamos activos.
        for (Prestamo prestamo : gestor.obtenerHistorialPrestamos()) {
            Equipo equipo = prestamo.getEquipo();
            if (prestamo.estaActivo()) {
                modeloActivos.addRow(new Object[]{prestamo.getCodigoPrestamo(), prestamo.getCodigoEstudiante(),
                        prestamo.getNombreEstudiante(), equipo.getCodigo(), equipo.getNombre(),
                        prestamo.getFechaPrestamoTexto()});
            }
            modeloHistorial.addRow(new Object[]{prestamo.getCodigoPrestamo(), prestamo.getCodigoEstudiante(),
                    prestamo.getNombreEstudiante(), equipo.getCodigo(), prestamo.getFechaPrestamoTexto(),
                    prestamo.getFechaDevolucionTexto(), prestamo.getEstado()});
        }
        lblActivos.setText("Préstamos activos · " + modeloActivos.getRowCount());
    }

    private void actualizarEspera() {
        modeloEspera.setRowCount(0);
        for (SolicitudPrestamo solicitud : gestor.obtenerSolicitudesEnEspera()) {
            modeloEspera.addRow(new Object[]{solicitud.getCodigoSolicitud(), solicitud.getCodigoEstudiante(),
                    solicitud.getNombreEstudiante(), solicitud.getCategoria()});
        }
        lblEspera.setText("Fila de espera · " + modeloEspera.getRowCount());
    }

    private void actualizarMantenimiento() {
        OrdenMantenimiento siguiente = gestor.consultarSiguienteMantenimiento();
        lblSiguiente.setText(siguiente == null ? "No hay reparaciones pendientes"
                : "Siguiente: " + siguiente.getCodigoOrden() + " · " + siguiente.getCodigoEquipo());
        btnFinalizar.setEnabled(siguiente != null);
        reparaciones = gestor.obtenerMantenimientosOrdenados();
        modeloMantenimiento.setRowCount(0);
        for (OrdenMantenimiento orden : reparaciones) {
            modeloMantenimiento.addRow(new Object[]{orden.getCodigoOrden(), orden.getCodigoEquipo(),
                    orden.getNombreEquipo(), orden.getDescripcion(), orden.getTextoPrioridad()});
        }
    }

    private void actualizarEstudiantes() {
        modeloEstudiantes.clear();
        for (String codigo : gestor.obtenerEstudiantesRegistrados()) {
            modeloEstudiantes.addElement(codigo);
        }
    }

    private void actualizarCategorias() {
        Object seleccion = comboCategoria.getSelectedItem();
        List<String> categorias = gestor.obtenerCategorias();
        comboCategoria.removeAllItems();
        for (String categoria : categorias) {
            comboCategoria.addItem(categoria);
        }
        if (categorias.contains(seleccion)) {
            comboCategoria.setSelectedItem(seleccion);
        }
    }

    private void mostrarAviso(String mensaje, Color color) {
        aviso.setForeground(color);
        aviso.setText(mensaje);
        aviso.setCaretPosition(0);
        ajustarLineasAviso();
    }

    private void ajustarLineasAviso() {
        int anchoTexto = aviso.getFontMetrics(aviso.getFont()).stringWidth(aviso.getText());
        int disponible = getWidth() - aviso.getInsets().left - aviso.getInsets().right;
        aviso.setRows(anchoTexto > disponible ? 2 : 1);
    }

    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Revisar datos", JOptionPane.WARNING_MESSAGE);
    }

    private static JPanel tarjeta(String titulo) {
        return tarjeta(etiqueta(titulo, 16, Font.BOLD, TEXTO));
    }

    private static JPanel tarjeta(JComponent encabezado) {
        JPanel panel = new JPanel(new BorderLayout(0, 6));
        panel.setBackground(BLANCO);
        panel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDE),
                new EmptyBorder(7, 10, 7, 10)));
        panel.add(encabezado, BorderLayout.NORTH);
        return panel;
    }

    private static JPanel acciones(JButton... botones) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 7, 1));
        panel.setOpaque(false);
        for (JButton boton : botones) {
            panel.add(boton);
        }
        return panel;
    }

    private static JPanel campoEtiquetado(String texto, JComponent campo) {
        JPanel grupo = new JPanel(new BorderLayout(0, 3));
        grupo.setOpaque(false);
        JLabel etiqueta = etiqueta(texto, 13, Font.BOLD, TEXTO);
        etiqueta.setLabelFor(campo);
        grupo.add(etiqueta, BorderLayout.NORTH);
        grupo.add(campo, BorderLayout.CENTER);
        return grupo;
    }

    private static JTextField campo(int columnas) {
        JTextField campo = new JTextField(columnas);
        campo.setFont(fuente(14, Font.PLAIN));
        campo.setForeground(TEXTO);
        campo.setCaretColor(AZUL_OSCURO);
        campo.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDE_CAMPO),
                new EmptyBorder(4, 7, 4, 7)));
        return campo;
    }

    private static JComboBox<String> crearCombo(String... opciones) {
        JComboBox<String> combo = new JComboBox<>(opciones);
        combo.setFont(fuente(14, Font.PLAIN));
        combo.setForeground(TEXTO);
        combo.setBackground(BLANCO);
        return combo;
    }

    private static JButton boton(String texto, boolean principal) {
        JButton boton = new JButton(texto);
        boton.setFont(fuente(13, Font.BOLD));
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        // Swing pinta el fondo sólido para conservar el contraste del botón.
        boton.setContentAreaFilled(false);
        boton.setOpaque(true);
        boton.setBackground(principal ? AZUL : BLANCO);
        boton.setForeground(principal ? BLANCO : TEXTO);
        boton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(principal ? AZUL_OSCURO : BORDE_CAMPO),
                new EmptyBorder(6, 10, 6, 10)));
        boton.getModel().addChangeListener(e -> {
            if (!boton.isEnabled()) {
                boton.setBackground(FONDO);
            } else if (boton.getModel().isPressed() || boton.getModel().isRollover()) {
                boton.setBackground(principal ? AZUL_OSCURO : FONDO);
            } else {
                boton.setBackground(principal ? AZUL : BLANCO);
            }
        });
        boton.setRolloverEnabled(true);
        return boton;
    }

    private static DefaultTableModel modelo(String... columnas) {
        return new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
    }

    private static JTable tabla(DefaultTableModel modelo, int[] anchos, int filas, int columnaEstado) {
        JTable tabla = new JTable(modelo) {
            @Override
            public boolean getScrollableTracksViewportWidth() {
                return getParent() != null && getParent().getWidth() >= getMinimumSize().width;
            }
        };
        tabla.setFont(fuente(13, Font.PLAIN));
        tabla.setRowHeight(27);
        tabla.setFillsViewportHeight(true);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setSelectionBackground(new Color(0xD0E3FE));
        tabla.setSelectionForeground(TEXTO);
        tabla.setShowVerticalLines(false);
        tabla.setGridColor(new Color(0xDDE6F1));
        tabla.getTableHeader().setReorderingAllowed(false);

        int total = 0;
        for (int i = 0; i < anchos.length; i++) {
            TableColumn columna = tabla.getColumnModel().getColumn(i);
            columna.setMinWidth(anchos[i]);
            columna.setPreferredWidth(anchos[i]);
            total += anchos[i];
        }
        tabla.setPreferredScrollableViewportSize(new Dimension(total, filas * tabla.getRowHeight()));

        tabla.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable vista, Object valor, boolean seleccion,
                                                            boolean foco, int fila, int columna) {
                super.getTableCellRendererComponent(vista, valor, seleccion, foco, fila, columna);
                setFont(fuente(13, Font.BOLD));
                setForeground(TEXTO);
                setBackground(new Color(0xE7EEF8));
                setBorder(new EmptyBorder(5, 6, 5, 6));
                return this;
            }
        });

        tabla.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable vista, Object valor, boolean seleccion,
                                                            boolean foco, int fila, int columna) {
                putClientProperty("html.disable", Boolean.TRUE);
                String texto = String.valueOf(valor);
                setForeground(TEXTO);
                setBackground(fila % 2 == 0 ? BLANCO : new Color(0xF2F6FC));
                super.getTableCellRendererComponent(vista, valor, seleccion, foco, fila, columna);
                setBorder(new EmptyBorder(0, 6, 0, 6));
                setToolTipText(texto);
                setFont(fuente(13, columna == columnaEstado ? Font.BOLD : Font.PLAIN));
                if (columna == columnaEstado && !seleccion) {
                    setForeground(switch (texto) {
                        case "DISPONIBLE", "DEVUELTO" -> VERDE;
                        case "PRESTADO", "Media" -> OCRE;
                        case "MANTENIMIENTO" -> MORADO;
                        case "Alta" -> ROJO;
                        default -> AZUL;
                    });
                }
                return this;
            }
        });
        return tabla;
    }

    private static JScrollPane contenedorTabla(JTable tabla) {
        JScrollPane panel = new JScrollPane(tabla);
        panel.setColumnHeaderView(tabla.getTableHeader());
        panel.setBorder(BorderFactory.createLineBorder(BORDE));
        panel.getViewport().setBackground(BLANCO);
        return panel;
    }

    private static JScrollPane vistaDesplazable(JPanel vista) {
        JScrollPane panel = new JScrollPane(vista,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        panel.setBorder(BorderFactory.createEmptyBorder());
        panel.getViewport().setBackground(FONDO);
        return panel;
    }

    private static JLabel etiqueta(String texto, int tamano, int estilo, Color color) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setFont(fuente(tamano, estilo));
        etiqueta.setForeground(color);
        return etiqueta;
    }

    private static Font fuente(int tamano, int estilo) {
        return new Font(Font.SANS_SERIF, estilo, tamano);
    }

    /** Mantiene el ancho de la pestaña y permite desplazarse cuando falta altura. */
    private static final class Contenido extends JPanel implements Scrollable {
        Contenido() {
            super(new BorderLayout(0, 8));
            setOpaque(false);
            setBorder(new EmptyBorder(7, 6, 6, 6));
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle vista, int orientacion, int direccion) {
            return 24;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle vista, int orientacion, int direccion) {
            return orientacion == SwingConstants.VERTICAL ? vista.height : vista.width;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return getParent() != null && getParent().getHeight() >= getPreferredSize().height;
        }
    }
}
