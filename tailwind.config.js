/** @type {import('tailwindcss').Config} */
module.exports = {
  content: [
    "./resources/public/index.html",
    "./resources/public/js/app.js",
    "./src/backend/**/*.clj"
  ],
  darkMode: 'class',
  theme: {
    extend: {
      colors: {
        card:         '#fdffff',
        ring:         '#00b3cb',
        muted:        '#e7eef0',
        accent:       '#00b3cb',
        border:       '#d9dfe2',
        primary:      '#00b3cb',
        'on-accent':  '#111111',
        secondary:    '#e7eef0',
        background:   '#f5fbfe',
        foreground:   '#0a1418',
        'on-primary': '#111111',
        destructive:  '#c9302d',
        'on-secondary':'#0a1418',
        'on-destructive':'#ffffff',
        'card-foreground': '#0a1418',
        'muted-foreground':'#5a666a',
      },
      fontFamily: {
        heading: ['Fraunces', 'serif'],
        body:    ['"Nunito Sans"', 'sans-serif'],
      },
      borderRadius: {
        DEFAULT: '8px',
      },
    },
  },
  plugins: [],
}
