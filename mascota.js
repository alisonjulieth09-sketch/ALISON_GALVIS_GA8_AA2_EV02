/*
 * Tienda de Ropa AYB - mascota que habla.
 * El administrador envía un mensaje desde el servidor (./tienda.sh decir "...")
 * y aquí se muestra en un globo y se lee en voz alta.
 */
(function () {
  const INTERVALO_MS = 3000;
  const VIGENCIA_MS = 2 * 60 * 1000; // al abrir la página solo se dice un mensaje de los últimos 2 minutos

  /* ---------- Dibujo de la mascota (camiseta original de la tienda) ---------- */
  const svg = `
<svg viewBox="0 0 120 120" aria-hidden="true">
  <defs>
    <linearGradient id="m-tela" x1="0" y1="0" x2="1" y2="1">
      <stop offset="0" stop-color="#ffb3d1"/><stop offset="1" stop-color="#c9a2f2"/>
    </linearGradient>
  </defs>
  <path class="m-cuerpo" d="M38 14 L20 22 L6 44 L22 54 L30 44 L30 108 Q60 114 90 108 L90 44 L98 54 L114 44 L100 22 L82 14
           Q76 26 60 26 Q44 26 38 14 Z"/>
  <path class="m-cuello" d="M42 15 Q60 32 78 15" fill="none"/>
  <g class="m-ojos">
    <ellipse cx="47" cy="57" rx="6.5" ry="8" class="m-ojo"/><ellipse cx="73" cy="57" rx="6.5" ry="8" class="m-ojo"/>
    <circle cx="49" cy="54" r="2.4" fill="#fff"/><circle cx="75" cy="54" r="2.4" fill="#fff"/>
    <circle cx="45.5" cy="60" r="1.2" fill="#fff"/><circle cx="71.5" cy="60" r="1.2" fill="#fff"/>
  </g>
  <ellipse cx="36" cy="70" rx="7" ry="4" class="m-mejilla"/><ellipse cx="84" cy="70" rx="7" ry="4" class="m-mejilla"/>
  <ellipse class="m-boca" cx="60" cy="74" rx="7" ry="3.5"/>
  <path class="m-corazon" d="M60 100 C52 94 50 88 55 86 C58 85 60 88 60 88 C60 88 62 85 65 86 C70 88 68 94 60 100 Z"/>
</svg>
<span class="m-chispa c1">✦</span><span class="m-chispa c2">♥</span><span class="m-chispa c3">✧</span><span class="m-chispa c4">♥</span>`;

  const caja = document.createElement("div");
  caja.className = "mascota oculto";
  caja.innerHTML = `
    <div class="mascota-globo" role="status" aria-live="polite">
      <button type="button" class="mascota-cerrar" aria-label="Cerrar">×</button>
      <div class="mascota-nombre">♥ Camí · Tienda AYB ♥</div>
      <p class="mascota-texto"></p>
      <button type="button" class="mascota-repetir">🔊 Escuchar</button>
    </div>
    <button type="button" class="mascota-figura" aria-label="Repetir el mensaje">${svg}</button>`;
  document.body.appendChild(caja);

  const texto = caja.querySelector(".mascota-texto");
  let ultimoId = 0;
  let ultimoTexto = "";
  let vozActivada = false;
  let primeraConsulta = true;
  let pendiente = false; // hay un mensaje que todavía no se ha escuchado

  /* ---------- Voz ---------- */
  function elegirVoz() {
    if (!("speechSynthesis" in window)) return null;
    const voces = window.speechSynthesis.getVoices().filter(v => v.lang && v.lang.toLowerCase().startsWith("es"));
    if (!voces.length) return null;
    const puntaje = v => {
      const l = v.lang.toLowerCase(), n = v.name.toLowerCase();
      let p = 0;
      if (l === "es-co") p += 50;
      else if (["es-419", "es-mx", "es-us"].includes(l)) p += 30;
      else if (l === "es-es") p += 10;
      if (/natural|online|neural|premium|enhanced|mejorad/.test(n)) p += 25;
      if (/google/.test(n)) p += 15;
      if (/salome|gonzalo|paulina|dalia|sabina|monica|elena/.test(n)) p += 10;
      return p;
    };
    return voces.sort((a, b) => puntaje(b) - puntaje(a))[0];
  }

  function hablar(frase) {
    if (!("speechSynthesis" in window) || !frase) return;
    try {
      window.speechSynthesis.cancel();
      const u = new SpeechSynthesisUtterance(frase);
      const voz = elegirVoz();
      if (voz) { u.voice = voz; u.lang = voz.lang; } else { u.lang = "es-CO"; }
      u.rate = 1; u.pitch = 1.05;
      pendiente = false;
      caja.classList.remove("sin-voz");
      u.onstart = () => caja.classList.add("hablando");
      u.onend = u.onerror = () => caja.classList.remove("hablando");
      window.speechSynthesis.speak(u);
    } catch (e) { /* el navegador no permite la voz */ }
  }

  // Los navegadores solo dejan hablar después de que la persona toca la pantalla una vez.
  function activarVoz() {
    if (vozActivada) return;
    vozActivada = true;
    if (pendiente) {
      hablar(ultimoTexto); // el primer toque en cualquier parte lee el mensaje que estaba esperando
    } else if ("speechSynthesis" in window) {
      try { window.speechSynthesis.speak(new SpeechSynthesisUtterance("")); } catch (e) { /* nada */ }
    }
  }
  ["click", "keydown", "touchend"].forEach(ev =>
    document.addEventListener(ev, activarVoz, { once: true, passive: true }));
  if ("speechSynthesis" in window) window.speechSynthesis.onvoiceschanged = () => {};

  /* ---------- Mostrar mensaje ---------- */
  function mostrar(frase) {
    ultimoTexto = frase;
    texto.textContent = frase;
    caja.classList.remove("oculto");
    caja.classList.add("entrando");
    setTimeout(() => caja.classList.remove("entrando"), 600);
    if (vozActivada) {
      hablar(frase);
    } else {
      pendiente = true;
      caja.classList.add("sin-voz"); // muestra "Escuchar" para que la persona toque
    }
  }

  const repetir = () => { vozActivada = true; hablar(ultimoTexto); };
  caja.querySelector(".mascota-repetir").addEventListener("click", repetir);
  caja.querySelector(".mascota-figura").addEventListener("click", repetir);
  caja.querySelector(".mascota-cerrar").addEventListener("click", () => {
    if ("speechSynthesis" in window) window.speechSynthesis.cancel();
    caja.classList.add("oculto");
  });

  /* ---------- Consultar el servidor ---------- */
  async function consultar() {
    try {
      const r = await fetch(`/api/mensajes/ultimo?desde=${ultimoId}`, { cache: "no-store" });
      if (r.status === 200) {
        const m = await r.json();
        ultimoId = m.id;
        const reciente = (m.ahora - m.epoch) < VIGENCIA_MS;
        if (!primeraConsulta || reciente) mostrar(m.texto);
      }
    } catch (e) { /* sin conexión: se intenta de nuevo */ }
    primeraConsulta = false;
    setTimeout(consultar, INTERVALO_MS);
  }
  consultar();
})();
