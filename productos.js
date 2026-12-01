/* Tienda de Ropa AYB - gestión de productos (HU03 a HU07) */

/* ---------- Cambio de vista (una sola pantalla) ---------- */
function leerSesion() {
  try { return sessionStorage.getItem("aybUsuario"); } catch (e) { return null; }
}
function guardarSesion(usuario) {
  try {
    if (usuario) sessionStorage.setItem("aybUsuario", usuario);
    else sessionStorage.removeItem("aybUsuario");
  } catch (e) { /* almacenamiento no disponible */ }
}

// Muestra el módulo de productos: solo usuarios autenticados (HU07).
function mostrarTienda(usuario) {
  guardarSesion(usuario);
  document.getElementById("nombre-usuario").textContent = usuario;
  document.getElementById("vista-acceso").classList.add("oculto");
  document.getElementById("vista-tienda").classList.remove("oculto");
  document.title = "AYB Tienda de Ropa - Productos";
  limpiarFormulario();
  ocultarAlerta("alerta");
  cargarProductos();
  window.scrollTo(0, 0);
}

// Vuelve a la pantalla de acceso y borra la sesión.
function mostrarAcceso() {
  guardarSesion(null);
  document.getElementById("modal").classList.add("oculto");
  document.getElementById("vista-tienda").classList.add("oculto");
  document.getElementById("vista-acceso").classList.remove("oculto");
  document.title = "AYB Tienda de Ropa - Acceso";
  window.scrollTo(0, 0);
}

const API = "/api/productos";
const form = document.getElementById("form-producto");
const campos = ["nombre", "categoria", "talla", "color", "precio", "stock", "fecha", "descripcion"];
let productos = [];
let idPorEliminar = null;

const formatoPrecio = new Intl.NumberFormat("es-CO", { style: "currency", currency: "COP", maximumFractionDigits: 0 });

function hoyISO() {
  const h = new Date();
  return `${h.getFullYear()}-${String(h.getMonth() + 1).padStart(2, "0")}-${String(h.getDate()).padStart(2, "0")}`;
}
document.getElementById("fecha").max = hoyISO();

/* ---------- Cerrar sesión ---------- */
document.getElementById("btn-salir").addEventListener("click", () => {
  mostrarAcceso();
  if (typeof cambiarPestana === "function") cambiarPestana(false);
  mostrarAlerta("alerta-acceso", "exito", "Sesión cerrada correctamente.");
});

/* ---------- Contador de caracteres de la descripción ---------- */
const descripcion = document.getElementById("descripcion");
descripcion.addEventListener("input", () => {
  document.getElementById("contador").textContent = `${descripcion.value.length} / 500`;
});

/* ---------- HU04: Listar y filtrar ---------- */
async function cargarProductos() {
  const categoria = document.getElementById("filtro-categoria").value;
  const url = categoria ? `${API}?categoria=${encodeURIComponent(categoria)}` : API;
  try {
    const r = await fetch(url);
    productos = await r.json();
    pintarTabla();
  } catch (e) {
    mostrarAlerta("alerta", "error", "No hay conexión con el servidor. Verifique que la aplicación esté en ejecución.");
  }
}

