# Minesweeper Game

A modern Minesweeper game with a Vue.js frontend and Spring Boot backend.

## Project Structure

```
├── backend/          # Java Spring Boot backend
│   ├── src/          # Source code
│   ├── target/       # Compiled files
│   └── pom.xml       # Maven configuration
├── frontend/         # Vue.js frontend
│   ├── public/       # Static files
│   ├── src/          # Source code
│   └── package.json  # npm configuration
└── README.md         # This file
```

## Features

- Interactive Minesweeper game
- Customizable board size and mine count
- Real-time game state updates
- Visual feedback for game events
- Responsive design

## Technologies Used

### Frontend
- Vue 3 with Composition API
- TypeScript
- Vite
- CSS3

### Backend
- Java 8
- Spring Boot 2.7.15
- Spring Web
- Maven

## Getting Started

### Prerequisites

- Java 8 or higher
- Node.js 16 or higher
- npm 7 or higher

### Running the Backend

1. Navigate to the backend directory:
   ```bash
   cd backend
   ```

2. Compile the project:
   ```bash
   mvn clean package -DskipTests
   ```

3. Run the application:
   ```bash
   java -jar target/minesweeper-backend-1.0.0.jar
   ```

   The backend will be available at `http://localhost:8080`

### Running the Frontend

1. Navigate to the frontend directory:
   ```bash
   cd frontend
   ```

2. Install dependencies:
   ```bash
   npm install
   ```

3. Start the development server:
   ```bash
   npm run dev
   ```

   The frontend will be available at `http://localhost:5173`

## How to Play

1. Open your browser and go to `http://localhost:5173`
2. Use the controls at the top to set the board size and number of mines
3. Click the "New Game" button to start a new game
4. Left-click on cells to reveal them
5. Right-click on cells to flag them as potential mines
6. The game ends when you either reveal all non-mine cells (win) or reveal a mine (lose)

## API Endpoints

### Backend

- `POST /api/game/start` - Start a new game
  - Parameters: `size` (board size), `mines` (number of mines)

- `POST /api/game/reveal` - Reveal a cell
  - Parameters: `row` (row index), `col` (column index)

- `POST /api/game/flag` - Flag a cell
  - Parameters: `row` (row index), `col` (column index)

- `GET /api/game/state` - Get the current game state

## License

This project is licensed under the MIT License - see the LICENSE file for details.
