package clases;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class Historial {
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private int id;
    private LocalDate fecha;
    private String accion;          // INSERTAR, MODIFICAR, ELIMINAR, ENTRADA, SALIDA
    private String campoAfectado;   // NOMBRE, CANTIDAD, PRECIO, CATEGORIA, TODO, N/A
    private int codigoComponente;
    private String nombreComponente;
    private String valorAnterior;  
    private String valorNuevo;
    private String detalle;


    public Historial(int id, LocalDate fecha, String accion, String campoAfectado, 
                     int codigoComponente, String nombreComponente, String valorAnterior, 
                     String valorNuevo, String detalle) {
        this.id = id;
        this.fecha = fecha;
        this.accion = accion;
        this.campoAfectado = campoAfectado;
        this.codigoComponente = codigoComponente;
        this.nombreComponente = nombreComponente;
        this.valorAnterior = valorAnterior;
        this.valorNuevo = valorNuevo;
        this.detalle = detalle;
    }

    public int getId() { return id; }
    public LocalDate getFecha() { return fecha; }
    public String getAccion() { return accion; }
    public String getCampoAfectado() { return campoAfectado; }
    public int getCodigoComponente() { return codigoComponente; }
    public String getNombreComponente() { return nombreComponente; }
    public String getValorAnterior() { return valorAnterior; }
    public String getValorNuevo() { return valorNuevo; }
    public String getDetalle() { return detalle; }

    public Object[] toFilaTabla() {
        String fechaStr = fecha != null ? fecha.format(FORMATO_FECHA) : "";
        return new Object[] {
            id,
            fechaStr,
            accion,
            campoAfectado,
            codigoComponente,
            nombreComponente,
            valorAnterior,
            valorNuevo,
            detalle
        };
    }
    
}