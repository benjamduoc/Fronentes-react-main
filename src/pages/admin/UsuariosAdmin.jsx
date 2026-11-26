import { useState } from 'react';
import { Link } from 'react-router-dom';
import { useDatos } from '../../context/DatosContext';
import { useSesion } from '../../context/SesionContext';
import { usePagina } from '../../hooks/usePagina';

export default function UsuariosAdmin() {
  usePagina('Usuarios - ADMI');
  const { usuarios, eliminarUsuario } = useDatos();
  const { sesion } = useSesion();
  const [error, setError] = useState(null);

  async function eliminar(id) {
    if (!confirm('¿Eliminar el usuario ' + id + '?')) return;
    try {
      await eliminarUsuario(id);
      setError(null);
    } catch (e) {
      setError(e.message);
    }
  }

  return (
    <>
      <h2>Usuarios</h2>
      {error && <div className="alert alert-danger">{error}</div>}
      <table className="table">
        <thead>
          <tr>
            <th scope="col">#</th>
            <th scope="col">Nombre</th>
            <th scope="col">Correo</th>
            <th scope="col">Rol</th>
            <th scope="col"></th>
          </tr>
        </thead>
        <tbody>
          {usuarios.map(u => (
            <tr key={u.id}>
              <th scope="row">{u.id}</th>
              <td>{u.nombre_completo}</td>
              <td>{u.correo}</td>
              <td>{u.rol}</td>
              <td>
                <Link className="btn btn-sm btn-secondary" to={`/admin/usuarios/${u.id}`}>Mostrar</Link>{' '}
                <Link className="btn btn-sm btn-info" to={`/admin/usuarios/${u.id}/editar`}>Editar</Link>{' '}
                {u.id !== sesion?.id && (
                  <button className="btn btn-sm btn-danger" onClick={() => eliminar(u.id)}>Eliminar</button>
                )}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
      <Link className="btn btn-success" to="/admin/usuarios/nuevo">Nuevo usuario</Link>
    </>
  );
}
