package co.edu.poli.actividad9.vista;

import co.edu.poli.actividad9.model.Comentario;
import co.edu.poli.actividad9.model.Ingrediente;
import co.edu.poli.actividad9.model.Instruction;
import co.edu.poli.actividad9.model.Pais;
import co.edu.poli.actividad9.model.Receta;
import co.edu.poli.actividad9.model.RecetaEspecial;
import co.edu.poli.actividad9.model.RecetaPostre;
import co.edu.poli.actividad9.model.ValorNutricional;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.PrintWriter;
import java.util.Scanner;

/**
 * Clase cliente con menú por consola para las operaciones CRUD y manejo de archivos.
 * 
 * @author Kevin
 * @version 2.0
 * @since 2025-10-23
 */
public class Cliente {

    private static final String UNIVERSIDAD = "Politécnico Grancolombiano";
    private static final String ARCHIVO_RECETAS = "recetas.dat";
    private static final String ARCHIVO_BINARIO = "recetas.bin";
    private static final Scanner scanner = new Scanner(System.in);
    private static final co.edu.poli.actividad9.servicios.ImplOperacionCrud servicio = new co.edu.poli.actividad9.servicios.ImplOperacionCrud();

    private static void manejarError(String mensaje) {
        System.out.println("Error: " + mensaje);
    }

    private static int leerEntero(String prompt) {
        System.out.print(prompt);
        try {
            return Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            manejarError("Debe ingresar un número válido.");
            return -1;
        }
    }

    private static double leerDecimal(String prompt) {
        System.out.print(prompt);
        try {
            return Double.parseDouble(scanner.nextLine());
        } catch (NumberFormatException e) {
            manejarError("Debe ingresar un número decimal válido.");
            return -1;
        }
    }

    public static void mensajeInstitucional() {
        System.out.println("SISTEMA DE GESTIÓN DE RECETAS - CRUD");
        System.out.println(UNIVERSIDAD);
    }

    /** Muestra el menú principal */
    private static void mostrarMenu() {
        System.out.println(" MENÚ PRINCIPAL ");
        System.out.println("1. Crear Receta (CREATE) ");
        System.out.println("2. Buscar Receta por ID (READ) ");
        System.out.println("3. Listar todas las Recetas (READ ALL) ");
        System.out.println("4. Actualizar Receta (UPDATE) ");
        System.out.println("5. Eliminar Receta (DELETE) ");
        System.out.println("6. Buscar por Categoría ");
        System.out.println("7. Buscar por Autor ");
        System.out.println("8. Guardar en Archivo (Texto) ");
        System.out.println("9. Cargar desde Archivo (Texto) ");
        System.out.println("10. Serializar a Archivo Binario ");
        System.out.println("11. Deserializar desde Archivo Binario ");
        System.out.println("0. Salir ");
        System.out.print("Seleccione una opción: ");
    }

    /** Método principal con menú por consola para operaciones CRUD */
    public static void main(String[] args) {
        mensajeInstitucional();
        int opcion = -1;
        do {
            try {
                mostrarMenu();
                opcion = Integer.parseInt(scanner.nextLine());
                switch (opcion) {
                    case 1 -> crearReceta();
                    case 2 -> buscarRecetaPorId();
                    case 3 -> listarTodasLasRecetas();
                    case 4 -> actualizarReceta();
                    case 5 -> eliminarReceta();
                    case 6 -> buscarPorCategoria();
                    case 7 -> buscarPorAutor();
                    case 8 -> guardarEnArchivo();
                    case 9 -> cargarDesdeArchivo();
                    case 10 -> serializarRecetas();
                    case 11 -> deserializarRecetas();
                    case 0 -> System.out.println("Gracias por usar el Sistema de Gestión de Recetas");
                    default -> System.out.println("Opción inválida. Intente nuevamente.");
                }

                if (opcion != 0) {
                    System.out.println("Presione Enter para continuar...");
                    scanner.nextLine();
                }

            } catch (NumberFormatException e) {
                System.out.println("Error: Debe ingresar un número válido.");
                System.out.println("Presione Enter para continuar...");
                scanner.nextLine();
            } catch (Exception e) {
                System.out.println("Error inesperado: " + e.getMessage());
                System.out.println("Presione Enter para continuar...");
                scanner.nextLine();
            }
        } while (opcion != 0);
    }

