// eslint.config.js
import js from "@eslint/js";
import pluginVue from "eslint-plugin-vue";
import prettier from "eslint-config-prettier";

/** @type {import('eslint').Linter.FlatConfig[]} */
export default [
  // Ignore build artifacts
  { ignores: ["dist/**", "node_modules/**", ".vite/**", "coverage/**"] },

  // Base JS rules
  js.configs.recommended,

  // Vue 3 rules (flat config)
  ...pluginVue.configs["flat/recommended"],

  // Project-specific tweaks
  {
    files: ["**/*.js", "**/*.vue"],
    languageOptions: {
      ecmaVersion: 2023,
      sourceType: "module",
      globals: {
        window: "readonly",
        document: "readonly",
        console: "readonly",
      },
    },
    rules: {
      "no-unused-vars": ["warn", { argsIgnorePattern: "^_" }],
      "no-undef": "error",
    },
  },

  // Turn off stylistic rules that clash with Prettier
  prettier,
];
