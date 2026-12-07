import java.util.*;

public class Grafo {

    // Atributos
    private final Map<String, List<Arista>> listaAdyacencia;

    // Métodos
    // Constructor
    public Grafo() {
        listaAdyacencia = new HashMap<>();
    }

    public void agregarVertice(String nuevaVertice) {
        listaAdyacencia.putIfAbsent(nuevaVertice, new ArrayList<>());
    }

    public void agregarArista(String origen, String nuevoDestino, int pesoArista) {
        agregarVertice(origen); // El algoritmo se asegura de agregar los vértices si son nuevos
        agregarVertice(nuevoDestino);
        // El algoritmo agrega la arista a ambos vértices involucrados
        listaAdyacencia.get(origen).add(new Arista(nuevoDestino, pesoArista));
        listaAdyacencia.get(nuevoDestino).add(new Arista(origen, pesoArista));
    }

    public void mostrarGrafo() {
        for (Map.Entry<String, List<Arista>> entry : listaAdyacencia.entrySet()) {
            System.out.print(entry.getKey() + " -> ");
            for (Arista arista : entry.getValue()) {
                System.out.print("(" + arista.getDestino() + "," + arista.getPeso() + ") ");
            }
            System.out.println();
        }
    }

    public void algoritmoDijkstra(String inicio,
                                  Map<String, Integer> distancias,
                                  Map<String, String> predecesores) {
        // Se inicializa una cola de prioridad (funcionalidad min-heap) para explorar los vértices
        PriorityQueue<Vertice> colaVertices = new PriorityQueue<>(Comparator.comparingInt(Vertice::getDistancia));

        // Inicialización
        for (String vertice : listaAdyacencia.keySet()) {
            distancias.put(vertice, Integer.MAX_VALUE);  // Inicialmente, todas las distancias son infinitas por defecto
            predecesores.put(vertice, null);
        }

        distancias.put(inicio, 0);  // La distancia al vértice de inicio es 0 por defecto
        colaVertices.add(new Vertice(inicio, 0));

        while (!colaVertices.isEmpty()) {
            Vertice v = colaVertices.poll();
            String verticeActual = v.getNombre();

            // Explorar todos los vecinos
            for (Arista arista : listaAdyacencia.get(verticeActual)) {
                String vecino = arista.getDestino();
                int nuevaDistancia = distancias.get(verticeActual) + arista.getPeso();

                if (nuevaDistancia < distancias.get(vecino)) {
                    distancias.put(vecino, nuevaDistancia);
                    predecesores.put(vecino, verticeActual);
                    colaVertices.add(new Vertice(vecino, nuevaDistancia));
                }
            }
        }
    }

    public List<String> reconstruirCamino(String inicio, String destino, Map<String, String> predecesores) {
        List<String> camino = new ArrayList<>();

        for (String verticeActual = destino; verticeActual != null; verticeActual = predecesores.get(verticeActual)) {
            camino.add(verticeActual);
        }

        Collections.reverse(camino);
        if (camino.getFirst().equals(inicio)) {
            return camino;
        }

        return new ArrayList<>();
    }

    // Verifica si una ubicación ya existe como vértice del mapa
    public boolean existeVertice(String ubicacion) {
        if (ubicacion == null) {
            return false;
        }
        return listaAdyacencia.containsKey(ubicacion);
    }

    // Verifica si ya existe una arista entre dos ubicaciones (evita duplicarlas)
    public boolean existeArista(String origen, String destino) {
        if (!existeVertice(origen) || !existeVertice(destino)) {
            return false;
        }

        for (Arista arista : listaAdyacencia.get(origen)) {
            if (arista.getDestino().equals(destino)) {
                return true;
            }
        }
        return false;
    }

    // Indica si existe algún camino entre dos ubicaciones, reutilizando Dijkstra y la reconstrucción del camino
    public boolean estaConectado(String origen, String destino) {
        if (!existeVertice(origen) || !existeVertice(destino)) {
            return false;
        }

        Map<String, Integer> distancias = new HashMap<>();
        Map<String, String> predecesores = new HashMap<>();

        algoritmoDijkstra(origen, distancias, predecesores);
        List<String> camino = reconstruirCamino(origen, destino, predecesores);

        return !camino.isEmpty();
    }

    // Retorna la lista de ubicaciones (vértices) registradas en el mapa
    public List<String> getUbicaciones() {
        return new ArrayList<>(listaAdyacencia.keySet());
    }

    // Retorna una copia de las aristas de una ubicación (lista vacía si no existe); la usa la interfaz gráfica para dibujar el mapa
    public List<Arista> getVecinos(String ubicacion) {
        if (!existeVertice(ubicacion)) {
            return new ArrayList<>();
        }
        return new ArrayList<>(listaAdyacencia.get(ubicacion));
    }

    // Calcula la ruta más corta entre dos ubicaciones; retorna null si alguna no existe o si no hay camino
    public Ruta calcularRuta(String origen, String destino) {
        if (!existeVertice(origen) || !existeVertice(destino)) {
            return null;
        }

        Map<String, Integer> distancias = new HashMap<>();
        Map<String, String> predecesores = new HashMap<>();
        algoritmoDijkstra(origen, distancias, predecesores);

        List<String> camino = reconstruirCamino(origen, destino, predecesores);
        if (camino.isEmpty()) {
            return null;
        }

        return new Ruta(camino, distancias.get(destino));
    }
}
