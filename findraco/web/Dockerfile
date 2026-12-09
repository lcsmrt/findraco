FROM node:24-slim AS build
RUN corepack enable && corepack prepare pnpm@11.1.2 --activate
WORKDIR /app
# pnpm only runs build scripts listed in pnpm-workspace.yaml's allowBuilds
# (esbuild), so playwright's ~300MB browser download never happens here. The
# browsers are only used by the Storybook test runner anyway.
ENV PLAYWRIGHT_SKIP_BROWSER_DOWNLOAD=1
ENV HUSKY=0
COPY pnpm-workspace.yaml pnpm-lock.yaml package.json ./
COPY findraco/api/package.json findraco/api/
COPY findraco/web/package.json findraco/web/
COPY daruma/web/package.json daruma/web/
COPY account/web/package.json account/web/
COPY e2e/package.json e2e/
RUN pnpm install --frozen-lockfile --filter findraco-frontend...
COPY findraco/web findraco/web
RUN pnpm --filter findraco-frontend build

FROM nginx:1.27-alpine AS runtime
COPY findraco/web/nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /app/findraco/web/dist /usr/share/nginx/html
