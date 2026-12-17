# Inspector de URLs HTTP (`Inspector`)

Programa en Java que realiza peticiones `GET` mediante `java.net.http.HttpClient` con un tiempo límite de 4 segundos, clasifica el código de estado HTTP, muestra la longitud del cuerpo de la respuesta, guarda el HTML en `pagina.html` cuando el estado es `200` y gestiona los errores de forma controlada sin mostrar *stack traces*.

## Requisitos

- **JDK 11 o superior** (necesario para `java.net.http.HttpClient` y `Files.writeString`).

## Compilación y ejecución

Desde la carpeta donde está `Inspector.java`:

```bash
javac Inspector.java
java Inspector
```

Al arrancar, el programa muestra el valor de la constante `BUFFER_INSPECCION` (`512`) y solicita una URL por consola.

## Pruebas recomendadas (4 escenarios)

1. **Respuesta correcta (`200` - Éxito):**
   - Entrada: `https://www.google.es` o `https://example.com`
   - Resultado: muestra código `200`, significado `Éxito`, número de caracteres del cuerpo y genera el archivo `pagina.html`.
2. **Recurso inexistente (`404` - Error del cliente):**
   - Entrada: `https://httpbin.org/status/404`
   - Resultado: muestra código `404`, significado `Error del cliente` y número de caracteres del cuerpo (no guarda `pagina.html`).
3. **URL mal escrita:**
   - Entrada: `www.google.es` (sin `http://` ni `https://`)
   - Resultado: muestra un mensaje de error claro sin *stack trace*.
4. **Tiempo de espera agotado (> 4 segundos):**
   - Entrada: `https://httpbin.org/delay/6`
   - Resultado: tras 4 segundos (`TIMEOUT_SEGUNDOS = 4`), captura el *timeout* y muestra un mensaje claro sin *stack trace*.

## Declaración de uso de IA

- **Herramienta utilizada:** Asistente de IA (Gemini).
- **Para qué se usó:** Estructura inicial de la clase `Inspector` y creacion del `Readme.md`.
