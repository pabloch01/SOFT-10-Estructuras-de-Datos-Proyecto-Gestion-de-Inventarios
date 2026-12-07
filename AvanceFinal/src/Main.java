import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;

public class Main {

    private static Scanner sc = new Scanner(System.in);
    private static Grafo mapa = new Grafo();
    private static Tienda tienda;

    public static void main(String[] args) {
        // 1. Mapa básico de ubicaciones (vértices y aristas) con el que el programa arranca
        precargarMapa();

        // 2. Tienda ubicada en uno de los vértices del mapa
        tienda = new Tienda("Tienda en Línea Cenfotec", "San Pedro", mapa);

        // 3. Productos de prueba en el inventario
        precargarDatosPrueba();

        // 4. Menú principal del sistema
        menu();
        sc.close();
    }

    public static void precargarMapa() {
        // Distancias en kilómetros; todas las ubicaciones quedan conectadas entre sí
        conectarUbicaciones("San Pedro", "Curridabat", 4);
        conectarUbicaciones("San Pedro", "Zapote", 3);
        conectarUbicaciones("San Pedro", "Barrio Escalante", 2);
        conectarUbicaciones("Barrio Escalante", "Centro", 3);
        conectarUbicaciones("Barrio Escalante", "Guadalupe", 4);
        conectarUbicaciones("Guadalupe", "Moravia", 5);
        conectarUbicaciones("Zapote", "Centro", 5);
        conectarUbicaciones("Centro", "Sabana", 4);
        conectarUbicaciones("Curridabat", "Zapote", 3);
    }

    private static void conectarUbicaciones(String origen, String destino, int distancia) {
        mapa.agregarArista(Cliente.normalizarUbicacion(origen), Cliente.normalizarUbicacion(destino), distancia);
    }

    public static void precargarDatosPrueba() {
        tienda.agregarProducto(new Producto("Arroz", 1200.0, "Granos", LocalDate.of(2027, 12, 31), 50));
        tienda.agregarProducto(new Producto("Frijoles", 950.0, "Granos", LocalDate.of(2027, 10, 15), 40));
        tienda.agregarProducto(new Producto("Leche", 900.0, "Lácteos", LocalDate.of(2027, 2, 20), 30));
    }

    public static void menu() {
        int opcion = -1;
        do {
            System.out.println("\n===== MENU DE GESTIÓN DE INVENTARIO Y VENTAS =====");
            System.out.println("1. Insertar producto al inventario");
            System.out.println("2. Registrar un cliente y llenar su carrito");
            System.out.println("3. Atender al siguiente cliente");
            System.out.println("4. Ver inventario completo (Arbol de Productos)");
            System.out.println("5. Buscar un producto en el inventario");
            System.out.println("6. Ver cola de clientes en espera");
            System.out.println("7. Agregar una ubicación al mapa");
            System.out.println("8. Agregar un camino entre dos ubicaciones");
            System.out.println("9. Ver mapa de ubicaciones");
            System.out.println("0. Salir del sistema");

            opcion = leerEntero("\nSeleccione una opción: ");

            switch (opcion) {
                case 1:
                    opcionInsertarProducto();
                    break;
                case 2:
                    opcionRegistrarCliente();
                    break;
                case 3:
                    opcionAtenderCliente();
                    break;
                case 4:
                    tienda.mostrarInventario();
                    break;
                case 5:
                    opcionBuscarProducto();
                    break;
                case 6:
                    tienda.mostrarCola();
                    break;
                case 7:
                    opcionAgregarUbicacion();
                    break;
                case 8:
                    opcionAgregarCamino();
                    break;
                case 9:
                    opcionVerMapa();
                    break;
                case 0:
                    System.out.println("\nSaliendo del sistema de gestión. ¡Hasta pronto!");
                    break;
                default:
                    System.out.println("\n[Error] Opción no válida. Por favor elija un número entre 0 y 9.");
            }
        } while (opcion != 0);
    }

