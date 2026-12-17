import js from "@eslint/js";
import globals from "globals";

const root = "app/src/main/resources/static/js";

// Loaded with a plain <script> tag: top-level functions are shared globals.
const classicScripts = [
  `${root}/util.js`,
  `${root}/render.js`,
  `${root}/components/header.js`,
  `${root}/components/footer.js`,
];

export default [
  js.configs.recommended,
  {
    files: [`${root}/**/*.js`],
    ignores: classicScripts,
    languageOptions: {
      ecmaVersion: 2022,
      sourceType: "module",
      globals: {
        ...globals.browser,
        // defined by classic scripts or assigned to window by another module
        selectRole: "readonly",
        signupPatient: "readonly",
        loginPatient: "readonly",
        adminAddDoctor: "readonly",
        adminLoginHandler: "readonly",
        doctorLoginHandler: "readonly",
      },
    },
  },
  {
    files: classicScripts,
    languageOptions: { ecmaVersion: 2022, sourceType: "script", globals: globals.browser },
    // "local": top-level functions are called from other files or inline onclick
    rules: { "no-unused-vars": ["error", { vars: "local" }] },
  },
  {
    files: [`${root}/render.js`],
    languageOptions: { globals: { setRole: "readonly", getRole: "readonly" } },
  },
];
