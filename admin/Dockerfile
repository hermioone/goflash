FROM node:22-slim AS builder

ARG NPM_REGISTRY=https://registry.npmmirror.com
ARG SITE_URL=

WORKDIR /app

RUN npm config set registry ${NPM_REGISTRY} && npm install -g pnpm@12
RUN pnpm config set registry ${NPM_REGISTRY}

COPY package.json pnpm-lock.yaml pnpm-workspace.yaml ./
RUN pnpm install --frozen-lockfile --ignore-scripts && pnpm rebuild esbuild

COPY . .
RUN pnpm exec max setup && SITE_URL=${SITE_URL} pnpm build

FROM nginx:alpine
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=builder /app/dist /usr/share/nginx/html/admin

EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]
