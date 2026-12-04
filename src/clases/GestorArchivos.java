package clases;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Scanner;

public class GestorArchivos {

    private static final String NOMBRE_ARCHIVO = "inventario.csv";
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    // 1. Método para GUARDAR todos los componentes en el archivo CSV
    public static void guardarEnArchivo(Inventario inventario) {
        try (FileWriter fw = new FileWriter(NOMBRE_ARCHIVO, StandardCharsets.UTF_8, false);
             PrintWriter pw = new PrintWriter(fw)) {

            for (Componentes c : inventario.getComponentes()) {
                pw.println(c.getCodigo() + ";" + 
                           c.getNombre() + ";" + 
                           c.getCantidad() + ";" + 
                           c.getPrecio() + ";" + 
                           c.getCategoria() + ";" + 
                           c.getFecha().format(FORMATO_FECHA)); // Formato yyyy-MM-dd
            }

        } catch (Exception e) {
            System.out.println("Error al guardar en el archivo: " + e.getMessage());
        }
    }

    // 2. Método para CARGAR los componentes desde el archivo CSV al iniciar
    public static void cargarDesdeArchivo(Inventario inventario) {
        File archivo = new File(NOMBRE_ARCHIVO);

        if (!archivo.exists()) {
            return;
        }

        try (Scanner lector = new Scanner(archivo, StandardCharsets.UTF_8)) {
            while (lector.hasNextLine()) {
                String linea = lector.nextLine().trim();
                if (linea.isEmpty()) continue;

                String[] datos = linea.split(";");

                if (datos.length == 6) {
                    int codigo = Integer.parseInt(datos[0]);
                    String nombre = datos[1];
                    int cantidad = Integer.parseInt(datos[2]);
                    double precio = Double.parseDouble(datos[3]);
                    String categoria = datos[4];
                    
                    // Parseamos solo la fecha yyyy-MM-dd
                    LocalDate fechaCorta = LocalDate.parse(datos[5], FORMATO_FECHA);
                    LocalDateTime fecha = fechaCorta.atStartOfDay();

                    Componentes comp = new Componentes(nombre, codigo, cantidad, precio, categoria);
                    comp.setFecha(fecha);

                    inventario.getComponentes().add(comp);
                }
            }
        } catch (Exception e) {
            System.out.println("Error al cargar el archivo de datos: " + e.getMessage());
        }
    }


    private static final String ARCHIVO_HISTORIAL = "historial.csv";
    private static final DateTimeFormatter FORMATO_FECHA_ANTIGUO = DateTimeFormatter.ofPattern("d/M/yyyy");

    // Método para registrar cada evento en el historial
    public static void registrarHistorial(String accion, String campoAfectado, int codComp, String nomComp, String valorAnterior, String valorNuevo, String detalle) {
        File archivo = new File(ARCHIVO_HISTORIAL);
        boolean existe = archivo.exists();

        try (FileWriter fw = new FileWriter(archivo, StandardCharsets.UTF_8, true);
            PrintWriter pw = new PrintWriter(fw)) {

            // Si el archivo es nuevo, creamos primero la cabecera completa de 8 columnas
            if (!existe || archivo.length() == 0) {
                pw.println("FECHA;ACCION;CAMPO_AFECTADO;COD_COMP;NOMBRE_COMP;VALOR_ANTERIOR;VALOR_NUEVO;DETALLE");
            }

            String fechaActual = LocalDate.now().format(FORMATO_FECHA);
            
            pw.println(fechaActual + ";" + 
                    accion + ";" + 
                    campoAfectado + ";" + 
                    codComp + ";" + 
                    nomComp + ";" + 
                    valorAnterior + ";" + 
                    valorNuevo + ";" + 
                    detalle);

        } catch (Exception e) {
            System.out.println("Error al escribir en el historial: " + e.getMessage());
        }
    }

    // Método para leer todos los registros del historial como objetos Historial
    public static ArrayList<Historial> cargarHistorial() {
        ArrayList<Historial> lista = new ArrayList<>();
        File archivo = new File(ARCHIVO_HISTORIAL);

        if (!archivo.exists()) {
            return lista;
        }

        int id = 1;
        try (Scanner lector = new Scanner(archivo, StandardCharsets.UTF_8)) {
            while (lector.hasNextLine()) {
                String linea = lector.nextLine().trim();
                if (linea.isEmpty()) continue;

                // Omitir cabecera (FECHA;... o FECHA_HORA;...)
                if (linea.toUpperCase().startsWith("FECHA;") || linea.toUpperCase().startsWith("FECHA_HORA;")) {
                    continue;
                }

                String[] datos = linea.split(";", -1);
                if (datos.length >= 8) {
                    try {
                        LocalDate fecha = parsearFechaHistorial(datos[0].trim());
                        String accion = datos[1].trim();
                        String campoAfectado = datos[2].trim();
                        int codComp = Integer.parseInt(datos[3].trim());
                        String nomComp = datos[4].trim();
                        String valorAnterior = datos[5].trim();
                        String valorNuevo = datos[6].trim();
                        String detalle = datos[7].trim();

                        lista.add(new Historial(id++, fecha, accion, campoAfectado, codComp, nomComp, valorAnterior, valorNuevo, detalle));
                    } catch (Exception ex) {
                        System.out.println("Línea de historial omitida por formato inválido: " + linea);
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("Error al cargar el historial: " + e.getMessage());
        }

        return lista;
    }

    private static LocalDate parsearFechaHistorial(String textoFecha) {
        try {
            return LocalDate.parse(textoFecha, FORMATO_FECHA);
        } catch (Exception e) {
            return LocalDate.parse(textoFecha, FORMATO_FECHA_ANTIGUO);
        }
    }
    
    public static void guardarCat(Inventario inv){//Guarda una categoria nueva  
        try (PrintWriter pw = new PrintWriter(new FileWriter("categorias.csv", StandardCharsets.UTF_8, false))) {
            for (String cat : inv.getCategoria()) {
                pw.println(cat);
            }
        } catch (IOException e) {e.printStackTrace();}
    }
    
    public static void cargarCategorias(Inventario inv) {
        File archivo = new File("categorias.csv");
            if (!archivo.exists()) {
                return; // Si aún no existe, no hace nada
            }
            try (Scanner lector = new Scanner(archivo, StandardCharsets.UTF_8)) {
                while (lector.hasNextLine()) {
                    String linea = lector.nextLine().trim();
                    // Si la línea no está vacía y la categoría no existe en la lista, la agregamos
                    if (!linea.isEmpty() && !inv.getCategoria().contains(linea)) {
                        inv.getCategoria().add(linea);
                    }
            }
        } catch (Exception e) {e.printStackTrace();}   
    }
}