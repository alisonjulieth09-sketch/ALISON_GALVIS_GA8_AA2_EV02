/*
 * Tienda de Ropa AYB - funciones de validación del lado del cliente.
 * Las mismas reglas se validan también en el servidor (Bean Validation),
 * de modo que la API rechaza los datos aunque se salte la interfaz.
 */
const Validar = {
  REGEX_USUARIO: /^[A-Za-z0-9._]+$/,
  REGEX_NOMBRE: /^[A-Za-zÁÉÍÓÚáéíóúÑñÜü0-9 .,-]+$/,
  REGEX_LETRAS: /^[A-Za-zÁÉÍÓÚáéíóúÑñÜü ]+$/,
  REGEX_ENTERO: /^\d+$/,
  REGEX_DECIMAL: /^\d+(\.\d{1,2})?$/,
  REGEX_FECHA: /^\d{4}-\d{2}-\d{2}$/,

  obligatorio(valor, mensaje) {
    if (valor === null || valor === undefined || String(valor).trim() === "") {
      return mensaje;
    }
    return null;
  },

  longitud(valor, min, max, nombreCampo) {
    const largo = String(valor).trim().length;
    if (min && largo < min) return `${nombreCampo} debe tener mínimo ${min} caracteres`;
    if (max && largo > max) return `${nombreCampo} no puede superar ${max} caracteres`;
    return null;
  },

  usuario(valor) {
    return this.obligatorio(valor, "El usuario es obligatorio")
      || this.longitud(valor, 3, 80, "El usuario")
      || (!this.REGEX_USUARIO.test(valor.trim())
            ? "Solo se permiten letras, números, punto (.) o guion bajo (_), sin espacios ni caracteres especiales"
            : null);
  },

  password(valor) {
    if (!valor) return "La contraseña es obligatoria";
    if (valor.length < 6) return "La contraseña debe tener mínimo 6 caracteres";
    if (valor.length > 100) return "La contraseña no puede superar 100 caracteres";
    if (/\s/.test(valor)) return "La contraseña no puede contener espacios";
    return null;
  },

  passwordSegura(valor) {
    const basico = this.password(valor);
    if (basico) return basico;
    if (!/[A-Za-z]/.test(valor) || !/\d/.test(valor)) {
      return "La contraseña debe combinar letras y números";
    }
    return null;
  },

  confirmacion(valor, original) {
    if (!valor) return "Debe confirmar la contraseña";
    return valor !== original ? "Las contraseñas no coinciden" : null;
  },

  nombreProducto(valor) {
    return this.obligatorio(valor, "El nombre es obligatorio")
      || this.longitud(valor, 3, 120, "El nombre")
      || (!this.REGEX_NOMBRE.test(valor.trim())
            ? "El nombre no puede tener caracteres especiales (@, #, $, %, &, *, etc.)"
            : null);
  },

  categoria(valor) {
    return this.obligatorio(valor, "Debe seleccionar una categoría");
  },

  talla(valor) {
    return this.obligatorio(valor, "Debe seleccionar una talla");
  },

  color(valor) {
    if (!valor || valor.trim() === "") return null; // opcional
    return this.longitud(valor, 0, 50, "El color")
      || (!this.REGEX_LETRAS.test(valor.trim()) ? "El color solo puede contener letras" : null);
  },

  precio(valor) {
    const texto = String(valor).trim().replace(",", ".");
    if (texto === "") return "El precio es obligatorio";
    if (texto.startsWith("-")) return "El precio no puede ser negativo";
    if (!this.REGEX_DECIMAL.test(texto)) return "El precio debe ser un número válido (máximo 2 decimales)";
    const numero = Number(texto);
    if (numero <= 0) return "El precio debe ser mayor que 0";
    if (numero > 99999999) return "El precio no puede superar 99.999.999";
    return null;
  },

  stock(valor) {
    const texto = String(valor).trim();
    if (texto === "") return "El stock es obligatorio";
    if (texto.startsWith("-")) return "El stock no puede ser negativo";
    if (!this.REGEX_ENTERO.test(texto)) return "El stock debe ser un número entero (sin decimales ni letras)";
    if (Number(texto) > 100000) return "El stock no puede superar 100.000 unidades";
    return null;
  },

  fecha(valor) {
    if (!valor) return "La fecha de ingreso es obligatoria";
    if (!this.REGEX_FECHA.test(valor)) return "La fecha debe tener el formato AAAA-MM-DD";
    const [a, m, d] = valor.split("-").map(Number);
    const fecha = new Date(a, m - 1, d);
    if (fecha.getFullYear() !== a || fecha.getMonth() !== m - 1 || fecha.getDate() !== d) {
      return "La fecha no es válida";
    }
    const hoy = new Date(); hoy.setHours(0, 0, 0, 0);
    if (fecha > hoy) return "La fecha de ingreso no puede ser futura";
    if (a < 2000) return "La fecha de ingreso no puede ser anterior al año 2000";
    return null;
  },

  descripcion(valor) {
    if (!valor) return null; // opcional
    return this.longitud(valor, 0, 500, "La descripción")
      || (/[<>]/.test(valor) ? "La descripción no puede contener los caracteres < o >" : null);
  }
};

/* ---------- Utilidades de interfaz ---------- */

function mostrarErrorCampo(idCampo, mensaje) {
  const entrada = document.getElementById(idCampo);
  const contenedor = entrada.closest(".campo");
  const destino = contenedor.querySelector(".mensaje-error");
  if (mensaje) {
    contenedor.classList.add("invalido");
    destino.textContent = mensaje;
  } else {
    contenedor.classList.remove("invalido");
    destino.textContent = "";
  }
  return !mensaje;
}

function limpiarErrores(formulario) {
  formulario.querySelectorAll(".campo").forEach(c => c.classList.remove("invalido"));
  formulario.querySelectorAll(".mensaje-error").forEach(e => (e.textContent = ""));
}

function mostrarAlerta(idAlerta, tipo, mensaje, detalles) {
  const alerta = document.getElementById(idAlerta);
  alerta.className = `alerta ${tipo}`;
  alerta.innerHTML = "";
  alerta.appendChild(document.createTextNode(mensaje));
  if (detalles && detalles.length) {
    const lista = document.createElement("ul");
    detalles.forEach(d => {
      const li = document.createElement("li");
      li.textContent = d;
      lista.appendChild(li);
    });
    alerta.appendChild(lista);
  }
}

function ocultarAlerta(idAlerta) {
  document.getElementById(idAlerta).className = "alerta oculto";
}

/* Convierte la respuesta de error de la API en una lista de mensajes. */
function erroresDeApi(datos) {
  if (datos && datos.errores) return Object.values(datos.errores);
  return [];
}
