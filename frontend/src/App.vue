<script setup lang="ts">
import { ref, onMounted } from 'vue';
import SystemMonitor from './components/SystemMonitor.vue';

interface GameState {
  board: string[][];
  displayBoard: string[][];
  gameOver: boolean;
  won: boolean;
  coveredCells: number;
  mines: number;
  size: number;
}

const activeTab = ref('minesweeper');
const gameState = ref<GameState | null>(null);
const statusMessage = ref('Click to start game');
const size = ref(10);
const mines = ref(10);

const getNumberColor = (num: string) => {
  switch (num) {
    case '1': return 'number-1';
    case '2': return 'number-2';
    case '3': return 'number-3';
    case '4': return 'number-4';
    case '5': return 'number-5';
    case '6': return 'number-6';
    case '7': return 'number-7';
    case '8': return 'number-8';
    default: return '';
  }
};

const startGame = async () => {
  try {
    const response = await fetch('http://localhost:8080/api/game/start?size=' + size.value + '&mines=' + mines.value, {
      method: 'POST'
    });
    const data = await response.json();
    gameState.value = data;
    updateStatusMessage();
  } catch (error) {
    console.error('Error starting game:', error);
    statusMessage.value = 'Error starting game';
  }
};

const revealCell = async (row: number, col: number) => {
  if (!gameState.value || gameState.value.gameOver) return;
  
  try {
    const response = await fetch('http://localhost:8080/api/game/reveal?row=' + row + '&col=' + col, {
      method: 'POST'
    });
    const data = await response.json();
    gameState.value = data;
    updateStatusMessage();
  } catch (error) {
    console.error('Error revealing cell:', error);
  }
};

const flagCell = async (row: number, col: number, event: MouseEvent) => {
  event.preventDefault();
  if (!gameState.value || gameState.value.gameOver) return;
  
  try {
    const response = await fetch('http://localhost:8080/api/game/flag?row=' + row + '&col=' + col, {
      method: 'POST'
    });
    const data = await response.json();
    gameState.value = data;
  } catch (error) {
    console.error('Error flagging cell:', error);
  }
};

const updateStatusMessage = () => {
  if (!gameState.value) {
    statusMessage.value = 'Click to start game';
    return;
  }
  
  if (gameState.value.won) {
    statusMessage.value = 'Congratulations! You won!';
  } else if (gameState.value.gameOver) {
    statusMessage.value = 'Game Over! You stepped on a mine!';
  } else {
    statusMessage.value = `Mines: ${gameState.value.mines} | Covered: ${gameState.value.coveredCells}`;
  }
};

onMounted(() => {
  startGame();
  loadCozeWebSDK();
});

const loadCozeWebSDK = () => {
  const webSdkScript = document.createElement('script');
  webSdkScript.src = 'https://lf-cdn.coze.cn/obj/unpkg/flow-platform/chat-app-sdk/1.2.0-beta.20/libs/cn/index.js';
  webSdkScript.async = true;
  
  webSdkScript.onload = () => {
    try {
      new (window as any).CozeWebSDK.WebChatClient({
        config: {
          bot_id: '7608603804518318080'
        },
        auth: {
          type: 'token',
          token: 'pat_ed1908945f1f566e9d33bd17b005a51779d49d934ccef95e92274b097f4d5bbb'
        }
      });
    } catch (error) {
      console.error('Failed to initialize CozeWebSDK:', error);
    }
  };
  
  webSdkScript.onerror = (error) => {
    console.error('Failed to load CozeWebSDK:', error);
  };
  
  document.head.appendChild(webSdkScript);
};
</script>

