import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { api } from '../../api/cliente';
import { usePagina } from '../../hooks/usePagina';
import { formatoPrecio, totalOrden } from '../../utils/formato';

// Interfaz restringida a usuarios autenticados (ver RutaProtegida en App.jsx).
export default function MisCompras() {
  usePagina('Mis compras');
  const [ordenes, setOrdenes] = useState(null);
  const [error, setError] = useState(null);

  useEffect(() => {
    api('/ordenes/mias').then(setOrdenes).catch(e => setError(e.message));
  }, []);

  return (
    <main className="container my-4">
      <h2 className="titulos">Mis compras</h2>
      {error && <div className="alert alert-danger">{error}</div>}
      {!ordenes && !error && <p>Cargando…</p>}
      {ordenes?.length === 0 && (
        <div className="mensaje-estado">
          <p>Aún no tienes compras.</p>
          <Link to="/productos" className="btn btn-dark">Ver productos</Link>
        </div>
      )}
      {ordenes?.map(o => (
        <details key={o.id} className="panel-blanco mb-3">
          <summary>
            <strong>{o.id}</strong> · {o.fecha} · {formatoPrecio(totalOrden(o))}
          </summary>
          <table className="table mt-3">
            <thead>
              <tr><th>Producto</th><th>Cant.</th><th>Precio</th></tr>
            </thead>
            <tbody>
              {o.items.map(i => (
                <tr key={i.id}><td>{i.id}</td><td>{i.cantidad}</td><td>{formatoPrecio(i.precio)}</td></tr>
              ))}
            </tbody>
          </table>
          <p className="mb-0">Entrega: {o.direccion.calle}, {o.direccion.comuna}</p>
        </details>
      ))}
    </main>
  );
}
