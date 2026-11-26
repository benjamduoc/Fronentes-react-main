import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react';
import { api } from '../api/cliente';
import { useSesion } from './SesionContext';

const DatosContext = createContext(null);
const cuerpo = (metodo, datos) => ({ metodo, cuerpo: datos });

export function DatosProvider({ children }) {
  const { sesion, validando } = useSesion();
  const esAdmin = sesion?.rol === 'admin';

  const [productos, setProductos] = useState([]);
  const [categorias, setCategorias] = useState([]);
  const [usuarios, setUsuarios] = useState([]);
  const [ordenes, setOrdenes] = useState([]);
  const [cargando, setCargando] = useState(true);
  const [error, setError] = useState(null);
  const [version, setVersion] = useState(0);

  // Catálogo público + (sólo si es admin) usuarios y órdenes. Se vuelve a cargar al cambiar de sesión.
  useEffect(() => {
    if (validando) return;
    let activo = true;
    setCargando(true);
    setError(null);
    Promise.all([
      api('/productos'),
      api('/categorias'),
      esAdmin ? api('/usuarios') : [],
      esAdmin ? api('/ordenes') : [],
    ])
      .then(([p, c, u, o]) => {
        if (!activo) return;
        setProductos(p);
        setCategorias(c);
        setUsuarios(u);
        setOrdenes(o);
      })
      .catch(e => activo && setError(e.message))
      .finally(() => activo && setCargando(false));
    return () => {
      activo = false;
    };
  }, [validando, esAdmin, sesion?.id, version]);

  const recargar = useCallback(() => setVersion(v => v + 1), []);
  const refrescarProductos = useCallback(() => api('/productos').then(setProductos), []);

  const acciones = useMemo(
    () => ({
      // Productos
      crearProducto: async d => {
        const p = await api('/productos', cuerpo('POST', d));
        setProductos(l => [...l, p]);
      },
      actualizarProducto: async (id, d) => {
        const p = await api(`/productos/${id}`, cuerpo('PUT', d));
        setProductos(l => l.map(x => (x.id === id ? p : x)));
      },
      eliminarProducto: async id => {
        await api(`/productos/${id}`, { metodo: 'DELETE' });
        setProductos(l => l.filter(x => x.id !== id));
      },
      // Categorías
      crearCategoria: async d => {
        const c = await api('/categorias', cuerpo('POST', d));
        setCategorias(l => [...l, c]);
      },
      actualizarCategoria: async (id, d) => {
        const c = await api(`/categorias/${id}`, cuerpo('PUT', d));
        setCategorias(l => l.map(x => (x.id === id ? c : x)));
      },
      eliminarCategoria: async id => {
        await api(`/categorias/${id}`, { metodo: 'DELETE' });
        setCategorias(l => l.filter(x => x.id !== id));
      },
      // Usuarios (admin)
      crearUsuario: async d => {
        const u = await api('/usuarios', cuerpo('POST', d));
        setUsuarios(l => [...l, u]);
      },
      actualizarUsuario: async (id, d) => {
        const u = await api(`/usuarios/${id}`, cuerpo('PUT', d));
        setUsuarios(l => l.map(x => (x.id === id ? u : x)));
        return u;
      },
      eliminarUsuario: async id => {
        await api(`/usuarios/${id}`, { metodo: 'DELETE' });
        setUsuarios(l => l.filter(x => x.id !== id));
      },
      // Compra: el servidor valida stock, fija precios y descuenta stock
      crearOrden: async d => {
        const o = await api('/ordenes', cuerpo('POST', d));
        setOrdenes(l => (esAdmin ? [...l, o] : l));
        await refrescarProductos().catch(() => {});
        return o;
      },
      enviarContacto: d => api('/contactos', cuerpo('POST', d)),
    }),
    [esAdmin, refrescarProductos]
  );

  const valor = useMemo(
    () => ({ productos, categorias, usuarios, ordenes, cargando, error, recargar, ...acciones }),
    [productos, categorias, usuarios, ordenes, cargando, error, recargar, acciones]
  );
  return <DatosContext.Provider value={valor}>{children}</DatosContext.Provider>;
}

export function useDatos() {
  const ctx = useContext(DatosContext);
  if (!ctx) throw new Error('useDatos debe usarse dentro de <DatosProvider>');
  return ctx;
}
