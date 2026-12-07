import java.awt.*;
import java.awt.geom.Point2D;
import java.util.*;
import java.util.List;
import javax.swing.*;

/**
 * Dibuja el Grafo de ubicaciones: vértices como círculos, aristas como líneas con su distancia
 * y, si se indica, la ruta más corta resaltada en dorado.
 * Las posiciones se guardan normalizadas (0 a 1) en un mapa compartido entre todos los paneles,
 * para que una ubicación aparezca en el mismo lugar en cada pestaña.
 */
public class PanelMapa extends JPanel {

    private static final long serialVersionUID = 1L;

    // Posiciones fijas de las ubicaciones del mapa precargado
    private static final Map<String, Point2D.Double> POSICIONES_BASE = new HashMap<>();
    static {
        POSICIONES_BASE.put("San Pedro", new Point2D.Double(0.50, 0.58));
        POSICIONES_BASE.put("Barrio Escalante", new Point2D.Double(0.42, 0.33));
        POSICIONES_BASE.put("Guadalupe", new Point2D.Double(0.66, 0.18));
        POSICIONES_BASE.put("Moravia", new Point2D.Double(0.88, 0.38));
        POSICIONES_BASE.put("Curridabat", new Point2D.Double(0.76, 0.82));
        POSICIONES_BASE.put("Zapote", new Point2D.Double(0.34, 0.86));
        POSICIONES_BASE.put("Centro", new Point2D.Double(0.17, 0.50));
        POSICIONES_BASE.put("Sabana", new Point2D.Double(0.11, 0.16));
    }

    private final Tienda tienda;
    private final Map<String, Point2D.Double> posiciones;
    private List<String> rutaResaltada = new ArrayList<>();

    public PanelMapa(Tienda tienda, Map<String, Point2D.Double> posiciones) {
        this.tienda = tienda;
        this.posiciones = posiciones;
        setBackground(Tema.FONDO_2);
        setPreferredSize(new Dimension(560, 420));
    }

    // Ruta que se dibuja resaltada (lista vacía para no resaltar ninguna)
    public void setRutaResaltada(List<String> camino) {
        rutaResaltada = (camino == null) ? new ArrayList<>() : new ArrayList<>(camino);
        repaint();
    }

    // Asigna posición a las ubicaciones nuevas: la casilla libre más alejada de las ubicaciones existentes
    private void asignarPosiciones(List<String> ubicaciones) {
        // Primero las ubicaciones del mapa base, para que las nuevas se acomoden lejos de ellas
        for (String ubicacion : ubicaciones) {
            if (!posiciones.containsKey(ubicacion) && POSICIONES_BASE.containsKey(ubicacion)) {
                posiciones.put(ubicacion, POSICIONES_BASE.get(ubicacion));
            }
        }
        for (String ubicacion : ubicaciones) {
            if (posiciones.containsKey(ubicacion)) {
                continue;
            }
            Point2D.Double mejor = new Point2D.Double(0.5, 0.5);
            double mejorDistancia = -1;
            for (int i = 0; i <= 8; i++) {
                for (int j = 0; j <= 6; j++) {
                    Point2D.Double candidato = new Point2D.Double(0.08 + i * 0.105, 0.10 + j * 0.13);
                    double minima = Double.MAX_VALUE;
                    for (Point2D.Double p : posiciones.values()) {
                        minima = Math.min(minima, candidato.distance(p));
                    }
                    if (minima > mejorDistancia) {
                        mejorDistancia = minima;
                        mejor = candidato;
                    }
                }
            }
            posiciones.put(ubicacion, mejor);
        }
    }

    // Convierte una posición normalizada a pixeles dentro del panel
    private Point aPixeles(Point2D.Double p) {
        int margenX = 70, margenY = 36;
        int x = margenX + (int) (p.x * (getWidth() - 2 * margenX));
        int y = margenY + (int) (p.y * (getHeight() - 2 * margenY));
        return new Point(x, y);
    }

