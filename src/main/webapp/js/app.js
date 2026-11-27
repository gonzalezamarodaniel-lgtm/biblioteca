'use strict';

/* ===================================================================
 *  Frontend de la Biblioteca: JavaScript vanilla + fetch.
 *  Todo el contenido dinámico se inserta con textContent (sin innerHTML)
 *  para evitar inyección de HTML/XSS.
 * =================================================================== */

// ---------------------------------------------------------------- utilidades

const $ = (sel, root = document) => root.querySelector(sel);

function el(tag, props = {}, ...children) {
    const node = document.createElement(tag);
    Object.entries(props).forEach(([k, v]) => {
        if (k === 'class') node.className = v;
        else if (k.startsWith('on')) node.addEventListener(k.slice(2), v);
        else node.setAttribute(k, v);
    });
    children.flat().forEach(c => node.append(c));
    return node;
}

let pendientes = 0;
function setLoading(delta) {
    pendientes += delta;
    $('#loading').hidden = pendientes <= 0;
}

let mensajeTimer;
function mostrarMensaje(texto, tipo = 'ok') {
    const box = $('#mensaje');
    box.textContent = texto;
    box.className = 'mensaje ' + tipo;
    box.hidden = false;
    clearTimeout(mensajeTimer);
    mensajeTimer = setTimeout(() => { box.hidden = true; }, 5000);
}

/** Llamada a la API. Lanza Error con el mensaje del servidor si la respuesta no es 2xx. */
async function api(path, method = 'GET', body) {
    setLoading(1);
    try {
        const resp = await fetch('api/' + path, {
            method,
            headers: body ? { 'Content-Type': 'application/json' } : {},
            body: body ? JSON.stringify(body) : undefined
        });
        let data = null;
        try { data = await resp.json(); } catch (e) { /* respuesta sin cuerpo JSON */ }
        if (!resp.ok) {
            throw new Error((data && data.error) || 'Error del servidor (' + resp.status + ')');
        }
        return data;
    } catch (e) {
        if (e instanceof TypeError) {
            throw new Error('No se pudo conectar con el servidor');
        }
        throw e;
    } finally {
        setLoading(-1);
    }
}

function vacio(tbody, columnas, texto) {
    tbody.replaceChildren(el('tr', {}, el('td', { class: 'vacio', colspan: columnas }, texto)));
}

function botonesFila(onEditar, onBorrar) {
    return el('td', { class: 'acciones' },
        el('button', { class: 'btn small', type: 'button', onclick: onEditar }, 'Editar'), ' ',
        el('button', { class: 'btn small danger', type: 'button', onclick: onBorrar }, 'Borrar'));
}

function resetForm(form) {
    form.reset();
    form.elements.id.value = '';
    $('.cancel', form).hidden = true;
    form.querySelector('[type=submit]').textContent = 'Guardar';
}

function modoEdicion(form) {
    $('.cancel', form).hidden = false;
    form.querySelector('[type=submit]').textContent = 'Actualizar';
    form.scrollIntoView({ behavior: 'smooth', block: 'start' });
}

/** Ejecuta una acción mostrando el resultado (éxito o error) al usuario. */
async function ejecutar(accion, mensajeOk) {
    try {
        await accion();
        if (mensajeOk) mostrarMensaje(mensajeOk, 'ok');
    } catch (e) {
        mostrarMensaje(e.message, 'error');
    }
}

// ---------------------------------------------------------------- estado

let autores = [];
let categorias = [];
let libros = [];

// ---------------------------------------------------------------- pestañas

document.querySelectorAll('.tab-btn').forEach(btn => {
    btn.addEventListener('click', () => {
        document.querySelectorAll('.tab-btn').forEach(b => b.classList.toggle('active', b === btn));
        document.querySelectorAll('.tab').forEach(t => t.classList.toggle('active', t.id === 'tab-' + btn.dataset.tab));
    });
});

// ================================================================ AUTORES

const formAutor = $('#form-autor');

async function cargarAutores() {
    autores = await api('autores');
    const tbody = $('#tabla-autores');
    if (autores.length === 0) {
        vacio(tbody, 3, 'No hay autores todavía');
    } else {
        tbody.replaceChildren(...autores.map(a => el('tr', {},
            el('td', {}, a.nombre),
            el('td', {}, a.nacionalidad || '—'),
            botonesFila(() => editarAutor(a), () => borrarAutor(a)))));
    }
    rellenarSelectAutores();
}

function editarAutor(a) {
    formAutor.elements.id.value = a.id;
    formAutor.elements.nombre.value = a.nombre;
    formAutor.elements.nacionalidad.value = a.nacionalidad || '';
    modoEdicion(formAutor);
}

function borrarAutor(a) {
    if (!confirm('¿Borrar al autor "' + a.nombre + '"?')) return;
    ejecutar(async () => {
        await api('autores/' + a.id, 'DELETE');
        await cargarAutores();
    }, 'Autor eliminado');
}

formAutor.addEventListener('submit', e => {
    e.preventDefault();
    const f = formAutor.elements;
    const datos = { nombre: f.nombre.value, nacionalidad: f.nacionalidad.value };
    const id = f.id.value;
    ejecutar(async () => {
        await (id ? api('autores/' + id, 'PUT', datos) : api('autores', 'POST', datos));
        resetForm(formAutor);
        await Promise.all([cargarAutores(), cargarLibros()]);
    }, id ? 'Autor actualizado' : 'Autor creado');
});
$('.cancel', formAutor).addEventListener('click', () => resetForm(formAutor));

