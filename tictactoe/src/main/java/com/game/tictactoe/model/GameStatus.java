package com.game.tictactoe.model;

/**
 * Represents the possible states of a Tic-Tac-Toe game.
 */
public enum GameStatus {
    WAITING_FOR_PLAYER,  // Game created, waiting for Player 2
    ONGOING,             // Both players joined, game in progress
    WIN,                 // A player has won
    DRAW,                // Board is full, no winner
    ABANDONED            // Game was abandoned
}
