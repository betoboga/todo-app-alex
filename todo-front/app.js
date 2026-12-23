const API_URL = "http://localhost:8080";

const listaTareas = document.getElementById("lista-tareas");
const cajaMensaje = document.getElementById("mensaje");
const formNueva = document.getElementById("form-nueva");
const inputTitulo = document.getElementById("titulo");
const formBuscar = document.getElementById("form-buscar");
const inputId = document.getElementById("id-tarea");
const botonesImportancia = document.querySelectorAll(".opcion-importancia");
let importanciaSeleccionada = "";

// Pide las tareas y aplica el filtro de importancia seleccionado
async function cargarTareas() {
    const importancia = importanciaSeleccionada;

    try {
        const url = importancia
            ? API_URL + "/tasks/importancia/" + encodeURIComponent(importancia)
            : API_URL + "/tasks";
        const respuesta = await fetch(url, { method: "GET" });

        if (importanciaSeleccionada !== importancia) {
            return;
        }

        if (!respuesta.ok) {
            listaTareas.textContent = "";
            mostrarMensaje("Error " + respuesta.status + " al cargar las tareas.", "error");
            return;
        }

        const tareas = await respuesta.json();
        pintarTareas(tareas, importancia);
        mostrarMensaje("", "");
    } catch (error) {
        if (importanciaSeleccionada !== importancia) {
            return;
        }

        listaTareas.textContent = "";
        mostrarMensaje("No se pudo conectar con el servidor. ¿Está arrancado?", "error");
    }
}

// Crea la lista visual a partir de los datos recibidos
function pintarTareas(tareas, importancia) {
    listaTareas.textContent = "";

    if (tareas.length === 0) {
        const vacio = document.createElement("li");
        vacio.className = "vacio";
        vacio.textContent = importancia
            ? "No hay tareas de importancia " + importancia + "."
            : "No hay tareas todavía";
        listaTareas.appendChild(vacio);
        return;
    }

    for (const tarea of tareas) {
        const item = document.createElement("li");
        item.className = "tarea";

        const titulo = document.createElement("span");
        titulo.className = "titulo";
        titulo.textContent = tarea.titulo;

        const estado = document.createElement("span");
        estado.className = "estado " + (tarea.completada ? "completada" : "pendiente");
        estado.textContent = tarea.completada ? "Completada" : "Pendiente";

        item.appendChild(titulo);
        item.appendChild(estado);
        listaTareas.appendChild(item);
    }
}

// Envía una tarea nueva al servidor
async function crearTarea(titulo) {
    try {
        const respuesta = await fetch(API_URL + "/tasks", {
            method: "POST",
            headers: { "Content-Type": "text/plain" },
            body: titulo
        });

        const texto = await respuesta.text();

        if (respuesta.status === 201) {
            await cargarTareas();
            mostrarMensaje("Tarea creada.", "ok");
            return true;
        }

        mostrarMensaje("Error " + respuesta.status + ": " + texto, "error");
        return false;
    } catch (error) {
        mostrarMensaje("No se pudo conectar con el servidor. ¿Está arrancado?", "error");
        return false;
    }
}

// Busca una tarea por id y muestra la respuesta tal cual
async function buscarPorId(id) {
    try {
        const respuesta = await fetch(API_URL + "/tasks/" + id);
        const texto = await respuesta.text();

        if (respuesta.ok) {
            mostrarMensaje("Resultado: " + texto, "ok");
        } else {
            mostrarMensaje("Error " + respuesta.status + ": " + texto, "error");
        }
    } catch (error) {
        mostrarMensaje("No se pudo conectar con el servidor. ¿Está arrancado?", "error");
    }
}

// Muestra un mensaje visible; con texto vacío lo oculta
function mostrarMensaje(texto, tipo) {
    cajaMensaje.textContent = texto;
    cajaMensaje.className = "mensaje " + tipo;
    cajaMensaje.hidden = texto === "";
}

formNueva.addEventListener("submit", async (evento) => {
    evento.preventDefault();
    const titulo = inputTitulo.value.trim();

    if (titulo === "") {
        mostrarMensaje("Escribe un título para la tarea.", "error");
        return;
    }

    const creada = await crearTarea(titulo);

    if (creada) {
        inputTitulo.value = "";
    }
});

formBuscar.addEventListener("submit", async (evento) => {
    evento.preventDefault();
    const id = inputId.value.trim();

    if (id === "") {
        mostrarMensaje("Escribe un id para buscar.", "error");
        return;
    }

    await buscarPorId(id);
});

for (const boton of botonesImportancia) {
    boton.addEventListener("click", () => {
        importanciaSeleccionada = boton.dataset.importancia;

        for (const opcion of botonesImportancia) {
            const seleccionada = opcion === boton;
            opcion.classList.toggle("activa", seleccionada);
            opcion.setAttribute("aria-pressed", String(seleccionada));
        }

        cargarTareas();
    });
}

cargarTareas();
