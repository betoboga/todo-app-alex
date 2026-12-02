# todo-api

Guía de funcionamiento de una API de tareas muy sencilla, escrita para un alumno de DAW que ya sabe Java básico y todavía no conoce Spring.

---

## 1. Qué es este proyecto

Es una **API REST de tareas** hecha con **Java 23**, sin Spring y sin dependencias externas.

Usa únicamente `com.sun.net.httpserver.HttpServer`, el servidor HTTP que viene incluido en el JDK. No hay base de datos: las tareas se guardan en memoria mientras el programa está arrancado.

La idea es ver con claridad las piezas de una API (modelo, repositorio, servicio, controlador y servidor) sin que un framework las esconda.

### Puesta en marcha

#### Compilar

```bash
mvn clean compile
```

#### Ejecutar

```bash
java -cp target/classes com.todo.Main
```

Verás en la consola:

```
Servidor en http://localhost:8080
main terminado
```

Que aparezca `main terminado` **no significa que el servidor se haya parado**. El servidor sigue escuchando en un hilo propio. Para detenerlo, pulsa `Ctrl + C` en la terminal.

#### Probar GET /tasks en Postman

En Postman crea una petición:

- Método: `GET`
- URL: `http://localhost:8080/tasks`
- Pulsa **Send**.

Respuesta esperada: código `200 OK`, `Content-Type: application/json; charset=utf-8` y, como cuerpo, un array JSON:

```json
[
  {"id":1,"titulo":"Aprender Java","completada":true},
  {"id":2,"titulo":"Crear la API de tareas","completada":false},
  {"id":3,"titulo":"Probar GET /tasks en Postman","completada":false}
]
```

La respuesta también incluye la cabecera `Access-Control-Allow-Origin: *` para permitir las peticiones del frontend.

#### Endpoints pendientes

Estos endpoints están preparados como TODO para que los implemente el alumno:

- `GET /tasks/1` responde `501 No implementado`.
- `POST /tasks` responde `501 No implementado`.

Cualquier otra ruta o método responde `404` con el texto `No encontrado`.

---

## 2. Estructura de paquetes

```text
todo-api/
├── pom.xml
└── src/main/java/
    └── com/todo/
        ├── Main.java
        ├── controller/
        │   └── TaskController.java
        ├── service/
        │   └── TaskService.java
        ├── repository/
        │   ├── TaskRepository.java
        │   └── InMemoryTaskRepository.java
        ├── model/
        │   └── Task.java
        └── http/
            └── HttpResponses.java
```

Responsabilidad de cada pieza:

- **`Main`**: arranca el servidor y construye las demás clases. Es el punto de entrada.
- **`controller/TaskController`**: recibe la petición HTTP, decide qué endpoint se ha llamado, pide los datos al service y envía la respuesta.
- **`service/TaskService`**: contiene la lógica de negocio. Por ahora solo delega en el repository, pero aquí irían las reglas de la aplicación.
- **`repository/TaskRepository`**: interfaz que define qué operaciones de datos existen. No sabe nada de HTTP.
- **`repository/InMemoryTaskRepository`**: implementación de la interfaz que guarda las tareas en una lista en memoria.
- **`model/Task`**: representa una tarea con sus datos (`id`, `titulo`, `completada`).
- **`http/HttpResponses`**: utilidad común para escribir una respuesta HTTP correctamente.

---

## 3. Cómo viaja una petición

```text
Postman
   |
   v
HttpServer (puerto 8080)
   |
   v
createContext("/tasks")  ->  TaskController.handle(ex)
   |
   v
getAll(ex) / getById(ex) / create(ex)
   |
   v
TaskService
   |
   v
TaskRepository (interfaz)  ->  InMemoryTaskRepository
   |
   v
HttpResponses.send / sendJson
   |
   v
Postman
```

Qué hace cada capa y qué **no** debe hacer:

- **Controller**: lee la petición, elige el método del endpoint, llama al service y responde. **No** accede a los datos ni decide reglas de negocio.
- **Service**: aplica la lógica y coordina el repository. **No** usa `HttpExchange` ni decide códigos HTTP.
- **Repository**: lee y guarda datos. **No** decide códigos HTTP ni escribe mensajes para el usuario.
- **Model**: solo guarda datos. **No** sabe de HTTP ni de persistencia.
- **HttpResponses**: solo escribe la respuesta HTTP. **No** contiene lógica de negocio.

La dirección importante es siempre esta: **controller -> service -> repository**. El controller nunca llama al repository directamente.

---

## 4. Qué hace el Main (línea a línea)

