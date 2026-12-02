# todo-front

Front básico de la lista de tareas. Está hecho con HTML, CSS y JavaScript puro: sin frameworks, sin npm y sin librerías.

## 1. Arranca el backend

El front llama a la API en `http://localhost:8080`, así que el backend debe estar arrancado:

```bash
cd ../todo-api
mvn clean compile
java -cp target/classes com.todo.Main
```

## 2. Sirve el front

Desde la carpeta `todo-front`, abre una terminal y ejecuta:

```bash
python3 -m http.server 5500
```

En Windows, si no tienes `python3`, usa:

```bash
py -m http.server 5500
```

Después abre en el navegador:

```text
http://localhost:5500
```

También puedes usar la extensión **Live Server** de VS Code: clic derecho sobre `index.html` y **Open with Live Server**.

El front se sirve en el puerto `5500` y el backend en el `8080`. Son orígenes distintos, por eso el backend envía la cabecera CORS.

## Si ves un error de CORS en la consola del navegador

CORS es una norma de seguridad del navegador para peticiones entre orígenes distintos (por ejemplo, del puerto `5500` al `8080`).
Significa que el servidor no ha autorizado esa petición con la cabecera `Access-Control-Allow-Origin`.
Comprueba que el backend está arrancado en el puerto `8080` y que has reiniciado el servidor después de los cambios.
