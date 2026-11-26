import { useState } from 'react';
import { Link } from 'react-router-dom';
import { useDatos } from '../../context/DatosContext';
import { usePagina } from '../../hooks/usePagina';

export default function CategoriasAdmin() {
  usePagina('Categorías - ADMI');
  const { categorias, eliminarCategoria } = useDatos();
  const [error, setError] = useState(null);

  async function eliminar(id) {
    if (!confirm('¿Eliminar la categoría ' + id + '?')) return;
    try {
      await eliminarCategoria(id);
      setError(null);
    } catch (e) {
      setError(e.message);
    }
  }

  return (
    <>
      <h2>Categorías</h2>
      {error && <div className="alert alert-danger">{error}</div>}
      <table className="table">
        <thead>
          <tr>
            <th scope="col">#</th>
            <th scope="col">Nombre</th>
            <th scope="col"></th>
          </tr>
        </thead>
        <tbody>
          {categorias.map(c => (
            <tr key={c.id}>
              <th scope="row">{c.id}</th>
              <td>{c.nombre}</td>
              <td>
                <Link className="btn btn-sm btn-info" to={`/admin/categorias/${c.id}/editar`}>Editar</Link>{' '}
                <button className="btn btn-sm btn-danger" onClick={() => eliminar(c.id)}>Eliminar</button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
      <Link className="btn btn-success" to="/admin/categorias/nueva">Nueva categoría</Link>
    </>
  );
}