    public static void opcionInsertarProducto() {
        System.out.println("\n--- INSERTAR PRODUCTO AL INVENTARIO ---");
        System.out.print("Nombre del producto: ");
        String nombre = sc.nextLine();
        double precio = leerDouble("Precio: ");
        System.out.print("Categoría: ");
        String categoria = sc.nextLine();
        LocalDate fecha = leerFecha("Fecha de vencimiento (aaaa-mm-dd, presione Enter si no aplica): ");
        int cantidad = leerEntero("Cantidad: ");

        try {
            Producto nuevoProducto = new Producto(nombre, precio, categoria, fecha, cantidad);
            tienda.agregarProducto(nuevoProducto);
            System.out.println("¡Producto procesado e insertado en el inventario exitosamente!");
        } catch (IllegalArgumentException e) {
            System.out.println("\n[Error de validación] " + e.getMessage());
        }
    }

    public static void opcionRegistrarCliente() {
        System.out.println("\n--- REGISTRO DE CLIENTE Y COMPRA ---");

        if (tienda.getInventario().estaVacio()) {
            System.out.println("[Error] El inventario está vacío; no hay productos para agregar al carrito.");
            return;
        }

        String nombreCliente = leerNombre("Nombre del cliente: ");

        int prioridad = 0;
        while (true) {
            prioridad = leerEntero("Prioridad (1: Básico, 2: Afiliado, 3: Premium): ");
            if (prioridad >= Cliente.PRIORIDAD_MINIMA && prioridad <= Cliente.PRIORIDAD_MAXIMA) {
                break;
            }
            System.out.println("[Error] La prioridad debe ser obligatoriamente 1, 2 o 3. Intente de nuevo.");
        }

        // Ubicación de entrega: puede ser una existente o una nueva
        System.out.println("\nUbicaciones registradas en el mapa:");
        mostrarUbicaciones();
        String ubicacion = leerUbicacion("Ubicación de entrega del cliente: ");

        // Si la ubicación es nueva o no tiene camino hacia la tienda, se ofrece conectarla de una vez
        // para que el cliente pueda ser atendido
        String conectarCon = null;
        int distanciaConexion = 0;
        if (!mapa.estaConectado(tienda.getUbicacion(), ubicacion)) {
            if (!mapa.existeVertice(ubicacion)) {
                System.out.println("[Aviso] \"" + ubicacion + "\" es una ubicación nueva y quedará desconectada del mapa.");
            } else {
                System.out.println("[Aviso] \"" + ubicacion + "\" ya existe, pero no tiene ningún camino hacia la tienda.");
            }
            if (leerSiNo("¿Desea conectarla ahora con una ubicación existente? (s/n): ")) {
                conectarCon = leerUbicacionParaConectar(ubicacion);
                distanciaConexion = leerDistancia("Distancia entre ambas ubicaciones (km): ");
            }
        }

        Cliente cliente = new Cliente(nombreCliente, prioridad, ubicacion);

        boolean continuar = true;
        while (continuar) {
            System.out.println("\n--- Inventario Disponible ---");
            tienda.mostrarInventario();

            System.out.print("\nEscriba el nombre exacto del producto que desea llevar: ");
            String nombreProd = sc.nextLine();
            int cantProd = leerCantidad("¿Cuántas unidades desea?: ");

            boolean exito = tienda.agregarAlCarrito(cliente, nombreProd, cantProd);
            if (exito) {
                System.out.println("¡Producto agregado al carrito del cliente con éxito!");
            } else {
                System.out.println("[Error] No se pudo agregar (revise si el nombre es correcto o si hay suficiente stock).");
            }

            continuar = leerSiNo("¿Desea agregar otro producto al carrito? (s/n): ");
        }

        if (cliente.getCarrito().estaVacia()) {
            System.out.println("\n[Aviso] El carrito quedó vacío, por lo que el cliente no fue registrado en la cola.");
            return;
        }

        // Confirmación de la compra: si se cancela, las unidades vuelven al inventario
        System.out.println("\n--- Resumen del carrito ---");
        cliente.getCarrito().reporteCostos();
        if (!leerSiNo("¿Confirmar la compra? (s/n): ")) {
            tienda.cancelarCompra(cliente);
            System.out.println("\nCompra cancelada. Las unidades del carrito fueron devueltas al inventario.");
            return;
        }

        tienda.registrarCliente(cliente);
        if (conectarCon != null) {
            mapa.agregarArista(ubicacion, conectarCon, distanciaConexion);
            System.out.println("Se agregó el camino " + ubicacion + " - " + conectarCon
                    + " (" + distanciaConexion + " km).");
        }
        System.out.println("\n¡Cliente registrado y encolado correctamente en el sistema!");
    }

