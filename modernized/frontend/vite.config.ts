import { defineConfig } from 'vitest/config';
import react from '@vitejs/plugin-react';

const backend = process.env.VITE_BACKEND_URL ?? 'http://localhost:8080';

export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    host: true,
    proxy: { '/api': backend, '/actuator': backend },
  },
  test: { environment: 'node' },
});
