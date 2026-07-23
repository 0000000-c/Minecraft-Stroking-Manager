
/** @type {import('tailwindcss').Config} */
export default {
  content: [
    "./index.html",
    "./src/**/*.{vue,js,ts,jsx,tsx}",
  ],
  theme: {
    extend: {
      colors: {
        minecraft: {
          green: '#5E8C31',
          dark: '#1a1a2e',
          purple: '#4a1942'
        }
      }
    },
  },
  plugins: [],
}
