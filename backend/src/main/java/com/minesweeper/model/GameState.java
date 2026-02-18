package com.minesweeper.model;

public class GameState {
    private char[][] board;
    private char[][] displayBoard;
    private boolean gameOver;
    private boolean won;
    private int coveredCells;
    private int mines;
    private int size;

    public GameState(int size, int mines) {
        this.size = size;
        this.mines = mines;
        this.board = new char[size][size];
        this.displayBoard = new char[size][size];
        this.gameOver = false;
        this.won = false;
        this.coveredCells = size * size;
    }

    public char[][] getBoard() {
        return board;
    }

    public void setBoard(char[][] board) {
        this.board = board;
    }

    public char[][] getDisplayBoard() {
        return displayBoard;
    }

    public void setDisplayBoard(char[][] displayBoard) {
        this.displayBoard = displayBoard;
    }

    public boolean isGameOver() {
        return gameOver;
    }

    public void setGameOver(boolean gameOver) {
        this.gameOver = gameOver;
    }

    public boolean isWon() {
        return won;
    }

    public void setWon(boolean won) {
        this.won = won;
    }

    public int getCoveredCells() {
        return coveredCells;
    }

    public void setCoveredCells(int coveredCells) {
        this.coveredCells = coveredCells;
    }

    public int getMines() {
        return mines;
    }

    public int getSize() {
        return size;
    }
}