function pintarTabla() {
  const texto = document.getElementById("filtro-nombre").value.trim().toLowerCase();
  const lista = productos.filter(p => p.nombre.toLowerCase().includes(texto));
  const cuerpo = document.getElementById("tabla-productos");
  cuerpo.innerHTML = "";

  if (lista.length === 0) {
    cuerpo.innerHTML = '<tr><td colspan="9" class="vacio">No se encontraron productos.</td></tr>';
    return;
  }

  lista.forEach(p => {
    const fila = document.createElement("tr");
    const celdas = [["ID", p.id], ["Nombre", p.nombre], ["Categoría", p.categoria],
                    ["Talla", p.talla || "—"], ["Color", p.color || "—"]];
    celdas.forEach(([etiqueta, valor]) => {
      const td = document.createElement("td");
      td.dataset.label = etiqueta;
      td.textContent = valor;
      if (etiqueta === "Nombre") td.className = "nombre-producto";
      fila.appendChild(td);
    });

    const tdPrecio = document.createElement("td");
    tdPrecio.className = "numero";
    tdPrecio.dataset.label = "Precio";
    tdPrecio.textContent = formatoPrecio.format(p.precio);
    fila.appendChild(tdPrecio);

    const tdStock = document.createElement("td");
    tdStock.className = "numero";
    tdStock.dataset.label = "Stock";
    const etiqueta = document.createElement("span");
    etiqueta.className = "etiqueta-stock" + (p.stock === 0 ? " agotado" : "");
    etiqueta.textContent = p.stock === 0 ? "Agotado" : p.stock;
    tdStock.appendChild(etiqueta);
    fila.appendChild(tdStock);

    const tdFecha = document.createElement("td");
    tdFecha.dataset.label = "Ingreso";
    tdFecha.textContent = p.fechaIngreso || "—";
    fila.appendChild(tdFecha);

    const tdAcciones = document.createElement("td");
    tdAcciones.className = "acciones-fila";
    const btnEditar = document.createElement("button");
    btnEditar.className = "boton secundario pequeno";
    btnEditar.textContent = "Editar";
    btnEditar.addEventListener("click", () => editarProducto(p));
    const btnEliminar = document.createElement("button");
    btnEliminar.className = "boton peligro pequeno";
    btnEliminar.textContent = "Eliminar";
    btnEliminar.style.marginLeft = "6px";
    btnEliminar.addEventListener("click", () => pedirConfirmacion(p));
    tdAcciones.append(btnEditar, btnEliminar);
    fila.appendChild(tdAcciones);

    cuerpo.appendChild(fila);
  });
}

document.getElementById("filtro-categoria").addEventListener("change", cargarProductos);
document.getElementById("filtro-nombre").addEventListener("input", pintarTabla);

/* ---------- HU03 / HU05: Crear y actualizar ---------- */
function validarFormulario() {
  const v = id => document.getElementById(id).value;
  return [
    mostrarErrorCampo("nombre", Validar.nombreProducto(v("nombre"))),
    mostrarErrorCampo("categoria", Validar.categoria(v("categoria"))),
    mostrarErrorCampo("talla", Validar.talla(v("talla"))),
    mostrarErrorCampo("color", Validar.color(v("color"))),
    mostrarErrorCampo("precio", Validar.precio(v("precio"))),
    mostrarErrorCampo("stock", Validar.stock(v("stock"))),
    mostrarErrorCampo("fecha", Validar.fecha(v("fecha"))),
    mostrarErrorCampo("descripcion", Validar.descripcion(v("descripcion")))
  ].every(Boolean);
}

// Validación en tiempo real al salir de cada campo.
const validadores = {
  nombre: Validar.nombreProducto, categoria: Validar.categoria, talla: Validar.talla,
  color: Validar.color, precio: Validar.precio, stock: Validar.stock,
  fecha: Validar.fecha, descripcion: Validar.descripcion
};
campos.forEach(id => {
  document.getElementById(id).addEventListener("blur", e => {
    mostrarErrorCampo(id, validadores[id].call(Validar, e.target.value));
  });
});

