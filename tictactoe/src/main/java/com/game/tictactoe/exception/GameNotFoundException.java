package com.game.tictactoe.exception;

/**
 * Thrown when a game with the given ID is not found.
 */
public class GameNotFoundException extends RuntimeException {
    public GameNotFoundException(Long gameId) {
        super("Game not found with ID: " + gameId);
    }
}
