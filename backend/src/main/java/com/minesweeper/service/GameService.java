package com.minesweeper.service;

import com.minesweeper.model.GameState;
import org.springframework.stereotype.Service;

import java.util.Random;

@Service
public class GameService {
    private static final char COVERED = '#';
    private static final char MINE = '*';
    private static final char EMPTY = ' ';
    private static final char FLAG = 'F';

    public GameState createGame(int size, int mines) {
        GameState gameState = new GameState(size, mines);
        initializeBoards(gameState);
        placeMines(gameState);
        calculateNumbers(gameState);
        return gameState;
    }

    private void initializeBoards(GameState gameState) {
        char[][] board = gameState.getBoard();
        char[][] displayBoard = gameState.getDisplayBoard();
        int size = gameState.getSize();

        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                board[i][j] = EMPTY;
                displayBoard[i][j] = COVERED;
            }
        }
    }

    private void placeMines(GameState gameState) {
        char[][] board = gameState.getBoard();
        int size = gameState.getSize();
        int mines = gameState.getMines();
        Random random = new Random();
        int minesPlaced = 0;

        while (minesPlaced < mines) {
            int row = random.nextInt(size);
            int col = random.nextInt(size);
            if (board[row][col] != MINE) {
                board[row][col] = MINE;
                minesPlaced++;
            }
        }
    }

    private void calculateNumbers(GameState gameState) {
        char[][] board = gameState.getBoard();
        int size = gameState.getSize();

        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                if (board[i][j] != MINE) {
                    int count = countMinesAround(board, size, i, j);
                    if (count > 0) {
                        board[i][j] = (char) (count + '0');
                    }
                }
            }
        }
    }

    private int countMinesAround(char[][] board, int size, int row, int col) {
        int count = 0;
        for (int i = row - 1; i <= row + 1; i++) {
            for (int j = col - 1; j <= col + 1; j++) {
                if (i >= 0 && i < size && j >= 0 && j < size && board[i][j] == MINE) {
                    count++;
                }
            }
        }
        return count;
    }

    public GameState revealCell(GameState gameState, int row, int col) {
        if (gameState.isGameOver()) {
            return gameState;
        }

        char[][] board = gameState.getBoard();
        char[][] displayBoard = gameState.getDisplayBoard();
        int size = gameState.getSize();

        if (row < 0 || row >= size || col < 0 || col >= size || displayBoard[row][col] != COVERED) {
            return gameState;
        }

        displayBoard[row][col] = board[row][col];
        gameState.setCoveredCells(gameState.getCoveredCells() - 1);

        if (board[row][col] == MINE) {
            gameState.setGameOver(true);
            revealAllMines(gameState);
        } else if (board[row][col] == EMPTY) {
            for (int i = row - 1; i <= row + 1; i++) {
                for (int j = col - 1; j <= col + 1; j++) {
                    revealCell(gameState, i, j);
                }
            }
        }

        checkWin(gameState);
        return gameState;
    }

    public GameState flagCell(GameState gameState, int row, int col) {
        if (gameState.isGameOver()) {
            return gameState;
        }

        char[][] displayBoard = gameState.getDisplayBoard();
        int size = gameState.getSize();

        if (row < 0 || row >= size || col < 0 || col >= size) {
            return gameState;
        }

        if (displayBoard[row][col] == COVERED) {
            displayBoard[row][col] = FLAG;
        } else if (displayBoard[row][col] == FLAG) {
            displayBoard[row][col] = COVERED;
        }

        return gameState;
    }

    private void revealAllMines(GameState gameState) {
        char[][] board = gameState.getBoard();
        char[][] displayBoard = gameState.getDisplayBoard();
        int size = gameState.getSize();

        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                if (board[i][j] == MINE) {
                    displayBoard[i][j] = MINE;
                }
            }
        }
    }

    private void checkWin(GameState gameState) {
        if (!gameState.isGameOver() && gameState.getCoveredCells() == gameState.getMines()) {
            gameState.setGameOver(true);
            gameState.setWon(true);
            revealAllMines(gameState);
        }
    }
}