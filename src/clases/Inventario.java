package clases;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;

public class Inventario {

    private ArrayList<Componentes> componentes = new ArrayList<>();
    private ArrayList<String> categorias = new ArrayList<>();

    
    public Inventario() {
        GestorArchivos.cargarCategorias(this);
        
        if(categorias.isEmpty()){
            categorias.add("Microcontroladores");
            categorias.add("Sensores");
            categorias.add("Componentes Pasivos");
            categorias.add("Semiconductores");
            
            GestorArchivos.guardarCat(this);
        }
    }
    
    public ArrayList<String> getCategoria(){
        return categorias;
    }
    
    public void insertar(int cod, String nom, int cant, double precio, String cat){
        insertar(cod, nom, cant, precio, cat, false);
    }

    public void insertar(int cod, String nom, int cant, double precio, String cat, boolean esNuevaCategoria){
       // Validamos todos los campos antes de crear la categoría o registrar el componente
        if (cod <= 0) {throw new IllegalArgumentException("El código debe ser un número entero positivo.");}
        if (cant < 0) {throw new IllegalArgumentException("La cantidad no puede ser un valor negativo.");} 
        if (!Double.isFinite(precio) || precio <= 0) {throw new IllegalArgumentException("El precio debe ser un valor mayor que 0.");}
        if (nom == null || nom.trim().isEmpty()) {throw new IllegalArgumentException("El nombre del componente no puede estar vacío.");}
        nom = nom.trim();
        if (nom.contains(";")) {throw new IllegalArgumentException("El nombre del componente no puede contener el carácter ';'.");}
        if (buscar(cod) != null) {throw new IllegalArgumentException("Ya existe un componente registrado con el código: " + cod);}
        if (buscar(nom) != null) {throw new IllegalArgumentException("Ya existe un componente registrado con el nombre: '" + nom + "'");}
        if (nom.matches("^\\d+$")) {throw new IllegalArgumentException("El nombre no puede estar compuesto unicamente por números.");}
        if (cat == null || cat.trim().isEmpty()) {throw new IllegalArgumentException("La categoría no puede estar vacía.");}
        cat = cat.trim();
        if (cat.contains(";")) {throw new IllegalArgumentException("La categoría no puede contener el carácter ';'.");}

        String catFinal;
        if (esNuevaCategoria) {
            NueCat(cat); // Solo se crea si todas las validaciones previas pasaron; rechaza si ya existe
            catFinal = cat;
        } else {
            String catRegistrada = null;
            for (String ca : categorias) {
                if (ca.equalsIgnoreCase(cat)) {
                    catRegistrada = ca;
                    break;
                }
            }
            if (catRegistrada == null) {throw new IllegalArgumentException("La categoría '" + cat + "' no existe.");}
            catFinal = catRegistrada;
        }
        
        componentes.add(new Componentes(nom, cod, cant, precio, catFinal));
        GestorArchivos.guardarEnArchivo(this); 
        GestorArchivos.registrarHistorial("INSERTAR", "N/A", cod, nom, "N/A", String.valueOf(cant), "Registro inicial de producto");
    }

    public Object[] info(Componentes c) {
        DateTimeFormatter formato = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        String fechaFormateada = c.getFecha() != null ? c.getFecha().format(formato) : "";

        return new Object[] {
            c.getCodigo(),
            c.getNombre(),
            c.getCategoria(),
            c.getCantidad(),
            String.format("S/. %.2f", c.getPrecio()),
            fechaFormateada
        };
    }
    
    public ArrayList<Object[]> listar(int opcion) {
        // Aplicas el ordenamiento según la opción elegida
        OrdenarPor(opcion); 
        
        ArrayList<Object[]> listaFilas = new ArrayList<>();
        for (Componentes c : componentes) { 
            listaFilas.add(info(c)); // Usa tu método info() para cada elemento
        }
        
        return listaFilas;
    }

    public void OrdenarPor(int opcion) {
        switch (opcion) {
            case 1: OrdenarCod(); break;
            case 2: OrdenarNom(); break;
            case 3: OrdenarCat(); break;
            case 4: OrdenarStock(); break;
            case 5: OrdenarPrecio(); break;
            case 6: OrdenarFecha(); break;
            default: OrdenarCod(); break;
        }
    }
    public void OrdenarCod(){
        Collections.sort(componentes, (c1, c2) -> Integer.valueOf(c1.getCodigo()).compareTo(c2.getCodigo()));//RF-22
    }

