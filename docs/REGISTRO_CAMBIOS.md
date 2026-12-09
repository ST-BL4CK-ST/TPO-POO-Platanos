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

---
## CAMBIO-004 — Implementación del inicio de sesión gráfico

### 1. ¿Qué pasaba?

Patitas funcionaba únicamente mediante menús de consola. Aunque ya había separado la autenticación en `ServicioAutenticacion`, todavía no existía una interfaz gráfica que utilizara ese servicio.

Quería incorporar un inicio de sesión visual sin duplicar la lógica existente ni modificar el funcionamiento de la consola.

### 2. ¿Qué cambié?

Creé `InicioGUI` como punto de entrada de la aplicación gráfica. Esta clase carga el sistema, inicializa los repositorios y prepara `ServicioAutenticacion` antes de abrir la ventana de login.

También implementé `VentanaLogin` utilizando Java Swing, con campos para el legajo y la contraseña, un botón de ingreso y una estética propia de Patitas.

Utilicé `GridBagLayout` para organizar los componentes y mantener sus dimensiones y alineaciones. Agregué un efecto hover al botón y permití enviar el formulario presionando Enter.

El login utiliza `ServicioAutenticacion` para validar las credenciales y comprueba que el empleado autenticado sea un `Recepcionista`.

Si las credenciales son incorrectas, aparece un mensaje rojo crema dentro del formulario. La ventana permanece abierta, conserva el legajo ingresado y limpia la contraseña para permitir otro intento.

Cuando el ingreso es válido, se abre `VentanaRecepcion` y se cierra la ventana de login.

Conservé el punto de entrada original `Main` para que la aplicación de consola siga funcionando de manera independiente.

### 3. ¿Cómo lo comprobé?

Ejecuté la aplicación desde `InicioGUI` en IntelliJ y realicé pruebas manuales:

- **Credenciales válidas:** comprobé que el usuario de Recepción fuera reconocido correctamente.
- **Contraseña incorrecta:** verifiqué que se rechazara el ingreso sin cerrar el login.
- **Usuario inexistente:** comprobé que se mostrara el mensaje de credenciales incorrectas.
- **Manejo de errores:** verifiqué que el mensaje apareciera dentro del formulario, conservando el legajo y limpiando la contraseña.
- **Interfaz gráfica:** comprobé visualmente la alineación de los componentes, los colores y el funcionamiento de la ventana.

La interfaz utiliza el servicio de autenticación que ya estaba separado y probado anteriormente. No fue necesario modificar las reglas de negocio.

**Clases involucradas:** `InicioGUI`, `VentanaLogin`, `VentanaRecepcion`, `ServicioAutenticacion`, `RepositorioSistema`, `RepositorioUsuarios` y `SistemaPatitas`.

---

## CAMBIO-005 — Visualización y registro gráfico de turnos

### 1. ¿Qué pasaba?

La aplicación gráfica permitía iniciar sesión y abrir Recepción, pero todavía no mostraba los turnos reales ni permitía registrarlos.

### 2. ¿Qué cambié?

Separé la pantalla de turnos en `PanelTurnos`, manteniendo `VentanaRecepcion` como contenedor de la interfaz.

Conecté el panel con las agendas existentes de los veterinarios para mostrar los turnos del día, ordenados cronológicamente.

Implementé `DialogoNuevoTurno` con Java Swing, reutilizando `ControladorTurnos.asignarTurno()` para aplicar las reglas de negocio existentes.

Incorporé mensajes de error dentro del formulario, un efecto hover para el botón y actualización automática de la agenda después de registrar un turno.

También conecté `RepositorioSistema` para guardar los cambios y conservarlos entre ejecuciones.

### 3. ¿Cómo lo comprobé?

- Registré un turno desde la consola y comprobé que apareciera en la GUI.
- Verifiqué que una mascota inexistente fuera rechazada.
- Comprobé que un arancel negativo fuera rechazado.
- Registré correctamente un turno desde la interfaz gráfica.
- Verifiqué que la agenda se actualizara sin reiniciar.
- Cerré y volví a abrir la aplicación, comprobando que el turno seguía registrado.

