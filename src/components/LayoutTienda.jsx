import { Outlet } from 'react-router-dom';
import CargaDatos from './CargaDatos';
import Footer from './Footer';
import Navbar from './Navbar';

export default function LayoutTienda() {
  return (
    <>
      <Navbar />
      <CargaDatos>
        <Outlet />
      </CargaDatos>
      <Footer />
    </>
  );
}