<template>
  <div class="app-container">
    <!-- Navigation -->
    <nav class="app-nav">
      <div class="nav-container">
        <h1 class="app-title">Application Suite</h1>
        <div class="nav-tabs">
          <button 
            class="nav-tab" 
            :class="{ active: activeTab === 'minesweeper' }"
            @click="activeTab = 'minesweeper'"
          >
            Minesweeper
          </button>
          <button 
            class="nav-tab" 
            :class="{ active: activeTab === 'system' }"
            @click="activeTab = 'system'"
          >
            System Monitor
          </button>
        </div>
      </div>
    </nav>

    <!-- Main Content -->
    <main class="app-content">
      <!-- Minesweeper Game -->
      <div v-if="activeTab === 'minesweeper'" class="game-container">
        <h2 class="game-title">Minesweeper</h2>
        
        <div class="game-controls">
          <div class="control-group">
            <label>Size:</label>
            <input type="number" v-model.number="size" min="5" max="20" class="control-input" />
          </div>
          <div class="control-group">
            <label>Mines:</label>
            <input type="number" v-model.number="mines" min="1" max="50" class="control-input" />
          </div>
          <button @click="startGame" class="new-game-btn">
            New Game
          </button>
        </div>
        
        <div class="status-bar">
          <p class="status-message">{{ statusMessage }}</p>
        </div>
        
        <div v-if="gameState" class="game-board">
          <div 
            v-for="(row, rowIndex) in gameState.displayBoard" 
            :key="rowIndex"
            class="board-row"
          >
            <div 
              v-for="(cell, colIndex) in row" 
              :key="colIndex"
              class="board-cell"
              :class="{
                'cell-covered': cell === '#',
                'cell-flagged': cell === 'F',
                'cell-mine': cell === '*',
                'cell-revealed': cell !== '#' && cell !== 'F' && cell !== '*'
              }"
              @click="revealCell(rowIndex, colIndex)"
              @contextmenu="flagCell(rowIndex, colIndex, $event)"
            >
              <span v-if="cell !== '#' && cell !== ' '" :class="getNumberColor(cell)">
                {{ cell }}
              </span>
            </div>
          </div>
        </div>
      </div>

      <!-- System Monitor -->
      <div v-else-if="activeTab === 'system'" class="system-container">
        <SystemMonitor />
      </div>
    </main>
  </div>
</template>

<style scoped>
.app-container {
  min-height: 100vh;
  font-family: Arial, sans-serif;
}

.app-nav {
  background: linear-gradient(135deg, #1a1a2e 0%, #16213e 100%);
  color: white;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.2);
  position: sticky;
  top: 0;
  z-index: 100;
}

.nav-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 15px 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.app-title {
  font-size: 1.5rem;
  margin: 0;
  color: #00d4ff;
}

.nav-tabs {
  display: flex;
  gap: 10px;
}

.nav-tab {
  padding: 10px 20px;
  background: rgba(255, 255, 255, 0.1);
  border: none;
  border-radius: 5px;
  color: white;
  cursor: pointer;
  font-size: 1rem;
  transition: all 0.3s ease;
}

.nav-tab:hover {
  background: rgba(255, 255, 255, 0.2);
}

.nav-tab.active {
  background: #00d4ff;
  color: #1a1a2e;
  font-weight: bold;
}

.app-content {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

/* Minesweeper Styles */
.game-container {
  background: white;
  border-radius: 10px;
  padding: 30px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
}

.game-title {
  text-align: center;
  font-size: 2rem;
  margin-bottom: 20px;
  color: #333;
}

.game-controls {
  display: flex;
  justify-content: center;
  align-items: center;
  margin-bottom: 20px;
  gap: 15px;
}

.control-group {
  display: flex;
  align-items: center;
  gap: 5px;
}

.control-input {
  width: 60px;
  padding: 5px;
  border: 1px solid #ddd;
  border-radius: 4px;
}

.new-game-btn {
  padding: 8px 16px;
  background-color: #4CAF50;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
}

.new-game-btn:hover {
  background-color: #45a049;
}

.status-bar {
  background-color: #f0f0f0;
  padding: 10px;
  border-radius: 4px;
  margin-bottom: 20px;
  text-align: center;
}

.status-message {
  font-size: 16px;
  font-weight: bold;
  margin: 0;
}

.game-board {
  display: inline-block;
  margin: 0 auto;
  border: 2px solid #333;
  border-radius: 4px;
  overflow: hidden;
}

.board-row {
  display: flex;
}

.board-cell {
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 1px solid #999;
  cursor: pointer;
  font-weight: bold;
}

.cell-covered {
  background-color: #ccc;
}

.cell-flagged {
  background-color: #ffeb3b;
}

.cell-mine {
  background-color: #f44336;
}

.cell-revealed {
  background-color: #fff;
}

/* Number colors */
.number-1 {
  color: blue;
}

.number-2 {
  color: green;
}

.number-3 {
  color: red;
}

.number-4 {
  color: purple;
}

.number-5 {
  color: orange;
}

.number-6 {
  color: cyan;
}

.number-7 {
  color: black;
}

.number-8 {
  color: gray;
}

/* System Monitor Container */
.system-container {
  min-height: 80vh;
}

@media (max-width: 768px) {
  .nav-container {
    flex-direction: column;
    gap: 15px;
    text-align: center;
  }
  
  .nav-tabs {
    justify-content: center;
  }
  
  .game-controls {
    flex-direction: column;
    align-items: stretch;
  }
  
  .control-group {
    justify-content: space-between;
  }
  
  .board-cell {
    width: 30px;
    height: 30px;
  }
}
</style>
