import { defineConfig } from "vitest/config";
import react from "@vitejs/plugin-react";
import { VitePWA } from "vite-plugin-pwa";

export default defineConfig(({ mode }) => ({
  base: mode === "android" ? "/" : process.env.VITE_BASE_PATH || "/",
  plugins: [
    react(),
    VitePWA({
      disable: mode === "android",
      registerType: "autoUpdate",
      includeAssets: [
        "manifest.en.webmanifest",
        "icons/icon.svg",
        "icons/icon-192.png",
        "icons/icon-512.png",
        "icons/apple-touch-icon.png",
      ],
      manifest: {
        id: ".",
        start_url: ".",
        scope: ".",
        name: "tick tea — время для чая",
        short_name: "tick tea",
        description:
          "Таймер для чая с настраиваемым шагом и историей проливов.",
        lang: "ru",
        theme_color: "#171816",
        background_color: "#171816",
        display: "standalone",
        icons: [
          {
            src: "icons/icon-192.png",
            sizes: "192x192",
            type: "image/png",
            purpose: "any",
          },
          {
            src: "icons/icon-512.png",
            sizes: "512x512",
            type: "image/png",
            purpose: "any",
          },
          {
            src: "icons/icon-512.png",
            sizes: "512x512",
            type: "image/png",
            purpose: "maskable",
          },
        ],
      },
      workbox: {
        globPatterns: ["**/*.{js,css,html,woff2,svg,png}"],
        navigateFallback: "index.html",
        cleanupOutdatedCaches: true,
      },
    }),
  ],
  test: { environment: "node", include: ["src/**/*.test.{ts,tsx}"] },
}));
