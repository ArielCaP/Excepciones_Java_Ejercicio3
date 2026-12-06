# Ejercicio 3: Sistema de Procesamiento de Pagos

## Enunciado
>Plataforma de comercio electrónico que integra múltiples métodos de pago: Tarjeta de Crédito, PayPal y Transferencia Bancaria. Todos los errores de pago se manejan desde un solo lugar mediante una jerarquía de excepciones personalizadas no verificadas (unchecked), al estilo de las aplicaciones empresariales. Todas heredan de PagoException, que hereda de RuntimeException, así se puede capturar una excepción específica o todas a la vez.

1. Clase PagoTarjeta (implementa MetodoPago, Reembolsable y Verificable):
- Atributos PRIVATE: numeroTarjeta, cvv, fechaExpiracion (YearMonth), titular, montoPagado, referencia
- Constructor y setters: número de 16 dígitos, CVV de 3 dígitos, fecha en formato MM/yyyy y titular no vacío
- La fecha se convierte con YearMonth.parse(); si el formato es incorrecto, se captura DateTimeParseException y se relanza como DatosPagoInvalidosException pasando la excepción original como causa (encadenamiento)
- validar() lanza DatosPagoInvalidosException si la tarjeta está expirada
- Devolución de hasta 30 días, sin devolver más de lo pagado. Requiere verificación de identidad

2. Clase PagoPayPal (implementa MetodoPago y Reembolsable):
- Atributos PRIVATE: email, token, montoPagado, referencia
- Constructor y setters: email con formato válido (no basta con que contenga arroba) y token no vacío
- Devolución de hasta 180 días, sin devolver más de lo pagado. No requiere verificación adicional

3. Clase PagoTransferencia (implementa MetodoPago y Verificable):
- Atributos PRIVATE: numeroCuenta, banco, titular, referencia
- Constructor y setters: número de cuenta de 10 dígitos, banco y titular no vacíos
- No permite devoluciones. Requiere verificación de identidad

4. Clase ProcesadorPagos:
- Atributos: totalProcesado y totalDevuelto
- realizarPago(): valida primero que el monto sea mayor que cero, luego llama a validar(); si el método es Verificable, verifica la identidad y la seguridad; procesa el pago, acumula el total y devuelve el comprobante
- realizarDevolucion(): si el método no es Reembolsable lanza DevolucionNoPermitidaException; si lo es, procesa la devolución y acumula el total devuelto

5. Clase Main:
- Compra de $250 con tarjeta, $180 con PayPal y $500 con transferencia
- Devolución en tarjeta ($50), en transferencia (lanza DevolucionNoPermitidaException) y de $300 en PayPal (solo se pagaron $180), este último con dos catch en orden: DevolucionNoPermitidaException y PagoException
- Comprobantes y totales
- Pruebas de excepciones, cada una en su propio try-catch: tarjeta con CVV "12", tarjeta con fecha "13/2028" mostrando la causa con getCause(), tarjeta con fecha "01/2020" que falla en validar(), PayPal con email "usuario.email.com" mostrando el nombre real de la excepción con getClass().getSimpleName(), pago de -$20 con transferencia y pago de $75 con tarjeta usando el documento "12345"
- Total procesado final para comprobar que los pagos fallidos no se sumaron y el mensaje "Fin del programa"

## Salida deseada:

