# Todo App — API REST y frontend educativo

Proyecto educativo **full stack** formado por dos aplicaciones independientes:

- **`todo-api`**: backend en **Java 23** con el servidor HTTP del JDK.
- **`todo-front`**: frontend en **HTML, CSS y JavaScript puro**.

No se usa Spring, ni npm, ni ninguna librería externa. La intención es entender cómo funciona una API REST por dentro antes de aprender un framework que lo automatice.

> **Idea principal:** este proyecto no busca ser una aplicación de producción, sino un laboratorio pequeño y legible para aprender los conceptos básicos.

---

## Índice

1. [Vista general](#1-vista-general)
2. [Objetivo educativo](#2-objetivo-educativo)
3. [Funcionalidades actuales](#3-funcionalidades-actuales)
4. [Arquitectura](#4-arquitectura)
5. [Tecnologías](#5-tecnologías)
6. [Estructura del repositorio](#6-estructura-del-repositorio)
7. [Puesta en marcha](#7-puesta-en-marcha)
8. [Cómo probar la API](#8-cómo-probar-la-api)
9. [Conceptos fundamentales](#9-conceptos-fundamentales)
10. [Recorrido de una petición](#10-recorrido-de-una-petición)
11. [Endpoints](#11-endpoints)
12. [Tareas para el alumno](#12-tareas-para-el-alumno)
13. [Guía rápida para añadir un endpoint](#13-guía-rápida-para-añadir-un-endpoint)
14. [Errores habituales](#14-errores-habituales)
15. [De este proyecto a Spring](#15-de-este-proyecto-a-spring)
16. [Glosario](#16-glosario)
17. [Recursos](#17-recursos)

---

## 1. Vista general

La aplicación muestra una lista de tareas y permite, cuando el alumno complete los endpoints pendientes, crear tareas, buscarlas por id, marcarlas como completadas y eliminarlas.

Ahora mismo el proyecto es un **esqueleto funcional**:

- El backend ya devuelve la lista de tareas en JSON.
- El frontend ya pinta esa lista.
- Los endpoints de detalle, creación, actualización y borrado están preparados como **TODO** para que los implemente el alumno.

Flujo general:

```text
Navegador (frontend)                       Backend Java
http://localhost:5500                      http://localhost:8080
       │                                          │
       │  GET /tasks                              │
       │ ───────────────────────────────────────> │
       │                                          │
       │  200 OK + JSON + cabecera CORS           │
       │ <─────────────────────────────────────── │
       │                                          │
   Pinta la lista                            Lee las tareas
```

Hay dos servidores porque son dos aplicaciones distintas:

- Un servidor **estático** sirve los archivos del frontend.
- Un servidor **Java** atiende la API.

---

## 2. Objetivo educativo

Este proyecto está pensado para un alumno de DAW que ya sabe Java básico y todavía no conoce Spring.

Al terminarlo, el alumno debería entender:

- Qué es una API REST y cómo se usan los métodos HTTP.
- Qué significan una URL, una cabecera, un body y un código de estado.
- Qué es JSON y cómo se construye sin librerías.
- Cómo se organiza un backend por capas: modelo, repositorio, servicio y controlador.
- Qué es la inyección de dependencias hecha a mano.
- Cómo funciona `HttpServer` y por qué el programa sigue vivo después de `main`.
- Qué es CORS y por qué aparece al separar frontend y backend.
- Cómo consumir una API desde JavaScript con `fetch`, `async` y `await`.
- Cómo mostrar datos en el DOM sin usar `innerHTML` con contenido del servidor.
- Qué piezas de este proyecto sustituye Spring cuando se aprende un framework.

La filosofía es: **primero entender el mecanismo, después usar la herramienta que lo automatiza**.

---

## 3. Funcionalidades actuales

| Método | Ruta | Estado | Respuesta actual |
| --- | --- | --- | --- |
| `GET` | `/tasks` | Implementado | `200` con un array JSON de tareas |
| `GET` | `/tasks/{id}` | Pendiente (TODO) | `501 No implementado` |
| `POST` | `/tasks` | Pendiente (TODO) | `501 No implementado` |
| `PUT` | `/tasks/{id}/completar` | Pendiente (TODO) | Hoy `404 No encontrado` porque aún no está enrutado |
| `DELETE` | `/tasks/{id}` | Pendiente (TODO) | Hoy `404 No encontrado` porque aún no está enrutado |
| Cualquier otra | — | No existe | `404 No encontrado` |

El frontend ya permite:

- Cargar y mostrar las tareas.
- Mostrar un indicador visual de “Completada” o “Pendiente”.
- Enviar una tarea nueva al backend.
- Buscar una tarea por id.
- Mostrar mensajes claros de error o de resultado.

Como los endpoints de creación y búsqueda todavía responden `501`, el frontend mostrará ese error de forma controlada. Eso también es parte del aprendizaje: una API puede existir a medias y el cliente debe saber manejar la respuesta.

---

## 4. Arquitectura

El backend sigue una arquitectura por capas. Cada capa tiene una responsabilidad concreta y no debería hacer el trabajo de las demás.

```text
┌──────────────────────────────┐
│  Frontend (puerto 5500)      │
│  HTML + CSS + JavaScript     │
└──────────────┬───────────────┘
               │ fetch HTTP
               ▼
┌──────────────────────────────┐
│  Backend Java (puerto 8080)  │
│                              │
│  HttpServer                  │
│      │                       │
│      ▼                       │
│  TaskController              │
│      │                       │
│      ▼                       │
│  TaskService                 │
│      │                       │
│      ▼                       │
│  TaskRepository (interfaz)   │
│      │                       │
│      ▼                       │
│  InMemoryTaskRepository      │
│                              │
│  Modelo: Task                │
│  Respuestas: HttpResponses   │
└──────────────────────────────┘
```

Idea clave:

```text
Controller -> Service -> Repository
```

El controller no accede directamente a los datos. El repository no decide códigos HTTP. El service no sabe que existe HTTP.

---

## 5. Tecnologías

| Parte | Tecnología | Para qué se usa |
| --- | --- | --- |
| Backend | Java 23 | Lenguaje del servidor |
| Backend | Maven | Compilar y organizar el proyecto |
| Backend | `com.sun.net.httpserver.HttpServer` | Servidor HTTP incluido en el JDK |
| Backend | JSON construido a mano | Enviar las tareas al cliente |
| Frontend | HTML5 | Estructura de la página |
| Frontend | CSS3 | Diseño limpio y responsive |
| Frontend | JavaScript puro | Lógica, eventos y peticiones |
| Frontend | Fetch API | Comunicación con el backend |
| Frontend | Python `http.server` o Live Server | Servir los archivos estáticos en local |

No hay dependencias externas en el backend ni librerías en el frontend.

---

## 6. Estructura del repositorio

```text
todo-app/
├── README.md                  <- este documento
├── todo-api/
│   ├── README.md              <- guía detallada del backend
│   ├── pom.xml
│   └── src/main/java/com/todo/
│       ├── Main.java
│       ├── controller/
│       │   └── TaskController.java
│       ├── service/
│       │   └── TaskService.java
│       ├── repository/
│       │   ├── TaskRepository.java
│       │   └── InMemoryTaskRepository.java
│       ├── model/
│       │   └── Task.java
│       └── http/
│           └── HttpResponses.java
└── todo-front/
    ├── README.md              <- guía detallada del frontend
    ├── index.html
    ├── styles.css
    └── app.js
```

La carpeta `.github/` contiene archivos de herramientas de modernización de Java. **No forma parte de la aplicación** y no es necesaria para compilar ni ejecutar el proyecto.

### Responsabilidad de cada clase del backend

| Clase | Responsabilidad | No debería… |
| --- | --- | --- |
| `Main` | Arrancar el servidor y construir las dependencias | Contener lógica de negocio |
| `TaskController` | Recibir la petición, elegir el endpoint y responder | Acceder al repository o decidir reglas |
| `TaskService` | Aplicar lógica de negocio y coordinar el repository | Usar `HttpExchange` o códigos HTTP |
| `TaskRepository` | Definir las operaciones de datos | Saber nada de HTTP |
| `InMemoryTaskRepository` | Guardar y leer tareas en memoria | Decidir respuestas HTTP |
| `Task` | Representar una tarea y construir su JSON | Conocer el servidor o la base de datos |
| `HttpResponses` | Escribir respuestas HTTP correctamente | Contener lógica de negocio |

---

## 7. Puesta en marcha

### Requisitos

- **JDK 23** instalado.
- **Maven 3.9** o superior.
- **Python 3** (opcional, para servir el frontend).
- Un navegador moderno.
- **Postman** o `curl` (opcional, para probar la API).

Comprueba las versiones:

```bash
java -version
mvn -version
python --version
```

En Windows puede que el comando de Python sea `py`:

```bash
py --version
```

### 1. Arrancar el backend

En una terminal:

```bash
cd todo-api
mvn clean compile
java -cp target/classes com.todo.Main
```

Deberías ver:

```text
Servidor en http://localhost:8080
main terminado
```

Ese mensaje no significa que el servidor se haya parado. El servidor sigue escuchando en un hilo propio. Para detenerlo, pulsa `Ctrl + C`.

### 2. Arrancar el frontend

En **otra terminal**:

```bash
cd todo-front
python3 -m http.server 5500
```

En Windows, si `python3` no existe:

```bash
py -m http.server 5500
```

Después abre:

```text
http://localhost:5500
```

También puedes usar la extensión **Live Server** de VS Code: clic derecho sobre `index.html` y **Open with Live Server**.

### 3. Comprobar que todo funciona

- El backend debe estar en `http://localhost:8080`.
- El frontend debe estar en `http://localhost:5500`.
- Abre el frontend y deberías ver las tres tareas iniciales.

Si el frontend muestra “No se pudo conectar con el servidor”, revisa que el backend esté arrancado.

---

## 8. Cómo probar la API

### GET /tasks con Postman

1. Crea una petición nueva.
2. Método: `GET`.
3. URL: `http://localhost:8080/tasks`.
4. Pulsa **Send**.

Respuesta esperada:

```http
HTTP/1.1 200 OK
Content-Type: application/json; charset=utf-8
Access-Control-Allow-Origin: *
```

```json
[
  {
    "id": 1,
    "titulo": "Aprender Java",
    "completada": true
  },
  {
    "id": 2,
    "titulo": "Crear la API de tareas",
    "completada": false
  },
  {
    "id": 3,
    "titulo": "Probar GET /tasks en Postman",
    "completada": false
  }
]
```

### GET /tasks con curl

```bash
curl.exe -i http://localhost:8080/tasks
```

La opción `-i` muestra también las cabeceras de la respuesta.

### Endpoints pendientes

```bash
curl.exe -i http://localhost:8080/tasks/1
```

Respuesta actual:

```text
501 No implementado
```

```bash
curl.exe -i -X POST http://localhost:8080/tasks \
  -H "Content-Type: text/plain" \
  -d "Comprar pan"
```

También responde `501 No implementado` hasta que el alumno implemente el endpoint.

### Qué demuestra cada código

- `200`: la petición funcionó y hay datos.
- `501`: la ruta existe, pero el endpoint todavía no está programado.
- `404`: la ruta o el recurso no existe, o el método no está contemplado.

---

## 9. Conceptos fundamentales

Esta sección explica los conceptos que aparecen en el proyecto. No hace falta memorizarlos: lo importante es entender qué papel cumple cada uno.

### 9.1 Cliente y servidor

Un **cliente** pide algo. Un **servidor** responde.

En este proyecto hay dos clientes posibles:

- El navegador, cuando usas el frontend.
- Postman o `curl`, cuando pruebas la API directamente.

El servidor es el backend Java. Escucha en el puerto `8080` y responde a las peticiones que llegan.

### 9.2 API y REST

Una **API** es el contrato que permite que dos programas hablen entre sí. En este caso, el contrato dice qué rutas existen, qué métodos aceptan y qué respuestas devuelven.

**REST** es una forma de diseñar APIs usando los recursos y los métodos de HTTP. De forma simplificada:

- `/tasks` representa la colección de tareas.
- `/tasks/1` representa una tarea concreta.
- `GET` se usa para leer.
- `POST` se usa para crear.
- `PUT` se usa para actualizar.
- `DELETE` se usa para borrar.

No es una norma mágica ni obligatoria, pero es una convención muy extendida.

### 9.3 HTTP

HTTP es el protocolo que usa el navegador para pedir páginas, archivos y datos.

Una petición HTTP tiene varias partes:

```http
GET /tasks HTTP/1.1
Host: localhost:8080
```

- **Método**: `GET`.
- **Ruta**: `/tasks`.
- **Cabeceras**: información adicional, como `Host` o `Content-Type`.

Una respuesta HTTP también tiene partes:

```http
HTTP/1.1 200 OK
Content-Type: application/json; charset=utf-8
Access-Control-Allow-Origin: *

[
  {"id":1,"titulo":"Aprender Java","completada":true}
]
```

- **Código de estado**: `200`.
- **Cabeceras**: tipo de contenido, permisos CORS, etc.
- **Body o cuerpo**: los datos de la respuesta.

### 9.4 Códigos de estado habituales

| Código | Nombre | Significado sencillo |
| --- | --- | --- |
| `200` | OK | Todo ha ido bien y devuelvo datos. |
| `201` | Created | He creado un recurso nuevo. |
| `204` | No Content | Todo ha ido bien, pero no devuelvo cuerpo. |
| `400` | Bad Request | El cliente ha enviado algo mal. |
| `404` | Not Found | La ruta o el recurso no existe. |
| `405` | Method Not Allowed | La ruta existe, pero ese método no está permitido. |
| `500` | Internal Server Error | Ha fallado algo inesperado en el servidor. |
| `501` | Not Implemented | El endpoint todavía no está programado. |

En el proyecto, `501` se usa a propósito en los stubs para que el alumno vea claramente qué falta por hacer.

### 9.5 JSON

**JSON** es un formato de texto para representar datos. Se parece mucho a los objetos y arrays de JavaScript.

Un objeto:

```json
{
  "id": 1,
  "titulo": "Aprender Java",
  "completada": true
}
```

Un array de objetos:

```json
[
  {"id": 1, "titulo": "Aprender Java", "completada": true},
  {"id": 2, "titulo": "Crear la API", "completada": false}
]
```

En el backend, `Task.toJson()` construye este texto a mano:

```java
public String toJson() {
    String tituloEscapado = titulo.replace("\"", "\\\"");
    return String.format(
            "{\"id\":%d,\"titulo\":\"%s\",\"completada\":%b}",
            id, tituloEscapado, completada
    );
}
```

Cosas importantes:

- Las claves y los textos van entre comillas dobles.
- Los booleanos son `true` o `false`, sin comillas.
- Si el título contiene comillas dobles, hay que escaparlas con `\"`.
- No se usa ninguna librería: el JSON se construye como una cadena de texto.

En una aplicación real se usaría una librería como Jackson o Gson, o un framework como Spring. Aquí se hace a mano para entender qué hay debajo.

### 9.6 Puertos y origen

Un **puerto** identifica un servicio dentro de una máquina. En este proyecto:

- `8080`: backend Java.
- `5500`: servidor de archivos del frontend.

Un **origen** en el navegador se compone de:

```text
protocolo + host + puerto
```

Por ejemplo:

```text
http://localhost:5500
http://localhost:8080
```

Aunque el host sea el mismo (`localhost`), los puertos son distintos, así que **son orígenes diferentes**.

### 9.7 CORS

CORS significa **Cross-Origin Resource Sharing** (compartir recursos entre orígenes).

Por seguridad, el navegador bloquea por defecto las peticiones a otro origen si el servidor no las autoriza. En este proyecto, el frontend está en el puerto `5500` y la API en el `8080`, así que el navegador considera que son orígenes distintos.

El backend lo permite añadiendo esta cabecera en las respuestas:

```http
Access-Control-Allow-Origin: *
```

Ese `*` significa “cualquier origen puede leer esta respuesta”.

Detalles importantes:

- CORS lo aplica el **navegador**, no el servidor.
- `curl` y Postman no suelen aplicar CORS, por eso pueden funcionar aunque el navegador falle.
- El backend añade la cabecera tanto en `send` (texto plano) como en `sendJson` (JSON).
- El frontend actual hace peticiones simples (`GET` y `POST` con `Content-Type: text/plain`), que no necesitan una petición previa `OPTIONS`.
- Si más adelante se envía JSON con `Content-Type: application/json`, el navegador podría enviar un `OPTIONS` de comprobación. El backend actual no lo maneja; sería una mejora futura para el alumno.

### 9.8 Las capas del backend

**Modelo (`Task`)**

Representa los datos de una tarea:

- `id`
- `titulo`
- `completada`

También sabe convertir sus datos a JSON con `toJson()`.

**Repository (`TaskRepository` e `InMemoryTaskRepository`)**

El repository se encarga del acceso a los datos.

- `TaskRepository` es una **interfaz**: dice qué operaciones existen.
- `InMemoryTaskRepository` es una **implementación**: guarda las tareas en una `List<Task>`.

Trabajar con una interfaz permite cambiar la implementación sin tocar el resto del código. Por ejemplo, más adelante se podría crear una implementación que use una base de datos.

**Service (`TaskService`)**

Contiene la lógica de negocio. Ahora mismo solo delega en el repository, pero aquí irían reglas como:

- Validar que el título no esté vacío.
- Comprobar si una tarea ya existe.
- Decidir qué hacer antes de guardar.
- Calcular datos derivados.

El service **no** debe saber nada de HTTP.

**Controller (`TaskController`)**

Recibe la petición HTTP y decide qué endpoint se ejecuta. Lee la ruta y el método, llama al service y envía la respuesta.

El controller **no** debe buscar tareas en la lista ni usar el repository directamente.

**HTTP (`HttpResponses`)**

Centraliza la escritura de respuestas:

- Pone el `Content-Type`.
- Añade la cabecera CORS.
- Envía el código de estado.
- Escribe el cuerpo.
- Cierra el `OutputStream`.

Así no se repite la misma lógica en cada endpoint.

### 9.9 Inyección de dependencias manual

En `Main` las dependencias se construyen de abajo hacia arriba:

```java
TaskRepository repository = new InMemoryTaskRepository();
TaskService service = new TaskService(repository);
TaskController controller = new TaskController(service);
```

Cada clase recibe por constructor lo que necesita:

- El service necesita un repository.
- El controller necesita un service.

Esto es **inyección de dependencias** hecha a mano. En lugar de que el service haga `new InMemoryTaskRepository()` por dentro, se lo pasamos desde fuera.

Ventajas:

- Es más fácil cambiar la implementación.
- Es más fácil probar cada clase por separado.
- Se ve claramente qué depende de qué.

Spring automatiza esta parte con su contenedor de dependencias, pero la idea es la misma.

### 9.10 Almacenamiento en memoria

Las tareas se guardan en una lista:

```java
private final List<Task> tasks = new ArrayList<>();
```

Eso significa que:

- Los datos existen mientras el programa está arrancado.
- Si reinicias el backend, vuelven las tres tareas iniciales.
- No hay base de datos ni ficheros.

Es suficiente para aprender. Más adelante se podría sustituir por una base de datos real.

### 9.11 `HttpServer` y los contextos

El servidor se crea así:

```java
HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
server.createContext("/tasks", controller::handle);
server.start();
```

`createContext` registra una ruta base. Cuando llega una petición cuya ruta empieza por `/tasks`, el servidor llama a `controller.handle(ex)`.

Importante: la coincidencia es **por prefijo**.

```text
/tasks          -> entra por el contexto /tasks
/tasks/1        -> entra por el contexto /tasks
/tasks/1/detalle -> entra por el contexto /tasks
```

Por eso el controller tiene que comprobar la ruta exacta y el método HTTP para decidir qué endpoint ejecutar.

`server.start()` arranca el servidor en un hilo propio. `main` puede terminar, pero la JVM sigue viva mientras el servidor esté escuchando.

### 9.12 `HttpExchange`

`HttpExchange` representa una petición concreta. Permite leer:

- El método: `ex.getRequestMethod()`.
- La ruta: `ex.getRequestURI().getPath()`.
- Las cabeceras: `ex.getRequestHeaders()`.
- El cuerpo: `ex.getRequestBody()`.

Y permite escribir la respuesta:

- Cabeceras: `ex.getResponseHeaders()`.
- Código y longitud: `ex.sendResponseHeaders(...)`.
- Cuerpo: `ex.getResponseBody()`.

Ese objeto es la conexión entre el mundo HTTP y el código Java.

### 9.13 Frontend: `fetch`, `async` y `await`

El frontend pide las tareas así:

```javascript
const respuesta = await fetch(API_URL + "/tasks");
const tareas = await respuesta.json();
```

- `fetch` hace la petición HTTP.
- `await` espera a que termine sin bloquear toda la página.
- `respuesta.json()` convierte el cuerpo JSON en objetos de JavaScript.

Si la respuesta no es correcta, se comprueba con `respuesta.ok` o con `respuesta.status`.

Para enviar una tarea:

```javascript
const respuesta = await fetch(API_URL + "/tasks", {
    method: "POST",
    headers: { "Content-Type": "text/plain" },
    body: titulo
});
```

`try/catch` se usa para capturar errores de red, por ejemplo si el backend no está arrancado.

### 9.14 DOM seguro

El frontend no usa `innerHTML` con datos que vienen del servidor. En su lugar crea elementos y asigna texto:

```javascript
const titulo = document.createElement("span");
titulo.textContent = tarea.titulo;
```

Esto evita que un título malicioso se interprete como HTML. Es una buena costumbre desde el primer día.

### 9.15 Servidor estático para el frontend

El frontend no necesita Java ni Python para funcionar. Solo necesita que alguien entregue sus archivos por HTTP.

Python incluye un servidor estático muy sencillo:

```bash
python3 -m http.server 5500
```

Ese comando publica la carpeta actual en `http://localhost:5500`. El navegador carga `index.html`, luego `styles.css` y `app.js`, y ejecuta el JavaScript.

Abrir el archivo con `file://` no es recomendable porque el origen cambia y las peticiones `fetch` pueden comportarse de forma distinta.

---

## 10. Recorrido de una petición

### 10.1 `GET /tasks`

1. El navegador o Postman envía `GET http://localhost:8080/tasks`.
2. `HttpServer` recibe la petición y la pasa al contexto `/tasks`.
3. `TaskController.handle` comprueba que el método es `GET` y la ruta es exactamente `/tasks`.
4. Se ejecuta `getAll(ex)`.
5. `getAll` llama a `service.findAll()`.
6. `TaskService` delega en `repository.findAll()`.
7. `InMemoryTaskRepository` devuelve su lista de tareas.
8. Cada tarea se convierte a JSON con `Task.toJson()` y se construye el array.
9. `HttpResponses.sendJson` envía `200`, el `Content-Type` JSON y la cabecera CORS.
10. El frontend recibe el array y lo pinta con `pintarTareas`.

### 10.2 `POST /tasks` (estado actual)

1. El usuario escribe un título y envía el formulario.
2. `crearTarea` hace `fetch` con método `POST` y `Content-Type: text/plain`.
3. `TaskController.handle` detecta `POST /tasks` y llama a `create(ex)`.
4. `create` es todavía un stub y responde `501 No implementado`.
5. El frontend lee la respuesta y muestra un mensaje con el código y el texto recibidos.
6. La página no se rompe: el error se muestra de forma controlada.

Este recorrido sirve para entender que el frontend y el backend son independientes. Uno puede estar incompleto y el otro debe saber reaccionar.

---

## 11. Endpoints

| Método | Ruta | Estado | Comportamiento esperado |
| --- | --- | --- | --- |
| `GET` | `/tasks` | Implementado | Devuelve todas las tareas en JSON |
| `GET` | `/tasks/{id}` | TODO | Devuelve una tarea o `404` si no existe |
| `POST` | `/tasks` | TODO | Crea una tarea y devuelve `201` |
| `PUT` | `/tasks/{id}/completar` | TODO | Marca una tarea como completada |
| `DELETE` | `/tasks/{id}` | TODO | Elimina una tarea |

Rutas actuales del código:

- `GET /tasks` → `getAll`
- `GET /tasks/...` → `getById` (stub `501`)
- `POST /tasks` → `create` (stub `501`)
- Cualquier otro caso → `404 No encontrado`

---

## 12. Tareas para el alumno

El objetivo es completar los endpoints que faltan sin romper lo que ya funciona.

### 12.1 `GET /tasks/{id}`

Debe:

- Leer el id de la ruta.
- Validar que es un número.
- Pedir la tarea al service.
- Responder `200` con la tarea en JSON si existe.
- Responder `404` si no existe.
- Responder `400` si el id no es válido.

Pistas:

- Añade `findById` al service y al repository.
- Añade el método a la interfaz **y** a la implementación en memoria.
- No busques en la lista desde el controller.

### 12.2 `POST /tasks`

Debe:

- Leer el body de la petición.
- Validar que el título no esté vacío.
- Crear una tarea con un id nuevo.
- Guardarla en el repository.
- Responder `201` con la tarea creada.
- Responder `400` si los datos no son válidos.

Pistas:

- El frontend envía el título como texto plano.
- Necesitarás decidir cómo calcular el siguiente id.
- Añade `save` o `create` en el service y en el repository.

### 12.3 `PUT /tasks/{id}/completar`

Debe:

- Leer el id.
- Buscar la tarea.
- Marcarla como completada.
- Responder `200` o `204`.
- Responder `404` si no existe.

### 12.4 `DELETE /tasks/{id}`

Debe:

- Leer el id.
- Eliminar la tarea.
- Responder `204` si se ha eliminado.
- Responder `404` si no existe.

### Orden recomendado

1. `GET /tasks/{id}`: es el más parecido a `GET /tasks`.
2. `POST /tasks`: obliga a leer el body y generar ids.
3. `PUT /tasks/{id}/completar`: reutiliza la búsqueda por id.
4. `DELETE /tasks/{id}`: completa el ciclo.

### Mejoras opcionales

- Manejar `OPTIONS` para peticiones CORS con preflight.
- Añadir tests.
- Sustituir la lista en memoria por una base de datos.
- Separar la construcción de JSON en una librería.
- Migrar el backend a Spring Boot y comparar cuánto código desaparece.

---

## 13. Guía rápida para añadir un endpoint

El detalle completo está en [`todo-api/README.md`](todo-api/README.md). Resumen:

1. **Enrutar**: añade la condición en `TaskController.handle` comprobando método y ruta.
2. **Crear el método** privado del endpoint en el controller.
3. **Leer la petición**: ruta, query, body o cabeceras con `HttpExchange`.
4. **Llamar al service**, nunca al repository desde el controller.
5. **Ampliar las capas** si hace falta: service, interfaz del repository e implementación.
6. **Responder** con `HttpResponses.send` o `HttpResponses.sendJson` y el código adecuado.
7. **Probar** el caso correcto y también los casos de error.

Checklist:

- ¿Compila?
- ¿Responde el código esperado?
- ¿Lo probé en Postman o con `curl`?
- ¿Probé un id inexistente?
- ¿Probé datos inválidos?
- ¿El frontend sigue funcionando?

---

## 14. Errores habituales

### El puerto 8080 está ocupado

Mensaje típico:

```text
BindException: Address already in use: bind
```

Suele significar que el backend ya está arrancado en otra terminal o en el IDE. Ciérralo antes de volver a ejecutar.

### El frontend no conecta

Si aparece:

```text
No se pudo conectar con el servidor. ¿Está arrancado?
```

Comprueba:

- Que el backend está en `http://localhost:8080`.
- Que la URL de `API_URL` en `app.js` es correcta.
- Que no hay un firewall bloqueando el puerto.

### Error de CORS en la consola del navegador

El navegador puede mostrar un mensaje parecido a:

```text
Access to fetch at 'http://localhost:8080/tasks' from origin
'http://localhost:5500' has been blocked by CORS policy
```

Significa que el servidor no ha enviado la cabecera `Access-Control-Allow-Origin` o que el backend no está arrancado.

Revisa `HttpResponses` y reinicia el servidor después de cambiar el código.

### `404` cuando esperaba `501`

- `404`: el controller no ha encontrado una condición que coincida.
- `501`: la condición existe, pero el método todavía no está implementado.

### Ruta con barra final

`/tasks` y `/tasks/` no son iguales para `equals`. Si usas `equals("/tasks")`, la segunda ruta no coincide.

Además, `/tasks/` empieza por `/tasks/`, así que puede acabar en `getById` con un id vacío. Valida antes de convertir.

### `NumberFormatException`

Ocurre al hacer:

```java
Integer.parseInt("abc");
```

Solución: validar el texto o capturar el error y responder `400`.

### Postman se queda cargando

Puede pasar si no se cierra el `OutputStream` de la respuesta. En este proyecto lo cierra `HttpResponses` con `try-with-resources`.

### Los datos no coinciden entre endpoints

Puede pasar si se crean dos instancias distintas del repository. Debe existir una sola instancia compartida, creada en `Main` y pasada a los services.

### Abrir el frontend con `file://`

Aunque a veces funciona, el origen es distinto y las peticiones al backend pueden fallar. Usa un servidor local en el puerto `5500`.

---

## 15. De este proyecto a Spring

Cuando aprendas Spring, verás que muchas de estas piezas siguen existiendo, pero el framework las gestiona por ti.

| En este proyecto | En Spring |
| --- | --- |
| `Main` con `new` en cadena | Contenedor de dependencias de Spring |
| `createContext("/tasks", ...)` | `@RequestMapping` |
| `if` de método + ruta | `@GetMapping`, `@PostMapping`, etc. |
| Leer el id de la ruta | `@PathVariable` |
| Leer el body | `@RequestBody` |
| `HttpResponses.send(...)` | `ResponseEntity` |
| `TaskRepository` como interfaz | `JpaRepository` |
| JSON construido a mano | Jackson automático |
| Lista en memoria | Base de datos |

La diferencia principal es que Spring elimina mucho código repetitivo. La ventaja de haber hecho este proyecto antes es que sabrás **qué está haciendo Spring por debajo**.

---

## 16. Glosario

- **API**: contrato que permite comunicar dos programas.
- **REST**: estilo de diseño de APIs basado en recursos y métodos HTTP.
- **Endpoint**: cada combinación de método y ruta que ofrece una API.
- **HTTP**: protocolo de comunicación de la web.
- **JSON**: formato de texto para representar datos.
- **Cabecera**: información adicional de una petición o respuesta.
- **Body**: cuerpo con los datos de una petición o respuesta.
- **Código de estado**: número que indica el resultado de una petición.
- **CORS**: mecanismo de seguridad del navegador para peticiones entre orígenes.
- **Origen**: combinación de protocolo, host y puerto.
- **Puerto**: número que identifica un servicio en una máquina.
- **Controller**: capa que atiende HTTP y elige el endpoint.
- **Service**: capa con la lógica de negocio.
- **Repository**: capa de acceso a datos.
- **Modelo**: clase que representa los datos.
- **Inyección de dependencias**: pasar a una clase lo que necesita en lugar de crearlo dentro.
- **`fetch`**: función del navegador para hacer peticiones HTTP.
- **`async` / `await`**: forma de escribir código asíncrono de manera legible.
- **DOM**: representación de la página HTML que el JavaScript puede modificar.
- **Servidor estático**: servidor que entrega archivos sin ejecutar lógica de backend.

---

## 17. Recursos

- [Documentación de `HttpServer` en Java 23](https://docs.oracle.com/en/java/javase/23/docs/api/jdk.httpserver/com/sun/net/httpserver/HttpServer.html)
- [MDN: HTTP](https://developer.mozilla.org/es/docs/Web/HTTP)
- [MDN: CORS](https://developer.mozilla.org/es/docs/Web/HTTP/CORS)
- [MDN: Fetch API](https://developer.mozilla.org/es/docs/Web/API/Fetch_API/Using_Fetch)
- [JSON en español](https://www.json.org/json-es.html)
- [Spring: guía de servicios REST](https://spring.io/guides/gs/rest-service/)

---

Proyecto con fines educativos. La mejor forma de aprenderlo es arrancarlo, probar los endpoints y completar los TODO uno a uno.