**Clases involucradas:** `PanelTurnos`, `DialogoNuevoTurno`, `VentanaRecepcion`, `VentanaLogin`, `InicioGUI`, `SistemaPatitas`, `ControladorTurnos` y `RepositorioSistema`.


---

## CAMBIO-006 — Modificación de turnos y gestión gráfica de urgencias

### 1. ¿Qué pasaba?

La interfaz gráfica permitía consultar y registrar turnos, pero las operaciones de reprogramación, cancelación, ausencia y urgencia todavía dependían de la consola.

### 2. ¿Qué cambié?

Implementé `DialogoModificarTurno` para reprogramar, cancelar y marcar ausente un turno existente.

También creé `DialogoUrgencia`, reutilizando la lógica del controlador para asignar un veterinario de guardia y desplazar turnos cuando corresponde.

Ambos formularios mantienen la estética de Patitas, muestran los errores de negocio dentro de la ventana y solicitan confirmación antes de las operaciones importantes.

Conecté los formularios con `PanelTurnos`, incorporé la actualización de la agenda después de cada operación y conservé la persistencia mediante `RepositorioSistema`.

No modifiqué las reglas de negocio existentes.

### 3. ¿Cómo lo comprobé?

- Rechacé correctamente un ID de turno inexistente.
- Comprobé que rechazar una confirmación no modificara el turno.
- Verifiqué el rechazo de reprogramaciones sobre turnos pasados y horarios ocupados.
- Reprogramé correctamente un turno a otro horario.
- Marqué un turno como ausente.
- Cancelé correctamente un turno.
- Registré una urgencia con veterinario de guardia.
- Verifiqué el rechazo de una urgencia sin guardia asignada.
- Comprobé el desplazamiento automático de un turno por una urgencia.
- Ejecuté las 59 pruebas unitarias y 17 funcionales, todas correctas.

**Clases involucradas:** `DialogoModificarTurno`, `DialogoUrgencia`, `PanelTurnos`, `ControladorTurnos`, `SistemaPatitas` y `RepositorioSistema`.
## CAMBIO-007 — Gestión gráfica de mascotas y propietarios

### 1. ¿Qué pasaba?

La interfaz gráfica de recepción permitía gestionar turnos y urgencias, pero el registro de propietarios, el alta de mascotas, las transferencias y la consulta de fichas todavía dependían de la consola.

### 2. ¿Qué cambié?

Incorporé la sección **Mascotas y dueños** a la ventana de recepción, manteniendo la navegación lateral y el diseño visual de Patitas.

Implementé formularios gráficos para registrar propietarios, registrar mascotas y transferir mascotas entre propietarios existentes, reutilizando las operaciones del sistema.

También agregué un listado de mascotas con buscador y una ficha de detalle que muestra los datos de la mascota y su propietario actual.

Integré el exportador de fichas clínicas a TXT desde la interfaz gráfica, permitiendo seleccionar el destino mediante un `JFileChooser`.

Las operaciones utilizan el sistema y el repositorio existentes, conservando la persistencia y evitando duplicar las reglas de negocio.

### 3. ¿Cómo lo comprobé?

- Registré un nuevo propietario desde la interfaz gráfica.
- Registré una mascota asociada a ese propietario.
- Creé otro propietario y transferí la mascota a su registro.
- Verifiqué que el listado mostrara correctamente la mascota y su nuevo propietario.
- Exporté su ficha clínica a TXT y comprobé su contenido.
- Cerré y reinicié la aplicación y confirmé que la mascota seguía registrada con su nuevo propietario.

**Clases involucradas:** `VentanaRecepcion`, `PanelMascotasDuenios`, `PanelListadoMascotas`, `DialogoMascotasBase`, `DialogoRegistrarDuenio`, `DialogoRegistrarMascota`, `DialogoTransferirMascota`, `SistemaPatitas`, `RepositorioSistema` y `ExportadorFichaMascotaTXT`.

## CAMBIO-008 — Gestión gráfica de cobros

### 1. ¿Qué pasaba?