    public static void opcionAtenderCliente() {
        System.out.println("\n--- ATENCIÓN DE CLIENTES ---");
        Cliente siguiente = tienda.getColaClientes().verSiguiente();

        // Si el siguiente cliente está desconectado, Tienda no lo atiende; se ofrece conectarlo en ese momento
        if (siguiente != null && !mapa.estaConectado(tienda.getUbicacion(), siguiente.getUbicacion())) {
            tienda.atenderSiguiente();
            if (!leerSiNo("¿Desea conectar la ubicación \"" + siguiente.getUbicacion() + "\" ahora? (s/n): ")) {
                return;
            }
            System.out.println("Ubicaciones registradas en el mapa:");
            mostrarUbicaciones();
            String conectarCon = leerUbicacionParaConectar(siguiente.getUbicacion());
            int distancia = leerDistancia("Distancia entre ambas ubicaciones (km): ");
            mapa.agregarArista(siguiente.getUbicacion(), conectarCon, distancia);
            System.out.println("Camino " + siguiente.getUbicacion() + " - " + conectarCon
                    + " (" + distancia + " km) agregado correctamente.\n");
        }

        tienda.atenderSiguiente();
    }

    public static void opcionBuscarProducto() {
        System.out.println("\n--- BUSCAR PRODUCTO EN EL INVENTARIO ---");
        System.out.print("Nombre del producto: ");
        String nombre = sc.nextLine();

        Producto encontrado = tienda.getInventario().buscar(nombre);
        if (encontrado != null) {
            System.out.println("Encontrado: " + encontrado);
        } else {
            System.out.println("[Error] No existe ningún producto llamado \"" + nombre.trim() + "\" en el inventario.");
        }
    }

    public static void opcionAgregarUbicacion() {
        System.out.println("\n--- AGREGAR UBICACIÓN AL MAPA ---");
        String ubicacion = leerUbicacion("Nombre de la nueva ubicación: ");

        if (mapa.existeVertice(ubicacion)) {
            System.out.println("[Error] La ubicación \"" + ubicacion + "\" ya existe en el mapa.");
            return;
        }
        mapa.agregarVertice(ubicacion);
        System.out.println("Ubicación \"" + ubicacion + "\" agregada. Quedará desconectada hasta que se le agregue un camino (opción 8).");
    }

    public static void opcionAgregarCamino() {
        System.out.println("\n--- AGREGAR CAMINO ENTRE UBICACIONES ---");
        if (mapa.getUbicaciones().size() < 2) {
            System.out.println("[Error] Se necesitan al menos dos ubicaciones en el mapa.");
            return;
        }

        System.out.println("Ubicaciones registradas en el mapa:");
        mostrarUbicaciones();
        String origen = leerUbicacionExistente("Ubicación de origen: ");
        String destino = leerUbicacionExistente("Ubicación de destino: ");

        if (origen.equals(destino)) {
            System.out.println("[Error] El origen y el destino deben ser ubicaciones distintas.");
            return;
        }
        if (mapa.existeArista(origen, destino)) {
            System.out.println("[Error] Ya existe un camino entre " + origen + " y " + destino + ".");
            return;
        }

        int distancia = leerDistancia("Distancia entre ambas ubicaciones (km): ");
        mapa.agregarArista(origen, destino, distancia);
        System.out.println("Camino " + origen + " - " + destino + " (" + distancia + " km) agregado correctamente.");
    }

