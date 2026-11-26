import { useDatos } from '../context/DatosContext';

/** Muestra un aviso mientras se cargan los datos de la API (o si el backend no responde). */
export default function CargaDatos({ children }) {
  const { cargando, error, recargar } = useDatos();
  if (cargando) return <p className="container my-4">Cargando…</p>;
  if (error) {
    return (
      <div className="container my-4">
        <div className="alert alert-danger" role="alert">{error}</div>
        <button className="btn btn-dark" onClick={recargar}>Reintentar</button>
      </div>
    );
  }
  return children;
}
