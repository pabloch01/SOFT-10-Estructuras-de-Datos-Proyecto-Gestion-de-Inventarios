/**
 * Tienda en línea. Reúne el inventario (ArbolProductos), la cola de clientes (ColaClientes)
 * y el mapa de ubicaciones (Grafo) que se usa para calcular las rutas de entrega.
 */
public class Tienda {

    //Atributos
    private String nombre;
    private String ubicacion;
    private Grafo mapa;
    private ArbolProductos inventario;
    private ColaClientes colaClientes;

    //Constructor
    public Tienda(String nombre, String ubicacion, Grafo mapa){
        this.nombre = nombre;
        this.ubicacion = Cliente.normalizarUbicacion(ubicacion);
        this.mapa = (mapa == null) ? new Grafo() : mapa;
        inventario = new ArbolProductos();
        colaClientes = new ColaClientes();
        // La ubicación de la tienda siempre debe ser un vértice del mapa
        if (!this.mapa.existeVertice(this.ubicacion)) {
            this.mapa.agregarVertice(this.ubicacion);
        }
    }

    //Getters
    public String getNombre(){
        return nombre;
    }

    public String getUbicacion(){
        return ubicacion;
    }

    public Grafo getMapa(){
        return mapa;
    }

    public ArbolProductos getInventario(){
        return inventario;
    }

    public ColaClientes getColaClientes(){
        return colaClientes;
    }

    //Setters
    public void setNombre(String nombre){
        this.nombre = nombre;
    }

    public void setUbicacion(String ubicacion){
        this.ubicacion = Cliente.normalizarUbicacion(ubicacion);
        if (!mapa.existeVertice(this.ubicacion)) {
            mapa.agregarVertice(this.ubicacion);
        }
    }

    public void setInventario(ArbolProductos inventario){
        if (inventario == null) this.inventario = new ArbolProductos();
        else this.inventario = inventario;
    }

    public void setColaClientes(ColaClientes colaClientes){
        if (colaClientes == null) this.colaClientes = new ColaClientes();
        else this.colaClientes = colaClientes;
    }

    //Operaciones
    public void agregarProducto(Producto producto){
        if (producto == null){
            System.out.println("No se puede agregar un producto nulo.");
            return;
        }
        inventario.insertar(producto);
    }

    public boolean agregarAlCarrito(Cliente cliente, String nombre, int cantidad){
        if (cliente == null || nombre == null || cantidad <= 0) return false;

        Producto producto = inventario.buscar(nombre);
        if (producto == null || cantidad > producto.getCantidad()) return false;

        Producto enCarrito = cliente.getCarrito().buscar(producto.getNombre());
        if (enCarrito != null){
            enCarrito.setCantidad(enCarrito.getCantidad() + cantidad);
        }
        else {
            Producto copia = new Producto(producto.getNombre(), producto.getPrecio(), producto.getCategoria(),
                                          producto.getFechaVencimiento(), cantidad);
            cliente.getCarrito().insertarFin(copia);
        }

        producto.setCantidad(producto.getCantidad() - cantidad);
        return true;
    }

    // Devuelve al inventario todas las unidades del carrito del cliente y lo deja vacío (compra cancelada)
    public void cancelarCompra(Cliente cliente){
        if (cliente == null) return;

        Nodo actual = cliente.getCarrito().getPrimero();
        while (actual != null){
            // insertar() suma la cantidad cuando el producto ya existe en el inventario
            inventario.insertar(actual.getDato());
            actual = actual.getSiguiente();
        }
        cliente.setCarrito(new ListaProductos());
    }

    /**
     * Encola al cliente y agrega su ubicación como vértice del mapa si todavía no existe.
     * Si la ubicación es nueva, queda desconectada hasta que se agregue una arista.
     */
    public void registrarCliente(Cliente cliente){
        if (cliente == null){
            System.out.println("No se puede registrar un cliente nulo.");
            return;
        }
        if (!mapa.existeVertice(cliente.getUbicacion())) {
            mapa.agregarVertice(cliente.getUbicacion());
        }
        colaClientes.encolar(cliente);
    }

    /**
     * Atiende al cliente de mayor prioridad solo si su ubicación está conectada con la tienda.
     * Si está desconectada, no se atiende, permanece en la cola y se informa el motivo.
     */
    public void atenderSiguiente(){
        Cliente cliente = colaClientes.verSiguiente(); // no lo saca de la cola todavía
        if (cliente == null){
            System.out.println("No hay clientes en espera.");
            return;
        }

        if (!mapa.estaConectado(ubicacion, cliente.getUbicacion())) {
            System.out.println("No se puede atender a " + cliente.getNombre()
                    + ": su ubicación (" + cliente.getUbicacion()
                    + ") no está conectada con la tienda (" + ubicacion + ").");
            System.out.println("El cliente permanece en la cola. Agregue un camino desde el menú.");
            return;
        }

        colaClientes.atender();
        Ruta ruta = mapa.calcularRuta(ubicacion, cliente.getUbicacion());
        imprimirFactura(cliente, ruta);
    }

    /** Imprime la factura del carrito junto con la ruta de entrega más corta y su distancia. */
    private void imprimirFactura(Cliente cliente, Ruta ruta){
        System.out.println("\n========== FACTURA ==========");
        System.out.println("Tienda: " + nombre + " | Ubicación: " + ubicacion);
        System.out.println(cliente);
        cliente.getCarrito().reporteCostos();
        System.out.println("-----------------------------");
        System.out.println("Ruta de entrega (la más corta):");
        System.out.println(ruta);
        System.out.println("=============================");
    }

    public void mostrarInventario(){
        inventario.mostrarInventario();
    }

    public void mostrarCola(){
        colaClientes.mostrarCola();
    }

    @Override
    public String toString(){
        return "Tienda: " + nombre + " | Ubicación: " + ubicacion;
    }
}
