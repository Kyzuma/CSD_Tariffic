/** @type {import('tailwindcss').Config} */
export default {
  content: [
    "./index.html",
    "./src/**/*.{vue,js,ts,jsx,tsx}",
  ],
  theme: {
    extend: {
      colors: {
        primary:   "#bb67ff",  // main brand color
        secondary: "#5aa9e6",  // button / accent
        warning:   "#af3800",  // warning / danger
        background: "#f9f9f9", // table body background
        header:    "#9e9885",  // table header background
      },
    },
  },
  plugins: [],
}
