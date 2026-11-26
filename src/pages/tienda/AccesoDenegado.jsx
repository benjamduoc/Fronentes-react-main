import { Link } from 'react-router-dom';
import { usePagina } from '../../hooks/usePagina';

export default function AccesoDenegado() {
  usePagina('Acceso denegado');
  return (
    <main className="container my-4">
      <div className="mensaje-estado">
        <h1 className="h3">Acceso denegado</h1>
        <p>No tienes permisos para ver esta sección.</p>
        <Link to="/" className="btn btn-dark">Volver al inicio</Link>
      </div>
    </main>
  );
}
