import ExcepcionesPersonalizadas.*;
import Funcionamiento.ControladorBiblioteca;
import Funcionamiento.Libro;
import Funcionamiento.Usuario;
import Funcionamiento.Prestamo;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.plaf.basic.BasicTabbedPaneUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

/**
 * Vista principal (MVC) con pestañas laterales, tablas de color por pestaña,
 * búsquedas dinámicas y guardado automático al cerrar.
 * En Préstamos se elige libro y usuario desde sus tablas para generar el préstamo.
 *
 * @author Sistema Biblioteca
 * @version 5.0
 */
public class VentanaPrincipal extends JFrame {

    // Colores generales
    private static final Color FONDO = new Color(238, 242, 247);
    private static final Color LATERAL = new Color(23, 32, 54);
    private static final Color LATERAL_SEL = new Color(59, 130, 246);
    private static final Color LATERAL_TXT = new Color(180, 192, 214);
    private static final Color BORDE = new Color(208, 215, 226);
    private static final Color TEXTO = new Color(40, 50, 70);
    private static final Color BLOQUEADO = new Color(228, 232, 239);

    // Un color de tabla distinto por pestaña (ninguno igual al lateral)
    private static final Color TEMA_LIBROS = new Color(22, 130, 90);
    private static final Color TEMA_STOCK = new Color(200, 110, 20);
    private static final Color TEMA_USUARIOS = new Color(120, 75, 175);
    private static final Color TEMA_PRESTAMOS = new Color(0, 130, 150);

    private static final Font FUENTE = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font NEGRITA = new Font("Segoe UI", Font.BOLD, 13);

    private ControladorBiblioteca controlador;

    // Libros
    private JTextField txtCodLibro, txtTitulo, txtAutor, txtBuscarLibro;
    private JTable tablaLibros;

    // Stock
    private JTextField txtCodLibroStock, txtCantidadAñadir, txtBuscarStock;
    private JTable tablaStock;

    // Usuarios
    private JTextField txtCodUsuario, txtNombreUsuario, txtCorreoUsuario, txtBuscarUsuario;
    private JTable tablaUsuarios;

    // Préstamos
    private JTextField txtCodPrestamo, txtCodLibroPrestamo, txtTituloPrestamo, txtCodUsrPrestamo,
            txtNombrePrestamo, txtCodDevolucion, txtBuscarPrestamo, txtBuscarLibroPres, txtBuscarUsrPres;
    private JTable tablaPrestamos, tablaLibrosPres, tablaUsuariosPres;

