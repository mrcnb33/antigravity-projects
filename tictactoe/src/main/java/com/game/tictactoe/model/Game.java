package com.game.tictactoe.model;

import javax.persistence.*;
import java.time.LocalDateTime;

/**
 * JPA entity representing a Tic-Tac-Toe game.
 * The board is stored as a 9-character string where:
 *  - '-' represents an empty cell
 *  - 'X' represents Player 1's mark
 *  - 'O' represents Player 2's mark
 *
 * Board positions map to a 3x3 grid:
 *  0 | 1 | 2
 *  ---------
 *  3 | 4 | 5
 *  ---------
 *  6 | 7 | 8
 */
@Entity
@Table(name = "games")
public class Game {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String player1;

    private String player2;

    @Column(nullable = false, length = 9)
    private String board;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private GameStatus status;

    @Column(nullable = false)
    private String currentTurn;

    private String winner;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    private int moveCount;

    @Version
    private Long version; // Optimistic locking for thread safety

    // ── Constructors ──────────────────────────────────────────

    public Game() {
        this.board = "---------";
        this.status = GameStatus.WAITING_FOR_PLAYER;
        this.moveCount = 0;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    // ── Getters & Setters ─────────────────────────────────────

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getPlayer1() { return player1; }
    public void setPlayer1(String player1) { this.player1 = player1; }

    public String getPlayer2() { return player2; }
    public void setPlayer2(String player2) { this.player2 = player2; }

    public String getBoard() { return board; }
    public void setBoard(String board) { this.board = board; }

    public GameStatus getStatus() { return status; }
    public void setStatus(GameStatus status) { this.status = status; }

    public String getCurrentTurn() { return currentTurn; }
    public void setCurrentTurn(String currentTurn) { this.currentTurn = currentTurn; }

    public String getWinner() { return winner; }
    public void setWinner(String winner) { this.winner = winner; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public int getMoveCount() { return moveCount; }
    public void setMoveCount(int moveCount) { this.moveCount = moveCount; }

    public Long getVersion() { return version; }
    public void setVersion(Long version) { this.version = version; }
}
