# 04. Configuración, parámetros y ejecución

## 1. Requisitos

El proyecto está preparado para compilar con Java 17, tal como indica `pom.xml` mediante `maven.compiler.release=17`. En la práctica puede compilarse con una versión superior del JDK siempre que mantenga compatibilidad con dicho nivel de lenguaje.

## 2. Fichero de configuración

La simulación se parametriza con un fichero `.properties`. El punto de entrada espera recibir su ruta como primer argumento de línea de comandos.

Ejemplo mínimo:

```properties
disease.name=COVID-19
disease.infectionProbability=0.30
disease.recoveryTicks=50
disease.mortalityProbability=0.80

world.boardDimensions=rectangle[20, 20]
world.population=20
world.initialInfectedCount=1

simulation.totalTicks=60
simulation.randomSeed=42
simulation.movementPolicy=random
```

## 3. Parámetros disponibles

### 3.1 Configuración de enfermedad

| Clave | Tipo | Restricción | Significado |
| --- | --- | --- | --- |
| `disease.name` | texto | no vacío | Nombre mostrado en la cabecera |
| `disease.infectionProbability` | `double` | `0.0 <= x <= 1.0` | Probabilidad base de contagio por vecino infectado |
| `disease.recoveryTicks` | `int` | `x >= 0` | Umbral temporal de resolución clínica |
| `disease.mortalityProbability` | `double` | `0.0 <= x <= 1.0` | Probabilidad de muerte al resolver una infección |

### 3.2 Configuración del mundo

| Clave | Tipo | Restricción | Significado |
| --- | --- | --- | --- |
| `world.boardDimensions` | texto | formato válido | Geometría del tablero |
| `world.population` | `int` | `x > 0` | Número total de agentes |
| `world.initialInfectedCount` | `int` | `0 <= x <= population` | Infectados presentes al inicio |

Formas admitidas en `world.boardDimensions`:

- `square[n]`
- `rectangle[width, height]`

Todos los argumentos geométricos deben ser enteros positivos.

### 3.3 Configuración de simulación

| Clave | Tipo | Restricción | Significado |
| --- | --- | --- | --- |
| `simulation.totalTicks` | `int` | `x >= 0` | Número de iteraciones dinámicas |
| `simulation.randomSeed` | `long` | cualquier valor `long` | Semilla de reproducibilidad |
| `simulation.movementPolicy` | texto | no vacío | Tipo de política de movimiento |

Valor actualmente soportado para `simulation.movementPolicy`:

- `random`

## 4. Validaciones relevantes

Además de las restricciones por campo, la configuración activa comprueba dos invariantes globales:

- `initialInfectedCount` no puede superar `population`;
- `population` no puede superar la capacidad total del tablero.

Si alguna validación falla, el programa lanza `IllegalArgumentException`.

## 5. Compilación y ejecución con `javac`

Compilación desde la raíz del proyecto:

```powershell
if (Test-Path out) { Remove-Item -Recurse -Force out }
New-Item -ItemType Directory -Path out | Out-Null
javac -d out (Get-ChildItem -Path src -Recurse -Filter *.java | ForEach-Object { $_.FullName })
```

Ejecución:

```powershell
java -cp out sim.Main config.properties
```

## 6. Compilación y ejecución con Maven

El proyecto incluye `pom.xml`, por lo que también puede ejecutarse con Maven si la herramienta está instalada en el entorno:

```powershell
mvn -q -DskipTests compile
mvn -q exec:java -Dexec.mainClass="sim.Main" -Dexec.args="config.properties"
```

El `pom.xml` usa `src` como directorio de código fuente, en lugar de la disposición estándar `src/main/java`.

## 7. Salida del programa

La salida siempre se produce por `stdout`. El flujo observable incluye:

1. cabecera de la simulación;
2. representación del estado inicial (`Tick 0`);
3. salida completa de cada tick restante.

Actualmente no existe una opción de configuración para escribir resultados a fichero.

## 8. Selección automática de renderer

`Simulation` decide el renderer en tiempo de ejecución:

- si `System.console() != null`, usa `TtyRenderer`;
- en caso contrario, usa `FileRenderer`.

Es importante subrayar que el nombre `FileRenderer` no implica persistencia en disco. En el estado actual del código, su única diferencia práctica respecto a `TtyRenderer` es que desactiva los colores ANSI.

## 9. Consideraciones de visualización en Windows

El renderizado usa caracteres Unicode para el histograma y, en modo TTY, secuencias ANSI para colores. Si la consola no está configurada en UTF-8, algunos glifos pueden mostrarse de forma incorrecta.

En PowerShell, una configuración habitual es:

```powershell
chcp 65001
[Console]::OutputEncoding = [System.Text.UTF8Encoding]::new()
```

## 10. Consejos para experimentación reproducible

Para comparar escenarios de forma rigurosa conviene:

- mantener fija la semilla `simulation.randomSeed`;
- variar un único parámetro cada vez;
- registrar siempre el fichero de configuración asociado a cada ejecución;
- recordar que el comportamiento depende del orden exacto de llamadas aleatorias del código actual.
