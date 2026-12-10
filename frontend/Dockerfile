# ---- Build stage: compile the React app into static files ----
FROM node:24-bookworm-slim AS build
WORKDIR /app

# Install dependencies first (cached until package*.json changes).
COPY package.json package-lock.json ./
RUN npm ci

COPY . .
RUN npm run build

# ---- Run stage: nginx serves the static files and proxies /api to the backend ----
FROM nginx:1.29-alpine
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /app/dist /usr/share/nginx/html
EXPOSE 80
