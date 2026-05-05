package com.game.tictactoe.model;

import javax.persistence.*;
import java.time.LocalDateTime;

/**
 * JPA entity tracking individual moves for game history.
 */
@Entity
@Table(name = "game_moves")
public class GameMove {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long gameId;

    @Column(nullable = false)
    private String player;

    @Column(nullable = false)
    private int position;

    @Column(nullable = false)
    private char mark;

    @Column(nullable = false)
    private int moveNumber;

    @Column(nullable = false, length = 9)
    private String boardAfterMove;

    @Column(nullable = false, updatable = false)
    private LocalDateTime timestamp;

    // ── Constructors ──────────────────────────────────────────

    public GameMove() {
        this.timestamp = LocalDateTime.now();
    }

    public GameMove(Long gameId, String player, int position, char mark,
                    int moveNumber, String boardAfterMove) {
        this();
        this.gameId = gameId;
        this.player = player;
        this.position = position;
        this.mark = mark;
        this.moveNumber = moveNumber;
        this.boardAfterMove = boardAfterMove;
    }

    // ── Getters & Setters ─────────────────────────────────────

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getGameId() { return gameId; }
    public void setGameId(Long gameId) { this.gameId = gameId; }

    public String getPlayer() { return player; }
    public void setPlayer(String player) { this.player = player; }

    public int getPosition() { return position; }
    public void setPosition(int position) { this.position = position; }

    public char getMark() { return mark; }
    public void setMark(char mark) { this.mark = mark; }

    public int getMoveNumber() { return moveNumber; }
    public void setMoveNumber(int moveNumber) { this.moveNumber = moveNumber; }

    public String getBoardAfterMove() { return boardAfterMove; }
    public void setBoardAfterMove(String boardAfterMove) { this.boardAfterMove = boardAfterMove; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
}
