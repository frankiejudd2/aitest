package com.minesweeper.controller;

import com.minesweeper.model.GameState;
import com.minesweeper.service.GameService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/game")
@CrossOrigin(origins = "http://localhost:5173")
public class GameController {

    @Autowired
    private GameService gameService;

    private GameState currentGame;

    @PostMapping("/start")
    public GameState startGame(@RequestParam int size, @RequestParam int mines) {
        currentGame = gameService.createGame(size, mines);
        return currentGame;
    }

    @PostMapping("/reveal")
    public GameState revealCell(@RequestParam int row, @RequestParam int col) {
        if (currentGame == null) {
            currentGame = gameService.createGame(10, 10);
        }
        return gameService.revealCell(currentGame, row, col);
    }

    @PostMapping("/flag")
    public GameState flagCell(@RequestParam int row, @RequestParam int col) {
        if (currentGame == null) {
            currentGame = gameService.createGame(10, 10);
        }
        return gameService.flagCell(currentGame, row, col);
    }

    @GetMapping("/state")
    public GameState getGameState() {
        if (currentGame == null) {
            currentGame = gameService.createGame(10, 10);
        }
        return currentGame;
    }
}