    public void OrdenarNom(){
        Collections.sort(componentes, (c1, c2) -> c1.getNombre().compareToIgnoreCase(c2.getNombre()));//RF-23
    }

    public void OrdenarCat(){
        Collections.sort(componentes, (c1, c2) -> c1.getCategoria().compareToIgnoreCase(c2.getCategoria()));//RF-24
    }

    public void OrdenarStock(){
        Collections.sort(componentes, (c1, c2) -> Integer.valueOf(c1.getCantidad()).compareTo(c2.getCantidad()));//RF-26
    }

    public void OrdenarPrecio(){
        Collections.sort(componentes, (c1, c2) -> Double.compare(c1.getPrecio(), c2.getPrecio()));//RF-EXTRA
    }

    public void OrdenarFecha(){
        Collections.sort(componentes, (c1, c2) -> c1.getFecha().compareTo(c2.getFecha()));//RF-25
    }

    public Componentes buscar(int codigo){ //Busqueda por codigo
        for (Componentes c : componentes){
            if (c.getCodigo() == codigo){
                return c;
            }
        }
        return null;
    }

    public Componentes buscar(String nombre){ //Busqueda por nombre
        for (Componentes n : componentes){
            if (n.getNombre().equalsIgnoreCase(nombre)){
                return n;
            }
        }
        return null;
    }
    
    public ArrayList<Componentes> buscarPorCategoria(String categoria) {
        ArrayList<Componentes> encontrados = new ArrayList<>();

        for (Componentes c : componentes) {
            if (c.getCategoria().equalsIgnoreCase(categoria)) {
                encontrados.add(c);
            }
        }
        return encontrados;
    }

    // Modifica un componente validando los datos y registrando en el historial cada campo que cambió.
    // Lanza IllegalArgumentException si algún dato es inválido. Retorna true si hubo cambios.
    public boolean modificarComponente(int codigo, String nombre, int cantidad, double precio, String categoria) {
        return modificarComponente(codigo, nombre, cantidad, precio, categoria, false);
    }

    public boolean modificarComponente(int codigo, String nombre, int cantidad, double precio, String categoria, boolean esNuevaCategoria) {
        Componentes c = buscar(codigo);
        if (c == null) {throw new IllegalArgumentException("No se encontró un componente con el código: " + codigo);}
        if (nombre == null || nombre.trim().isEmpty()) {throw new IllegalArgumentException("El nombre del componente no puede estar vacío.");}
        nombre = nombre.trim();
        if (nombre.contains(";")) {throw new IllegalArgumentException("El nombre del componente no puede contener el carácter ';'.");}
        if (nombre.matches("^\\d+$")) {throw new IllegalArgumentException("El nombre no puede estar compuesto unicamente por números.");}
        Componentes otro = buscar(nombre);
        if (otro != null && otro != c) {throw new IllegalArgumentException("Ya existe un componente registrado con el nombre: '" + nombre + "'");}
        if (cantidad < 0) {throw new IllegalArgumentException("La cantidad no puede ser un valor negativo.");}
        if (!Double.isFinite(precio) || precio <= 0) {throw new IllegalArgumentException("El precio debe ser un valor mayor que 0.");}
        if (categoria == null || categoria.trim().isEmpty()) {throw new IllegalArgumentException("La categoría no puede estar vacía.");}
        categoria = categoria.trim();
        if (categoria.contains(";")) {throw new IllegalArgumentException("La categoría no puede contener el carácter ';'.");}

        String catFinal;
        if (esNuevaCategoria) {
            NueCat(categoria); // Lanza IllegalArgumentException si la categoría ya existe
            catFinal = categoria;
        } else {
            String catRegistrada = null;
            for (String ca : categorias) {
                if (ca.equalsIgnoreCase(categoria)) {
                    catRegistrada = ca;
                    break;
                }
            }
            if (catRegistrada == null) {throw new IllegalArgumentException("La categoría '" + categoria + "' no existe.");}
            catFinal = catRegistrada;
        }

        boolean cambio = false;

        if (!c.getNombre().equals(nombre)) {
            String anterior = c.getNombre();
            c.setNombre(nombre);
            GestorArchivos.registrarHistorial("MODIFICAR", "NOMBRE", c.getCodigo(), c.getNombre(), anterior, nombre, "Cambio de nombre del componente");
            cambio = true;
        }
        if (c.getCantidad() != cantidad) {
            String anterior = String.valueOf(c.getCantidad());
            c.setCantidad(cantidad);
            GestorArchivos.registrarHistorial("MODIFICAR", "CANTIDAD", c.getCodigo(), c.getNombre(), anterior, String.valueOf(cantidad), "Ajuste directo de stock");
            cambio = true;
        }
        if (c.getPrecio() != precio) {
            String anterior = String.valueOf(c.getPrecio());
            c.setPrecio(precio);
            GestorArchivos.registrarHistorial("MODIFICAR", "PRECIO", c.getCodigo(), c.getNombre(), anterior, String.valueOf(precio), "Actualizacion de precio");
            cambio = true;
        }
        if (!c.getCategoria().equals(catFinal)) {
            String anterior = c.getCategoria();
            c.setCategoria(catFinal);
            GestorArchivos.registrarHistorial("MODIFICAR", "CATEGORIA", c.getCodigo(), c.getNombre(), anterior, catFinal, "Reclasificación de categoría");
            cambio = true;
        }
        if (cambio) {GestorArchivos.guardarEnArchivo(this);}
        return cambio;
    }

