# SOFT-10 Estructuras-de-Datos - Proyecto-Gestion de Inventarios
Repositorio creado con el fin de desarrollar el proyecto de la aplicación de gestión de inventarios del curso SOFT-10 Estructuras de Datos.

&emsp;**Integrantes del proyecto**  
Santiago Abril Madrigal  
Leonardo David Arrieta Jimenez  
Pablo Andres Chinchilla Moya  
Naith Akari Perez Miranda

&emsp;**Estructura de branches del repositorio**  
├── primer-avance\
│ &emsp; └──PrimerAvance/\
├── segundo-avance\
│ &emsp; └──SegundoAvance/\
├── avance-final\
│ &emsp; └──AvanceFinal/\
└── main\
&emsp; &emsp; └──SistemaGestionInventarios/

&emsp;**Versiones del proyecto final**  
El proyecto final se encuentra en dos branches:

- **`main` → `SistemaGestionInventarios/`**: versión final con **interfaz gráfica** (Java Swing). Incluye el código del avance final, dos métodos de consulta nuevos (`ColaClientes.getClientes()` y `Grafo.getVecinos()`) y las clases `VentanaPrincipal`, `PanelMapa`, `PanelCola` y `Tema`, con las pestañas Inventario, Clientes, Mapa y Atención. Esta versión conserva también el menú de consola.
- **`avance-final` → `AvanceFinal/`**: versión original del avance final, **sin interfaz gráfica**, que funciona únicamente con el menú de consola.

&emsp;**Cómo ejecutar la versión de `main`**  
Desde la carpeta `SistemaGestionInventarios` (requiere Java 21 o superior):

```
javac -d bin src/*.java
java -cp bin VentanaPrincipal   # interfaz gráfica
java -cp bin Main               # menú de consola
```

En VS Code basta con abrir `src/VentanaPrincipal.java` (o `src/Main.java`) y presionar **Run**.