    private static String clavePar(String a, String b) {
        return (a.compareTo(b) < 0) ? a + "|" + b : b + "|" + a;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        Grafo mapa = tienda.getMapa();
        List<String> ubicaciones = mapa.getUbicaciones();
        Collections.sort(ubicaciones);
        asignarPosiciones(ubicaciones);

        // Distancias desde la tienda con el Dijkstra del profesor: sirve para marcar las ubicaciones desconectadas
        Map<String, Integer> distancias = new HashMap<>();
        Map<String, String> predecesores = new HashMap<>();
        mapa.algoritmoDijkstra(tienda.getUbicacion(), distancias, predecesores);

        // Pares de la ruta resaltada
        Set<String> paresRuta = new HashSet<>();
        for (int i = 0; i + 1 < rutaResaltada.size(); i++) {
            paresRuta.add(clavePar(rutaResaltada.get(i), rutaResaltada.get(i + 1)));
        }

        // Aristas: cada par se dibuja una sola vez; primero las normales y encima las de la ruta
        List<String[]> aristas = new ArrayList<>();
        for (String origen : ubicaciones) {
            for (Arista arista : mapa.getVecinos(origen)) {
                if (origen.compareTo(arista.getDestino()) < 0) {
                    aristas.add(new String[]{origen, arista.getDestino(), String.valueOf(arista.getPeso())});
                }
            }
        }
        for (int pasada = 0; pasada < 2; pasada++) {
            for (String[] a : aristas) {
                boolean enRuta = paresRuta.contains(clavePar(a[0], a[1]));
                if (enRuta != (pasada == 1)) {
                    continue;
                }
                Point p1 = aPixeles(posiciones.get(a[0]));
                Point p2 = aPixeles(posiciones.get(a[1]));
                g2.setStroke(new BasicStroke(enRuta ? 4.5f : 2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.setColor(enRuta ? Tema.DORADO : Tema.LINEA_GRAFO);
                g2.drawLine(p1.x, p1.y, p2.x, p2.y);
                dibujarPeso(g2, a[2], (p1.x + p2.x) / 2, (p1.y + p2.y) / 2, enRuta);
            }
        }

        // Vértices
        String destino = rutaResaltada.isEmpty() ? null : rutaResaltada.get(rutaResaltada.size() - 1);
        for (String ubicacion : ubicaciones) {
            Point p = aPixeles(posiciones.get(ubicacion));
            boolean esTienda = ubicacion.equals(tienda.getUbicacion());
            boolean conectada = distancias.getOrDefault(ubicacion, Integer.MAX_VALUE) != Integer.MAX_VALUE;
            int radio = esTienda ? 14 : 9;
            Color relleno;
            if (esTienda || rutaResaltada.contains(ubicacion)) relleno = Tema.DORADO;
            else if (!conectada) relleno = Tema.ROJO;
            else relleno = Tema.VERDE;
            if (ubicacion.equals(destino) && !esTienda) {
                relleno = Tema.NARANJA;
                radio = 11;
                g2.setColor(Tema.DORADO);
                g2.fillOval(p.x - radio - 3, p.y - radio - 3, 2 * radio + 6, 2 * radio + 6);
            }
            g2.setColor(relleno);
            g2.fillOval(p.x - radio, p.y - radio, 2 * radio, 2 * radio);

            String texto = esTienda ? ubicacion + " (tienda)" : ubicacion;
            g2.setFont(esTienda ? Tema.FUENTE_NEGRITA : Tema.FUENTE_PEQUENA);
            g2.setColor(conectada || esTienda ? Tema.TEXTO : Tema.ROJO);
            g2.drawString(texto, p.x + radio + 6, p.y - radio + 2);
        }

        if (ubicaciones.isEmpty()) {
            g2.setColor(Tema.TEXTO_SUAVE);
            g2.drawString("El mapa no tiene ubicaciones.", 20, 30);
        }
        g2.dispose();
    }

    // Distancia de una arista en una pequeña etiqueta sobre la línea
    private void dibujarPeso(Graphics2D g2, String peso, int x, int y, boolean enRuta) {
        g2.setFont(Tema.FUENTE_PEQUENA);
        FontMetrics fm = g2.getFontMetrics();
        int ancho = fm.stringWidth(peso) + 10;
        int alto = fm.getHeight();
        g2.setColor(Tema.FONDO_2);
        g2.fillRoundRect(x - ancho / 2, y - alto / 2, ancho, alto, 8, 8);
        g2.setColor(enRuta ? Tema.DORADO : Tema.TEXTO_SUAVE);
        g2.drawString(peso, x - fm.stringWidth(peso) / 2, y + fm.getAscent() / 2 - 2);
    }
}
