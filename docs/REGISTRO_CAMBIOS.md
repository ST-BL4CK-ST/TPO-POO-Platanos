# Patitas 2.0 — Registro de cambios

Este archivo reúne los cambios y mejoras que fui haciendo sobre la primera versión de Patitas. La idea es dejar registrado qué problemas encontré, cómo los resolví y qué pruebas hice para asegurarme de que todo siga funcionando.

---

## CAMBIO-001 — Corrección de reprogramación de turnos

### 1. ¿Qué pasaba?

Encontré un problema al reprogramar turnos con menos de dos horas de anticipación.

El sistema aplicaba el recargo del 20 % antes de comprobar si el nuevo horario estaba disponible. Entonces, si el horario estaba ocupado, la reprogramación se rechazaba y el turno original quedaba igual, pero el dueño recibía el cargo de todas formas.

### 2. ¿Qué cambié?

Modifiqué el método `reprogramarTurno()` de `ControladorTurnos` para que primero calcule el posible recargo, sin aplicarlo todavía.

Después se comprueba que el veterinario esté disponible y que no haya superposición con otros turnos. Si todo está bien, se reprograma el turno y recién ahí se agrega el cargo correspondiente.

No hizo falta modificar `Agenda` ni `Duenio`, ya que el problema estaba en el orden de las operaciones del controlador.

### 3. ¿Cómo lo comprobé?

Agregué dos pruebas en `PruebasUnitarias`:

- **Reprogramación rechazada:** intenté mover un turno a un horario ocupado. El sistema debía rechazar el cambio, mantener el turno original y no generar ningún cargo.
- **Reprogramación válida:** moví un turno a un horario disponible, con menos de dos horas de anticipación. El sistema debía actualizar el horario y aplicar el recargo del 20 %.

La primera prueba permitió reproducir el error: antes de corregirlo, había 48 verificaciones correctas y una fallida.

Después de modificar el método y agregar la segunda prueba, el resultado fue de **52 verificaciones correctas**.

**Clases involucradas:** `ControladorTurnos`, `Agenda`, `Duenio` y `PruebasUnitarias`.

---
## CAMBIO-002 — Separación de la autenticación de Main

### 1. ¿Qué pasaba?

En la primera versión de Patitas, `Main` se encargaba de pedir las credenciales, validarlas y buscar al empleado correspondiente dentro del sistema.

Esto funcionaba bien para la aplicación de consola, pero al querer agregar una interfaz gráfica iba a ser necesario repetir parte de esa lógica.

### 2. ¿Qué cambié?

Creé `ServicioAutenticacion` para separar la validación de credenciales de la interfaz.

Ahora `Main` se encarga de pedir los datos y mostrar los mensajes, mientras que el servicio consulta `RepositorioUsuarios` y busca al empleado en `SistemaPatitas`.

El servicio también devuelve un resultado que permite distinguir entre un login correcto, credenciales incorrectas y un usuario sin personal asociado.

De esta manera, tanto la consola como la futura interfaz Swing van a poder utilizar la misma lógica de autenticación.

### 3. ¿Cómo lo comprobé?

Primero compilé el proyecto y probé el inicio de sesión desde IntelliJ, verificando que siguiera funcionando el menú de recepcionista.

Después agregué tres pruebas unitarias para comprobar los posibles resultados del nuevo servicio, usando un archivo temporal de usuarios para no modificar los datos reales.

Finalmente, ejecuté las pruebas del proyecto y obtuve **55 verificaciones unitarias y 17 funcionales correctas, sin fallos**.

**Clases involucradas:** `Main`, `ServicioAutenticacion`, `RepositorioUsuarios`, `SistemaPatitas` y `PruebasUnitarias`.

---
## CAMBIO-003 — Exportación de fichas clínicas TXT

### 1. ¿Qué pasaba?

Patitas ya permitía registrar mascotas, propietarios y consultas clínicas, pero toda esa información se consultaba desde el sistema.

Quería agregar una forma de generar un documento individual con los datos de cada mascota y su historia clínica, sin modificar la persistencia existente.

### 2. ¿Qué cambié?

Creé `ExportadorFichaMascotaTXT`, una clase encargada de generar fichas en formato de texto.

Cada ficha incluye los datos generales de la mascota, la información del propietario y las consultas registradas, junto con sus diagnósticos, observaciones, tratamientos, vacunas y notas rectificatorias cuando corresponda.

Separé la generación del contenido de la escritura del archivo, para poder probar ambas operaciones de forma independiente.

También agregué la opción **Exportar ficha de mascota (TXT)** al menú de recepcionista. Desde ahí se puede seleccionar una mascota por su ID y generar el archivo.

El exportador no depende de la consola, así que también se puede reutilizar desde la interfaz gráfica.

### 3. ¿Cómo lo comprobé?

Agregué cuatro verificaciones unitarias para comprobar que la ficha incluye los datos de la mascota, del propietario y de su historia clínica, además de verificar que el archivo se guarde correctamente.

Las pruebas unitarias terminaron con **59 verificaciones correctas, sin fallos**.

También probé la exportación manualmente desde el menú de recepcionista. El TXT se generó correctamente y pude abrirlo para revisar tanto el contenido como su formato.

**Clases involucradas:** `ExportadorFichaMascotaTXT`, `Mascota`, `Duenio`, `Consulta`, `MenuRecepcionista` y `PruebasUnitarias`.