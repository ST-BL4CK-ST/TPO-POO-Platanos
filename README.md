<div align="center">

# 🐾 Patitas

### Sistema de gestión para una clínica veterinaria

**Un lugar para organizar el cuidado de cada mascota.**

`Java` · `Programación Orientada a Objetos` · `Aplicación de consola` · `MVC / GRASP / SOLID`

**Estado:** versión original funcional · **Patitas 2.0:** en desarrollo

</div>

---

## 🌿 Sobre el proyecto

**Patitas** es una aplicación de consola escrita en Java para gestionar las operaciones de una clínica veterinaria: desde registrar una mascota y asignarle un turno hasta documentar una consulta, administrar el inventario y facturar la atención.

Se desarrolló como Trabajo Práctico Obligatorio de **Paradigma Orientado a Objetos (UADE)**, a partir de la *Propuesta B: Clínica veterinaria*. La implementación utiliza jerarquías de clases, polimorfismo, controladores GRASP y abstracciones orientadas a reducir el acoplamiento.

> **Nota sobre esta rama:** `feature/patitas-2.0` conserva la aplicación de consola mientras se preparan mejoras. La interfaz JavaFX y la persistencia JSON **todavía no están implementadas**.

## ✨ Funcionalidades

| Área | Capacidades actuales |
| --- | --- |
| 🐶 Mascotas y dueños | Registro de propietarios y mascotas; transferencia de mascotas conservando su historia. |
| 📅 Turnos | Asignación, reprogramación, cancelación, ausencias y atención de urgencias. |
| 🩺 Atención clínica | Consultas, tratamientos, vacunación e historia clínica con notas rectificatorias. |
| 💉 Vacunas | Definiciones, aplicaciones y recordatorios. |
| 📦 Inventario | Productos y lotes; control de stock y vencimientos. |
| 🧾 Facturación | Facturas, pagos, descuentos, recargos y notas de crédito. |
| 👥 Acceso por roles | Inicio de sesión y menús específicos para recepción, veterinarios y administración. |

### Algunas reglas de negocio

- Los turnos de un mismo veterinario no pueden superponerse y deben respetar su disponibilidad.
- Las cancelaciones con menos de dos horas de anticipación generan un cargo del **20 %** del arancel.
- Las urgencias pueden desplazar un turno según las reglas del sistema, sin encadenar desplazamientos.
- Solo el personal veterinario puede registrar y confirmar información clínica.
- Una consulta confirmada preserva su historia; las correcciones se realizan mediante notas rectificatorias.
- Antes de confirmar una consulta se verifica el stock, y los productos se descuentan por lote priorizando el vencimiento más cercano válido.
- Se contemplan descuentos por pago en efectivo (**10 %**) y plan (**15 %**, se aplica el mayor), además de un recargo por crédito (**8 %**) después del descuento.

Para las reglas y decisiones completas de la implementación original, consultá el [informe de la Etapa 2](docs/historico/etapa-2/informe_final.md).

## 🛠️ Tecnologías y diseño

- **Java 17 o superior** para compilar y ejecutar la aplicación original.
- **POO:** herencia, clases abstractas, interfaces, polimorfismo y excepciones propias.
- **Separación de responsabilidades:** menús de consola, controladores y entidades de dominio.
- **GRASP y SOLID:** aplicación de controladores y abstracciones como `IServicioStock` e `ICalculadorDescuento`.
- **Persistencia actual:** serialización de objetos Java (`ObjectInputStream` / `ObjectOutputStream`).
- **Pruebas:** clases Java ejecutables sin dependencias externas.

La versión actual **no requiere Maven, Gradle, JUnit ni bibliotecas externas**. La futura incorporación de nuevas tecnologías se documentará cuando esté implementada.

## 🚀 Cómo ejecutar Patitas

### Requisitos

- JDK **17 o superior** instalado.
- Una terminal ubicada en la **raíz del repositorio**.

### 1. Compilar

**Linux / macOS (Bash)**

```bash
mkdir -p out
javac -encoding UTF-8 -d out $(find src -name '*.java' | sort)
```

**Windows (PowerShell)**

```powershell
New-Item -ItemType Directory -Force out | Out-Null
$fuentes = @(Get-ChildItem -Path src -Recurse -Filter *.java | ForEach-Object { $_.FullName })
javac -encoding UTF-8 -d out $fuentes
```

### 2. Iniciar la aplicación

**Linux, macOS y Windows (PowerShell)**

```bash
java -cp out ar.edu.uade.patitas.app.Main
```

> En Windows se recomienda utilizar PowerShell (no pegar los comandos Bash en `cmd.exe`). También podés abrir el proyecto en IntelliJ IDEA, configurar el JDK y ejecutar `ar.edu.uade.patitas.app.Main`.

La aplicación inicia con un formulario de acceso en consola y muestra el menú correspondiente al rol del usuario.

### Credenciales de demostración

| Rol | Legajo | Contraseña | Usuario |
| --- | --- | --- | --- |
| Recepción | `R001` | `1234` | Ana Pérez |
| Veterinaria | `V001` | `1234` | Carla Díaz (`MP100`) |
| Administración | `A001` | `1234` | Luis Gómez |

Estas credenciales son **ficticias y exclusivas del entorno de demostración**. Se almacenan en `data/usuarios.txt`, con formato `legajo;contrasenia`. Si el archivo no existe, el sistema puede crearlo con usuarios demo al iniciarse.

