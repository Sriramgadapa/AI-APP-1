/** @type {import('tailwindcss').Config} */
export default {
  content: [
    "./index.html",
    "./src/**/*.{js,ts,jsx,tsx}",
  ],
  theme: {
    extend: {
      colors: {
        // Enterprise Grade Palette
        primary: {
            DEFAULT: '#2563eb', // Blue 600
            dark: '#1e40af', // Blue 800
            light: '#60a5fa', // Blue 400
        },
        dark: {
            bg: '#0f172a', // Slate 900
            surface: '#1e293b', // Slate 800
            border: '#334155', // Slate 700
        }
      },
      fontFamily: {
        sans: ['Inter', 'sans-serif'],
        mono: ['JetBrains Mono', 'monospace'],
      }
    },
  },
  plugins: [],
}
