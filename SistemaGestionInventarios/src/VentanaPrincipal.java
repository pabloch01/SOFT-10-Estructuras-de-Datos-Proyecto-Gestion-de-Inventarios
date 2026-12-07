import java.awt.*;
import java.awt.geom.Point2D;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/**
 * Interfaz gráfica del Sistema de Gestión de Inventarios.
 * Es una forma alternativa de usar el programa: trabaja sobre las mismas clases (Tienda, ArbolProductos,
 * ColaClientes, ListaProductos y Grafo) y no modifica el menú de consola de Main.
 * Pestañas: Inventario, Clientes, Mapa y Atención.
 */
public class VentanaPrincipal extends JFrame {

    private static final long serialVersionUID = 1L;

    private static final int POCO_STOCK = 10;

    private final Grafo mapa = new Grafo();
    private final Tienda tienda;
    private final Map<String, Point2D.Double> posiciones = new HashMap<>();

    // Encabezado
    private final JLabel lblResumen = Tema.etiqueta("", Tema.TEXTO_SUAVE, Tema.FUENTE_PEQUENA);

    // Inventario
    private final DefaultTableModel modeloInventario = modeloNoEditable("Nombre", "Precio", "Categoría", "Vencimiento", "Cantidad");
    private final JTable tablaInventario = new JTable(modeloInventario);
    private final JTextField txtProdNombre = new JTextField(14);
    private final JSpinner spnProdPrecio = new JSpinner(new SpinnerNumberModel(1000.0, 0.0, 10000000.0, 50.0));
    private final JTextField txtProdCategoria = new JTextField(14);
    private final JTextField txtProdFecha = new JTextField(14);
    private final JSpinner spnProdCantidad = new JSpinner(new SpinnerNumberModel(10, 0, 100000, 1));
    private final JTextField txtBuscar = new JTextField(14);

    // Clientes
    private final JTextField txtCliNombre = new JTextField(14);
    private final JComboBox<String> cmbCliPrioridad = new JComboBox<>(new String[]{"1 · Básico", "2 · Afiliado", "3 · Premium"});
    private final JComboBox<String> cmbCliUbicacion = new JComboBox<>();
    private final JComboBox<String> cmbCliProducto = new JComboBox<>();
    private final JSpinner spnCliCantidad = new JSpinner(new SpinnerNumberModel(1, 1, 100000, 1));
    private final DefaultTableModel modeloCarrito = modeloNoEditable("Producto", "Cantidad", "Subtotal");
    private final JLabel lblTotalCarrito = Tema.etiqueta("Total: ₡0", Tema.TEXTO, Tema.FUENTE_NEGRITA);
    private Cliente clienteEnCurso;

    // Mapa
    private final JTextField txtNuevaUbicacion = new JTextField(14);
    private final JComboBox<String> cmbOrigen = new JComboBox<>();
    private final JComboBox<String> cmbDestino = new JComboBox<>();
    private final JSpinner spnDistancia = new JSpinner(new SpinnerNumberModel(1, 1, 10000, 1));

    // Atención
    private final JLabel lblFactura = new JLabel();
    private final JLabel lblRuta = Tema.etiqueta(" ", Tema.DORADO, Tema.FUENTE_PEQUENA);

    // Pestañas
    private final CardLayout tarjetas = new CardLayout();
    private final JPanel contenedorPestanas = new JPanel(tarjetas);
    private final List<JToggleButton> botonesPestana = new ArrayList<>();

    // Paneles que se refrescan después de cada operación
    private final PanelCola colaEnClientes;
    private final PanelCola colaEnAtencion;
    private final PanelMapa mapaEnMapa;
    private final PanelMapa mapaEnAtencion;