La interfaz gráfica de recepción ya permitía gestionar turnos, urgencias, mascotas y propietarios, pero las operaciones de facturación y cobros todavía dependían de la consola.

### 2. ¿Qué cambié?

Incorporé la sección **Cobros** a la ventana de recepción, manteniendo la navegación lateral y el diseño visual de Patitas.

Implementé tres formularios gráficos:

- **Cobrar factura:** permite ingresar el número de factura, seleccionar el medio de pago y establecer cuotas cuando corresponde. Los descuentos y recargos se calculan mediante la lógica existente.
- **Cobrar cancelación:** permite identificar al propietario mediante su DNI y abonar total o parcialmente los cargos pendientes.
- **Cobrar seña:** permite registrar el pago de una seña pendiente para rehabilitar la solicitud de turnos. El modelo actual no establece un importe monetario para esta operación.

Los formularios reutilizan los controladores existentes, muestran los errores de negocio dentro de la ventana y conservan la persistencia mediante `RepositorioSistema`.

No modifiqué las reglas de negocio.

### 3. ¿Cómo lo comprobé?

- Intenté cobrar una factura inexistente y verifiqué que se rechazara.
- Cobré correctamente la factura F-2 en efectivo.
- Intenté cobrar nuevamente F-2 y comprobé que el sistema rechazara el pago duplicado.
- Intenté cobrar una cancelación a un propietario inexistente y verifiqué el rechazo.
- Intenté cobrar una cancelación a un propietario sin cargos pendientes y comprobé que se rechazara.
- Intenté cobrar una seña a un propietario sin seña pendiente y comprobé que se rechazara.
- Verifiqué que los mensajes de error aparecieran dentro de los formularios, sin cerrar la aplicación.

**Pruebas manuales pendientes:** cobro parcial y total de una cancelación con deuda real, y cobro de una seña efectivamente pendiente. Estos escenarios requieren preparar datos de prueba válidos.

**Clases involucradas:** `VentanaRecepcion`, `PanelCobros`, `DialogoCobroBase`, `DialogoCobrarFactura`, `DialogoCobrarCancelacion`, `DialogoCobrarSena`, `ControladorFacturacion` y `RepositorioSistema`.

## CAMBIO-009 — Mejoras finales de navegación y consultas

### 1. ¿Qué pasaba?

La interfaz gráfica de recepción ya permitía gestionar turnos, mascotas, propietarios y cobros, pero todavía tenía algunas limitaciones de uso.

El texto «Cerrar sesión» no realizaba ninguna acción, la sección de Cobros no permitía consultar las facturas pendientes y la agenda de Turnos mostraba únicamente los turnos del día actual.

### 2. ¿Qué cambié?

Implementé tres mejoras:

- **Cerrar sesión:** convertí la opción de la barra lateral en una acción funcional que solicita confirmación, cierra la ventana de recepción y permite regresar al inicio de sesión sin finalizar la aplicación.
- **Consulta de facturas pendientes:** incorporé una opción en Cobros para visualizar las facturas pendientes, consultar sus datos y copiar su identificador para facilitar el cobro.
- **Consulta de turnos por fecha:** agregué a la agenda un campo para seleccionar una fecha y botones para consultar sus turnos o regresar rápidamente a la fecha actual.

Para implementar estas funciones reutilicé las entidades y operaciones existentes del sistema. No modifiqué los controladores, la persistencia ni las reglas de negocio.

### 3. ¿Cómo lo comprobé?

- Cerré sesión desde la interfaz gráfica y regresé correctamente al login.
- Volví a iniciar sesión sin reiniciar la aplicación.
- Abrí la consulta de facturas pendientes desde Cobros.
- Comprobé que la consulta mostrara las facturas disponibles para cobrar.
- Consulté la agenda de turnos utilizando una fecha distinta de la actual.
- Regresé a la agenda del día mediante el botón «Hoy».
- Verifiqué que las tres mejoras funcionaran junto con los módulos gráficos ya implementados.

**Clases involucradas:** `VentanaLogin`, `VentanaRecepcion`, `PanelTurnos` y `PanelCobros`.