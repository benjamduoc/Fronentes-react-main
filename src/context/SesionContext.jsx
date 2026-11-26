import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react';
import { api, guardarSesion, leerSesion, suscribirSesion } from '../api/cliente';

const SesionContext = createContext(null);

// Forma "plana" que consumen las páginas: { id, nombre, correo, rol, ... }
const aplanar = s =>
  s?.usuario
    ? { ...s.usuario, nombre: s.usuario.nombre_completo }
    : null;

export function SesionProvider({ children }) {
  const [almacenada, setAlmacenada] = useState(leerSesion);
  // Si hay token guardado, se valida contra el backend antes de decidir si el usuario sigue autenticado.
  const [validando, setValidando] = useState(() => !!leerSesion());

  useEffect(() => suscribirSesion(setAlmacenada), []);

  useEffect(() => {
    if (!leerSesion()) return;
    let activo = true;
    api('/auth/me')
      .then(usuario => {
        const actual = leerSesion();
        if (activo && actual) guardarSesion({ ...actual, usuario });
      })
      .catch(() => activo && guardarSesion(null))
      .finally(() => activo && setValidando(false));
    return () => {
      activo = false;
    };
  }, []);

  const iniciarSesion = useCallback(async (correo, contrasena) => {
    const d = await api('/auth/login', { metodo: 'POST', cuerpo: { correo, contrasena }, publico: true });
    guardarSesion({ token: d.token, refreshToken: d.refreshToken, usuario: d.usuario });
    return d.usuario;
  }, []);

  const cerrarSesion = useCallback(() => guardarSesion(null), []);

  const actualizarUsuario = useCallback(usuario => {
    const actual = leerSesion();
    if (actual) guardarSesion({ ...actual, usuario });
  }, []);

  const sesion = useMemo(() => aplanar(almacenada), [almacenada]);
  const valor = useMemo(
    () => ({ sesion, validando, iniciarSesion, cerrarSesion, actualizarUsuario }),
    [sesion, validando, iniciarSesion, cerrarSesion, actualizarUsuario]
  );
  return <SesionContext.Provider value={valor}>{children}</SesionContext.Provider>;
}

export function useSesion() {
  const ctx = useContext(SesionContext);
  if (!ctx) throw new Error('useSesion debe usarse dentro de <SesionProvider>');
  return ctx;
}
