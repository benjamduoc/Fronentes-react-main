// Cliente HTTP de la API REST: agrega el token JWT, renueva la sesión cuando expira y normaliza errores.
const BASE = import.meta.env.VITE_API_URL ?? '/api';
const CLAVE_SESION = 'sesion';

export class ErrorApi extends Error {
  constructor(status, mensaje) {
    super(mensaje);
    this.status = status;
  }
}

// ---------- Sesión persistida (sessionStorage: sobrevive a recargas, se borra al cerrar la pestaña) ----------
const oyentes = new Set();

export function leerSesion() {
  try {
    return JSON.parse(window.sessionStorage.getItem(CLAVE_SESION));
  } catch {
    return null;
  }
}

export function guardarSesion(sesion) {
  try {
    if (sesion) window.sessionStorage.setItem(CLAVE_SESION, JSON.stringify(sesion));
    else window.sessionStorage.removeItem(CLAVE_SESION);
  } catch (error) {
    console.error('No se pudo guardar la sesión', error);
  }
  oyentes.forEach(fn => fn(sesion));
}

export function suscribirSesion(fn) {
  oyentes.add(fn);
  return () => oyentes.delete(fn);
}

// ---------- Peticiones ----------
async function enviar(ruta, { metodo = 'GET', cuerpo, token } = {}) {
  const headers = { Accept: 'application/json' };
  if (cuerpo !== undefined) headers['Content-Type'] = 'application/json';
  if (token) headers.Authorization = `Bearer ${token}`;
  try {
    return await fetch(BASE + ruta, {
      method: metodo,
      headers,
      body: cuerpo !== undefined ? JSON.stringify(cuerpo) : undefined,
    });
  } catch {
    throw new ErrorApi(0, 'No se pudo conectar con el servidor. ¿Está corriendo el backend?');
  }
}

async function leerRespuesta(resp) {
  if (resp.status === 204) return null;
  const datos = await resp.json().catch(() => null);
  if (!resp.ok) throw new ErrorApi(resp.status, datos?.mensaje ?? `Error ${resp.status}`);
  return datos;
}

let renovando = null;

// Un solo refresh a la vez aunque varias peticiones fallen juntas.
function renovarSesion() {
  const sesion = leerSesion();
  if (!sesion?.refreshToken) return Promise.reject(new ErrorApi(401, 'Sesión expirada'));
  renovando ??= enviar('/auth/refresh', { metodo: 'POST', cuerpo: { refreshToken: sesion.refreshToken } })
    .then(leerRespuesta)
    .then(d => guardarSesion({ token: d.token, refreshToken: d.refreshToken, usuario: d.usuario }))
    .finally(() => {
      renovando = null;
    });
  return renovando;
}

/**
 * api('/productos'), api('/productos', { metodo: 'POST', cuerpo }).
 * `publico: true` evita enviar el token ni intentar renovarlo (login, registro).
 */
export async function api(ruta, { metodo = 'GET', cuerpo, publico = false } = {}, reintento = true) {
  const token = publico ? undefined : leerSesion()?.token;
  const resp = await enviar(ruta, { metodo, cuerpo, token });

  if (resp.status === 401 && token && reintento) {
    try {
      await renovarSesion();
    } catch {
      guardarSesion(null); // refresh vencido o inválido: se cierra la sesión
      throw new ErrorApi(401, 'Tu sesión expiró. Vuelve a iniciar sesión.');
    }
    return api(ruta, { metodo, cuerpo, publico }, false);
  }
  return leerRespuesta(resp);
}
