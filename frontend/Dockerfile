# 1. Use Node.js as the base image
FROM node:22-alpine

# 2. Set the working directory inside the container
WORKDIR /app

# 3. Copy package files and install dependencies
COPY package*.json ./
RUN npm install

# 4. Copy the rest of your React code
COPY . .

# 5. Expose the port React runs on
EXPOSE 3000

# 6. Start the app
CMD ["npm", "run", "dev"]