// ================================================================ CATEGORÍAS

const formCategoria = $('#form-categoria');

async function cargarCategorias() {
    categorias = await api('categorias');
    const tbody = $('#tabla-categorias');
    if (categorias.length === 0) {
        vacio(tbody, 2, 'No hay categorías todavía');
    } else {
        tbody.replaceChildren(...categorias.map(c => el('tr', {},
            el('td', {}, c.nombre),
            botonesFila(() => editarCategoria(c), () => borrarCategoria(c)))));
    }
    rellenarChecksCategorias();
}

function editarCategoria(c) {
    formCategoria.elements.id.value = c.id;
    formCategoria.elements.nombre.value = c.nombre;
    modoEdicion(formCategoria);
}

function borrarCategoria(c) {
    if (!confirm('¿Borrar la categoría "' + c.nombre + '"?')) return;
    ejecutar(async () => {
        await api('categorias/' + c.id, 'DELETE');
        await Promise.all([cargarCategorias(), cargarLibros()]);
    }, 'Categoría eliminada');
}

formCategoria.addEventListener('submit', e => {
    e.preventDefault();
    const f = formCategoria.elements;
    const datos = { nombre: f.nombre.value };
    const id = f.id.value;
    ejecutar(async () => {
        await (id ? api('categorias/' + id, 'PUT', datos) : api('categorias', 'POST', datos));
        resetForm(formCategoria);
        await Promise.all([cargarCategorias(), cargarLibros()]);
    }, id ? 'Categoría actualizada' : 'Categoría creada');
});
$('.cancel', formCategoria).addEventListener('click', () => resetForm(formCategoria));

// ================================================================ LIBROS

const formLibro = $('#form-libro');

function rellenarSelectAutores() {
    const select = formLibro.elements.autorId;
    const actual = select.value;
    select.replaceChildren(
        el('option', { value: '' }, '— Selecciona un autor —'),
        ...autores.map(a => el('option', { value: a.id }, a.nombre)));
    select.value = actual;
}

function rellenarChecksCategorias(seleccionadas) {
    const cont = $('#libro-categorias');
    const marcadas = seleccionadas || idsCategoriasMarcadas();
    if (categorias.length === 0) {
        cont.replaceChildren(el('span', {}, 'No hay categorías (créalas en la pestaña Categorías)'));
        return;
    }
    cont.replaceChildren(...categorias.map(c => {
        const input = el('input', { type: 'checkbox', value: c.id });
        input.checked = marcadas.includes(c.id);
        return el('label', {}, input, c.nombre);
    }));
}

function idsCategoriasMarcadas() {
    return [...document.querySelectorAll('#libro-categorias input:checked')].map(i => Number(i.value));
}

async function cargarLibros() {
    libros = await api('libros');
    const tbody = $('#tabla-libros');
    if (libros.length === 0) {
        vacio(tbody, 6, 'No hay libros todavía');
        return;
    }
    tbody.replaceChildren(...libros.map(l => el('tr', {},
        el('td', {}, l.titulo),
        el('td', {}, l.autorNombre || '—'),
        el('td', {}, String(l.anio)),
        el('td', {}, l.isbn),
        el('td', {}, (l.categorias || []).map(c => el('span', { class: 'badge' }, c.nombre))),
        botonesFila(() => editarLibro(l), () => borrarLibro(l)))));
}

function editarLibro(l) {
    const f = formLibro.elements;
    f.id.value = l.id;
    f.titulo.value = l.titulo;
    f.isbn.value = l.isbn;
    f.anio.value = l.anio;
    f.autorId.value = l.autorId;
    rellenarChecksCategorias(l.categoriaIds || []);
    modoEdicion(formLibro);
}

function borrarLibro(l) {
    if (!confirm('¿Borrar el libro "' + l.titulo + '"?')) return;
    ejecutar(async () => {
        await api('libros/' + l.id, 'DELETE');
        await cargarLibros();
    }, 'Libro eliminado');
}

formLibro.addEventListener('submit', e => {
    e.preventDefault();
    const f = formLibro.elements;
    const datos = {
        titulo: f.titulo.value,
        isbn: f.isbn.value,
        anio: f.anio.value === '' ? null : Number(f.anio.value),
        autorId: f.autorId.value === '' ? null : Number(f.autorId.value),
        categoriaIds: idsCategoriasMarcadas()
    };
    const id = f.id.value;
    ejecutar(async () => {
        await (id ? api('libros/' + id, 'PUT', datos) : api('libros', 'POST', datos));
        resetForm(formLibro);
        rellenarChecksCategorias([]);
        await cargarLibros();
    }, id ? 'Libro actualizado' : 'Libro creado');
});
$('.cancel', formLibro).addEventListener('click', () => {
    resetForm(formLibro);
    rellenarChecksCategorias([]);
});

// ================================================================ arranque

ejecutar(async () => {
    await Promise.all([cargarAutores(), cargarCategorias()]);
    await cargarLibros();
});
