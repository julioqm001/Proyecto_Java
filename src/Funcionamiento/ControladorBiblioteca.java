package Funcionamiento;

import ExcepcionesPersonalizadas.CampoObligatorioException;
import ExcepcionesPersonalizadas.EstadoPrestamoInvalidoException;
import ExcepcionesPersonalizadas.LibroNoDisponibleException;
import ExcepcionesPersonalizadas.LibroNoEncontradoException;
import ExcepcionesPersonalizadas.PrestamoNoEncontradoException;
import ExcepcionesPersonalizadas.StockInvalidoException;
import ExcepcionesPersonalizadas.UsuarioBloqueadoException;
import ExcepcionesPersonalizadas.UsuarioNoEncontradoException;

import java.io.*;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;

/**
 * Controlador principal que centraliza la lógica de negocio, reglas de préstamos, 
 * control de stock, bloqueo por mora y persistencia automática en archivos CSV.
 * 
 * @author Sistema Biblioteca
 * @version 4.0
 */
public class ControladorBiblioteca {
    private List<Libro> libros = new ArrayList<>();
    private List<Usuario> usuarios = new ArrayList<>();
    private List<Prestamo> prestamos = new ArrayList<>();
    
    private final String ARCHIVO_LIBROS = "Inventario_Biblioteca.csv";
    private final String ARCHIVO_USUARIOS = "Registro_Usuarios.csv";
    private final String ARCHIVO_PRESTAMOS = "Registro_Prestamos.csv";

    // Si algún CSV existe pero no se pudo leer, no se exporta para no sobrescribirlo con datos vacíos.
    private boolean errorDeCarga = false;

    public ControladorBiblioteca() {
        cargarDatosIniciales();
        cargarUsuariosGuardados();
        cargarPrestamosGuardados();
        
        // Usuarios de ejemplo solo la primera vez (sin CSV); si se eliminan todos, no reaparecen
        if (usuarios.isEmpty() && !new File(ARCHIVO_USUARIOS).exists()) {
            usuarios.add(new Usuario("US-001", "Maria Gutierrez", "maria@mail.com"));
            usuarios.add(new Usuario("US-002", "Valentino Morales", "valentino@mail.com"));
        }

        actualizarEstadosAutomaticos();
    }

    public List<Libro> getLibros() { return libros; }
    public List<Usuario> getUsuarios() { return usuarios; }
    public List<Prestamo> getPrestamos() { return prestamos; }

    public String generarNuevoCodigoLibro() {
        int mayor = 0;
        for (Libro l : libros) {
            try {
                String[] partes = l.getCodigo().split("-");
                int num = Integer.parseInt(partes[1]);
                if (num > mayor) mayor = num;
            } catch (Exception e) {}
        }
        // También cuenta los libros eliminados que siguen en el historial de préstamos
        for (Prestamo p : prestamos) {
            try {
                int num = Integer.parseInt(p.getLibro().getCodigo().split("-")[1]);
                if (num > mayor) mayor = num;
            } catch (Exception e) {}
        }
        return String.format("LIB-%03d", mayor + 1);
    }

    public String generarNuevoCodigoUsuario() {
        int mayor = 0;
        for (Usuario u : usuarios) {
            try {
                String[] partes = u.getCodigo().split("-");
                int num = Integer.parseInt(partes[1]);
                if (num > mayor) mayor = num;
            } catch (Exception e) {}
        }
        // También cuenta los usuarios eliminados que siguen en el historial de préstamos
        for (Prestamo p : prestamos) {
            try {
                int num = Integer.parseInt(p.getUsuario().getCodigo().split("-")[1]);
                if (num > mayor) mayor = num;
            } catch (Exception e) {}
        }
        return String.format("US-%03d", mayor + 1);
    }

    public String generarNuevoCodigoPrestamo() {
        int mayor = 0;
        for (Prestamo p : prestamos) {
            try {
                int num = Integer.parseInt(p.getCodigoPrestamo().split("-")[1]);
                if (num > mayor) mayor = num;
            } catch (Exception e) {}
        }
        return String.format("PRES-%03d", mayor + 1);
    }

    // =====================================================================
    //  BÚSQUEDAS INTERNAS (lanzan excepción personalizada si no existe)
    // =====================================================================
    private static void exigir(String valor, String nombreCampo) throws CampoObligatorioException {
        if (valor == null || valor.trim().isEmpty()) {
            throw new CampoObligatorioException("El campo '" + nombreCampo + "' es obligatorio.");
        }
    }

