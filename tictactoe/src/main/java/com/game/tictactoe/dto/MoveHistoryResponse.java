package com.game.tictactoe.dto;

import com.game.tictactoe.model.GameMove;

import java.time.LocalDateTime;

/**
 * Response DTO for a single move in the game history.
 */
public class MoveHistoryResponse {

    private int moveNumber;
    private String player;
    private int position;
    private char mark;
    private String boardAfterMove;
    private String[][] boardGridAfterMove;
    private LocalDateTime timestamp;

    public MoveHistoryResponse() {}

    public static MoveHistoryResponse fromEntity(GameMove move) {
        MoveHistoryResponse response = new MoveHistoryResponse();
        response.moveNumber = move.getMoveNumber();
        response.player = move.getPlayer();
        response.position = move.getPosition();
        response.mark = move.getMark();
        response.boardAfterMove = move.getBoardAfterMove();
        response.boardGridAfterMove = toBoardGrid(move.getBoardAfterMove());
        response.timestamp = move.getTimestamp();
        return response;
    }

    private static String[][] toBoardGrid(String board) {
        String[][] grid = new String[3][3];
        for (int i = 0; i < 9; i++) {
            char c = board.charAt(i);
            grid[i / 3][i % 3] = (c == '-') ? " " : String.valueOf(c);
        }
        return grid;
    }

    // ── Getters & Setters ─────────────────────────────────────

    public int getMoveNumber() {
        return moveNumber;
    }

    public void setMoveNumber(int moveNumber) {
        this.moveNumber = moveNumber;
    }

    public String getPlayer() {
        return player;
    }

    public void setPlayer(String player) {
        this.player = player;
    }

    public int getPosition() {
        return position;
    }

    public void setPosition(int position) {
        this.position = position;
    }

    public char getMark() {
        return mark;
    }

    public void setMark(char mark) {
        this.mark = mark;
    }

    public String getBoardAfterMove() {
        return boardAfterMove;
    }

    public void setBoardAfterMove(String boardAfterMove) {
        this.boardAfterMove = boardAfterMove;
    }

    public String[][] getBoardGridAfterMove() {
        return boardGridAfterMove;
    }

    public void setBoardGridAfterMove(String[][] boardGridAfterMove) {
        this.boardGridAfterMove = boardGridAfterMove;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
}
