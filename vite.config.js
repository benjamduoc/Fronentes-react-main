import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

export default defineConfig({
  plugins: [react()],
  server: {
    // El frontend llama a /api y Vite lo reenvía al backend Spring Boot (evita problemas de CORS en desarrollo).
    proxy: { '/api': 'http://localhost:8080' },
  },
});