    private Libro obtenerLibro(String codigo) throws LibroNoEncontradoException {
        for (Libro l : libros) {
            if (l.getCodigo().equalsIgnoreCase(codigo)) return l;
        }
        throw new LibroNoEncontradoException("No se encontró el libro con código '" + codigo + "'.");
    }

    private Usuario obtenerUsuario(String codigo) throws UsuarioNoEncontradoException {
        for (Usuario u : usuarios) {
            if (u.getCodigo().equalsIgnoreCase(codigo)) return u;
        }
        throw new UsuarioNoEncontradoException("No se encontró el usuario con código '" + codigo + "'.");
    }

    private Prestamo obtenerPrestamo(String codigo) throws PrestamoNoEncontradoException {
        for (Prestamo p : prestamos) {
            if (p.getCodigoPrestamo().equalsIgnoreCase(codigo)) return p;
        }
        throw new PrestamoNoEncontradoException("No se encontró el préstamo con código '" + codigo + "'.");
    }

    // =====================================================================
    //  LIBROS
    // =====================================================================
    /**
     * Registra un nuevo libro en el catálogo con stock inicial en 0.
     */
    public void registrarLibro(String codigo, String titulo, String autor) throws CampoObligatorioException {
        exigir(titulo, "Título");
        exigir(autor, "Autor");
        libros.add(new Libro(codigo, titulo.trim(), autor.trim(), 0));
    }

    public void modificarLibro(String codigo, String nuevoTitulo, String nuevoAutor, int stockActual)
            throws CampoObligatorioException, LibroNoEncontradoException {
        exigir(codigo, "Código del libro");
        exigir(nuevoTitulo, "Título");
        exigir(nuevoAutor, "Autor");
        Libro l = obtenerLibro(codigo);
        l.setTitulo(nuevoTitulo.trim());
        l.setAutor(nuevoAutor.trim());
        l.setStock(stockActual);
    }

    public void ajustarStockLibro(String codigo, int cantidadAñadir)
            throws CampoObligatorioException, LibroNoEncontradoException, StockInvalidoException {
        exigir(codigo, "Código del libro");
        Libro l = obtenerLibro(codigo);
        if (cantidadAñadir == 0) {
            throw new StockInvalidoException("La cantidad no puede ser cero.");
        }
        int nuevoStock = l.getStock() + cantidadAñadir;
        if (nuevoStock < 0) {
            throw new StockInvalidoException("No se puede restar " + Math.abs(cantidadAñadir)
                    + " ejemplares: el libro '" + l.getTitulo() + "' solo tiene " + l.getStock() + " en stock.");
        }
        l.setStock(nuevoStock);
    }

    /** Un préstamo está pendiente si el libro aún no volvió: activo (incluye vencido) o dado de baja. */
    private static boolean estaPendiente(Prestamo p) {
        return p.getEstado().startsWith("Activo") || p.getEstado().startsWith("Dado de Baja");
    }

    /**
     * Elimina el libro del catálogo. No se permite si tiene préstamos sin devolver.
     * Sus préstamos ya devueltos NO se eliminan: quedan en el historial.
     */
    public void eliminarLibro(String codigo)
            throws CampoObligatorioException, LibroNoEncontradoException, EstadoPrestamoInvalidoException {
        exigir(codigo, "Código del libro");
        Libro l = obtenerLibro(codigo);
        for (Prestamo p : prestamos) {
            if (p.getLibro().getCodigo().equalsIgnoreCase(l.getCodigo()) && estaPendiente(p)) {
                throw new EstadoPrestamoInvalidoException("No se puede eliminar el libro '" + l.getTitulo()
                        + "': tiene el préstamo " + p.getCodigoPrestamo() + " sin devolver.");
            }
        }
        libros.remove(l);
    }

    public List<Libro> buscarLibros(String filtro) {
        List<Libro> resultados = new ArrayList<>();
        String query = filtro.toLowerCase().trim();
        for (Libro l : libros) {
            if (l.getCodigo().toLowerCase().contains(query) ||
                l.getTitulo().toLowerCase().contains(query) ||
                l.getAutor().toLowerCase().contains(query)) {
                resultados.add(l);
            }
        }
        return resultados;
    }

    // =====================================================================
    //  USUARIOS
    // =====================================================================
    public void registrarUsuario(String codigo, String nombre, String correo) throws CampoObligatorioException {
        exigir(nombre, "Nombre");
        usuarios.add(new Usuario(codigo, nombre.trim(), correo));
    }

