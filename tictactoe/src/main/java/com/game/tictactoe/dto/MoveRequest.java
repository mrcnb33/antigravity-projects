package com.game.tictactoe.dto;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * DTO for making a move in the game.
 */
public class MoveRequest {

    @NotNull(message = "Game ID is required")
    private Long gameId;

    @NotBlank(message = "Player name is required")
    private String player;

    @NotNull(message = "Position is required")
    @Min(value = 0, message = "Position must be between 0 and 8")
    @Max(value = 8, message = "Position must be between 0 and 8")
    private Integer position;

    public MoveRequest() {}

    public MoveRequest(Long gameId, String player, Integer position) {
        this.gameId = gameId;
        this.player = player;
        this.position = position;
    }

    public Long getGameId() { return gameId; }
    public void setGameId(Long gameId) { this.gameId = gameId; }

    public String getPlayer() { return player; }
    public void setPlayer(String player) { this.player = player; }

    public Integer getPosition() { return position; }
    public void setPosition(Integer position) { this.position = position; }
}
