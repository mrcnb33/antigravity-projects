package com.game.tictactoe.exception;

/**
 * Thrown when a player attempts an invalid move
 * (e.g., cell already occupied, position out of range).
 */
public class InvalidMoveException extends RuntimeException {
    public InvalidMoveException(String message) {
        super(message);
    }
}
