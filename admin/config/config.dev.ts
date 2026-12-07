import { defineConfig } from '@umijs/max';

export default defineConfig({
  define: {
    SITE_URL: process.env.SITE_URL ?? 'http://localhost:3101',
  },
});