```java
TaskRepository repository = new InMemoryTaskRepository();
TaskService service = new TaskService(repository);
TaskController controller = new TaskController(service);

HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
server.createContext("/tasks", controller::handle);
server.start();

System.out.println("Servidor en http://localhost:8080");
System.out.println("main terminado");
```

### Inyección manual de dependencias

Las tres primeras líneas construyen las capas **de abajo hacia arriba**:

1. Se crea el repository, porque no depende de nadie.
2. Se crea el service pasándole el repository, porque el service lo necesita.
3. Se crea el controller pasándole el service, porque el controller lo necesita.

Esto es inyección de dependencias hecha a mano: cada clase recibe por constructor lo que necesita. Si el orden se cambia, no compila, porque todavía no existiría el objeto que hay que pasar.

### `HttpServer.create`

```java
HttpServer.create(new InetSocketAddress(8080), 0)
```

Crea el servidor y lo deja preparado en el puerto `8080`. El segundo parámetro (`0`) es el tamaño de la cola de conexiones pendientes; con `0` se usa el valor por defecto.

### `createContext`

```java
server.createContext("/tasks", controller::handle)
```

Registra una ruta base y le dice al servidor qué método atenderá las peticiones.

`createContext` **coincide por prefijo**, no por igualdad. Por eso el contexto `/tasks` recibe tanto `/tasks` como `/tasks/5` o `/tasks/5/completar`. Después, dentro de `handle`, se decide qué endpoint concreto se ejecuta.

### `start`

```java
server.start()
```

Arranca el servidor en un hilo propio. `main` termina enseguida, pero la JVM sigue viva porque el servidor mantiene un hilo escuchando. Por eso se imprime `main terminado` y aun así el programa sigue funcionando.

---

## 5. Cómo añadir un método nuevo a un controller existente

Ejemplo guiado con `GET /tasks/{id}`. **No copies una solución completa**: sigue los pasos y escribe tú la lógica.

### a) Añadir la condición en `handle`

`handle` solo decide qué método se ejecuta. La condición debe comprobar **método HTTP + ruta**.

En este proyecto esa condición ya existe:

```java
} else if (metodo.equals("GET") && ruta.startsWith("/tasks/")) {
    getById(ex);
}
```

Si añades otro endpoint, crea una condición parecida **antes** del `else` final que responde `404`.

### b) Crear el método privado del endpoint

Cada endpoint tiene su propio método privado. El de este ejemplo ya existe como stub:

```java
private void getById(HttpExchange ex) throws IOException {
    // aquí irá la lógica
}
```

Dentro sustituirás el `501` por el comportamiento real.

### c) Leer lo que necesites de la petición

Para leer la ruta:

```java
String ruta = ex.getRequestURI().getPath();
String idTexto = ruta.substring("/tasks/".length());
int id = Integer.parseInt(idTexto);
```

Ese `substring` funciona si la ruta es exactamente `/tasks/5`. Si puede haber barras adicionales, valida antes de convertir.

Para leer el cuerpo de un `POST`:

```java
String body = new String(
        ex.getRequestBody().readAllBytes(),
        StandardCharsets.UTF_8
);
```

Necesitarás importar `java.nio.charset.StandardCharsets`.

### d) Llamar al service, nunca al repository directamente

```java
Task task = service.findById(id);
```

`findById` todavía no existe en el service: lo añadirás en el paso siguiente. El controller no debe buscar en la lista ni tocar `InMemoryTaskRepository`.

### e) Añadir el método en el service y en el repository

Si el endpoint necesita una operación nueva, añádela en **las tres piezas**:

En `TaskService`:

```java
public Task findById(int id) {
    return repository.findById(id);
}
```

En la interfaz `TaskRepository`:

```java
Task findById(int id);
```

Y en `InMemoryTaskRepository` debes implementar ese método. Si te olvidas de la implementación, el proyecto no compila.

### f) Responder con `HttpResponses.sendJson`

```java
HttpResponses.sendJson(ex, 200, task.toJson());
```

Elige el código según el resultado:

- Si la tarea existe: `200`.
- Si no existe: `404`.
- Si el id no es un número: `400`.

### Códigos de estado habituales

