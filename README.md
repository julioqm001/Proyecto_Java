## SISTEMA DE GESTION Y CONTROL DE PRESTAMOS DE UNA BIBLIOTECA
En una biblioteca, llevar el control de los libros, usuarios, préstamos y devoluciones de manera manual puede generar errores y pérdida de información. Además, puede resultar difícil conocer qué libros están disponibles, quién tiene un libro prestado y cuándo debe ser devuelto. Por este motivo, se propone desarrollar un sistema de gestión de biblioteca utilizando Programación Orientada a Objetos, que permita organizar y facilitar el control de libros, usuarios y préstamos.

## INTEGRADOS
- Diego Miguel Ordinola Rodríguez 
- Garrido Mantilla Yohan Javier 
- Quiñonez Morón Julio Marcelo 
- Rodríguez Iñigua Fabricio Leonardo
- Jose Fernando Flores Quintana

## BREVE EXPLICACION DEL CODIGO
## Arquitectura General (MVC)
El proyecto está estructurado para separar la interfaz gráfica de la lógica de datos y negocio:

- **Modelo** (`Libro`, `Usuario`, `Prestamo` y las Excepciones): define las entidades con sus atributos, estados y validaciones básicas. `Prestamo` une a un `Libro` con un `Usuario` y sabe calcular si está vencido o si debe darse de baja.
- **Controlador** (`ControladorBiblioteca`): centraliza todas las reglas de negocio, el manejo de listas en memoria, los cálculos de fechas (bloqueo y baja automática) y la persistencia en archivos CSV.
- **Vista** (`VentanaPrincipal`): interfaz gráfica construida con Java Swing, organizada en 4 pestañas interactivas.

```
VentanaPrincipal (Vista)  ──►  ControladorBiblioteca  ──►  Libro ◄── Prestamo ──► Usuario
        ▲                              │
        └────── Excepciones ◄──────────┘
```

## Reglas de tiempo de los préstamos
El plazo estándar de un préstamo es de **7 días**. Las reglas se aplican de forma automática (sin pulsar ningún botón) cada vez que se abre la aplicación, se refrescan las tablas, se registra un préstamo o se registra una devolución.

| Días sin devolver el libro | Estado del préstamo | Estado del usuario |
|---|---|---|
| 0 a 7 | Activo | Activo |
| 8 a 49 | Vencido (N días tarde) | **Bloqueado (Mora)** |
| 50 o más | **Dado de Baja (Automática - 50 días)** | Bloqueado (Mora) |

- El **día 7 todavía es a tiempo**; el día 8 ya cuenta como 1 día de retraso.
- La baja automática **no modifica el stock**: el ejemplar ya estaba descontado desde que se prestó.
- Una baja automática se puede revertir con **Revertir Baja / Reponer** si el libro aparece o es repuesto.
- Un usuario bloqueado no puede recibir nuevos préstamos.

## Funcionamiento por Módulos (Pestañas)
📖 **Catálogo de Libros:** Permite dar de alta nuevos títulos ingresando título y autor. El sistema genera el código de forma automática (LIB-001, LIB-002, etc.) con stock inicial en cero. Cuenta con un buscador en tiempo real (KeyAdapter) que filtra al instante por código, título o autor. Botones: Registrar Libro, Modificar, Eliminar y Limpiar. No se puede eliminar un libro que tenga préstamos sin devolver (activos, vencidos o dados de baja). Si todos sus préstamos ya fueron devueltos, se puede eliminar y **sus préstamos se conservan en el historial**; su código no se vuelve a utilizar.

📦 **Gestión de Stock:** Muestra el inventario físico actual de los libros. Seleccionando un libro de la tabla, el administrador puede ingresar una cantidad entera positiva (para sumar ejemplares) o negativa (para restar) de forma dinámica. No se permite una cantidad cero ni un resultado negativo.

👥 **Gestión de Usuarios:** Administra el registro de los lectores con códigos automáticos (US-001). Controla visualmente si un usuario se encuentra Activo o Bloqueado (Mora), e incluye un buscador en tiempo real por nombre o código. Botones: Registrar Usuario, Modificar, Eliminar, **Desbloquear** y Limpiar.
- **Desbloquear:** permite al administrador quitar el bloqueo de un usuario (por ejemplo, cuando pagó la multa). No se permite mientras el usuario aún tenga un libro vencido sin devolver.
- **Eliminar:** no se puede eliminar un usuario que tenga préstamos sin devolver (activos, vencidos o dados de baja). Si todos sus préstamos ya fueron devueltos, se puede eliminar y **sus préstamos se conservan en el historial**.

