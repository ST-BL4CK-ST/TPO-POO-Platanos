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