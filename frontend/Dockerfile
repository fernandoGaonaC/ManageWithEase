FROM node:22-alpine

ARG API_URL
ENV API_URL=${API_URL}

WORKDIR /frontend
COPY package*.json ./
RUN npm ci
COPY . .

RUN node set-env.js

EXPOSE 4200
CMD ["npm", "start", "--", "--host", "0.0.0.0"]