El inicio de sesión permite **hasta tres intentos fallidos**, y cada rol dispone de sus propias opciones, además de cerrar sesión o guardar y salir.

## 🧪 Pruebas

Primero compilá el código principal siguiendo las instrucciones anteriores. Después compilá y ejecutá las pruebas según tu sistema operativo.

**Linux / macOS (Bash)**

```bash
mkdir -p out-test
javac -encoding UTF-8 -cp out -d out-test $(find test -name '*.java' | sort)
java -cp out:out-test ar.edu.uade.patitas.test.PruebasUnitarias
java -cp out:out-test ar.edu.uade.patitas.test.PruebasFuncionales
```

**Windows (PowerShell)**

```powershell
New-Item -ItemType Directory -Force out-test | Out-Null
$pruebas = @(Get-ChildItem -Path test -Recurse -Filter *.java | ForEach-Object { $_.FullName })
javac -encoding UTF-8 -cp out -d out-test $pruebas
java -cp 'out;out-test' ar.edu.uade.patitas.test.PruebasUnitarias
java -cp 'out;out-test' ar.edu.uade.patitas.test.PruebasFuncionales
```

> **Diferencia importante:** en el classpath, Linux/macOS utiliza `:` y Windows utiliza `;`. Ejecutá estos comandos desde la raíz del repositorio.

En la puesta a punto documentada del TP original se registraron **35 verificaciones unitarias y 17 funcionales correctas, sin fallos**. El archivo de resultados funcionales enumera **12 casos identificados como PF-01 a PF-12**; la cantidad de verificaciones y la de casos no son necesariamente equivalentes.

La compilación y ambas suites volvieron a ejecutarse sin fallos después de reorganizar el repositorio para Patitas 2.0.

Documentación de pruebas:

- [Plan de pruebas funcionales](docs/pruebas/plan_pruebas_funcionales.md)
- [Resultados de pruebas unitarias](docs/pruebas/resultados_pruebas_unitarias.txt)
- [Resultados de pruebas funcionales](docs/pruebas/resultados_pruebas_funcionales.txt)
- [Registro histórico de la consola](docs/historico/etapa-2/smoke_consola.txt)

## 💾 Persistencia actual

Patitas guarda su estado mediante **serialización binaria de Java** en `data/patitas.dat`. Los usuarios demo y sus contraseñas se almacenan en `data/usuarios.txt`. Las notificaciones simuladas pueden quedar registradas en `data/notificaciones.log`.

La carpeta `data/` contiene archivos **locales de ejecución** y está excluida de Git mediante `.gitignore`.

> Para Patitas 2.0 está prevista una migración a un formato JSON legible. **Por ahora el programa sigue utilizando `.dat`.**

## 🗂️ Estructura del repositorio

```text
.
├── src/              # Código fuente de la aplicación
├── test/             # Pruebas unitarias y funcionales
├── docs/
│   ├── historico/    # Documentación original de las entregas
│   ├── pruebas/      # Plan y resultados de pruebas
│   └── uml/          # Diagramas PlantUML
├── data/             # Archivos locales (ignorados por Git)
├── Patitas.iml       # Configuración del módulo de IntelliJ
└── README.md
```

El código se organiza bajo el paquete `ar.edu.uade.patitas`, con áreas como `app`, `personas`, `mascotas`, `turnos`, `historia`, `stock`, `facturacion`, `persistencia` y `notificaciones`.

## 📚 Documentación

El repositorio incluye documentación técnica, diagramas UML y registros de pruebas.

Los documentos correspondientes a las entregas originales de la materia se conservan en `docs/historico/` como referencia.

La documentación actualizada de **Patitas 2.0** se incorporará conforme se implementen y validen sus nuevas funcionalidades.

En la implementación original se utilizaron las clases propias `Fecha`, `Hora` y `FechaHora` en lugar de `java.time`, para adecuarse a los contenidos de la materia. El detalle de esta y otras decisiones se conserva en la documentación histórica.

## 🐾 Camino a Patitas 2.0

La siguiente versión busca mejorar la experiencia de uso y facilitar el mantenimiento **sin reemplazar de inmediato la aplicación de consola**.

- [ ] Incorporar una interfaz gráfica de escritorio con **JavaFX**.
- [ ] Incorporar un inicio de sesión y paneles visuales según el rol.
- [ ] Mostrar listados de mascotas, dueños y turnos.
- [ ] Implementar al menos un circuito de negocio completo desde la GUI.
- [ ] Migrar el almacenamiento del sistema de `.dat` a **JSON**.
- [ ] Revisar responsabilidades arquitectónicas y ampliar las pruebas.
- [ ] Actualizar los diagramas UML y la documentación técnica.

Estas son **mejoras planificadas**, no funcionalidades disponibles todavía.

## 🎓 Origen académico y autores

Proyecto realizado para **Paradigma Orientado a Objetos — UADE**.

| Integrante | Legajo | GitHub |
| --- | --- | --- |
| Adrian Maldonado | 1220625 | `@ADRIANOBAANANO1` |
| Santiago Coco | 1220810 | `@ST-BL4CK-ST` |
| Milena Mendez | 1214694 | `@milemendez-17` |

**Comisión:** miércoles, turno tarde · **Docente:** Leon Maria Angela

**Etapa 1:** 25/10/2026 (`etapa-1`) · **Etapa 2:** 04/11/2026 (`etapa-2`) · **Defensa:** 11/11/2026

---

<div align="center">

*Hecho con Java, paciencia y unas cuantas patitas.* 🐾

</div>
