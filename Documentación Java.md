# Documentación del Módulo Java (Etapa 4)

## 1. Arquitectura General del Módulo

El sistema completo se construye de forma incremental (C -> Racket -> Prolog -> Java). El módulo de Java actúa como el **integrador final**. No genera combinaciones ni evalúa reglas académicas (eso lo hacen las etapas previas); su función es leer los resultados, presentarlos mediante una interfaz gráfica amigable y permitir al usuario explorar y visualizar los horarios.

El código está organizado por paquetes para mantener la cohesión y el bajo acoplamiento:

```text
Paradigmasproyect/
├── lib/
│   └── gson-2.10.1.jar        (Librería externa para leer JSON, compartida en la raíz)
├── java/
│   ├── modelo/
│   │   ├── BloqueHorario.java (Representa un bloque de tiempo: día, hora inicio, hora fin)
│   │   ├── CombinacionHorario.java (Clase abstracta base + subclases Valida y Rechazada)
│   │   ├── Curso.java         (Entidad del curso: código, nombre, etc.)
│   │   ├── Grupo.java         (Agrupa un Curso, número de grupo y sus bloques horarios)
│   │   └── LectorProlog.java  (Adaptador de datos - Patrón Adapter)
│   ├── vista/
│   │   └── VentanaPrincipal.java (Interfaz Gráfica de Usuario en Swing)
│   └── main.java              (Punto de entrada del programa)
├── c/                         (Módulo C)
├── racket/                    (Módulo Racket)
├── Prolog/                    (Módulo Prolog)
└── Documentación Java.md

### Requisitos y Ejecución del Módulo Java (Etapa 4)

Para compilar y ejecutar la interfaz gráfica, es necesario tener configurado el entorno de Java y la librería Gson (utilizada para el patrón Adapter de lectura de JSON).

### Instalar el JDK
Asegúrese de tener instalado Java (JDK 17 o superior) y configurado en las variables de entorno (PATH).

### Configurar la librería Gson
El proyecto utiliza Gson para procesar los archivos JSON de Prolog. La librería ya se encuentra en la carpeta `/lib` del repositorio. 

Para que VS Code o su IDE la reconozca, asegúrese de que el archivo `settings.json` de su workspace tenga la siguiente configuración:
```json
"java.project.referencedLibraries": [
    "lib/**/*.jar"
]


##  Control de Versiones (Archivos Ignorados)

Dado que la carpeta out/ y los archivos .class son generados automáticamente por el compilador y varían según el sistema operativo, no deben ser subidos al repositorio. El archivo .gitignore en la raíz del proyecto ya incluye las reglas para ignorar estos archivos (*.class y out/).


###  Compilar y Ejecutar
Para mantener el proyecto limpio, no se deben generar los archivos .class (bytecode) mezclados con el código fuente. Por ello, utilizamos el parámetro -d out para indicarle a Java que guarde todos los archivos compilados dentro de la carpeta out/.

Dado que la carpeta lib/ (con Gson) está un nivel arriba de java/, desde la terminal ubíquese en la carpeta java/ y ejecute los siguientes comandos:

Compilar todo el proyecto, incluyendo pruebas:
cd java
javac -cp "../lib/gson-2.10.1.jar;." -d out main.java modelo\*.java vista\*.java ordenamiento\*.java pruebas\*.java

Ejecutar la interfaz gráfica:
java -cp "out;../lib/gson-2.10.1.jar" main

Ejecutar el archivo de pruebas:
java -cp "out;../lib/gson-2.10.1.jar" pruebas.PruebasOrdenamiento