import { defineConfig } from '@umijs/max';
import defaultSettings from './defaultSettings';
import proxy from './proxy';
import routes from './routes';

const { REACT_APP_ENV = 'dev' } = process.env;

export default defineConfig({
  hash: true,
  base: '/admin/',
  publicPath: '/admin/',
  title: 'GoFlashDeals Admin',
  favicons: ['/admin/favicon.ico'],
  antd: {},
  access: {},
  model: {},
  initialState: {},
  request: {},
  layout: {
    locale: true,
    ...defaultSettings,
  },
  locale: {
    default: 'en-US',
    antd: true,
    baseNavigator: true,
  },
  define: {
    SITE_URL: process.env.SITE_URL ?? '',
  },
  routes,
  ignoreMomentLocale: true,
  proxy: proxy[REACT_APP_ENV as keyof typeof proxy],
  mfsu: false,
  esbuildMinifyIIFE: true,
  npmClient: 'pnpm',
});
