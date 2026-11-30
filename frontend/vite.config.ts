/// <reference types="vitest/config" />
import tailwindcss from "@tailwindcss/vite";
import react from "@vitejs/plugin-react";
import { defineConfig } from "vite";

// Endereço do backend Spring Boot. Tudo que começa com /api é repassado para ele.
const BACKEND_URL = process.env.BACKEND_URL ?? "http://localhost:8080";

// https://vite.dev/config/
export default defineConfig({
  plugins: [react(), tailwindcss()],
  server: {
    port: 5173,
    proxy: { "/api": BACKEND_URL },
  },
  preview: {
    port: 4173,
    proxy: { "/api": BACKEND_URL },
  },
  test: {
    environment: "jsdom",
    globals: true,
    setupFiles: ["./src/test/setup.ts"],
  },
});