    public void modificarUsuario(String codigo, String nuevoNombre, String nuevoCorreo)
            throws CampoObligatorioException, UsuarioNoEncontradoException {
        exigir(codigo, "Código del usuario");
        exigir(nuevoNombre, "Nombre");
        Usuario u = obtenerUsuario(codigo);
        u.setNombre(nuevoNombre.trim());
        u.setCorreo(nuevoCorreo);
    }

    /**
     * Elimina el usuario. No se permite si tiene préstamos sin devolver.
     * Sus préstamos ya devueltos NO se eliminan: quedan en el historial.
     */
    public void eliminarUsuario(String codigo)
            throws CampoObligatorioException, UsuarioNoEncontradoException, EstadoPrestamoInvalidoException {
        exigir(codigo, "Código del usuario");
        Usuario u = obtenerUsuario(codigo);
        for (Prestamo p : prestamos) {
            if (p.getUsuario().getCodigo().equalsIgnoreCase(u.getCodigo()) && estaPendiente(p)) {
                throw new EstadoPrestamoInvalidoException("No se puede eliminar al usuario '" + u.getNombre()
                        + "': tiene el préstamo " + p.getCodigoPrestamo() + " sin devolver.");
            }
        }
        usuarios.remove(u);
    }

    public List<Usuario> buscarUsuarios(String filtro) {
        List<Usuario> resultados = new ArrayList<>();
        String query = filtro.toLowerCase().trim();
        for (Usuario u : usuarios) {
            if (u.getCodigo().toLowerCase().contains(query) ||
                u.getNombre().toLowerCase().contains(query)) {
                resultados.add(u);
            }
        }
        return resultados;
    }

    // =====================================================================
    //  PRÉSTAMOS
    // =====================================================================
    /**
     * Valida existencia, disponibilidad y que el usuario no esté bloqueado antes de realizar el préstamo.
     */
    public void registrarPrestamo(String codP, String codLibro, String codUsuario)
            throws CampoObligatorioException, LibroNoEncontradoException, UsuarioNoEncontradoException,
                   UsuarioBloqueadoException, LibroNoDisponibleException {
        exigir(codLibro, "Libro");
        exigir(codUsuario, "Usuario");
        actualizarEstadosAutomaticos();

        Libro libroEncontrado = obtenerLibro(codLibro);
        Usuario usuarioEncontrado = obtenerUsuario(codUsuario);

        if (usuarioEncontrado.isBloqueado()) {
            throw new UsuarioBloqueadoException("El usuario '" + usuarioEncontrado.getNombre() + "' está BLOQUEADO por multas o retrasos.");
        }
        if (!libroEncontrado.isDisponible()) {
            throw new LibroNoDisponibleException("No hay stock disponible del libro '" + libroEncontrado.getTitulo() + "'.");
        }

        prestamos.add(new Prestamo(codP, libroEncontrado, usuarioEncontrado));
    }

    public void registrarDevolucion(String codigoPrestamo)
            throws CampoObligatorioException, PrestamoNoEncontradoException, EstadoPrestamoInvalidoException {
        exigir(codigoPrestamo, "Código del préstamo");
        actualizarEstadosAutomaticos();
        Prestamo p = obtenerPrestamo(codigoPrestamo);
        if (!p.getEstado().startsWith("Activo")) {
            throw new EstadoPrestamoInvalidoException("El préstamo " + p.getCodigoPrestamo()
                    + " no está activo (estado actual: " + p.getEstado() + ").");
        }

        LocalDate hoy = LocalDate.now();
        long diasPasados = ChronoUnit.DAYS.between(p.getFechaPrestamo(), hoy);

        p.finalizarPrestamo(); // también registra la fecha final (devolución)

        if (diasPasados > Prestamo.DIAS_PLAZO) {
            p.getUsuario().setBloqueado(true);
        } else {
            verificarYDesbloquearUsuario(p.getUsuario());
        }
    }

    public void registrarBajaPorPerdida(String codigoPrestamo)
            throws CampoObligatorioException, PrestamoNoEncontradoException, EstadoPrestamoInvalidoException {
        exigir(codigoPrestamo, "Código del préstamo");
        Prestamo p = obtenerPrestamo(codigoPrestamo);
        if (!p.getEstado().startsWith("Activo")) {
            throw new EstadoPrestamoInvalidoException("El préstamo " + p.getCodigoPrestamo()
                    + " no está activo, no se puede dar de baja (estado actual: " + p.getEstado() + ").");
        }
        p.setEstado("Dado de Baja (Pérdida / Daño)");
        p.getUsuario().setBloqueado(true);
    }

