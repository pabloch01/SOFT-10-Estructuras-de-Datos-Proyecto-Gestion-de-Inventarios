import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;

/**
 * Muestra la ColaClientes como una lista de tarjetas, del frente al final.
 * Marca al cliente que se atenderá a continuación y a los que tienen la ubicación desconectada de la tienda.
 */
public class PanelCola extends JPanel {

    private static final long serialVersionUID = 1L;

    private final Tienda tienda;
    private final JPanel lista = new JPanel();

    public PanelCola(Tienda tienda) {
        this.tienda = tienda;
        setLayout(new BorderLayout(0, 8));
        setBackground(Tema.FONDO_2);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Tema.LINEA, 1, true), new EmptyBorder(10, 12, 10, 12)));
        add(Tema.etiqueta("Cola de clientes (frente → final)", Tema.TEXTO_SUAVE, Tema.FUENTE_PEQUENA), BorderLayout.NORTH);
        lista.setLayout(new BoxLayout(lista, BoxLayout.Y_AXIS));
        lista.setBackground(Tema.FONDO_2);
        JScrollPane scroll = new JScrollPane(lista);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(Tema.FONDO_2);
        add(scroll, BorderLayout.CENTER);
        refrescar();
    }

    // Vuelve a construir las tarjetas a partir del estado actual de la cola
    public void refrescar() {
        lista.removeAll();
        List<Cliente> clientes = tienda.getColaClientes().getClientes();
        Cliente siguiente = tienda.getColaClientes().verSiguiente();

        if (clientes.isEmpty()) {
            lista.add(Tema.etiqueta("No hay clientes en espera.", Tema.TEXTO_SUAVE, Tema.FUENTE));
        }
        for (Cliente cliente : clientes) {
            boolean conectado = tienda.getMapa().estaConectado(tienda.getUbicacion(), cliente.getUbicacion());
            JPanel fila = new JPanel(new BorderLayout());
            fila.setBackground(Tema.FONDO_2);
            fila.setBorder(BorderFactory.createCompoundBorder(
                    new MatteBorder(0, 0, 1, 0, Tema.LINEA), new EmptyBorder(6, 0, 6, 0)));
            fila.setAlignmentX(Component.LEFT_ALIGNMENT);
            fila.setMaximumSize(new Dimension(Integer.MAX_VALUE, 54));

            String nombre = cliente.getNombre() + (cliente == siguiente ? "  ← siguiente" : "");
            JLabel lblNombre = Tema.etiqueta(nombre, Tema.TEXTO, cliente == siguiente ? Tema.FUENTE_NEGRITA : Tema.FUENTE);
            JLabel lblUbicacion = Tema.etiqueta(cliente.getUbicacion() + (conectado ? "" : " · sin conexión"),
                    conectado ? Tema.TEXTO_SUAVE : Tema.ROJO, Tema.FUENTE_PEQUENA);
            JPanel textos = new JPanel(new GridLayout(2, 1));
            textos.setOpaque(false);
            textos.add(lblNombre);
            textos.add(lblUbicacion);

            JLabel lblTipo = Tema.etiqueta(cliente.getTipo(), Tema.colorPrioridad(cliente.getPrioridad()), Tema.FUENTE_PEQUENA);
            fila.add(textos, BorderLayout.CENTER);
            fila.add(lblTipo, BorderLayout.EAST);
            lista.add(fila);
        }
        lista.revalidate();
        lista.repaint();
    }
}
