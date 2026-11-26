import { useState } from 'react';
import { api } from '../../api/cliente';
import { useSesion } from '../../context/SesionContext';
import { useFormulario } from '../../hooks/useFormulario';
import { usePagina } from '../../hooks/usePagina';

export default function Perfil() {
  usePagina('Perfil - ADMI');
  const { sesion: yo, actualizarUsuario } = useSesion();
  const form = useFormulario({
    nombre: yo?.nombre_completo ?? '',
    correo: yo?.correo ?? '',
    telefono: yo?.telefono ?? '',
  });
  const [guardado, setGuardado] = useState(false);
  const [error, setError] = useState(null);

  if (!yo) return <p>No se encontró el usuario de esta sesión.</p>;

  async function guardar(e) {
    e.preventDefault();
    setGuardado(false);
    try {
      const actualizado = await api('/usuarios/me', { metodo: 'PUT', cuerpo: form.valores });
      actualizarUsuario(actualizado);
      setError(null);
      setGuardado(true);
    } catch (err) {
      setError(err.message);
    }
  }

  return (
    <>
      <h2>Perfil</h2>
      <div className="panel-blanco text-dark col-md-7">
        <form onSubmit={guardar}>
          <div className="mb-3">
            <label className="form-label">Nombre</label>
            <input className="form-control" name="nombre" type="text" value={form.valores.nombre} onChange={form.cambiar} required />
          </div>
          <div className="mb-3">
            <label className="form-label">Correo</label>
            <input className="form-control" name="correo" type="email" value={form.valores.correo} onChange={form.cambiar} required />
          </div>
          <div className="mb-3">
            <label className="form-label">Teléfono</label>
            <input className="form-control" name="telefono" type="text" value={form.valores.telefono} onChange={form.cambiar} required />
          </div>
          <button className="btn btn-info">Guardar</button>
          {error && <div className="alert alert-danger mt-3">{error}</div>}
          {guardado && <div className="alert alert-success mt-3">Perfil actualizado</div>}
        </form>
      </div>
    </>
  );
}