    public VentanaPrincipal() {
        controlador = new ControladorBiblioteca();

        setTitle("Sistema Integral de Gestión de Biblioteca - MVC");
        setSize(1250, 800);
        setMinimumSize(new Dimension(1100, 700));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Guardado automático al cerrar con la 'X'
        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) {
                try {
                    controlador.exportarTodoACSV();
                } catch (java.io.IOException ex) {
                    JOptionPane.showMessageDialog(VentanaPrincipal.this,
                            "No se pudieron guardar los datos al cerrar:\n" + ex.getMessage(),
                            "Error al guardar", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        // ===== PESTAÑA 1: LIBROS =====
        txtCodLibro = campoBloqueado(15);
        txtTitulo = campo(25);
        txtAutor = campo(25);
        txtBuscarLibro = campo(25);
        JPanel formL = tarjeta("Catálogo de Libros (Registro de Títulos y Autores)", new GridBagLayout(), TEMA_LIBROS);
        fila(formL, 0, "Código (Auto):", txtCodLibro);
        fila(formL, 1, "Título:", txtTitulo);
        fila(formL, 2, "Autor:", txtAutor);
        fila(formL, 3, "Buscar Libro:", txtBuscarLibro);

        JButton bRegL = boton("Registrar Libro", new Color(40, 167, 69));
        JButton bModL = boton("Modificar", new Color(23, 162, 184));
        JButton bDelL = boton("Eliminar", new Color(220, 53, 69));
        JButton bLimL = boton("Limpiar", new Color(100, 100, 100));

        tablaLibros = tabla(new String[]{"Código", "Título", "Autor", "Stock", "Fecha Registro", "Estado"}, TEMA_LIBROS);
        JPanel panelLibros = pestana(formL, botones(bRegL, bModL, bDelL, bLimL), tablaLibros);

        // ===== PESTAÑA 2: STOCK =====
        txtCodLibroStock = campoBloqueado(15);
        txtCantidadAñadir = campo(15);
        txtBuscarStock = campo(25);
        JPanel formS = tarjeta("Auditoría y Aumento de Stock Físico", new GridBagLayout(), TEMA_STOCK);
        fila(formS, 0, "Cod. Libro seleccionado:", txtCodLibroStock);
        fila(formS, 1, "Cantidad a Sumar (+ / -):", txtCantidadAñadir);
        fila(formS, 2, "Buscar por Título/Autor:", txtBuscarStock);

        JButton bSumarStock = boton("Actualizar / Sumar Stock", new Color(40, 167, 69));
        JButton bLimS = boton("Limpiar", new Color(100, 100, 100));

        tablaStock = tabla(new String[]{"Código", "Título", "Autor", "Stock Actual", "Estado"}, TEMA_STOCK);
        JPanel panelStock = pestana(formS, botones(bSumarStock, bLimS), tablaStock);

        // ===== PESTAÑA 3: USUARIOS =====
        txtCodUsuario = campoBloqueado(15);
        txtNombreUsuario = campo(25);
        txtCorreoUsuario = campo(25);
        txtBuscarUsuario = campo(25);
        JPanel formU = tarjeta("Gestión de Usuarios / Lectores (Control de Bloqueo por Mora)", new GridBagLayout(), TEMA_USUARIOS);
        fila(formU, 0, "Cod. Usuario (Auto):", txtCodUsuario);
        fila(formU, 1, "Nombre Completo:", txtNombreUsuario);
        fila(formU, 2, "Correo Electrónico:", txtCorreoUsuario);
        fila(formU, 3, "Buscar Usuario:", txtBuscarUsuario);

        JButton bRegU = boton("Registrar Usuario", new Color(40, 167, 69));
        JButton bModU = boton("Modificar", new Color(23, 162, 184));
        JButton bDelU = boton("Eliminar", new Color(220, 53, 69));
        JButton bDesbU = boton("Desbloquear", new Color(255, 140, 0));
        JButton bLimU = boton("Limpiar", new Color(100, 100, 100));

        tablaUsuarios = tabla(new String[]{"Código", "Nombre", "Correo", "Fecha Registro", "Estado / Bloqueo"}, TEMA_USUARIOS);
        JPanel panelUsuarios = pestana(formU, botones(bRegU, bModU, bDelU, bDesbU, bLimU), tablaUsuarios);

        // ===== PESTAÑA 4: PRÉSTAMOS =====
        txtCodPrestamo = campoBloqueado(10);
        txtCodLibroPrestamo = campoBloqueado(10);
        txtTituloPrestamo = campoBloqueado(25);
        txtCodUsrPrestamo = campoBloqueado(10);
        txtNombrePrestamo = campoBloqueado(25);
        txtCodDevolucion = campo(10);
        JPanel formP = tarjeta("Control de Préstamos, Devoluciones, Pérdidas y Reposiciones", new GridBagLayout(), TEMA_PRESTAMOS);
        agregar(formP, etiqueta("Cod. Préstamo (Auto):"), 0, 0);
        agregar(formP, txtCodPrestamo, 1, 0);
        agregar(formP, etiqueta("Libro seleccionado:"), 2, 0);
        agregar(formP, txtCodLibroPrestamo, 3, 0);
        agregar(formP, txtTituloPrestamo, 4, 0);
        agregar(formP, etiqueta("Cod. a Devolver/Revertir:"), 0, 1);
        agregar(formP, txtCodDevolucion, 1, 1);
        agregar(formP, etiqueta("Usuario seleccionado:"), 2, 1);
        agregar(formP, txtCodUsrPrestamo, 3, 1);
        agregar(formP, txtNombrePrestamo, 4, 1);

        JButton bPrestar = boton("Realizar Préstamo", new Color(70, 130, 180));
        JButton bDevolver = boton("Registrar Devolución", new Color(255, 140, 0));
        JButton bPerdida = boton("Registrar Pérdida (Baja)", new Color(220, 53, 69));
        JButton bRevertir = boton("Revertir Baja / Reponer", new Color(40, 167, 69));
        JButton bLimP = boton("Limpiar", new Color(100, 100, 100));

        txtBuscarLibroPres = campo(20);
        txtBuscarUsrPres = campo(20);
        txtBuscarPrestamo = campo(25);
        tablaLibrosPres = tabla(new String[]{"Código", "Título", "Autor", "Stock", "Estado"}, TEMA_PRESTAMOS);
        tablaUsuariosPres = tabla(new String[]{"Código", "Nombre", "Correo", "Estado / Bloqueo"}, TEMA_PRESTAMOS);
        tablaPrestamos = tabla(new String[]{"Préstamo", "Libro", "Usuario", "Fecha Inicio", "Fecha Final", "Estado / Retraso"}, TEMA_PRESTAMOS);

        JPanel seleccion = new JPanel(new GridLayout(1, 2, 12, 0));
        seleccion.setOpaque(false);
        seleccion.add(tablaConBusqueda("1. Seleccione un Libro", "Buscar libro:", txtBuscarLibroPres, tablaLibrosPres));
        seleccion.add(tablaConBusqueda("2. Seleccione un Usuario", "Buscar usuario:", txtBuscarUsrPres, tablaUsuariosPres));

        JSplitPane divisor = new JSplitPane(JSplitPane.VERTICAL_SPLIT, seleccion,
                tablaConBusqueda("3. Préstamos Registrados", "Buscar Préstamo (Usuario/Libro):", txtBuscarPrestamo, tablaPrestamos));
        divisor.setResizeWeight(0.5);
        divisor.setDividerSize(10);
        divisor.setBorder(null);
        divisor.setOpaque(false);

        JPanel panelPrestamos = panelPestana();
        panelPrestamos.add(norte(formP, botones(bPrestar, bDevolver, bPerdida, bRevertir, bLimP)), BorderLayout.NORTH);
        panelPrestamos.add(divisor, BorderLayout.CENTER);

        // ===== PESTAÑAS LATERALES =====
        JTabbedPane pestanas = new JTabbedPane(JTabbedPane.LEFT);
        pestanas.setUI(new TabsLateralUI());
        pestanas.setBackground(LATERAL);
        pestanas.setFont(new Font("Segoe UI", Font.BOLD, 14));
        pestanas.addTab("Catálogo Libros", panelLibros);
        pestanas.addTab("Gestión de Stock", panelStock);
        pestanas.addTab("Usuarios", panelUsuarios);
        pestanas.addTab("Préstamos", panelPrestamos);
        add(pestanas);

        // ===== SELECCIÓN EN TABLAS (columna i -> campo i) =====
        vincular(tablaLibros, txtCodLibro, txtTitulo, txtAutor);
        vincular(tablaStock, txtCodLibroStock);
        vincular(tablaUsuarios, txtCodUsuario, txtNombreUsuario, txtCorreoUsuario);
        vincular(tablaPrestamos, txtCodDevolucion);
        vincular(tablaLibrosPres, txtCodLibroPrestamo, txtTituloPrestamo);
        vincular(tablaUsuariosPres, txtCodUsrPrestamo, txtNombrePrestamo);

        // ===== BUSCADORES =====
        buscarLibros(txtBuscarLibro, tablaLibros);
        buscarLibros(txtBuscarStock, tablaStock);
        buscarLibros(txtBuscarLibroPres, tablaLibrosPres);
        buscarUsuarios(txtBuscarUsuario, tablaUsuarios);
        buscarUsuarios(txtBuscarUsrPres, tablaUsuariosPres);
        alEscribir(txtBuscarPrestamo, () -> llenarPrestamos(txtBuscarPrestamo.getText().toLowerCase().trim()));

        limpiarFormularios();

        // ===== ACCIONES: LIBROS =====
        bRegL.addActionListener(e -> {
            try {
                controlador.registrarLibro(txtCodLibro.getText().trim(), txtTitulo.getText().trim(), txtAutor.getText().trim());
                msg("¡Libro registrado exitosamente!");
                limpiarFormularios();
            } catch (CampoObligatorioException ex) { aviso(ex.getMessage()); }
        });

        bModL.addActionListener(e -> {
            String cod = txtCodLibro.getText().trim();
            String titulo = txtTitulo.getText().trim();
            String autor = txtAutor.getText().trim();

            int stockActual = 0;
            for (Libro l : controlador.getLibros()) {
                if (l.getCodigo().equalsIgnoreCase(cod)) {
                    stockActual = l.getStock();
                    break;
                }
            }
            try {
                controlador.modificarLibro(cod, titulo, autor, stockActual);
                msg("¡Libro modificado correctamente!");
                limpiarFormularios();
            } catch (CampoObligatorioException | LibroNoEncontradoException ex) {
                aviso(ex.getMessage());
            }
        });

        bDelL.addActionListener(e -> {
            String codigo = txtCodLibro.getText().trim();
            if (codigo.isEmpty()) {
                aviso("Seleccione un libro.");
                return;
            }
            int opcion = JOptionPane.showConfirmDialog(
                this,
                "¿Está seguro de eliminar este libro?",
                "Confirmar eliminación",
                JOptionPane.YES_NO_OPTION
            );
            if (opcion == JOptionPane.YES_OPTION) {
                try {
                    controlador.eliminarLibro(codigo);
                    msg("Libro eliminado correctamente.");
                    limpiarFormularios();
                } catch (CampoObligatorioException | LibroNoEncontradoException | EstadoPrestamoInvalidoException ex) {
                    aviso(ex.getMessage());
                }
            }
        });

        // ===== ACCIONES: STOCK =====
        bSumarStock.addActionListener(e -> {
            try {
                String cod = txtCodLibroStock.getText().trim();
                int cantidad = Integer.parseInt(txtCantidadAñadir.getText().trim());
                controlador.ajustarStockLibro(cod, cantidad);
                msg("¡Stock actualizado correctamente!");
                limpiarFormularios();
            } catch (NumberFormatException ex) {
                error("Ingrese un número entero válido para sumar o restar stock.");
            } catch (CampoObligatorioException | LibroNoEncontradoException ex) {
                aviso(ex.getMessage());
            } catch (StockInvalidoException ex) {
                error(ex.getMessage());
            }
        });

        // ===== ACCIONES: USUARIOS =====
        bRegU.addActionListener(e -> {
            try {
                controlador.registrarUsuario(txtCodUsuario.getText().trim(), txtNombreUsuario.getText().trim(), txtCorreoUsuario.getText().trim());
                msg("¡Usuario registrado!");
                limpiarFormularios();
            } catch (CampoObligatorioException ex) { aviso(ex.getMessage()); }
        });

        bModU.addActionListener(e -> {
            String codigo = txtCodUsuario.getText().trim();
            String nombre = txtNombreUsuario.getText().trim();
            String correo = txtCorreoUsuario.getText().trim();
            try {
                controlador.modificarUsuario(codigo, nombre, correo);
                msg("¡Usuario modificado correctamente!");
                limpiarFormularios();
            } catch (CampoObligatorioException | UsuarioNoEncontradoException ex) {
                aviso(ex.getMessage());
            }
        });

        bDelU.addActionListener(e -> {
            String codigo = txtCodUsuario.getText().trim();

            if (codigo.isEmpty()) {
                aviso("Seleccione un usuario.");
                return;
            }

            int opcion = JOptionPane.showConfirmDialog(
                this,
                "¿Está seguro de eliminar este usuario?",
                "Confirmar eliminación",
                JOptionPane.YES_NO_OPTION
            );

            if (opcion == JOptionPane.YES_OPTION) {
                try {
                    controlador.eliminarUsuario(codigo);
                    msg("Usuario eliminado correctamente.");
                    limpiarFormularios();
                } catch (CampoObligatorioException | UsuarioNoEncontradoException | EstadoPrestamoInvalidoException ex) {
                    aviso(ex.getMessage());
                }
            }
        });

        bDesbU.addActionListener(e -> {
            String codigo = txtCodUsuario.getText().trim();
            if (codigo.isEmpty()) { aviso("Seleccione un usuario."); return; }
            try {
                controlador.desbloquearUsuario(codigo);
                msg("¡Usuario desbloqueado correctamente!");
                limpiarFormularios();
            } catch (CampoObligatorioException | UsuarioNoEncontradoException | EstadoPrestamoInvalidoException ex) {
                aviso(ex.getMessage());
            }
        });

        // ===== ACCIONES: PRÉSTAMOS =====
        bPrestar.addActionListener(e -> {
            try {
                String codL = txtCodLibroPrestamo.getText().trim(), codU = txtCodUsrPrestamo.getText().trim();
                controlador.registrarPrestamo(txtCodPrestamo.getText(), codL, codU);
                msg("¡Préstamo registrado exitosamente!");
                limpiarFormularios();
            } catch (CampoObligatorioException | LibroNoEncontradoException | UsuarioNoEncontradoException
                     | UsuarioBloqueadoException | LibroNoDisponibleException ex) {
                aviso(ex.getMessage());
            }
        });

        accionPrestamo(bDevolver, "Ingrese el código del préstamo a devolver.", controlador::registrarDevolucion,
                "¡Devolución procesada! Se verificó retraso, se restituyó el stock y se actualizó el estado del usuario.");
        accionPrestamo(bPerdida, "Ingrese el código del préstamo a dar de baja.", controlador::registrarBajaPorPerdida,
                "¡Pérdida registrada! El stock se descontó permanentemente y el usuario fue bloqueado.");
        accionPrestamo(bRevertir, "Ingrese el código del préstamo dado de baja a reponer.", controlador::revertirBajaPorPerdida,
                "¡Baja revertida con éxito! Se reintegró el libro al stock y el usuario fue desbloqueado.");

        // Botones Limpiar
        bLimL.addActionListener(e -> limpiarFormularios());
        bLimS.addActionListener(e -> limpiarFormularios());
        bLimU.addActionListener(e -> limpiarFormularios());
        bLimP.addActionListener(e -> limpiarFormularios());
    }

    // ==========================================
    // LÓGICA DE LA VISTA
    // ==========================================
    /** Acción sobre un préstamo existente (devolver, dar de baja o reponer) que puede lanzar excepciones propias. */
    @FunctionalInterface
    private interface AccionPrestamo {
        void ejecutar(String codigo) throws CampoObligatorioException, PrestamoNoEncontradoException, EstadoPrestamoInvalidoException;
    }

    private void accionPrestamo(JButton b, String pedir, AccionPrestamo accion, String ok) {
        b.addActionListener(e -> {
            String cod = txtCodDevolucion.getText().trim();
            if (cod.isEmpty()) { aviso(pedir); return; }
            try {
                accion.ejecutar(cod);
                msg(ok);
                limpiarFormularios();
            } catch (PrestamoNoEncontradoException | EstadoPrestamoInvalidoException | CampoObligatorioException ex) {
                error(ex.getMessage());
            }
        });
    }

    private void vincular(JTable t, JTextField... campos) {
        t.getSelectionModel().addListSelectionListener(e -> {
            int f = t.getSelectedRow();
            if (!e.getValueIsAdjusting() && f != -1)
                for (int i = 0; i < campos.length; i++) campos[i].setText(t.getValueAt(f, i).toString());
        });
    }

    private void alEscribir(JTextField c, Runnable r) {
        c.addKeyListener(new KeyAdapter() {
            @Override public void keyReleased(KeyEvent e) { r.run(); }
        });
    }

    private void buscarLibros(JTextField c, JTable t) {
        alEscribir(c, () -> llenarLibros(t, controlador.buscarLibros(c.getText())));
    }

    private void buscarUsuarios(JTextField c, JTable t) {
        alEscribir(c, () -> llenarUsuarios(t, controlador.buscarUsuarios(c.getText())));
    }

    private void llenarLibros(JTable t, List<Libro> libros) {
        DefaultTableModel m = (DefaultTableModel) t.getModel();
        m.setRowCount(0);
        boolean conFecha = m.getColumnCount() > 5; // solo la tabla del catálogo muestra la fecha
        for (Libro l : libros) {
            m.addRow(conFecha
                    ? new Object[]{l.getCodigo(), l.getTitulo(), l.getAutor(), l.getStock(), l.getFechaRegistro(), l.getEstadoTexto()}
                    : new Object[]{l.getCodigo(), l.getTitulo(), l.getAutor(), l.getStock(), l.getEstadoTexto()});
        }
    }

    private void llenarUsuarios(JTable t, List<Usuario> usuarios) {
        DefaultTableModel m = (DefaultTableModel) t.getModel();
        m.setRowCount(0);
        boolean conFecha = m.getColumnCount() > 4; // solo la tabla de Usuarios muestra la fecha
        for (Usuario u : usuarios) {
            m.addRow(conFecha
                    ? new Object[]{u.getCodigo(), u.getNombre(), u.getCorreo(), u.getFechaRegistro(), u.getEstadoTexto()}
                    : new Object[]{u.getCodigo(), u.getNombre(), u.getCorreo(), u.getEstadoTexto()});
        }
    }

    private void llenarPrestamos(String q) {
        DefaultTableModel m = (DefaultTableModel) tablaPrestamos.getModel();
        m.setRowCount(0);
        for (Prestamo p : controlador.getPrestamos()) {
            if (p.getUsuario().getNombre().toLowerCase().contains(q)
                    || p.getLibro().getTitulo().toLowerCase().contains(q)
                    || p.getCodigoPrestamo().toLowerCase().contains(q))
                m.addRow(new Object[]{p.getCodigoPrestamo(), p.getLibro().getTitulo(), p.getUsuario().getNombre(), p.getFechaPrestamo(), p.getFechaFinalTexto(), p.getEstadoTexto()});
        }
    }

    private void actualizarTablas() {
        controlador.actualizarEstadosAutomaticos(); // bloqueo a los 7 días y baja a los 50
        for (JTable t : new JTable[]{tablaLibros, tablaStock, tablaLibrosPres}) llenarLibros(t, controlador.getLibros());
        for (JTable t : new JTable[]{tablaUsuarios, tablaUsuariosPres}) llenarUsuarios(t, controlador.getUsuarios());
        llenarPrestamos("");
    }

    private void limpiarFormularios() {
        txtCodLibro.setText(controlador.generarNuevoCodigoLibro());
        txtCodUsuario.setText(controlador.generarNuevoCodigoUsuario());
        txtCodPrestamo.setText(controlador.generarNuevoCodigoPrestamo());
        txtCantidadAñadir.setText("1");
        for (JTextField c : new JTextField[]{txtTitulo, txtAutor, txtBuscarLibro, txtCodLibroStock, txtBuscarStock,
                txtNombreUsuario, txtCorreoUsuario, txtBuscarUsuario, txtCodLibroPrestamo, txtTituloPrestamo,
                txtCodUsrPrestamo, txtNombrePrestamo, txtCodDevolucion, txtBuscarPrestamo, txtBuscarLibroPres, txtBuscarUsrPres})
            c.setText("");
        for (JTable t : new JTable[]{tablaLibros, tablaStock, tablaUsuarios, tablaPrestamos, tablaLibrosPres, tablaUsuariosPres})
            t.clearSelection();
        actualizarTablas();
    }

    private void msg(String t) { JOptionPane.showMessageDialog(this, t); }
    private void aviso(String t) { JOptionPane.showMessageDialog(this, t, "Aviso", JOptionPane.WARNING_MESSAGE); }
    private void error(String t) { JOptionPane.showMessageDialog(this, t, "Error", JOptionPane.ERROR_MESSAGE); }

    // ==========================================
    // COMPONENTES CON ESTILO
    // ==========================================
    private JButton boton(String texto, Color color) { return new BotonRedondeado(texto, color); }

    private JPanel panelPestana() {
        JPanel p = new JPanel(new BorderLayout(0, 12));
        p.setBackground(FONDO);
        p.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        return p;
    }

    private JPanel botones(JButton... bs) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        p.setOpaque(false);
        for (JButton b : bs) p.add(b);
        return p;
    }

    private JPanel norte(JPanel form, JPanel botones) {
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setOpaque(false);
        p.add(form, BorderLayout.CENTER);
        p.add(botones, BorderLayout.SOUTH);
        return p;
    }

    /** Pestaña estándar: formulario + botones arriba y tabla debajo. */
    private JPanel pestana(JPanel form, JPanel botones, JTable tabla) {
        JPanel p = panelPestana();
        p.add(norte(form, botones), BorderLayout.NORTH);
        p.add(scroll(tabla), BorderLayout.CENTER);
        return p;
    }

    private JPanel tarjeta(String titulo, LayoutManager layout, Color tema) {
        JPanel p = new JPanel(layout);
        p.setBackground(Color.WHITE);
        TitledBorder tb = BorderFactory.createTitledBorder(BorderFactory.createLineBorder(BORDE, 1, true), "  " + titulo + "  ");
        tb.setTitleFont(NEGRITA);
        tb.setTitleColor(tema);
        p.setBorder(BorderFactory.createCompoundBorder(tb, BorderFactory.createEmptyBorder(6, 8, 8, 8)));
        return p;
    }

    private JPanel tablaConBusqueda(String titulo, String textoBusqueda, JTextField campo, JTable tabla) {
        JPanel barra = new JPanel(new BorderLayout(8, 0));
        barra.setOpaque(false);
        barra.add(etiqueta(textoBusqueda), BorderLayout.WEST);
        barra.add(campo, BorderLayout.CENTER);
        JPanel c = tarjeta(titulo, new BorderLayout(0, 6), TEMA_PRESTAMOS);
        c.add(barra, BorderLayout.NORTH);
        c.add(scroll(tabla), BorderLayout.CENTER);
        return c;
    }

    private JLabel etiqueta(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(new Font("Segoe UI", Font.BOLD, 12));
        l.setForeground(new Color(51, 65, 85));
        return l;
    }

    private JTextField campo(int columnas) {
        JTextField t = new JTextField(columnas);
        t.setFont(FUENTE);
        t.setForeground(TEXTO);
        t.setBorder(bordeCampo(BORDE));
        t.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { if (t.isEditable()) t.setBorder(bordeCampo(LATERAL_SEL)); }
            @Override public void focusLost(FocusEvent e) { t.setBorder(bordeCampo(BORDE)); }
        });
        return t;
    }

    private JTextField campoBloqueado(int columnas) {
        JTextField t = campo(columnas);
        t.setEditable(false);
        t.setBackground(BLOQUEADO);
        t.setFont(NEGRITA);
        return t;
    }

    private Border bordeCampo(Color c) {
        return BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(c, 1, true),
                BorderFactory.createEmptyBorder(5, 8, 5, 8));
    }

    private void agregar(JPanel p, JComponent c, int x, int y) {
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 8, 5, 8);
        g.anchor = GridBagConstraints.WEST;
        g.gridx = x;
        g.gridy = y;
        p.add(c, g);
    }

    /** Fila "etiqueta + campo"; la primera fila añade un relleno para que no se estiren los campos. */
    private void fila(JPanel p, int y, String texto, JComponent campo) {
        agregar(p, etiqueta(texto), 0, y);
        agregar(p, campo, 1, y);
        if (y == 0) {
            GridBagConstraints g = new GridBagConstraints();
            g.gridx = 2;
            g.weightx = 1;
            p.add(Box.createHorizontalGlue(), g);
        }
    }

    private JScrollPane scroll(JTable t) {
        JScrollPane sp = new JScrollPane(t);
        sp.setBorder(BorderFactory.createLineBorder(BORDE, 1));
        sp.getViewport().setBackground(Color.WHITE);
        return sp;
    }

    /** Tabla con cabecera, filas alternas y selección en el color de su pestaña. */
    private JTable tabla(String[] columnas, Color tema) {
        JTable t = new JTable(new DefaultTableModel(columnas, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        });
        t.setRowHeight(28);
        t.setFont(FUENTE);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.setFillsViewportHeight(true);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        Color alterno = aclarar(tema, 0.92f), seleccion = aclarar(tema, 0.70f);
        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable tb, Object v, boolean sel, boolean foco, int r, int c) {
                super.getTableCellRendererComponent(tb, v, sel, false, r, c);
                boolean estado = c == tb.getColumnCount() - 1;
                setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                setFont(estado ? NEGRITA : FUENTE);
                setBackground(sel ? seleccion : (r % 2 == 0 ? Color.WHITE : alterno));
                setForeground(sel ? Color.BLACK : (estado ? colorEstado(String.valueOf(v)) : TEXTO));
                return this;
            }
        });

        JTableHeader h = t.getTableHeader();
        h.setReorderingAllowed(false);
        h.setPreferredSize(new Dimension(100, 32));
        h.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable tb, Object v, boolean sel, boolean foco, int r, int c) {
                super.getTableCellRendererComponent(tb, v, false, false, r, c);
                setBackground(tema);
                setForeground(Color.WHITE);
                setFont(NEGRITA);
                setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                return this;
            }
        });
        return t;
    }

    /** Mezcla un color con blanco (f = 0 deja el color, f = 1 da blanco). */
    private static Color aclarar(Color c, float f) {
        return new Color(Math.round(c.getRed() + (255 - c.getRed()) * f),
                Math.round(c.getGreen() + (255 - c.getGreen()) * f),
                Math.round(c.getBlue() + (255 - c.getBlue()) * f));
    }

    /** Verde si el estado es correcto, rojo si hay problema. */
    private static Color colorEstado(String texto) {
        String s = texto.toLowerCase();
        if (s.contains("agotad") || s.contains("sin stock") || s.contains("baja") || s.contains("perd")
                || s.contains("vencid") || s.contains("retras")) return new Color(185, 28, 28);
        if (s.contains("no bloque") || s.contains("sin ") || s.contains("dispon") || s.contains("activo")
                || s.contains("devuelto")) return new Color(22, 128, 61);
        if (s.contains("bloque") || s.contains("retras") || s.contains("mora")) return new Color(185, 28, 28);
        return TEXTO;
    }

    // ==========================================
    // CLASES DE ESTILO
    // ==========================================

    /** Botón redondeado con efecto al pasar el mouse. */
    private static class BotonRedondeado extends JButton {
        private final Color base;
        private boolean encima;

        BotonRedondeado(String texto, Color base) {
            super(texto);
            this.base = base;
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setForeground(Color.WHITE);
            setFont(new Font("Segoe UI", Font.BOLD, 12));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(9, 18, 9, 18));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { encima = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { encima = false; repaint(); }
            });
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getModel().isPressed() ? base.darker() : encima ? base.brighter() : base);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** Pestañas laterales: barra oscura con la pestaña activa resaltada. */
    private static class TabsLateralUI extends BasicTabbedPaneUI {
        @Override protected void installDefaults() {
            super.installDefaults();
            tabPane.setOpaque(true);
            tabInsets = new Insets(12, 16, 12, 16);
            selectedTabPadInsets = new Insets(0, 0, 0, 0);
            tabAreaInsets = new Insets(14, 10, 10, 10);
            contentBorderInsets = new Insets(0, 0, 0, 0);
        }

        @Override protected int calculateTabWidth(int p, int i, FontMetrics m) { return Math.max(210, super.calculateTabWidth(p, i, m)); }
        @Override protected int calculateTabHeight(int p, int i, int fh) { return 48; }

        @Override protected void paintTabBackground(Graphics g, int p, int i, int x, int y, int w, int h, boolean sel) {
            if (!sel) return;
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(LATERAL_SEL);
            g2.fillRoundRect(x, y + 3, w, h - 6, 14, 14);
            g2.dispose();
        }

        @Override protected void paintText(Graphics g, int p, Font font, FontMetrics m, int i, String title, Rectangle r, boolean sel) {
            Graphics2D g2 = (Graphics2D) g.create();
            // Mismo suavizado que usa el sistema y espaciado uniforme entre letras
            java.util.Map<?, ?> hints = (java.util.Map<?, ?>) Toolkit.getDefaultToolkit().getDesktopProperty("awt.font.desktophints");
            if (hints != null) g2.addRenderingHints(hints);
            else g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
            g2.setFont(font);
            g2.setColor(sel ? Color.WHITE : LATERAL_TXT);
            g2.drawString(title, r.x, r.y + m.getAscent());
            g2.dispose();
        }

        @Override protected void paintTabBorder(Graphics g, int p, int i, int x, int y, int w, int h, boolean s) { }
        @Override protected void paintContentBorder(Graphics g, int p, int s) { }
        @Override protected void paintFocusIndicator(Graphics g, int p, Rectangle[] r, int i, Rectangle ic, Rectangle tx, boolean s) { }
        @Override protected int getTabLabelShiftX(int p, int i, boolean s) { return 0; }
        @Override protected int getTabLabelShiftY(int p, int i, boolean s) { return 0; }
    }

    public static void main(String[] args) {
        try {
            // Metal sin el sonido de error (al borrar en un campo vacío, etc.)
            UIManager.setLookAndFeel(new javax.swing.plaf.metal.MetalLookAndFeel() {
                @Override public void provideErrorFeedback(Component c) { }
            });
        } catch (Exception ignored) { }
        SwingUtilities.invokeLater(() -> new VentanaPrincipal().setVisible(true));
    }
}