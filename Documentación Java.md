## Requisitos y Ejecución del Módulo Java (Etapa 4)

Para compilar y ejecutar la interfaz gráfica, es necesario tener configurado el entorno de Java y la librería Gson (utilizada para el patrón Adapter de lectura de JSON).

### 1. Instalar el JDK
Asegúrese de tener instalado Java (JDK 17 o superior) y configurado en las variables de entorno (PATH).

### 2. Configurar la librería Gson
El proyecto utiliza Gson para procesar los archivos JSON de Prolog. La librería ya se encuentra en la carpeta `/lib` del repositorio. 

Para que VS Code o su IDE la reconozca, asegúrese de que el archivo `settings.json` de su workspace tenga la siguiente configuración:
```json
"java.project.referencedLibraries": [
    "lib/**/*.jar"
]