/**
 * Representa a un cliente de la tienda.
 * Cada cliente tiene un nombre, una prioridad de atención (1 a 3),
 * una ubicación (vértice del Grafo que funciona como mapa de entregas)
 * y un carrito de compras implementado como ListaProductos.
 *
 * Prioridades: 1 = básico, 2 = afiliado, 3 = premium.
 */
public class Cliente {
    public static final int PRIORIDAD_MINIMA = 1;
    public static final int PRIORIDAD_MAXIMA = 3;

    private String nombre;
    private int prioridad;
    private String ubicacion;
    private ListaProductos carrito;

    /**
     * @param nombre    nombre del cliente (no puede ser vacío)
     * @param prioridad entero entre 1 y 3
     * @param ubicacion ubicación de entrega del cliente (no puede ser vacía)
     * @throws IllegalArgumentException si el nombre o la ubicación son vacíos o la prioridad está fuera de rango
     */
    public Cliente(String nombre, int prioridad, String ubicacion) {
        setNombre(nombre);
        setPrioridad(prioridad);
        setUbicacion(ubicacion);
        this.carrito = new ListaProductos();
    }

    /**
     * Regla acordada por el grupo para no duplicar vértices (ej. "centro" y "Centro"):
     * toda ubicación se guarda sin espacios sobrantes y con la primera letra de cada palabra
     * en mayúscula y el resto en minúscula. Tienda, el menú y registrarCliente() usan este método.
     */
    public static String normalizarUbicacion(String ubicacion) {
        if (ubicacion == null || ubicacion.trim().isEmpty()) {
            return "";
        }
        String[] palabras = ubicacion.trim().toLowerCase().split("\\s+");
        StringBuilder resultado = new StringBuilder();
        for (String palabra : palabras) {
            if (resultado.length() > 0) {
                resultado.append(" ");
            }
            resultado.append(palabra.substring(0, 1).toUpperCase()).append(palabra.substring(1));
        }
        return resultado.toString();
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del cliente no puede estar vacío.");
        }
        this.nombre = nombre.trim();
    }

    public int getPrioridad() {
        return prioridad;
    }

    public void setPrioridad(int prioridad) {
        if (prioridad < PRIORIDAD_MINIMA || prioridad > PRIORIDAD_MAXIMA) {
            throw new IllegalArgumentException(
                    "La prioridad debe estar entre " + PRIORIDAD_MINIMA + " y " + PRIORIDAD_MAXIMA + ".");
        }
        this.prioridad = prioridad;
    }

    public String getUbicacion() {
        return ubicacion;
    }

    public void setUbicacion(String ubicacion) {
        String normalizada = normalizarUbicacion(ubicacion);
        if (normalizada.isEmpty()) {
            throw new IllegalArgumentException("La ubicación del cliente no puede estar vacía.");
        }
        this.ubicacion = normalizada;
    }

    public ListaProductos getCarrito() {
        return carrito;
    }

    public void setCarrito(ListaProductos carrito) {
        this.carrito = (carrito == null) ? new ListaProductos() : carrito;
    }

    /** @return descripción textual de la prioridad (Básico, Afiliado o Premium). */
    public String getTipo() {
        switch (prioridad) {
            case 3:  return "Premium";
            case 2:  return "Afiliado";
            default: return "Básico";
        }
    }

    @Override
    public String toString() {
        return "Cliente: " + nombre + " | Prioridad: " + prioridad + " (" + getTipo() + ")"
                + " | Ubicación: " + ubicacion;
    }
}