    /** Crea una nueva receta solicitando solo 6 datos primitivos */
    private static void crearReceta() {
        System.out.println("CREAR NUEVA RECETA");
        int id = leerEntero("ID de la receta: ");
        if (id == -1) return;

        System.out.print("Descripción de la receta: ");
        String descripcion = scanner.nextLine();

        int porciones = leerEntero("Número de porciones: ");
        if (porciones == -1) return;

        double calificacion = leerDecimal("Calificación (0.0 - 5.0): ");
        if (calificacion == -1) return;

        int anioCreacion = leerEntero("Año de creación: ");
        if (anioCreacion == -1) return;

        System.out.print("Nombre del chef: ");
        String nombreChef = scanner.nextLine();

        try {
            Pais paisDefecto = new Pais("CO", "Colombia");
            Ingrediente[] ingredientes = { new Ingrediente("Ingrediente principal", "g", 100.0) };
            Instruction[] instrucciones = { new Instruction("INS01", 1, "Preparar según indicaciones", 15, "Media") };
            ValorNutricional valorNutricional = new ValorNutricional(200, 10, 5, 25);
            Comentario comentario = new Comentario("C001", "Usuario", "2025-10-02", calificacion);

            Receta nuevaReceta = new Receta(
                    "Media", ingredientes, nombreChef, instrucciones, 15, 20, "Horno",
                    "Plato Principal", porciones, "General", descripcion, valorNutricional,
                    id, paisDefecto, anioCreacion, false, comentario, calificacion
            );

            if (servicio.create(nuevaReceta)) {
                System.out.println("Receta creada exitosamente!");
                System.out.println("ID: " + id);
                System.out.println("Descripción: " + descripcion);
                System.out.println("Chef: " + nombreChef);
                System.out.println("Porciones: " + porciones);
                System.out.println("Calificación: " + calificacion);
                System.out.println("Año: " + anioCreacion);
            } else {
                System.out.println("Error al crear la receta.");
            }
        } catch (Exception e) {
            manejarError("al crear receta: " + e.getMessage());
        }
    }

    /** Busca una receta por ID */
    private static void buscarRecetaPorId() {
        System.out.println("BUSCAR RECETA POR ID");
        int id = leerEntero("Ingrese el ID de la receta: ");
        if (id == -1) return;

        try {
            Receta receta = servicio.read(id);
            if (receta != null) {
                mostrarDetalleReceta(receta);
            } else {
                System.out.println("No se encontró ninguna receta con ID: " + id);
            }
        } catch (Exception e) {
            manejarError("en la búsqueda: " + e.getMessage());
        }
    }

    /** Lista todas las recetas del sistema */
    private static void listarTodasLasRecetas() {
        System.out.println("LISTADO DE TODAS LAS RECETAS");
        try {
            Receta[] todasLasRecetas = servicio.readAll();
            if (todasLasRecetas.length == 0) {
                System.out.println("No hay recetas registradas en el sistema.");
                return;
            }

            System.out.println("Total de recetas: " + todasLasRecetas.length);
            System.out.println("-".repeat(50));

            for (int i = 0; i < todasLasRecetas.length; i++) {
                Receta receta = todasLasRecetas[i];
                String tipo = obtenerTipoReceta(receta);
                System.out.printf("%d. [ID:%d] %s %s%n", (i + 1), receta.getIdReceta(), receta.getDescripcion(), tipo);
                System.out.printf(" Autor: %s | Porciones: %d | Calificación: %.1f%n",
                        receta.getAutor(), receta.getPorciones(), receta.getCalificacion());
                System.out.println("-".repeat(50));
            }
        } catch (Exception e) {
            manejarError("al listar recetas: " + e.getMessage());
        }
    }

    /** Actualiza una receta existente */
    private static void actualizarReceta() {
        System.out.println("ACTUALIZAR RECETA");
        int id = leerEntero("Ingrese el ID de la receta a actualizar: ");
        if (id == -1) return;

        try {
            Receta recetaExistente = servicio.read(id);
            if (recetaExistente == null) {
                System.out.println("No se encontró ninguna receta con ID: " + id);
                return;
            }

            System.out.println("Receta actual:");
            mostrarDetalleReceta(recetaExistente);

            System.out.println("Ingrese los nuevos valores (Enter para mantener el actual):");

            System.out.print("Nueva descripción [" + recetaExistente.getDescripcion() + "]: ");
            String nuevaDescripcion = scanner.nextLine();
            if (!nuevaDescripcion.trim().isEmpty()) {
                recetaExistente.setDescripcion(nuevaDescripcion);
            }

            System.out.print("Nuevas porciones [" + recetaExistente.getPorciones() + "]: ");
            String nuevasPorcionesStr = scanner.nextLine();
            if (!nuevasPorcionesStr.trim().isEmpty()) {
                try {
                    recetaExistente.setPorciones(Integer.parseInt(nuevasPorcionesStr));
                } catch (NumberFormatException e) {
                    /* ignorar */
                }
            }

            System.out.print("Nueva calificación [" + recetaExistente.getCalificacion() + "]: ");
            String nuevaCalificacionStr = scanner.nextLine();
            if (!nuevaCalificacionStr.trim().isEmpty()) {
                double nuevaCalificacion = Double.parseDouble(nuevaCalificacionStr);
                recetaExistente.setCalificacion(nuevaCalificacion);
            }

            if (servicio.update(recetaExistente)) {
                System.out.println("Receta actualizada exitosamente!");
                mostrarDetalleReceta(recetaExistente);
            } else {
                System.out.println("Error al actualizar la receta.");
            }

        } catch (NumberFormatException e) {
            manejarError("al actualizar receta: " + e.getMessage());
        }
    }