    public static void opcionVerMapa() {
        System.out.println("\n--- MAPA DE UBICACIONES (ubicación -> (vecino, distancia)) ---");
        System.out.println("La tienda se encuentra en: " + tienda.getUbicacion());
        mapa.mostrarGrafo();
    }

    // Imprime las ubicaciones del mapa en orden alfabético
    private static void mostrarUbicaciones() {
        List<String> ubicaciones = mapa.getUbicaciones();
        Collections.sort(ubicaciones);
        for (String ubicacion : ubicaciones) {
            System.out.println(" - " + ubicacion);
        }
    }

    // Lee una ubicación no vacía y la devuelve normalizada con la regla del grupo
    private static String leerUbicacion(String msg) {
        while (true) {
            System.out.print(msg);
            String ubicacion = Cliente.normalizarUbicacion(sc.nextLine());
            if (!ubicacion.isEmpty()) {
                return ubicacion;
            }
            System.out.println("\nError: la ubicación no puede estar vacía.");
        }
    }

    // Lee una ubicación que ya exista en el mapa
    private static String leerUbicacionExistente(String msg) {
        while (true) {
            String ubicacion = leerUbicacion(msg);
            if (mapa.existeVertice(ubicacion)) {
                return ubicacion;
            }
            System.out.println("\nError: \"" + ubicacion + "\" no existe en el mapa. Elija una de la lista.");
        }
    }

    // Lee una ubicación existente, distinta de la indicada y sin un camino directo previo hacia ella
    private static String leerUbicacionParaConectar(String ubicacion) {
        while (true) {
            String conectarCon = leerUbicacionExistente("Ubicación existente a la que se conecta: ");
            if (conectarCon.equals(ubicacion)) {
                System.out.println("\nError: elija una ubicación distinta de \"" + ubicacion + "\".");
            } else if (mapa.existeArista(ubicacion, conectarCon)) {
                System.out.println("\nError: ya existe un camino entre " + ubicacion + " y " + conectarCon + ".");
            } else {
                return conectarCon;
            }
        }
    }

    private static int leerDistancia(String msg) {
        while (true) {
            int distancia = leerEntero(msg);
            if (distancia > 0) {
                return distancia;
            }
            System.out.println("\nError: la distancia debe ser mayor que 0.");
        }
    }

    private static boolean leerSiNo(String msg) {
        while (true) {
            System.out.print(msg);
            String respuesta = sc.nextLine().trim();
            if (respuesta.equalsIgnoreCase("s")) {
                return true;
            }
            if (respuesta.equalsIgnoreCase("n")) {
                return false;
            }
            System.out.println("\nError: responda con s o n.");
        }
    }

    private static String leerNombre(String msg) {
        while (true) {
            System.out.print(msg);
            String nombre = sc.nextLine().trim();
            if (nombre.matches("\\p{L}+( \\p{L}+)*")) {
                return nombre;
            }
            System.out.println("\nError: el nombre solo puede tener letras y espacios (sin números ni símbolos).");
        }
    }

    private static int leerCantidad(String msg) {
        while (true) {
            int cantidad = leerEntero(msg);
            if (cantidad > 0) {
                return cantidad;
            }
            System.out.println("\nError: la cantidad debe ser mayor que 0.");
        }
    }

    private static double leerDouble(String msg) {
        while (true) {
            try {
                System.out.print(msg);
                return Double.parseDouble(sc.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("\nError: escriba un numero decimal.");
            }
        }
    }

    private static int leerEntero(String msg) {
        while (true) {
            try {
                System.out.print(msg);
                return Integer.parseInt(sc.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("\nError: escriba un numero entero.");
            }
        }
    }

    private static LocalDate leerFecha(String msg) {
        while (true) {
            System.out.print(msg);
            String texto = sc.nextLine().trim();
            if (texto.isEmpty()) {
                return null;
            }
            try {
                return LocalDate.parse(texto);
            } catch (DateTimeParseException e) {
                System.out.println("\nError: use el formato aaaa-mm-dd (ej. 2026-12-31).");
            }
        }
    }
}
