package com.game.tictactoe.exception;

/**
 * Thrown when the game is in an invalid state for the requested action
 * (e.g., game already finished, game full, wrong turn).
 */
public class InvalidGameStateException extends RuntimeException {
    public InvalidGameStateException(String message) {
        super(message);
    }
}