    /** Elimina una receta del sistema */
    private static void eliminarReceta() {
        System.out.println("ELIMINAR RECETA");
        int id = leerEntero("Ingrese el ID de la receta a eliminar: ");
        if (id == -1) return;

        try {
            Receta receta = servicio.read(id);
            if (receta == null) {
                System.out.println("No se encontró ninguna receta con ID: " + id);
                return;
            }

            System.out.println("Receta a eliminar:");
            mostrarDetalleReceta(receta);
            System.out.print("¿Está seguro de que desea eliminar esta receta? (s/N): ");
            String confirmacion = scanner.nextLine();

            if (confirmacion.equalsIgnoreCase("s") || confirmacion.equalsIgnoreCase("si")) {
                if (servicio.delete(id)) {
                    System.out.println("Receta eliminada exitosamente!");
                } else {
                    System.out.println("Error al eliminar la receta.");
                }
            } else {
                System.out.println("Eliminación cancelada.");
            }

        } catch (Exception e) {
            manejarError("al eliminar receta: " + e.getMessage());
        }
    }

    /** Busca recetas por categoría */
    private static void buscarPorCategoria() {
        System.out.println("BUSCAR POR CATEGORÍA");
        try {
            System.out.print("Ingrese la categoría a buscar: ");
            String categoria = scanner.nextLine();

            Receta[] recetas = servicio.findByCategoria(categoria);
            if (recetas.length == 0) {
                System.out.println("No se encontraron recetas en la categoría: " + categoria);
                return;
            }

            System.out.println("Se encontraron " + recetas.length + " receta(s) en la categoría '" + categoria + "':");
            System.out.println("-".repeat(50));

            for (int i = 0; i < recetas.length; i++) {
                System.out.printf("%d. [ID:%d] %s%n", (i + 1), recetas[i].getIdReceta(), recetas[i].getDescripcion());
                System.out.printf(" Autor: %s | Calificación: %.1f%n", recetas[i].getAutor(), recetas[i].getCalificacion());
            }

        } catch (Exception e) {
            System.out.println("Error en la búsqueda: " + e.getMessage());
        }
    }

    /** Busca recetas por autor */
    private static void buscarPorAutor() {
        System.out.println("BUSCAR POR AUTOR");
        try {
            System.out.print("Ingrese el nombre del autor: ");
            String autor = scanner.nextLine();

            Receta[] recetas = servicio.findByAutor(autor);
            if (recetas.length == 0) {
                System.out.println("No se encontraron recetas del autor: " + autor);
                return;
            }

            System.out.println("Se encontraron " + recetas.length + " receta(s) del autor '" + autor + "':");
            System.out.println("-".repeat(50));

            for (int i = 0; i < recetas.length; i++) {
                System.out.printf("%d. [ID:%d] %s%n", (i + 1), recetas[i].getIdReceta(), recetas[i].getDescripcion());
                System.out.printf(" Categoría: %s | Calificación: %.1f%n",
                        recetas[i].getCategoria(), recetas[i].getCalificacion());
            }

        } catch (Exception e) {
            System.out.println("Error en la búsqueda: " + e.getMessage());
        }
    }

    /** Guarda todas las recetas en un archivo */
    private static void guardarEnArchivo() {
        System.out.println(" GUARDAR EN ARCHIVO");
        try {
            Receta[] recetas = servicio.readAll();
            if (recetas.length == 0) {
                System.out.println("No hay recetas para guardar.");
                return;
            }

            try (PrintWriter writer = new PrintWriter(new FileWriter(ARCHIVO_RECETAS))) {
                writer.println("SISTEMA DE GESTIÓN DE RECETAS");
                writer.println("Archivo generado: " + java.time.LocalDateTime.now());
                writer.println("Total de recetas: " + recetas.length);
                writer.println("-" + "-".repeat(50));
                writer.println();

                for (int i = 0; i < recetas.length; i++) {
                    Receta receta = recetas[i];
                    writer.println("RECETA #" + (i + 1));
                    writer.println("-".repeat(20));
                    writer.println("ID: " + receta.getIdReceta());
                    writer.println("Descripción: " + receta.getDescripcion());
                    writer.println("Autor: " + receta.getAutor());
                    writer.println("Categoría: " + receta.getCategoria());
                    writer.println("Porciones: " + receta.getPorciones());
                    writer.println("Calificación: " + receta.getCalificacion());
                    writer.println("Año: " + receta.getAnioCreacion());
                    writer.println("Tipo: " + obtenerTipoReceta(receta));
                    writer.println();
                }
            }

            System.out.println("Archivo guardado exitosamente: " + ARCHIVO_RECETAS);
            System.out.println("Se guardaron " + recetas.length + " recetas.");

        } catch (Exception e) {
            manejarError("al guardar archivo: " + e.getMessage());
        }
    }

