/** @type {import('tailwindcss').Config} */
export default {
  content: ['./index.html', './src/**/*.{js,ts,jsx,tsx}'],
  theme: {
    extend: {
      colors: {
        vedat: {
          primary:   '#FF6000',
          secondary: '#1A1A2E',
          accent:    '#FFA500',
          light:     '#FFF4ED',
          dark:      '#0F0F23',
        },
      },
      fontFamily: {
        sans: ['Inter', 'system-ui', 'sans-serif'],
      },
    },
  },
  plugins: [],
}