    public void revertirBajaPorPerdida(String codigoPrestamo)
            throws CampoObligatorioException, PrestamoNoEncontradoException, EstadoPrestamoInvalidoException {
        exigir(codigoPrestamo, "Código del préstamo");
        Prestamo p = obtenerPrestamo(codigoPrestamo);
        if (!p.getEstado().startsWith("Dado de Baja")) {
            throw new EstadoPrestamoInvalidoException("El préstamo " + p.getCodigoPrestamo()
                    + " no está dado de baja, no hay nada que reponer (estado actual: " + p.getEstado() + ").");
        }
        p.setEstado("Devuelto tras Baja (Repuesto)");
        p.setFechaDevolucion(LocalDate.now());
        p.getLibro().devolverEjemplar();
        verificarYDesbloquearUsuario(p.getUsuario());
    }

    /**
     * Aplica las reglas por tiempo (se llama al iniciar, al prestar, al devolver y al refrescar tablas):
     *  - Más de 7 días sin devolver  -> el usuario queda bloqueado (Mora).
     *  - 50 días o más sin devolver  -> el préstamo se da de baja automáticamente (el usuario sigue bloqueado).
     * La baja no toca el stock: el ejemplar ya estaba descontado desde el préstamo.
     */
    public void actualizarEstadosAutomaticos() {
        for (Prestamo p : prestamos) {
            if (p.debeDarseDeBajaAutomatica()) {
                p.setEstado(Prestamo.ESTADO_BAJA_AUTOMATICA);
                p.getUsuario().setBloqueado(true);
            } else if (p.estaVencido()) {
                p.getUsuario().setBloqueado(true);
            }
        }
    }

    /** Desbloqueo manual (p. ej. el lector pagó la multa). No se permite si aún tiene un libro vencido sin devolver. */
    public void desbloquearUsuario(String codigo)
            throws CampoObligatorioException, UsuarioNoEncontradoException, EstadoPrestamoInvalidoException {
        exigir(codigo, "Código del usuario");
        Usuario u = obtenerUsuario(codigo);
        if (!u.isBloqueado()) {
            throw new EstadoPrestamoInvalidoException("El usuario '" + u.getNombre() + "' no está bloqueado.");
        }
        for (Prestamo p : prestamos) {
            if (p.getUsuario().getCodigo().equalsIgnoreCase(u.getCodigo()) && p.estaVencido()) {
                throw new EstadoPrestamoInvalidoException("El usuario '" + u.getNombre() + "' aún tiene el préstamo "
                        + p.getCodigoPrestamo() + " vencido sin devolver.");
            }
        }
        u.setBloqueado(false);
    }

    /** Desbloquea solo si no queda ningún préstamo vencido ni libro dado de baja. */
    private void verificarYDesbloquearUsuario(Usuario u) {
        for (Prestamo p : prestamos) {
            if (p.getUsuario().getCodigo().equalsIgnoreCase(u.getCodigo())
                    && (p.estaVencido() || p.getEstado().startsWith("Dado de Baja"))) {
                return;
            }
        }
        u.setBloqueado(false);
    }

    // =====================================================================
    //  PERSISTENCIA CSV
    //  - UTF-8 con BOM (Excel muestra bien tildes y ñ)
    //  - Campos con ';' o '"' se entrecomillan, así no se corrompen las columnas
    //  - Escritura en archivo temporal + reemplazo, para no dejar archivos a medias
    //  - Las fechas nuevas van como última columna, así los CSV antiguos siguen cargando
    // =====================================================================
    private static final char SEP = ';';
    private static final String BOM = "\uFEFF";
    private static final String FIN_LINEA = "\r\n";

    private static String esc(String s) {
        if (s == null) return "";
        s = s.replace("\r", " ").replace("\n", " ");
        if (s.indexOf(SEP) >= 0 || s.indexOf('"') >= 0) {
            s = "\"" + s.replace("\"", "\"\"") + "\"";
        }
        return s;
    }