    /** Simula la carga desde archivo (solo muestra el contenido) */
    private static void cargarDesdeArchivo() {
        System.out.println("CARGAR DESDE ARCHIVO");
        try {
            File archivo = new File(ARCHIVO_RECETAS);
            if (!archivo.exists()) {
                System.out.println("El archivo " + ARCHIVO_RECETAS + " no existe.");
                System.out.println("Sugerencia: Primero guarde las recetas usando la opción 8.");
                return;
            }

            try (BufferedReader reader = new BufferedReader(new FileReader(archivo))) {
                System.out.println("Contenido del archivo:");
                System.out.println("-".repeat(50));

                String linea;
                while ((linea = reader.readLine()) != null) {
                    System.out.println(linea);
                }

                System.out.println("-".repeat(50));
                System.out.println("Archivo leído exitosamente.");
            }

        } catch (IOException e) {
            manejarError("al leer archivo: " + e.getMessage());
        }
    }

    /** Serializa todas las recetas a un archivo binario */
    private static void serializarRecetas() {
        System.out.println("SERIALIZAR RECETAS");
        try {
            Receta[] recetas = servicio.readAll();
            if (recetas.length == 0) {
                System.out.println("No hay recetas para serializar.");
                return;
            }

            try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(ARCHIVO_BINARIO))) {
                oos.writeObject(recetas);
                System.out.println("Recetas serializadas exitosamente: " + ARCHIVO_BINARIO);
                System.out.println("Se serializaron " + recetas.length + " recetas.");
            }

        } catch (IOException e) {
            manejarError("al serializar recetas: " + e.getMessage());
        }
    }

    /** Deserializa recetas desde un archivo binario */
    private static void deserializarRecetas() {
        System.out.println("DESERIALIZAR RECETAS");
        try {
            File archivo = new File(ARCHIVO_BINARIO);
            if (!archivo.exists()) {
                System.out.println("El archivo " + ARCHIVO_BINARIO + " no existe.");
                System.out.println("Sugerencia: Primero serialice las recetas usando la opción 10.");
                return;
            }

            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(archivo))) {
                Receta[] recetas = (Receta[]) ois.readObject();
                System.out.println("Recetas deserializadas exitosamente.");
                System.out.println("Se encontraron " + recetas.length + " recetas:");
                System.out.println("-".repeat(50));

                for (int i = 0; i < recetas.length; i++) {
                    Receta receta = recetas[i];
                    System.out.printf("%d. [ID:%d] %s%n", (i + 1), receta.getIdReceta(), receta.getDescripcion());
                    System.out.printf("   Autor: %s | Calificación: %.1f%n", receta.getAutor(), receta.getCalificacion());
                }
            }

        } catch (IOException | ClassNotFoundException e) {
            manejarError("al deserializar recetas: " + e.getMessage());
        }
    }

    /** Muestra los detalles de una receta */
    private static void mostrarDetalleReceta(Receta receta) {
        System.out.println("DETALLES DE LA RECETA:");
        System.out.println("-".repeat(30));
        System.out.println("ID: " + receta.getIdReceta());
        System.out.println("Descripción: " + receta.getDescripcion());
        System.out.println("Autor: " + receta.getAutor());
        System.out.println("Categoría: " + receta.getCategoria());
        System.out.println("Porciones: " + receta.getPorciones());
        System.out.println("Calificación: " + receta.getCalificacion());
        System.out.println("Año de creación: " + receta.getAnioCreacion());
        System.out.println("Tipo: " + obtenerTipoReceta(receta));
        System.out.println("Dificultad: " + receta.getDificultad());
        System.out.println("Tipo de cocción: " + receta.getTipoCoccion());
    }

    /** Obtiene el tipo de receta para mostrar */
    private static String obtenerTipoReceta(Receta receta) {
        if (receta instanceof RecetaPostre) {
            return "[POSTRE]";
        } else if (receta instanceof RecetaEspecial) {
            return "[ESPECIAL]";
        } else {
            return "[GENERAL]";
        }
    }
}
