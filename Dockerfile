FROM node:20-alpine AS server-build
WORKDIR /app
COPY server/package.json server/package-lock.json* ./server/
RUN cd server && npm ci --production

FROM node:20-alpine AS client-build
WORKDIR /app
COPY client/package.json client/package-lock.json* ./client/
RUN cd client && npm ci
COPY client/ ./client/
RUN cd client && npm run build

FROM node:20-alpine
WORKDIR /app

COPY --from=server-build /app/server/node_modules ./server/node_modules
COPY server/package.json server/src ./server/
COPY --from=client-build /app/client/dist ./client/dist

ENV NODE_ENV=production
ENV PORT=3001

EXPOSE 3001

CMD ["node", "server/src/index.js"]