    public VentanaPrincipal() {
        super("Sistema de gestión de inventarios");

        // Mismos datos precargados que la versión de consola (Main)
        precargarMapa();
        tienda = new Tienda("Tienda en Línea Cenfotec", "San Pedro", mapa);
        precargarProductos();

        colaEnClientes = new PanelCola(tienda);
        colaEnAtencion = new PanelCola(tienda);
        mapaEnMapa = new PanelMapa(tienda, posiciones);
        mapaEnAtencion = new PanelMapa(tienda, posiciones);

        JPanel raiz = new JPanel(new BorderLayout());
        raiz.setBackground(Tema.FONDO);
        raiz.add(crearEncabezado(), BorderLayout.NORTH);

        // Pestañas: barra de botones propia + CardLayout, para que conserven el tema oscuro
        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        barra.setBackground(Tema.FONDO);
        barra.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Tema.LINEA), new EmptyBorder(4, 10, 0, 10)));
        ButtonGroup grupo = new ButtonGroup();
        String[] nombres = {"Inventario", "Clientes", "Mapa", "Atención"};
        JPanel[] contenidos = {crearPestanaInventario(), crearPestanaClientes(), crearPestanaMapa(), crearPestanaAtencion()};
        for (int i = 0; i < nombres.length; i++) {
            String nombre = nombres[i];
            contenedorPestanas.add(contenidos[i], nombre);
            JToggleButton boton = Tema.botonPestana(nombre);
            boton.addActionListener(e -> tarjetas.show(contenedorPestanas, nombre));
            grupo.add(boton);
            barra.add(boton);
            botonesPestana.add(boton);
        }
        botonesPestana.get(0).setSelected(true);
        JPanel cuerpo = new JPanel(new BorderLayout());
        cuerpo.add(barra, BorderLayout.NORTH);
        cuerpo.add(contenedorPestanas, BorderLayout.CENTER);
        raiz.add(cuerpo, BorderLayout.CENTER);

        setContentPane(raiz);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1180, 720);
        setMinimumSize(new Dimension(1000, 640));
        setLocationRelativeTo(null);
        refrescarTodo();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Tema.aplicar();
            new VentanaPrincipal().setVisible(true);
        });
    }

    // ---------------------------------------------------------------- Datos precargados

    private void precargarMapa() {
        conectar("San Pedro", "Curridabat", 4);
        conectar("San Pedro", "Zapote", 3);
        conectar("San Pedro", "Barrio Escalante", 2);
        conectar("Barrio Escalante", "Centro", 3);
        conectar("Barrio Escalante", "Guadalupe", 4);
        conectar("Guadalupe", "Moravia", 5);
        conectar("Zapote", "Centro", 5);
        conectar("Centro", "Sabana", 4);
        conectar("Curridabat", "Zapote", 3);
    }

    private void conectar(String origen, String destino, int distancia) {
        mapa.agregarArista(Cliente.normalizarUbicacion(origen), Cliente.normalizarUbicacion(destino), distancia);
    }

    private void precargarProductos() {
        tienda.agregarProducto(new Producto("Arroz", 1200.0, "Granos", LocalDate.of(2027, 12, 31), 50));
        tienda.agregarProducto(new Producto("Frijoles", 950.0, "Granos", LocalDate.of(2027, 10, 15), 40));
        tienda.agregarProducto(new Producto("Leche", 900.0, "Lácteos", LocalDate.of(2027, 2, 20), 30));
    }

    // ---------------------------------------------------------------- Encabezado

    private JPanel crearEncabezado() {
        JPanel encabezado = new JPanel(new BorderLayout());
        encabezado.setBackground(new Color(0x04060d));
        encabezado.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Tema.LINEA), new EmptyBorder(12, 18, 12, 18)));
        JLabel titulo = Tema.etiqueta(tienda.getNombre() + "  ·  Sistema de gestión de inventarios", Tema.TEXTO, Tema.FUENTE_TITULO);
        encabezado.add(titulo, BorderLayout.WEST);
        encabezado.add(lblResumen, BorderLayout.EAST);
        return encabezado;
    }

    // ---------------------------------------------------------------- Pestaña Inventario

    private JPanel crearPestanaInventario() {
        JPanel panel = pestanaBase();

        estilizarTabla(tablaInventario);
        // Resalta en ámbar la cantidad de los productos con poco stock
        tablaInventario.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object valor, boolean sel, boolean foco, int fila, int col) {
                Component c = super.getTableCellRendererComponent(t, valor, sel, foco, fila, col);
                int cantidad = (valor instanceof Integer) ? (Integer) valor : 0;
                c.setForeground(cantidad < POCO_STOCK ? Tema.DORADO : Tema.TEXTO);
                return c;
            }
        });
        JPanel centro = new JPanel(new BorderLayout(0, 8));
        centro.setOpaque(false);
        centro.add(Tema.etiqueta("Inventario en orden alfabético (recorrido inorden del árbol binario de búsqueda) · "
                + "ámbar = menos de " + POCO_STOCK + " unidades", Tema.TEXTO_SUAVE, Tema.FUENTE_PEQUENA), BorderLayout.NORTH);
        centro.add(scrollOscuro(tablaInventario), BorderLayout.CENTER);
        panel.add(centro, BorderLayout.CENTER);

        JPanel form = Tema.tarjeta(new GridBagLayout());
        int y = 0;
        y = tituloForm(form, y, "Agregar producto");
        y = filaForm(form, y, "Nombre", txtProdNombre);
        y = filaForm(form, y, "Precio (₡)", spnProdPrecio);
        y = filaForm(form, y, "Categoría", txtProdCategoria);
        txtProdFecha.setToolTipText("Formato aaaa-mm-dd; déjelo vacío si no aplica");
        y = filaForm(form, y, "Vence (aaaa-mm-dd)", txtProdFecha);
        y = filaForm(form, y, "Cantidad", spnProdCantidad);
        JButton btnAgregar = Tema.botonPrincipal("Agregar al inventario");
        btnAgregar.addActionListener(e -> agregarProducto());
        y = filaAncha(form, y, btnAgregar, 10);
        y = tituloForm(form, y, "Buscar producto");
        y = filaForm(form, y, "Nombre", txtBuscar);
        JButton btnBuscar = Tema.botonSecundario("Buscar");
        btnBuscar.addActionListener(e -> buscarProducto());
        y = filaAncha(form, y, btnBuscar, 6);
        relleno(form, y);
        panel.add(form, BorderLayout.EAST);
        return panel;
    }

    private void agregarProducto() {
        LocalDate fecha = null;
        String textoFecha = txtProdFecha.getText().trim();
        if (!textoFecha.isEmpty()) {
            try {
                fecha = LocalDate.parse(textoFecha);
            } catch (DateTimeParseException e) {
                error("Use el formato aaaa-mm-dd para la fecha (ej. 2027-12-31), o déjela vacía si no aplica.");
                return;
            }
        }
        try {
            Producto producto = new Producto(txtProdNombre.getText(), (Double) spnProdPrecio.getValue(),
                    txtProdCategoria.getText(), fecha, (Integer) spnProdCantidad.getValue());
            boolean existia = tienda.getInventario().buscar(producto.getNombre()) != null;
            tienda.agregarProducto(producto);
            txtProdNombre.setText("");
            txtProdCategoria.setText("");
            txtProdFecha.setText("");
            refrescarTodo();
            info(existia ? "El producto ya existía: se sumó la cantidad al inventario." : "Producto agregado al inventario.");
        } catch (IllegalArgumentException e) {
            error(e.getMessage());
        }
    }

    private void buscarProducto() {
        String nombre = txtBuscar.getText().trim();
        if (nombre.isEmpty()) {
            error("Escriba el nombre del producto que desea buscar.");
            return;
        }
        Producto producto = tienda.getInventario().buscar(nombre);
        if (producto == null) {
            error("No existe ningún producto llamado \"" + nombre + "\" en el inventario.");
            return;
        }
        for (int fila = 0; fila < modeloInventario.getRowCount(); fila++) {
            if (modeloInventario.getValueAt(fila, 0).equals(producto.getNombre())) {
                tablaInventario.setRowSelectionInterval(fila, fila);
                tablaInventario.scrollRectToVisible(tablaInventario.getCellRect(fila, 0, true));
            }
        }
        info(producto.toString().replace(" | ", "\n"));
    }

    // ---------------------------------------------------------------- Pestaña Clientes

    private JPanel crearPestanaClientes() {
        JPanel panel = pestanaBase();

        JPanel form = Tema.tarjeta(new GridBagLayout());
        int y = 0;
        y = tituloForm(form, y, "Datos del cliente");
        y = filaForm(form, y, "Nombre", txtCliNombre);
        y = filaForm(form, y, "Prioridad", cmbCliPrioridad);
        cmbCliUbicacion.setEditable(true);
        cmbCliUbicacion.setToolTipText("Elija una ubicación o escriba una nueva");
        y = filaForm(form, y, "Ubicación", cmbCliUbicacion);
        y = tituloForm(form, y, "Carrito");
        y = filaForm(form, y, "Producto", cmbCliProducto);
        y = filaForm(form, y, "Cantidad", spnCliCantidad);
        JButton btnAgregar = Tema.botonSecundario("Agregar al carrito");
        btnAgregar.addActionListener(e -> agregarAlCarrito());
        y = filaAncha(form, y, btnAgregar, 6);
        relleno(form, y);

        JTable tablaCarrito = new JTable(modeloCarrito);
        estilizarTabla(tablaCarrito);
        JPanel carrito = Tema.tarjeta(new BorderLayout(0, 8));
        carrito.add(Tema.etiqueta("Carrito del cliente en curso", Tema.TEXTO_SUAVE, Tema.FUENTE_PEQUENA), BorderLayout.NORTH);
        carrito.add(scrollOscuro(tablaCarrito), BorderLayout.CENTER);
        JPanel pie = new JPanel(new BorderLayout(8, 8));
        pie.setOpaque(false);
        pie.add(lblTotalCarrito, BorderLayout.NORTH);
        JPanel botones = new JPanel(new GridLayout(1, 2, 8, 0));
        botones.setOpaque(false);
        JButton btnCancelar = Tema.botonSecundario("Cancelar compra");
        btnCancelar.addActionListener(e -> cancelarCompra());
        JButton btnConfirmar = Tema.botonPrincipal("Confirmar compra");
        btnConfirmar.addActionListener(e -> confirmarCompra());
        botones.add(btnCancelar);
        botones.add(btnConfirmar);
        pie.add(botones, BorderLayout.SOUTH);
        carrito.add(pie, BorderLayout.SOUTH);

        JPanel centro = new JPanel(new GridLayout(1, 2, 14, 0));
        centro.setOpaque(false);
        centro.add(carrito);
        centro.add(colaEnClientes);

        panel.add(form, BorderLayout.WEST);
        panel.add(centro, BorderLayout.CENTER);
        return panel;
    }

    private void agregarAlCarrito() {
        // El cliente se crea con el primer producto; desde ahí sus datos quedan fijos hasta confirmar o cancelar
        if (clienteEnCurso == null) {
            String nombre = txtCliNombre.getText().trim();
            if (!nombre.matches("\\p{L}+( \\p{L}+)*")) {
                error("El nombre solo puede tener letras y espacios (sin números ni símbolos).");
                return;
            }
            String ubicacion = Cliente.normalizarUbicacion(textoUbicacionCliente());
            if (ubicacion.isEmpty()) {
                error("Indique la ubicación de entrega del cliente.");
                return;
            }
            clienteEnCurso = new Cliente(nombre, cmbCliPrioridad.getSelectedIndex() + 1, ubicacion);
            bloquearDatosCliente(true);
        }
        String producto = (String) cmbCliProducto.getSelectedItem();
        if (producto == null) {
            error("El inventario está vacío; no hay productos para agregar.");
            return;
        }
        int cantidad = (Integer) spnCliCantidad.getValue();
        if (!tienda.agregarAlCarrito(clienteEnCurso, producto, cantidad)) {
            Producto p = tienda.getInventario().buscar(producto);
            error("No hay suficiente stock: quedan " + (p == null ? 0 : p.getCantidad()) + " unidades de " + producto + ".");
            return;
        }
        refrescarTodo();
    }

    private void confirmarCompra() {
        if (clienteEnCurso == null || clienteEnCurso.getCarrito().estaVacia()) {
            error("Agregue al menos un producto al carrito antes de confirmar.");
            return;
        }
        String ubicacion = clienteEnCurso.getUbicacion();
        Object[] conexion = null;
        if (!mapa.estaConectado(tienda.getUbicacion(), ubicacion)) {
            String motivo = mapa.existeVertice(ubicacion)
                    ? "\"" + ubicacion + "\" ya existe, pero no tiene ningún camino hacia la tienda."
                    : "\"" + ubicacion + "\" es una ubicación nueva y quedará desconectada del mapa.";
            int respuesta = JOptionPane.showConfirmDialog(this, motivo + "\n¿Desea conectarla ahora con una ubicación existente?",
                    "Ubicación desconectada", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (respuesta == JOptionPane.YES_OPTION) {
                conexion = pedirConexion(ubicacion);
            }
        }
        tienda.registrarCliente(clienteEnCurso);
        if (conexion != null) {
            mapa.agregarArista(ubicacion, (String) conexion[0], (Integer) conexion[1]);
        }
        String nombre = clienteEnCurso.getNombre();
        reiniciarCliente();
        refrescarTodo();
        info(nombre + " fue registrado y encolado correctamente.");
    }

    private void cancelarCompra() {
        if (clienteEnCurso == null) {
            reiniciarCliente();
            return;
        }
        tienda.cancelarCompra(clienteEnCurso);
        reiniciarCliente();
        refrescarTodo();
        info("Compra cancelada. Las unidades del carrito fueron devueltas al inventario.");
    }

    private void reiniciarCliente() {
        clienteEnCurso = null;
        txtCliNombre.setText("");
        cmbCliPrioridad.setSelectedIndex(0);
        cmbCliUbicacion.getEditor().setItem("");
        spnCliCantidad.setValue(1);
        bloquearDatosCliente(false);
    }

    private void bloquearDatosCliente(boolean bloquear) {
        txtCliNombre.setEnabled(!bloquear);
        cmbCliPrioridad.setEnabled(!bloquear);
        cmbCliUbicacion.setEnabled(!bloquear);
    }

    private String textoUbicacionCliente() {
        Object item = cmbCliUbicacion.getEditor().getItem();
        return item == null ? "" : item.toString();
    }

    // ---------------------------------------------------------------- Pestaña Mapa

    private JPanel crearPestanaMapa() {
        JPanel panel = pestanaBase();
        panel.add(envolverMapa(mapaEnMapa, "Mapa de ubicaciones", null), BorderLayout.CENTER);

        JPanel form = Tema.tarjeta(new GridBagLayout());
        int y = 0;
        y = tituloForm(form, y, "Agregar ubicación");
        y = filaForm(form, y, "Nombre", txtNuevaUbicacion);
        JButton btnUbicacion = Tema.botonSecundario("Agregar ubicación");
        btnUbicacion.addActionListener(e -> agregarUbicacion());
        y = filaAncha(form, y, btnUbicacion, 6);
        y = tituloForm(form, y, "Agregar camino");
        y = filaForm(form, y, "Origen", cmbOrigen);
        y = filaForm(form, y, "Destino", cmbDestino);
        y = filaForm(form, y, "Distancia (km)", spnDistancia);
        JButton btnCamino = Tema.botonPrincipal("Agregar camino");
        btnCamino.addActionListener(e -> agregarCamino());
        y = filaAncha(form, y, btnCamino, 10);
        y = tituloForm(form, y, "Leyenda");
        y = filaAncha(form, y, leyenda(Tema.DORADO, "Tienda y ruta de entrega"), 2);
        y = filaAncha(form, y, leyenda(Tema.VERDE, "Ubicación conectada"), 2);
        y = filaAncha(form, y, leyenda(Tema.ROJO, "Sin camino hacia la tienda"), 2);
        relleno(form, y);
        panel.add(form, BorderLayout.EAST);
        return panel;
    }

    private void agregarUbicacion() {
        String ubicacion = Cliente.normalizarUbicacion(txtNuevaUbicacion.getText());
        if (ubicacion.isEmpty()) {
            error("Escriba el nombre de la ubicación.");
            return;
        }
        if (mapa.existeVertice(ubicacion)) {
            error("La ubicación \"" + ubicacion + "\" ya existe en el mapa.");
            return;
        }
        mapa.agregarVertice(ubicacion);
        txtNuevaUbicacion.setText("");
        refrescarTodo();
        info("Ubicación \"" + ubicacion + "\" agregada. Quedará desconectada hasta que se le agregue un camino.");
    }

    private void agregarCamino() {
        String origen = (String) cmbOrigen.getSelectedItem();
        String destino = (String) cmbDestino.getSelectedItem();
        if (origen == null || destino == null) {
            error("Se necesitan al menos dos ubicaciones en el mapa.");
            return;
        }
        if (origen.equals(destino)) {
            error("El origen y el destino deben ser ubicaciones distintas.");
            return;
        }
        if (mapa.existeArista(origen, destino)) {
            error("Ya existe un camino entre " + origen + " y " + destino + ".");
            return;
        }
        int distancia = (Integer) spnDistancia.getValue();
        mapa.agregarArista(origen, destino, distancia);
        refrescarTodo();
        info("Camino " + origen + " - " + destino + " (" + distancia + " km) agregado correctamente.");
    }

    // ---------------------------------------------------------------- Pestaña Atención

    private JPanel crearPestanaAtencion() {
        JPanel panel = pestanaBase();
        panel.add(envolverMapa(mapaEnAtencion, "Mapa de entregas", lblRuta), BorderLayout.CENTER);

        JPanel lateral = new JPanel(new BorderLayout(0, 12));
        lateral.setOpaque(false);
        lateral.setPreferredSize(new Dimension(380, 0));
        colaEnAtencion.setPreferredSize(new Dimension(380, 190));
        lateral.add(colaEnAtencion, BorderLayout.NORTH);

        JPanel factura = new JPanel(new BorderLayout());
        factura.setBackground(Tema.FONDO_2);
        factura.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 4, 1, 1, Tema.DORADO), new EmptyBorder(12, 14, 12, 14)));
        lblFactura.setVerticalAlignment(SwingConstants.TOP);
        lblFactura.setForeground(Tema.TEXTO);
        lblFactura.setFont(Tema.FUENTE);
        mostrarFacturaVacia();
        JScrollPane scrollFactura = new JScrollPane(lblFactura);
        scrollFactura.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollFactura.setBorder(null);
        scrollFactura.getViewport().setBackground(Tema.FONDO_2);
        factura.add(scrollFactura, BorderLayout.CENTER);
        lateral.add(factura, BorderLayout.CENTER);

        JButton btnAtender = Tema.botonPrincipal("Atender siguiente cliente");
        btnAtender.setPreferredSize(new Dimension(380, 46));
        btnAtender.addActionListener(e -> atenderSiguiente());
        lateral.add(btnAtender, BorderLayout.SOUTH);

        panel.add(lateral, BorderLayout.EAST);
        return panel;
    }

    private void atenderSiguiente() {
        Cliente siguiente = tienda.getColaClientes().verSiguiente();
        if (siguiente == null) {
            info("No hay clientes en espera.");
            return;
        }
        // Igual que Tienda.atenderSiguiente(): no se atiende a un cliente cuya ubicación está desconectada
        if (!mapa.estaConectado(tienda.getUbicacion(), siguiente.getUbicacion())) {
            int respuesta = JOptionPane.showConfirmDialog(this,
                    "No se puede atender a " + siguiente.getNombre() + ": su ubicación (" + siguiente.getUbicacion()
                            + ") no está conectada con la tienda (" + tienda.getUbicacion() + ").\n"
                            + "¿Desea conectar esa ubicación ahora?",
                    "Ubicación desconectada", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (respuesta != JOptionPane.YES_OPTION) {
                return;
            }
            Object[] conexion = pedirConexion(siguiente.getUbicacion());
            if (conexion == null) {
                return;
            }
            mapa.agregarArista(siguiente.getUbicacion(), (String) conexion[0], (Integer) conexion[1]);
            if (!mapa.estaConectado(tienda.getUbicacion(), siguiente.getUbicacion())) {
                refrescarTodo();
                error("La ubicación elegida tampoco tiene camino hacia la tienda; el cliente sigue en la cola.");
                return;
            }
        }
        Ruta ruta = mapa.calcularRuta(tienda.getUbicacion(), siguiente.getUbicacion());
        tienda.getColaClientes().atender();
        mostrarFactura(siguiente, ruta);
        mapaEnAtencion.setRutaResaltada(ruta.getCamino());
        lblRuta.setText("Ruta más corta: " + ruta.getDistancia() + " km");
        refrescarTodo();
    }

    private void mostrarFacturaVacia() {
        lblFactura.setText("<html><div style='width:250px; color:#9aa8c6'>Factura<br><br>"
                + "Presione «Atender siguiente cliente» para procesar el carrito del cliente con mayor prioridad "
                + "y ver su ruta de entrega más corta.</div></html>");
    }

    // Arma la factura recorriendo el carrito (ListaProductos) del cliente atendido
    private void mostrarFactura(Cliente cliente, Ruta ruta) {
        StringBuilder html = new StringBuilder("<html><div style='width:250px'>");
        html.append("<div style='color:#f7c873'>Factura</div>");
        html.append("<div style='font-size:13px; margin-top:4px'><b>").append(escapar(cliente.getNombre())).append("</b> · ")
                .append(cliente.getTipo()).append(" · ").append(escapar(cliente.getUbicacion())).append("</div>");
        html.append("<table width='100%' style='margin-top:8px; color:#c3cde3'>");
        double total = 0;
        Nodo actual = cliente.getCarrito().getPrimero();
        while (actual != null) {
            Producto p = actual.getDato();
            html.append("<tr><td>").append(escapar(p.getNombre())).append(" × ").append(p.getCantidad())
                    .append("</td><td align='right'>").append(colones(p.getCostoTotal())).append("</td></tr>");
            total += p.getCostoTotal();
            actual = actual.getSiguiente();
        }
        html.append("</table><hr style='color:#24345e'>");
        html.append("<table width='100%'><tr><td><b>Total</b></td><td align='right'><b>").append(colones(total))
                .append("</b></td></tr></table>");
        html.append("<div style='color:#9aa8c6; margin-top:8px'>Ruta de entrega:<br>")
                .append(escapar(String.join(" → ", ruta.getCamino()))).append("<br>Distancia: ")
                .append(ruta.getDistancia()).append(" km</div>");
        html.append("</div></html>");
        lblFactura.setText(html.toString());
    }

    // ---------------------------------------------------------------- Conexión de ubicaciones

    /**
     * Pide una ubicación existente y una distancia para conectar la ubicación indicada.
     * Excluye la propia ubicación y las que ya tienen un camino directo con ella.
     * @return {ubicación destino, distancia} o null si se cancela
     */
    private Object[] pedirConexion(String ubicacion) {
        List<String> opciones = new ArrayList<>();
        for (String u : mapa.getUbicaciones()) {
            if (!u.equals(ubicacion) && !mapa.existeArista(ubicacion, u)) {
                opciones.add(u);
            }
        }
        if (opciones.isEmpty()) {
            error("No hay ubicaciones disponibles para conectar.");
            return null;
        }
        Collections.sort(opciones);
        JComboBox<String> cmb = new JComboBox<>(opciones.toArray(new String[0]));
        JSpinner spn = new JSpinner(new SpinnerNumberModel(1, 1, 10000, 1));
        JPanel panel = new JPanel(new GridLayout(4, 1, 4, 4));
        panel.add(new JLabel("Conectar \"" + ubicacion + "\" con:"));
        panel.add(cmb);
        panel.add(new JLabel("Distancia (km):"));
        panel.add(spn);
        int respuesta = JOptionPane.showConfirmDialog(this, panel, "Agregar camino",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (respuesta != JOptionPane.OK_OPTION) {
            return null;
        }
        return new Object[]{cmb.getSelectedItem(), spn.getValue()};
    }

    // ---------------------------------------------------------------- Actualización de la vista

    // Vuelve a leer las estructuras de datos y actualiza todas las pestañas
    private void refrescarTodo() {
        // Inventario: recorrido inorden del árbol desde la raíz
        modeloInventario.setRowCount(0);
        List<Producto> productos = new ArrayList<>();
        recorrerInorden(tienda.getInventario().getRaiz(), productos);
        for (Producto p : productos) {
            modeloInventario.addRow(new Object[]{p.getNombre(), colones(p.getPrecio()), p.getCategoria(),
                    p.getFechaVencimiento() == null ? "No aplica" : p.getFechaVencimiento().toString(), p.getCantidad()});
        }

        // Productos disponibles para el carrito
        Object productoElegido = cmbCliProducto.getSelectedItem();
        cmbCliProducto.removeAllItems();
        for (Producto p : productos) {
            cmbCliProducto.addItem(p.getNombre());
        }
        if (productoElegido != null) cmbCliProducto.setSelectedItem(productoElegido);

        // Carrito del cliente en curso
        modeloCarrito.setRowCount(0);
        double total = 0;
        if (clienteEnCurso != null) {
            Nodo actual = clienteEnCurso.getCarrito().getPrimero();
            while (actual != null) {
                Producto p = actual.getDato();
                modeloCarrito.addRow(new Object[]{p.getNombre(), p.getCantidad(), colones(p.getCostoTotal())});
                total += p.getCostoTotal();
                actual = actual.getSiguiente();
            }
        }
        lblTotalCarrito.setText("Total: " + colones(total));

        // Ubicaciones en los selectores
        List<String> ubicaciones = mapa.getUbicaciones();
        Collections.sort(ubicaciones);
        String textoCliente = textoUbicacionCliente();
        actualizarCombo(cmbCliUbicacion, ubicaciones);
        cmbCliUbicacion.getEditor().setItem(textoCliente);
        actualizarCombo(cmbOrigen, ubicaciones);
        actualizarCombo(cmbDestino, ubicaciones);

        colaEnClientes.refrescar();
        colaEnAtencion.refrescar();
        mapaEnMapa.repaint();
        mapaEnAtencion.repaint();
        lblResumen.setText("Ubicación: " + tienda.getUbicacion() + "   ·   " + productos.size() + " productos   ·   "
                + tienda.getColaClientes().getTamano() + " clientes en cola   ·   " + ubicaciones.size() + " ubicaciones");
    }

    private void recorrerInorden(Nodo nodo, List<Producto> productos) {
        if (nodo == null) return;
        recorrerInorden(nodo.getIzquierdo(), productos);
        productos.add(nodo.getDato());
        recorrerInorden(nodo.getDerecho(), productos);
    }

    private void actualizarCombo(JComboBox<String> combo, List<String> valores) {
        Object elegido = combo.getSelectedItem();
        combo.removeAllItems();
        for (String v : valores) combo.addItem(v);
        if (elegido != null && valores.contains(elegido)) combo.setSelectedItem(elegido);
    }

    // ---------------------------------------------------------------- Utilidades de construcción

    private static DefaultTableModel modeloNoEditable(String... columnas) {
        return new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
    }

    private static JPanel pestanaBase() {
        JPanel panel = new JPanel(new BorderLayout(14, 14));
        panel.setBackground(Tema.FONDO);
        panel.setBorder(new EmptyBorder(14, 14, 14, 14));
        return panel;
    }

    private static void estilizarTabla(JTable tabla) {
        tabla.setRowHeight(30);
        tabla.setShowGrid(false);
        tabla.setIntercellSpacing(new Dimension(0, 0));
        tabla.setFillsViewportHeight(true);
        tabla.getTableHeader().setReorderingAllowed(false);
        tabla.setFont(Tema.FUENTE);
        // Fila seleccionada: fondo azul con el texto claro (Nimbus lo oscurece por defecto)
        tabla.setSelectionBackground(new Color(0x2c4a86));
        tabla.setSelectionForeground(Tema.TEXTO);
        // Encabezado de columnas con los colores del tema
        tabla.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object valor, boolean sel, boolean foco, int fila, int col) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(t, valor, false, false, fila, col);
                label.setBackground(Tema.FONDO_2);
                label.setForeground(Tema.TEXTO_SUAVE);
                label.setFont(Tema.FUENTE_PEQUENA);
                label.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, Tema.LINEA), new EmptyBorder(6, 8, 6, 8)));
                return label;
            }
        });
    }

    private static JScrollPane scrollOscuro(JComponent componente) {
        JScrollPane scroll = new JScrollPane(componente);
        scroll.setBorder(BorderFactory.createLineBorder(Tema.LINEA));
        scroll.getViewport().setBackground(Tema.FONDO_3);
        return scroll;
    }

    private static JPanel envolverMapa(PanelMapa panelMapa, String titulo, JLabel derecha) {
        JPanel tarjeta = Tema.tarjeta(new BorderLayout(0, 6));
        JPanel cabecera = new JPanel(new BorderLayout());
        cabecera.setOpaque(false);
        cabecera.add(Tema.etiqueta(titulo, Tema.TEXTO_SUAVE, Tema.FUENTE_PEQUENA), BorderLayout.WEST);
        if (derecha != null) cabecera.add(derecha, BorderLayout.EAST);
        tarjeta.add(cabecera, BorderLayout.NORTH);
        tarjeta.add(panelMapa, BorderLayout.CENTER);
        return tarjeta;
    }

    private static int tituloForm(JPanel form, int y, String texto) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0; c.gridy = y; c.gridwidth = 2; c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(y == 0 ? 0 : 16, 0, 6, 0);
        form.add(Tema.etiqueta(texto, Tema.DORADO, Tema.FUENTE_NEGRITA), c);
        return y + 1;
    }

    private static int filaForm(JPanel form, int y, String etiqueta, JComponent campo) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0; c.gridy = y; c.anchor = GridBagConstraints.WEST; c.insets = new Insets(4, 0, 4, 10);
        form.add(Tema.etiqueta(etiqueta, Tema.TEXTO_SUAVE, Tema.FUENTE_PEQUENA), c);
        c.gridx = 1; c.fill = GridBagConstraints.HORIZONTAL; c.weightx = 1; c.insets = new Insets(4, 0, 4, 0);
        campo.setPreferredSize(new Dimension(190, 30));
        form.add(campo, c);
        return y + 1;
    }

    private static int filaAncha(JPanel form, int y, JComponent componente, int arriba) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0; c.gridy = y; c.gridwidth = 2; c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(arriba, 0, 2, 0);
        form.add(componente, c);
        return y + 1;
    }

    private static void relleno(JPanel form, int y) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0; c.gridy = y; c.weighty = 1;
        form.add(Box.createVerticalGlue(), c);
    }

    private static JLabel leyenda(Color color, String texto) {
        JLabel label = Tema.etiqueta("●  " + texto, Tema.TEXTO_SUAVE, Tema.FUENTE_PEQUENA);
        label.setText("<html><span style='color:#" + String.format("%06x", color.getRGB() & 0xffffff) + "'>●</span>&nbsp;&nbsp;" + texto + "</html>");
        return label;
    }

    private static String colones(double monto) {
        return "₡" + String.format("%,.0f", monto);
    }

    private static String escapar(String texto) {
        return texto.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private void info(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Información", JOptionPane.INFORMATION_MESSAGE);
    }

    private void error(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Atención", JOptionPane.WARNING_MESSAGE);
    }
}
