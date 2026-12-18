/** @type {import('tailwindcss').Config} */
module.exports = {
  content: ['./src/**/*.{js,jsx,ts,tsx}'],
  theme: {
    extend: {
      colors: {
        paper: '#F7F5F0',
        surface: '#FFFDF8',
        ink: '#16191D',
        'ink-soft': '#4A5158',
        'ink-faint': '#61686F',
        rule: '#DDD8CD',
        'rule-strong': '#C4BDAE',
        accent: '#12564A',
        'accent-dark': '#0D443A',
        'accent-soft': '#DCECE6',
        danger: '#A02C22',
        'danger-soft': '#F6E1DE',
        warning: '#8A5A12',
        'warning-soft': '#FDF2DC',
        success: '#17624F',
      },
      fontFamily: {
        sans: ['Inter', 'Segoe UI', 'system-ui', 'sans-serif'],
        mono: ['JetBrains Mono', 'Consolas', 'monospace'],
      },
    },
  },
  plugins: [],
};