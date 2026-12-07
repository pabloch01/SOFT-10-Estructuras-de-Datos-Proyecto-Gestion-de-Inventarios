import java.util.List;

// Resultado del algoritmo de Dijkstra: camino más corto (de la Tienda al Cliente) y su distancia total
public class Ruta {

    // Atributos
    private final List<String> camino;
    private final int distancia;

    // Constructor
    public Ruta(List<String> camino, int distancia) {
        this.camino = camino;
        this.distancia = distancia;
    }

    // Getters
    public List<String> getCamino() {
        return camino;
    }

    public int getDistancia() {
        return distancia;
    }

    @Override
    public String toString() {
        return String.join(" -> ", camino) + " | Distancia: " + distancia;
    }
}
