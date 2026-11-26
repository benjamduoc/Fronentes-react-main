import { Navigate, useLocation } from 'react-router-dom';
import { useSesion } from '../context/SesionContext';

/**
 * Restringe una ruta por sesión y rol.
 *   <RutaProtegida roles={['admin']}>…</RutaProtegida>   -> sólo admin
 *   <RutaProtegida>…</RutaProtegida>                     -> cualquier usuario autenticado
 * Esto controla la interfaz; la seguridad real la aplica el backend (JWT + roles) en cada endpoint.
 */
export default function RutaProtegida({ roles, children }) {
  const { sesion, validando } = useSesion();
  const ubicacion = useLocation();

  if (validando) return <p className="container my-4">Verificando sesión…</p>;
  if (!sesion) return <Navigate to="/inicio-sesion" replace state={{ desde: ubicacion.pathname }} />;
  if (roles && !roles.includes(sesion.rol)) return <Navigate to="/acceso-denegado" replace />;
  return children;
}