    private static String fila(String... campos) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < campos.length; i++) {
            if (i > 0) sb.append(SEP);
            sb.append(esc(campos[i]));
        }
        return sb.toString();
    }

    private static List<String> separar(String linea) {
        List<String> campos = new ArrayList<>();
        StringBuilder actual = new StringBuilder();
        boolean enComillas = false;
        for (int i = 0; i < linea.length(); i++) {
            char c = linea.charAt(i);
            if (enComillas) {
                if (c == '"') {
                    if (i + 1 < linea.length() && linea.charAt(i + 1) == '"') { actual.append('"'); i++; }
                    else enComillas = false;
                } else {
                    actual.append(c);
                }
            } else if (c == '"') {
                enComillas = true;
            } else if (c == SEP) {
                campos.add(actual.toString());
                actual.setLength(0);
            } else {
                actual.append(c);
            }
        }
        campos.add(actual.toString());
        return campos;
    }

    /** Lee la fecha de la columna i; devuelve null si la columna no existe, está vacía o es inválida. */
    private static LocalDate leerFecha(List<String> campos, int i) {
        if (i >= campos.size() || campos.get(i).trim().isEmpty()) return null;
        try {
            return LocalDate.parse(campos.get(i).trim());
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    private void escribirCSV(String nombre, String cabecera, List<String> filas) throws IOException {
        Path destino = Paths.get(nombre).toAbsolutePath();
        Path temporal = destino.resolveSibling(nombre + ".tmp");
        try (BufferedWriter w = Files.newBufferedWriter(temporal, StandardCharsets.UTF_8)) {
            w.write(BOM);
            w.write(cabecera);
            w.write(FIN_LINEA);
            for (String f : filas) {
                w.write(f);
                w.write(FIN_LINEA);
            }
        }
        try {
            Files.move(temporal, destino, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(temporal, destino, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    /** Lee un CSV (sin la cabecera). Acepta UTF-8 con/sin BOM y, si no es UTF-8 válido, Windows-1252. */
    private List<List<String>> leerCSV(String nombre) throws IOException {
        List<List<String>> filas = new ArrayList<>();
        File archivo = new File(nombre);
        if (!archivo.exists()) return filas;

        byte[] bytes = Files.readAllBytes(archivo.toPath());
        String texto;
        try {
            texto = StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT)
                    .decode(ByteBuffer.wrap(bytes)).toString();
        } catch (CharacterCodingException e) {
            texto = new String(bytes, Charset.forName("windows-1252"));
        }
        if (texto.startsWith(BOM)) texto = texto.substring(1);

        boolean cabecera = true;
        for (String linea : texto.split("\\r?\\n")) {
            if (cabecera) { cabecera = false; continue; }
            if (linea.trim().isEmpty()) continue;
            filas.add(separar(linea));
        }
        return filas;
    }

    /**
     * Guarda libros, usuarios y préstamos en sus archivos CSV.
     * @throws IOException si algún archivo no se pudo escribir (p. ej. está abierto en Excel).
     */
    public void exportarTodoACSV() throws IOException {
        if (errorDeCarga) {
            throw new IOException("No se exportó para no sobrescribir archivos CSV que no pudieron leerse al iniciar. "
                    + "Revisa Inventario_Biblioteca.csv, Registro_Usuarios.csv y Registro_Prestamos.csv.");
        }

        List<String> filas = new ArrayList<>();
        for (Libro l : libros) {
            filas.add(fila(l.getCodigo(), l.getTitulo(), l.getAutor(), String.valueOf(l.getStock()),
                    l.getEstadoTexto(), l.getFechaRegistro().toString()));
        }
        escribirCSV(ARCHIVO_LIBROS, "Código;Título;Autor;Stock;Estado;FechaRegistro", filas);

        filas = new ArrayList<>();
        for (Usuario u : usuarios) {
            filas.add(fila(u.getCodigo(), u.getNombre(), u.getCorreo(), u.getEstadoTexto(),
                    u.getFechaRegistro().toString()));
        }
        escribirCSV(ARCHIVO_USUARIOS, "Código;Nombre;Correo;EstadoBloqueo;FechaRegistro", filas);

        filas = new ArrayList<>();
        for (Prestamo p : prestamos) {
            filas.add(fila(p.getCodigoPrestamo(),
                    p.getLibro().getCodigo(), p.getLibro().getTitulo(),
                    p.getUsuario().getCodigo(), p.getUsuario().getNombre(),
                    p.getFechaPrestamo().toString(), p.getEstado(),
                    p.getFechaDevolucion() == null ? "" : p.getFechaDevolucion().toString()));
        }
        escribirCSV(ARCHIVO_PRESTAMOS, "CodigoPrestamo;CodigoLibro;Libro;CodigoUsuario;Usuario;FechaPrestamo;Estado;FechaDevolucion", filas);
    }

    /** Ruta absoluta de la carpeta donde se guardan los CSV (para mostrarla al usuario). */
    public String getRutaExportacion() {
        return new File(ARCHIVO_LIBROS).getAbsoluteFile().getParent();
    }

    private void cargarDatosIniciales() {
        if (!new File(ARCHIVO_LIBROS).exists()) {
            libros.add(new Libro("LIB-001", "El Señor de los Anillos", "John Ronald Reuel Tolkien", 3));
            libros.add(new Libro("LIB-002", "Harry Potter", "Joanne Rowling", 2));
            return;
        }
        try {
            for (List<String> p : leerCSV(ARCHIVO_LIBROS)) {
                if (p.size() >= 4) {
                    try {
                        libros.add(new Libro(p.get(0), p.get(1), p.get(2), Integer.parseInt(p.get(3).trim()), leerFecha(p, 5)));
                    } catch (NumberFormatException e) {
                        System.err.println("Fila de inventario ignorada (stock inválido): " + p);
                    }
                }
            }
        } catch (IOException e) {
            errorDeCarga = true;
            System.err.println("No se pudo leer " + ARCHIVO_LIBROS + ": " + e.getMessage());
        }
    }

    private void cargarUsuariosGuardados() {
        try {
            for (List<String> p : leerCSV(ARCHIVO_USUARIOS)) {
                if (p.size() >= 3) {
                    Usuario u = new Usuario(p.get(0), p.get(1), p.get(2), leerFecha(p, 4));
                    if (p.size() >= 4 && p.get(3).contains("Bloqueado")) {
                        u.setBloqueado(true);
                    }
                    usuarios.add(u);
                }
            }
        } catch (IOException e) {
            errorDeCarga = true;
            System.err.println("No se pudo leer " + ARCHIVO_USUARIOS + ": " + e.getMessage());
        }
    }

    /**
     * Restaura los préstamos guardados.
     * Acepta el formato nuevo (8 columnas, con fecha de devolución), el de 7 columnas
     * y el antiguo (5 columnas, por título y nombre).
     */
    private void cargarPrestamosGuardados() {
        try {
            for (List<String> p : leerCSV(ARCHIVO_PRESTAMOS)) {
                Libro libro; Usuario usuario; String fecha, estado;
                LocalDate fechaFin = null;
                if (p.size() >= 7) {
                    libro = buscarLibroPorCodigo(p.get(1));
                    usuario = buscarUsuarioPorCodigo(p.get(3));
                    // Si el libro o usuario fue eliminado, el préstamo se conserva con los datos guardados en el CSV
                    if (libro == null) libro = new Libro(p.get(1).trim(), p.get(2), "(libro eliminado)", 0);
                    if (usuario == null) usuario = new Usuario(p.get(3).trim(), p.get(4), "(usuario eliminado)");
                    fecha = p.get(5); estado = p.get(6);
                    fechaFin = leerFecha(p, 7);
                } else if (p.size() >= 5) {
                    libro = buscarLibroPorTitulo(p.get(1));
                    usuario = buscarUsuarioPorNombre(p.get(2));
                    fecha = p.get(3); estado = p.get(4);
                } else {
                    continue;
                }
                if (libro == null || usuario == null) {
                    System.err.println("Préstamo ignorado (libro o usuario no existe): " + p);
                    continue;
                }
                try {
                    prestamos.add(new Prestamo(p.get(0), libro, usuario, LocalDate.parse(fecha.trim()), estado, fechaFin));
                } catch (DateTimeParseException e) {
                    System.err.println("Préstamo ignorado (fecha inválida): " + p);
                }
            }
        } catch (IOException e) {
            errorDeCarga = true;
            System.err.println("No se pudo leer " + ARCHIVO_PRESTAMOS + ": " + e.getMessage());
        }
    }

    private Libro buscarLibroPorCodigo(String codigo) {
        for (Libro l : libros) if (l.getCodigo().equalsIgnoreCase(codigo.trim())) return l;
        return null;
    }

    private Libro buscarLibroPorTitulo(String titulo) {
        for (Libro l : libros) if (l.getTitulo().equalsIgnoreCase(titulo.trim())) return l;
        return null;
    }

    private Usuario buscarUsuarioPorCodigo(String codigo) {
        for (Usuario u : usuarios) if (u.getCodigo().equalsIgnoreCase(codigo.trim())) return u;
        return null;
    }

    private Usuario buscarUsuarioPorNombre(String nombre) {
        for (Usuario u : usuarios) if (u.getNombre().equalsIgnoreCase(nombre.trim())) return u;
        return null;
    }
}