    public void eliminar(Componentes c){
        componentes.remove(c);
        GestorArchivos.guardarEnArchivo(this); // <-- AUTO-GUARDADO
        GestorArchivos.registrarHistorial("ELIMINAR", "N/A", c.getCodigo(), c.getNombre(), String.valueOf(c.getCantidad()), "0", "Producto eliminado del sistema");

    }

    public boolean BuscarCat(String cate) {//Verifica si existe o no la categoria ingresada
        if (cate == null) {
            return false;
        }
        String catBuscada = cate.trim();
        for (String ca : categorias) {
            if (ca.equalsIgnoreCase(catBuscada)) {
                return true;
            }      
        }
        return false;
    }
    public void NueCat(String nueCat) { // Añade una nueva categoria
        if (nueCat == null || nueCat.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre de la categoría no puede estar vacío.");
        }
        nueCat = nueCat.trim();
        if (nueCat.equalsIgnoreCase("--Nueva categoria--")) {
            throw new IllegalArgumentException("El nombre '--Nueva categoria--' está reservado por el sistema.");
        }
        if (nueCat.contains(";")) {
            throw new IllegalArgumentException("La categoría no puede contener el carácter ';'.");
        }
        // Usamos tu propio método BuscarCat para evitar duplicados
        if (BuscarCat(nueCat)) {
            throw new IllegalArgumentException("La categoría '" + nueCat + "' ya existe.");
        }
        categorias.add(nueCat); 
        GestorArchivos.guardarCat(this);
    }

    public ArrayList<Object[]> listarPorCategoria(String categoria) {
        ArrayList<Object[]> filas = new ArrayList<>();
        for (Componentes c : buscarPorCategoria(categoria)) {
            filas.add(info(c));
        }
        return filas;
    }

    // Elimina una categoría del catálogo. Si eliminarComponentes es true, también elimina los componentes asociados.
    // Retorna la cantidad de componentes eliminados junto con la categoría.
    public int eliminarCategoria(String categoria, boolean eliminarComponentes) {
        if (categoria == null || categoria.trim().isEmpty()) {
            throw new IllegalArgumentException("Debe seleccionar una categoría válida.");
        }
        String catBuscada = categoria.trim();

        String catRegistrada = null;
        for (String ca : categorias) {
            if (ca.equalsIgnoreCase(catBuscada)) {
                catRegistrada = ca;
                break;
            }
        }
        if (catRegistrada == null) {
            throw new IllegalArgumentException("La categoría '" + catBuscada + "' no existe.");
        }
        if (categorias.size() <= 1) {
            throw new IllegalArgumentException("No se puede eliminar la última categoría del sistema.");
        }

        ArrayList<Componentes> asociados = buscarPorCategoria(catRegistrada);
        if (!asociados.isEmpty() && !eliminarComponentes) {
            throw new IllegalArgumentException("La categoría '" + catRegistrada + "' está siendo usada por " + asociados.size() + " componente(s).");
        }

        for (Componentes c : asociados) {
            componentes.remove(c);
            GestorArchivos.registrarHistorial(
                "ELIMINAR",
                "N/A",
                c.getCodigo(),
                c.getNombre(),
                String.valueOf(c.getCantidad()),
                "0",
                "Producto eliminado junto con la categoría '" + catRegistrada + "'"
            );
        }
        if (!asociados.isEmpty()) {
            GestorArchivos.guardarEnArchivo(this);
        }

        categorias.remove(catRegistrada);
        GestorArchivos.guardarCat(this);
        return asociados.size();
    }

