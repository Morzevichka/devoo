/** @type {import('tailwindcss').Config} */
export default {
  content: ["./app/**/*.{vue,js,ts}"],
  theme: {
    extend: {
      colors: {
        primary: {
          DEFAULT: "#0d0d0d",
          foreground: "#ffffff"
        },
        secondary: { 
          DEFAULT: "#ffffff",
          foreground: "#202020"
        },
        background: "#ffffff",
        foreground: "#202020",
        surface: "#f9f9f9",
        muted: "#646464",
        border: "#f0f0f0",
        ring: "#0588f0",
        accent: {
          DEFAULT: "#0588f0",
          subtle: "#e6f4fe"
        },
        success: "#30a46c",
        destructive: "#e54d2e",
      },
      fontFamily: {
        sans: ["Inter", "Segoe UI", "sans-serif"],
        mono: ["JetBrains Mono", "Consolas", "monospace"],
      },
      fontSize: {
        display: ["56px", { lineHeight: "46px", letterSpacing: "-0.36px" }],
        // h1
        page: ["36px", { lineHeight: "40px", letterSpacing: "-0.8px" }],
        // h2
        section: ["28px", { lineHeight: "36px", letterSpacing: "-0.28px" }],
        // h3
        panel: ["24px", { lineHeight: "32px", letterSpacing: "-0.24px" }],
        // h4
        body: ["15px", "24px"],
        // h5
        ui: ["13px", "20px"],
        // h6
        meta: ["12px", "16px"],
      },
      spacing: { compact: "32px", control: "44px" },
      maxWidth: { site: "1244px" },
      borderRadius: { control: "8px", card: "12px", panel: "16px" },
      boxShadow: {
        key: "0 0 0 0.5px rgb(0 0 0 / 6%), 0 1px 2px rgb(0 0 0 / 5%)",
        window: "0 18px 64px -26px #25253242, 0 1px 4px #0000000a",
      },
      backgroundImage: {
        aurora:
          "linear-gradient(90deg, rgba(255,59,0,.2), rgba(246,0,157,.2) 38%, rgba(151,62,198,.2) 71%, rgba(0,142,255,.2))",
      },
    },
  },
};
