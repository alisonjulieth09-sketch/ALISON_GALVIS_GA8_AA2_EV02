/* Tienda de Ropa AYB - registro e inicio de sesión (HU01 y HU02) */
const formLogin = document.getElementById("form-login");
const formRegistro = document.getElementById("form-registro");
const tabLogin = document.getElementById("tab-login");
const tabRegistro = document.getElementById("tab-registro");

function cambiarPestana(registro) {
  tabLogin.classList.toggle("activa", !registro);
  tabRegistro.classList.toggle("activa", registro);
  formLogin.classList.toggle("oculto", registro);
  formRegistro.classList.toggle("oculto", !registro);
  limpiarErrores(formLogin);
  limpiarErrores(formRegistro);
  ocultarAlerta("alerta-acceso");
}

tabLogin.addEventListener("click", () => cambiarPestana(false));
tabRegistro.addEventListener("click", () => cambiarPestana(true));

async function enviar(url, cuerpo) {
  const respuesta = await fetch(url, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(cuerpo)
  });
  let datos = {};
  try { datos = await respuesta.json(); } catch (e) { /* respuesta sin cuerpo */ }
  return { ok: respuesta.ok, estado: respuesta.status, datos };
}

/* ---------- HU01: Registro ---------- */
formRegistro.addEventListener("submit", async (evento) => {
  evento.preventDefault();
  ocultarAlerta("alerta-acceso");

  const usuario = document.getElementById("reg-usuario").value;
  const password = document.getElementById("reg-password").value;
  const confirmar = document.getElementById("reg-confirmar").value;

  const valido = [
    mostrarErrorCampo("reg-usuario", Validar.usuario(usuario)),
    mostrarErrorCampo("reg-password", Validar.passwordSegura(password)),
    mostrarErrorCampo("reg-confirmar", Validar.confirmacion(confirmar, password))
  ].every(Boolean);

  if (!valido) {
    mostrarAlerta("alerta-acceso", "error", "Revise los campos marcados en rojo.");
    return;
  }

  try {
    const r = await enviar("/api/auth/registro", { usuario: usuario.trim(), password });
    if (r.ok) {
      formRegistro.reset();
      cambiarPestana(false);
      document.getElementById("login-usuario").value = usuario.trim();
      mostrarAlerta("alerta-acceso", "exito", `${r.datos.message}. Ya puede iniciar sesión.`);
    } else {
      mostrarAlerta("alerta-acceso", "error", r.datos.message || "No fue posible registrar el usuario", erroresDeApi(r.datos));
    }
  } catch (e) {
    mostrarAlerta("alerta-acceso", "error", "No hay conexión con el servidor. Verifique que la aplicación esté en ejecución.");
  }
});

/* ---------- HU02: Inicio de sesión ---------- */
formLogin.addEventListener("submit", async (evento) => {
  evento.preventDefault();
  ocultarAlerta("alerta-acceso");

  const usuario = document.getElementById("login-usuario").value;
  const password = document.getElementById("login-password").value;

  const valido = [
    mostrarErrorCampo("login-usuario", Validar.obligatorio(usuario, "El usuario es obligatorio")),
    mostrarErrorCampo("login-password", Validar.obligatorio(password, "La contraseña es obligatoria"))
  ].every(Boolean);
  if (!valido) return;

  try {
    const r = await enviar("/api/auth/login", { usuario: usuario.trim(), password });
    if (r.ok) {
      mostrarAlerta("alerta-acceso", "exito", r.datos.message);
      formLogin.reset();
      setTimeout(() => {
        ocultarAlerta("alerta-acceso");
        mostrarTienda(usuario.trim());
        mostrarAlerta("alerta", "exito", `Bienvenida(o), ${usuario.trim()}. ${r.datos.message}.`);
      }, 700);
    } else {
      // Mismo mensaje para usuario inexistente o contraseña incorrecta (seguridad).
      mostrarAlerta("alerta-acceso", "error", r.estado === 401 ? r.datos.message : "Usuario o contraseña con formato inválido",
        r.estado === 401 ? [] : erroresDeApi(r.datos));
      document.getElementById("login-password").value = "";
    }
  } catch (e) {
    mostrarAlerta("alerta-acceso", "error", "No hay conexión con el servidor. Verifique que la aplicación esté en ejecución.");
  }
});

// Al cargar la pantalla: si ya hay sesión activa se muestra el módulo de productos.
const sesionGuardada = leerSesion();
if (sesionGuardada) {
  mostrarTienda(sesionGuardada);
}