| Código | Nombre | Cuándo usarlo |
| --- | --- | --- |
| `200` | OK | La operación ha funcionado y devuelves datos. |
| `201` | Created | Has creado un recurso nuevo. |
| `204` | No Content | Ha funcionado, pero no devuelves cuerpo (por ejemplo, un `DELETE`). |
| `400` | Bad Request | La petición del cliente está mal: falta un dato, el id no es un número, etc. |
| `404` | Not Found | La ruta o el recurso no existe. |
| `405` | Method Not Allowed | La ruta existe, pero ese método HTTP no está permitido. |
| `500` | Internal Server Error | Ha fallado algo inesperado en el servidor. |
| `501` | Not Implemented | El endpoint todavía no está implementado (los stubs actuales). |

### Checklist final

Antes de dar un endpoint por terminado, comprueba:

- ¿Compila?
- ¿Lo probé en Postman?
- ¿Probé también el caso de error? Por ejemplo, un id que no existe o un id que no es un número.

---

## 6. Cómo añadir un controller nuevo

Imagina que quieres añadir categorías. Los pasos son los mismos que ya sigue `TaskController`, pero con clases nuevas:

1. Crear un modelo, por ejemplo `model/Category.java`.
2. Crear la interfaz `repository/CategoryRepository.java`.
3. Crear su implementación, por ejemplo `repository/InMemoryCategoryRepository.java`.
4. Crear `service/CategoryService.java`, que recibe el repository por constructor.
5. Crear `controller/CategoryController.java`, con su propio método `handle(HttpExchange ex)`.
6. Construirlo todo en `Main` de abajo hacia arriba y registrar su ruta.

En el `Main` tendrías **dos controllers**, cada uno con su ruta base:

```java
TaskRepository taskRepository = new InMemoryTaskRepository();
TaskService taskService = new TaskService(taskRepository);
TaskController taskController = new TaskController(taskService);

CategoryRepository categoryRepository = new InMemoryCategoryRepository();
CategoryService categoryService = new CategoryService(categoryRepository);
CategoryController categoryController = new CategoryController(categoryService);

HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
server.createContext("/tasks", taskController::handle);
server.createContext("/categories", categoryController::handle);
server.start();
```

Cada controller tiene su propio `handle` y su propia ruta base. El controller de tareas no atiende categorías, y el de categorías no atiende tareas.

`createContext` coincide por prefijo. Si dos contextos pudieran coincidir, **gana el más específico**, es decir, el que tiene la ruta más larga. Por ejemplo, entre `/tasks` y `/tasks/5`, una petición a `/tasks/5/completar` entraría por `/tasks/5`.

### Compartir datos entre services

Si dos services necesitan los mismos datos, deben recibir **la misma instancia** del repository:

```java
TaskRepository repository = new InMemoryTaskRepository();
TaskService taskService = new TaskService(repository);
// Otro service que también use tareas debe recibir esta misma variable repository
```

No crees un `new InMemoryTaskRepository()` dentro de cada service. Si lo haces, cada uno tendrá su propia lista y los datos no coincidirán: una tarea creada en un sitio no aparecerá en el otro.

---

## 7. Errores habituales

- **Puerto 8080 ocupado (`BindException`)**: normalmente ya tienes el programa arrancado en otra terminal o en el IDE. Ciérralo antes de volver a ejecutar. El mensaje suele ser `Address already in use: bind`.
- **Ruta con barra final (`/tasks/`)**: `ruta.equals("/tasks")` es `false` para `/tasks/`. Además, `/tasks/` sí empieza por `/tasks/`, así que puede acabar en `getById` con un id vacío. Decide si quieres aceptar esa ruta o rechazarla, y valida antes de convertir el id.
- **`NumberFormatException` al convertir el id**: `Integer.parseInt("abc")` lanza una excepción. Valida el texto o captura el error y responde `400 Bad Request`.
- **Olvidar cerrar el `OutputStream`**: si no se cierra, Postman puede quedarse cargando. En este proyecto lo cierra `HttpResponses.send` con `try-with-resources`.
- **Crear dos instancias del mismo repository**: cada una tendrá su propia lista. Crea el repository una vez en `Main` y pásalo a todos los services que lo necesiten.

---

## 8. Pistas hacia Spring

Cuando conozcas Spring, verás que las ideas son las mismas, pero el framework escribe por ti gran parte del código:

| En este proyecto | En Spring |
| --- | --- |
| `Main` con `new` en cadena | Contenedor de Spring |
| `createContext("/tasks", ...)` | `@RequestMapping` |
| `if` de método + ruta | `@GetMapping`, `@PostMapping`, etc. |
| Leer el id de la ruta | `@PathVariable` |
| Leer el body | `@RequestBody` |
| `HttpResponses.send(...)` | `ResponseEntity` |
| Repository como interfaz | `JpaRepository` |

En Spring haces lo mismo, pero el framework lo automatiza.
