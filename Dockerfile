FROM node:20-alpine

WORKDIR /app

# Copy package files
COPY package*.json ./

# Install dependencies if any
RUN npm install --omit=dev

# Copy application files
COPY . .

# Expose default Cloud Run port
ENV PORT=3000
EXPOSE 3000

# Start command
CMD ["npm", "start"]