    // Valida si es posible renombrar categoriaActual a nuevoNombre.
    // Lanza IllegalArgumentException si es inválido o choca con otra categoría.
    // Retorna true si hay cambio real, o false si es idéntico al actual.
    public boolean validarRenombrarCategoria(String categoriaActual, String nuevoNombre) {
        if (categoriaActual == null || categoriaActual.trim().isEmpty()) {
            throw new IllegalArgumentException("Debe seleccionar una categoría válida.");
        }
        String catBuscada = categoriaActual.trim();
        String catRegistrada = null;
        for (String ca : categorias) {
            if (ca.equalsIgnoreCase(catBuscada)) {
                catRegistrada = ca;
                break;
            }
        }
        if (catRegistrada == null) {
            throw new IllegalArgumentException("La categoría '" + catBuscada + "' no existe.");
        }
        if (nuevoNombre == null || nuevoNombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nuevo nombre de la categoría no puede estar vacío.");
        }
        String nombreLimpio = nuevoNombre.trim();
        if (nombreLimpio.equalsIgnoreCase("--Nueva categoria--")) {
            throw new IllegalArgumentException("El nombre '--Nueva categoria--' está reservado por el sistema.");
        }
        if (nombreLimpio.contains(";")) {
            throw new IllegalArgumentException("La categoría no puede contener el carácter ';'.");
        }
        for (String ca : categorias) {
            if (!ca.equals(catRegistrada) && ca.equalsIgnoreCase(nombreLimpio)) {
                throw new IllegalArgumentException("Ya existe una categoría registrada con el nombre '" + ca + "'.");
            }
        }
        return !catRegistrada.equals(nombreLimpio);
    }

    // Renombra una categoría en el catálogo y actualiza todos los componentes que la usan.
    // Retorna -1 si el nombre no cambió, o la cantidad de componentes actualizados (>= 0).
    public int modificarCategoria(String categoriaActual, String nuevoNombre) {
        if (!validarRenombrarCategoria(categoriaActual, nuevoNombre)) {
            return -1;
        }
        String catBuscada = categoriaActual.trim();
        String nombreLimpio = nuevoNombre.trim();

        int idx = -1;
        String catRegistrada = null;
        for (int i = 0; i < categorias.size(); i++) {
            if (categorias.get(i).equalsIgnoreCase(catBuscada)) {
                idx = i;
                catRegistrada = categorias.get(i);
                break;
            }
        }

        categorias.set(idx, nombreLimpio);
        GestorArchivos.guardarCat(this);

        ArrayList<Componentes> asociados = buscarPorCategoria(catRegistrada);
        for (Componentes c : asociados) {
            String anterior = c.getCategoria();
            c.setCategoria(nombreLimpio);
            GestorArchivos.registrarHistorial(
                "MODIFICAR",
                "CATEGORIA",
                c.getCodigo(),
                c.getNombre(),
                anterior,
                nombreLimpio,
                "Renombrado de categoría '" + catRegistrada + "' a '" + nombreLimpio + "'"
            );
        }
        if (!asociados.isEmpty()) {
            GestorArchivos.guardarEnArchivo(this);
        }
        return asociados.size();
    }

    // Registrar entrada de stock (+ Reposición)
    public boolean registrarEntrada(int codigo, int cantidadIngreso) {
        Componentes c = buscar(codigo);
        if (c != null) {
            // 1. Guardamos el stock previo antes de aumentar
            int stockAnterior = c.getCantidad();

            // 2. Modificamos la cantidad
            c.setCantidad(stockAnterior + cantidadIngreso);

            // 3. Auto-guardado en el CSV del inventario
            GestorArchivos.guardarEnArchivo(this);

            // 4. Registro en el Historial con VALOR_ANTERIOR y VALOR_NUEVO
            GestorArchivos.registrarHistorial(
                "ENTRADA",
                "CANTIDAD",
                c.getCodigo(),
                c.getNombre(),
                String.valueOf(stockAnterior),            // VALOR_ANTERIOR (ej: "10")
                String.valueOf(c.getCantidad()),           // VALOR_NUEVO (ej: "25")
                "Ingreso de " + cantidadIngreso + " unidades" // DETALLE
            );

            return true;
        }
        return false;
    }