form.addEventListener("submit", async (evento) => {
  evento.preventDefault();
  ocultarAlerta("alerta");

  if (!validarFormulario()) {
    mostrarAlerta("alerta", "error", "No se guardó el producto. Revise los campos marcados en rojo.");
    window.scrollTo({ top: 0, behavior: "smooth" });
    return;
  }

  const id = document.getElementById("producto-id").value;
  const producto = {
    nombre: document.getElementById("nombre").value.trim(),
    categoria: document.getElementById("categoria").value,
    talla: document.getElementById("talla").value,
    color: document.getElementById("color").value.trim(),
    precio: Number(document.getElementById("precio").value.trim().replace(",", ".")),
    stock: Number(document.getElementById("stock").value.trim()),
    fechaIngreso: document.getElementById("fecha").value,
    descripcion: document.getElementById("descripcion").value.trim()
  };

  try {
    const r = await fetch(id ? `${API}/${id}` : API, {
      method: id ? "PUT" : "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(producto)
    });
    const datos = await r.json();
    if (r.ok) {
      mostrarAlerta("alerta", "exito",
        id ? `Producto "${datos.nombre}" actualizado correctamente.` : `Producto "${datos.nombre}" registrado con el ID ${datos.id}.`);
      limpiarFormulario();
      cargarProductos();
    } else {
      mostrarAlerta("alerta", "error", datos.message || "No fue posible guardar el producto", erroresDeApi(datos));
    }
  } catch (e) {
    mostrarAlerta("alerta", "error", "No hay conexión con el servidor. Verifique que la aplicación esté en ejecución.");
  }
  window.scrollTo({ top: 0, behavior: "smooth" });
});

function editarProducto(p) {
  ocultarAlerta("alerta");
  limpiarErrores(form);
  document.getElementById("producto-id").value = p.id;
  document.getElementById("nombre").value = p.nombre;
  document.getElementById("categoria").value = p.categoria;
  document.getElementById("talla").value = p.talla || "";
  document.getElementById("color").value = p.color || "";
  document.getElementById("precio").value = p.precio;
  document.getElementById("stock").value = p.stock;
  document.getElementById("fecha").value = p.fechaIngreso || "";
  document.getElementById("descripcion").value = p.descripcion || "";
  descripcion.dispatchEvent(new Event("input"));
  document.getElementById("titulo-formulario").textContent = `Editar producto #${p.id}`;
  document.getElementById("btn-guardar").textContent = "Actualizar producto";
  document.getElementById("btn-cancelar").textContent = "Cancelar edición";
  window.scrollTo({ top: 0, behavior: "smooth" });
}

function limpiarFormulario() {
  form.reset();
  limpiarErrores(form);
  document.getElementById("producto-id").value = "";
  document.getElementById("contador").textContent = "0 / 500";
  document.getElementById("titulo-formulario").textContent = "Registrar producto";
  document.getElementById("btn-guardar").textContent = "Guardar producto";
  document.getElementById("btn-cancelar").textContent = "Limpiar";
}
document.getElementById("btn-cancelar").addEventListener("click", () => {
  limpiarFormulario();
  ocultarAlerta("alerta");
});

/* ---------- HU06: Eliminar con confirmación ---------- */
const modal = document.getElementById("modal");

function pedirConfirmacion(p) {
  idPorEliminar = p.id;
  document.getElementById("texto-modal").textContent =
    `¿Está seguro de eliminar el producto "${p.nombre}" (ID ${p.id})? Esta acción no se puede deshacer.`;
  modal.classList.remove("oculto");
}

document.getElementById("btn-cancelar-modal").addEventListener("click", () => {
  modal.classList.add("oculto");
  idPorEliminar = null;
});

document.getElementById("btn-confirmar").addEventListener("click", async () => {
  modal.classList.add("oculto");
  try {
    const r = await fetch(`${API}/${idPorEliminar}`, { method: "DELETE" });
    if (r.status === 204) {
      mostrarAlerta("alerta", "exito", "Producto eliminado correctamente.");
      if (document.getElementById("producto-id").value == idPorEliminar) limpiarFormulario();
      cargarProductos();
    } else {
      const datos = await r.json();
      mostrarAlerta("alerta", "error", datos.message || "No fue posible eliminar el producto");
    }
  } catch (e) {
    mostrarAlerta("alerta", "error", "No hay conexión con el servidor.");
  }
  idPorEliminar = null;
  window.scrollTo({ top: 0, behavior: "smooth" });
});

