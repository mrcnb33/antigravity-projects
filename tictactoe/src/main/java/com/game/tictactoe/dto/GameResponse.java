package com.game.tictactoe.dto;

import com.game.tictactoe.model.Game;
import com.game.tictactoe.model.GameStatus;

import java.time.LocalDateTime;

/**
 * Response DTO exposing game state to the client.
 * Includes a formatted 3x3 board for readability.
 */
public class GameResponse {

    private Long gameId;
    private String player1;
    private String player2;
    private String board;        // raw 9-char string
    private String[][] boardGrid; // 3x3 array for readability
    private GameStatus status;
    private String currentTurn;
    private String winner;
    private int moveCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String message;

    public GameResponse() {}

    /**
     * Factory method to build a GameResponse from a Game entity.
     */
    public static GameResponse fromEntity(Game game, String message) {
        GameResponse response = new GameResponse();
        response.gameId = game.getId();
        response.player1 = game.getPlayer1();
        response.player2 = game.getPlayer2();
        response.board = game.getBoard();
        response.boardGrid = toBoardGrid(game.getBoard());
        response.status = game.getStatus();
        response.currentTurn = game.getCurrentTurn();
        response.winner = game.getWinner();
        response.moveCount = game.getMoveCount();
        response.createdAt = game.getCreatedAt();
        response.updatedAt = game.getUpdatedAt();
        response.message = message;
        return response;
    }

    /**
     * Converts the 9-character board string into a 3x3 grid.
     */
    private static String[][] toBoardGrid(String board) {
        String[][] grid = new String[3][3];
        for (int i = 0; i < 9; i++) {
            char c = board.charAt(i);
            grid[i / 3][i % 3] = (c == '-') ? " " : String.valueOf(c);
        }
        return grid;
    }

    // ── Getters & Setters ─────────────────────────────────────

    public Long getGameId() {
        return gameId;
    }

    public void setGameId(Long gameId) {
        this.gameId = gameId;
    }

    public String getPlayer1() {
        return player1;
    }

    public void setPlayer1(String player1) {
        this.player1 = player1;
    }

    public String getPlayer2() {
        return player2;
    }

    public void setPlayer2(String player2) {
        this.player2 = player2;
    }

    public String getBoard() {
        return board;
    }

    public void setBoard(String board) {
        this.board = board;
    }

    public String[][] getBoardGrid() {
        return boardGrid;
    }

    public void setBoardGrid(String[][] boardGrid) {
        this.boardGrid = boardGrid;
    }

    public GameStatus getStatus() {
        return status;
    }

    public void setStatus(GameStatus status) {
        this.status = status;
    }

    public String getCurrentTurn() {
        return currentTurn;
    }

    public void setCurrentTurn(String currentTurn) {
        this.currentTurn = currentTurn;
    }

    public String getWinner() {
        return winner;
    }

    public void setWinner(String winner) {
        this.winner = winner;
    }

    public int getMoveCount() {
        return moveCount;
    }

    public void setMoveCount(int moveCount) {
        this.moveCount = moveCount;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