🔄 **Préstamos y Devoluciones:**
- **Préstamos:** se elige un libro y un usuario desde sus tablas. Valida automáticamente que el libro tenga stock disponible y que el usuario no esté bloqueado. Asigna un plazo estándar de 7 días.
- **Devoluciones:** al registrar una devolución mediante el código del préstamo, el sistema calcula los días transcurridos y restituye el stock. Si excede los 7 días, el préstamo queda como "Devuelto con Retraso (N días tarde)" y el usuario queda bloqueado; si no, queda como "Devuelto a Tiempo".
- **Bajas y Reposiciones:** permite dar de baja un ejemplar por pérdida o daño (el ejemplar no regresa al stock y se bloquea al usuario) o revertir dicha baja si el libro es recuperado o repuesto, reintegrando el ejemplar al inventario y desbloqueando al lector. Las bajas también ocurren de forma automática a los 50 días.

## Persistencia Automática de Datos (CSV)
**Al Iniciar:** El `ControladorBiblioteca` lee automáticamente los archivos `Inventario_Biblioteca.csv`, `Registro_Usuarios.csv` y `Registro_Prestamos.csv` para cargar toda la información previa en la memoria RAM. Si algún archivo existe pero no se puede leer, no se sobrescribe al cerrar, para evitar perder datos.

**Al Cerrar:** Gracias al evento `WindowListener` implementado en la ventana principal, en el preciso instante en que el usuario cierra la aplicación (haciendo clic en la "X"), se ejecuta un guardado automático (`exportarTodoACSV`) de los tres archivos. Si la aplicación se cierra de otra forma (por ejemplo, deteniéndola desde el IDE), los cambios de esa sesión no se guardan.

**Formato:** los CSV usan separador `;` y codificación UTF-8 con BOM (para que Excel muestre bien tildes y ñ). La escritura se hace primero en un archivo temporal y luego se reemplaza el original, para no dejar archivos a medias.

**Historial conservado:** si se elimina un libro o un usuario (solo posible cuando no tiene préstamos sin devolver), sus préstamos permanecen en `Registro_Prestamos.csv` con el título y el nombre guardados. Los usuarios de ejemplo (Maria Gutierrez y Valentino Morales) solo se crean la primera vez, cuando todavía no existe el archivo de usuarios.

## Excepciones Personalizadas
Los errores de negocio se manejan con excepciones propias, que el Controlador lanza y la Vista muestra en un aviso:

| Excepción | Cuándo se lanza |
|---|---|
| `CampoObligatorioException` | Falta un dato obligatorio en un formulario |
| `LibroNoEncontradoException` | El código de libro no existe |
| `UsuarioNoEncontradoException` | El código de usuario no existe |
| `PrestamoNoEncontradoException` | El código de préstamo no existe |
| `LibroNoDisponibleException` | Se intenta prestar un libro sin stock |
| `UsuarioBloqueadoException` | Se intenta prestar a un usuario bloqueado |
| `StockInvalidoException` | Ajuste de stock en cero o que deja el stock negativo |
| `EstadoPrestamoInvalidoException` | La operación no corresponde al estado del préstamo, se intenta desbloquear a un usuario que no está bloqueado o que aún tiene un libro vencido, o se intenta eliminar un libro o usuario con préstamos sin devolver |

## Características de Usabilidad
**Limpieza Global:** Cada pestaña cuenta con un botón "Limpiar" que no solo vacía los formularios y restablece los códigos automáticos, sino que restaura las listas completas en las tablas si se estaba realizando una búsqueda.

**Búsquedas Dinámicas:** Todas las pestañas disponen de campos de búsqueda en tiempo real que filtran los registros a medida que se escribe.

**Colores de estado:** en las tablas, los estados correctos se muestran en verde (Activo, Disponible, Devuelto a Tiempo) y los problemas en rojo (Bloqueado, Vencido, Retraso, Dado de Baja, Agotado).