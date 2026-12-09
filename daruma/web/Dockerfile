FROM node:24-slim AS build
RUN corepack enable && corepack prepare pnpm@11.1.2 --activate
WORKDIR /app
# pnpm only runs build scripts listed in pnpm-workspace.yaml's allowBuilds (esbuild).
ENV HUSKY=0
# Every workspace package's manifest is copied: a frozen install checks the lockfile against all of them,
# although only daruma-web is installed and built.
COPY pnpm-workspace.yaml pnpm-lock.yaml package.json ./
COPY findraco/api/package.json findraco/api/
COPY findraco/web/package.json findraco/web/
COPY daruma/web/package.json daruma/web/
COPY account/web/package.json account/web/
COPY e2e/package.json e2e/
RUN pnpm install --frozen-lockfile --filter daruma-web...
COPY daruma/web daruma/web
RUN pnpm --filter daruma-web build

FROM nginx:1.27-alpine AS runtime
COPY daruma/web/nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /app/daruma/web/dist /usr/share/nginx/html
