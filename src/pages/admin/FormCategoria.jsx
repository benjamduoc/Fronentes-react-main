import { useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { useDatos } from '../../context/DatosContext';
import { useFormulario } from '../../hooks/useFormulario';
import { usePagina } from '../../hooks/usePagina';

function Formulario({ actual }) {
  const navigate = useNavigate();
  const { crearCategoria, actualizarCategoria } = useDatos();
  const [error, setError] = useState(null);
  const form = useFormulario({ nombre: actual?.nombre ?? '' });

  async function guardar(e) {
    e.preventDefault();
    const datos = { nombre: form.valores.nombre };
    try {
      if (actual) await actualizarCategoria(actual.id, datos);
      else await crearCategoria(datos);
      navigate('/admin/categorias');
    } catch (err) {
      setError(err.message);
    }
  }

  return (
    <div className="panel-blanco text-dark col-md-7">
      <h3>{actual ? 'EDITAR CATEGORÍA ' + actual.id : 'NUEVA CATEGORÍA'}</h3>
      {error && <div className="alert alert-danger">{error}</div>}
      <form onSubmit={guardar}>
        <div className="mb-3">
          <label className="form-label">Nombre</label>
          <input className="form-control" name="nombre" type="text" value={form.valores.nombre} onChange={form.cambiar} required />
        </div>
        <button className="btn btn-info" type="submit">Guardar</button>{' '}
        <Link className="btn btn-danger" to="/admin/categorias">Cancelar</Link>
      </form>
    </div>
  );
}

export default function FormCategoria() {
  usePagina('Categoría - ADMI');
  const { id } = useParams();
  const { categorias } = useDatos();
  const actual = id ? categorias.find(c => c.id === id) : undefined;

  if (id && !actual) {
    return (
      <p>
        Categoría no encontrada. <Link to="/admin/categorias">Volver a categorías</Link>
      </p>
    );
  }
  return <Formulario key={id ?? 'nueva'} actual={actual} />;
}
