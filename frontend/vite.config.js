import react from '@vitejs/plugin-react';
import { defineConfig } from 'vitest/config';

export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    strictPort: true,
    // Send anything starting with /api to the Java backend
    proxy: { '/api': 'http://localhost:8080' },
  },
  test: { environment: 'jsdom' },
});