```text
=== PROCESAMIENTO DE PAGOS ===

--- Pago con Tarjeta de Crédito ---
✓ Validación exitosa
✓ Identidad verificada: CI 1234567890
✓ Método de pago seguro
💳 Pago procesado: $250.0 - Ref: TXN-001
Comprobante: TARJETA-xxxx-5678-TXN-001

--- Pago con PayPal ---
✓ Validación exitosa
💰 Pago procesado: $180.0 - Ref: TXN-002
Comprobante: PAYPAL-usuario@email.com-TXN-002

--- Pago con Transferencia ---
✓ Validación exitosa
✓ Identidad verificada: CI 0987654321
✓ Método de pago seguro
🏦 Pago procesado: $500.0 - Ref: TXN-003
Comprobante: TRANSFER-1234567890-TXN-003

=== PROCESAMIENTO DE DEVOLUCIONES ===

--- Devolución Tarjeta ---
✓ Devolución procesada: $50.0
Motivo: Producto defectuoso
Días permitidos: 30 días

--- Devolución Transferencia ---
✗ Este método de pago no permite devoluciones

--- Devolución PayPal ---
✗ [DevolucionNoPermitidaException] Monto de devolución inválido: $300.0 (pagado: $180.0)

TOTAL PROCESADO: $930.0
TOTAL DEVUELTO: $50.0
NETO: $880.0

=== PRUEBAS DE EXCEPCIONES ===

[DatosPagoInvalidosException] El CVV debe tener exactamente 3 dígitos: 12
[DatosPagoInvalidosException] Formato de fecha inválido (MM/yyyy): 13/2028
Causa original: DateTimeParseException
[DatosPagoInvalidosException] Tarjeta expirada: 01/2020
[DatosPagoInvalidosException] Email inválido: usuario.email.com
[PagoRechazadoException] El monto debe ser mayor que cero: -20.0
✓ Validación exitosa
[PagoRechazadoException] Documento de identidad inválido: 12345
TOTAL PROCESADO: $930.0

Fin del programa
```

## Preguntas de repaso

**a) ¿Por qué en este ejercicio no se necesita throws en ninguna interface?**

Porque todas las excepciones del ejercicio son no verificadas pues PagoException hereda de RuntimeException, y las tres excepciones hijas heredan de la misma. Java solo obliga a declarar con throws las excepciones verificadas, así que aquí Java no lo exige.

**b) Si invierte el orden de los catch y coloca PagoException antes de DevolucionNoPermitidaException, ¿qué sucede y por qué?**

No compila. Java ejecuta el primer catch que coincide con el tipo de la excepción y como PagoException es la clase padre, atrapa también a DevolucionNoPermitidaException y a todas sus hermanas. Entonces el segundo catch nunca se ejecuta y el compilador marca error entonces los catch específicos deben ir primero y los generales al final.

**c) ¿Qué ventaja da que las tres excepciones hereden de PagoException en lugar de heredar directamente de RuntimeException?**

Que todos los errores de pago se pueden manejar desde un solo lugar con un único catch se atrapan las tres a la vez, sin necesidad de escribir un catch por cada una ni de capturar la clase generica. Y si hace falta manejarla de una de forma distinta, se pone antes su catch específico.

**d) ¿Qué se pierde si en setFechaExpiracion() se lanza la nueva excepción sin pasar la causa?**

Se pierde el detalle tecnico o profundo del error original que fue una DateTimeParseException y por qué fallo. Sin la causa, getCause() devuelve null y ya no se puede recuperar esa información, lo que dificulta encontrar el origen del problema.

**e) ¿Por qué realizarPago() valida el monto antes de llamar a validar() y verificarIdentidad()?**

Porque es la comprobación más simple y barata, y si el monto es inválido no tiene sentido hacer el resto del trabajo: validar la tarjeta, verificar la identidad y mostrar mensajes de éxito para un pago que igual va a fallar. Así se rechaza el pago de inmediato y el error que se informa es el del monto.

**f) ¿Cambiaría alguna de estas excepciones a checked? Justifique su respuesta.**

DatosPagoInvalidosException y DevolucionNoPermitidaException las dejaría como unchecked, porque son errores de quien usa la clase. PagoRechazadoException sí podría ser checked, porque un pago rechazado es una situación del negocio que puede ocurrir aunque el código esté bien escrito, y conviene que el compilador obligue a quien llama a decidir qué hacer. En este ejercicio se dejaron todas como unchecked para poder manejarlas de forma centralizada, al estilo de las aplicaciones empresariales.

## Ejecucion:

<p><img width="450" height="469" alt="image" src="https://github.com/user-attachments/assets/fe9f7c08-a989-4c2b-b93b-d69042b8e7c1" />
</p>
<p><img width="667" height="402" alt="image" src="https://github.com/user-attachments/assets/7f40e295-fb35-407a-9873-7952bf7d694d" />
</p>