    // Registrar salida de stock (- Venta / Despacho)
    // Retorna -1 si el componente no existe, -2 si la salida supera el stock actual, o el nuevo stock
    public int registrarSalida(int codigo, int cantidadSalida) {
        Componentes c = buscar(codigo);
        if (c == null) {
            return -1; // Componente no encontrado
        }

        if (cantidadSalida > c.getCantidad()) {
            return -2; // Stock insuficiente
        }

        // 1. Guardamos el stock anterior antes de restarle la salida
        int stockAnterior = c.getCantidad();

        // 2. Modificamos el stock
        c.setCantidad(stockAnterior - cantidadSalida);

        // 3. Auto-guardado en el CSV principal
        GestorArchivos.guardarEnArchivo(this);

        // 4. Registro en el Historial con VALOR_ANTERIOR y VALOR_NUEVO
        GestorArchivos.registrarHistorial(
            "SALIDA", 
            "CANTIDAD", 
            c.getCodigo(), 
            c.getNombre(), 
            String.valueOf(stockAnterior),            // VALOR_ANTERIOR
            String.valueOf(c.getCantidad()),           // VALOR_NUEVO 
            "Despacho de " + cantidadSalida + " unidades" // DETALLE
        );

        return c.getCantidad(); // Retorna el nuevo stock
    }

    // ===================== ALERTAS DE STOCK Y MOVIMIENTOS (GUI) =====================
    public static final int STOCK_CRITICO = 5; // Umbral de stock crítico (<= 5 unidades)

    public boolean esStockCritico(Componentes c) {
        return c.getCantidad() <= STOCK_CRITICO;
    }

    // Filas (para una JTable) de los componentes con stock crítico, del menor al mayor stock
    public ArrayList<Object[]> listarStockCritico() {
        ArrayList<Componentes> criticos = new ArrayList<>();
        for (Componentes c : componentes) {
            if (esStockCritico(c)) {
                criticos.add(c);
            }
        }
        criticos.sort((c1, c2) -> Integer.compare(c1.getCantidad(), c2.getCantidad()));

        ArrayList<Object[]> filas = new ArrayList<>();
        for (Componentes c : criticos) {
            filas.add(info(c));
        }
        return filas;
    }

    // Registra una entrada o una salida de stock validando los datos.
    // Lanza IllegalArgumentException si algo es inválido. Retorna el nuevo stock.
    public int registrarMovimiento(int codigo, boolean esEntrada, int unidades) {
        Componentes c = buscar(codigo);
        if (c == null) {throw new IllegalArgumentException("No se encontró un componente con el código: " + codigo);}
        if (unidades <= 0) {throw new IllegalArgumentException("La cantidad del movimiento debe ser mayor que cero.");}

        if (esEntrada) {
            if (unidades > Integer.MAX_VALUE - c.getCantidad()) {throw new IllegalArgumentException("La cantidad ingresada es demasiado grande.");}
            registrarEntrada(codigo, unidades);
        } else {
            if (unidades > c.getCantidad()) {throw new IllegalArgumentException("Stock insuficiente: solo hay " + c.getCantidad() + " unidades disponibles.");}
            registrarSalida(codigo, unidades);
        }
        return c.getCantidad();
    }


    // ===================== HISTORIAL DE MOVIMIENTOS Y CAMBIOS =====================
    public ArrayList<Historial> obtenerHistorial() {
        return GestorArchivos.cargarHistorial();
    }

    // Filtra el historial por acción ("Todas" o null = sin filtro), código (null = sin filtro)
    // y fecha exacta (null = sin filtro). Devuelve los registros del más reciente al más antiguo.
    public ArrayList<Historial> filtrarHistorial(String accion, Integer codigo, LocalDate fecha) {
        ArrayList<Historial> todos = GestorArchivos.cargarHistorial();
        ArrayList<Historial> filtrados = new ArrayList<>();

        for (int i = todos.size() - 1; i >= 0; i--) {
            Historial h = todos.get(i);
            if (accion != null && !accion.trim().isEmpty() && !accion.equalsIgnoreCase("Todas")
                    && !h.getAccion().equalsIgnoreCase(accion.trim())) {
                continue;
            }
            if (codigo != null && h.getCodigoComponente() != codigo) {
                continue;
            }
            if (fecha != null && (h.getFecha() == null || !h.getFecha().equals(fecha))) {
                continue;
            }
            filtrados.add(h);
        }
        return filtrados;
    }

    public ArrayList<Componentes> getComponentes() {
        return componentes;
    }

}
