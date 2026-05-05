package com.game.tictactoe.controller;

import com.game.tictactoe.dto.*;
import com.game.tictactoe.service.GameService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * REST controller exposing all game endpoints.
 */
@RestController
@RequestMapping("/game")
@Tag(name = "Tic-Tac-Toe", description = "Multiplayer Tic-Tac-Toe Game API")
public class GameController {

    private static final Logger log = LoggerFactory.getLogger(GameController.class);

    private final GameService gameService;

    public GameController(GameService gameService) {
        this.gameService = gameService;
    }

    // ── POST /game/create ─────────────────────────────────────

    @PostMapping("/create")
    @Operation(summary = "Create a new game", description = "Player 1 creates a new game and waits for Player 2.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Game created successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid request body")
    })
    public ResponseEntity<GameResponse> createGame(@Valid @RequestBody CreateGameRequest request) {
        log.debug("POST /game/create - player: {}", request.getPlayerName());
        GameResponse response = gameService.createGame(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // ── POST /game/join/{gameId} ──────────────────────────────

    @PostMapping("/join/{gameId}")
    @Operation(summary = "Join an existing game", description = "Player 2 joins a game using the game ID.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Successfully joined the game"),
        @ApiResponse(responseCode = "404", description = "Game not found"),
        @ApiResponse(responseCode = "409", description = "Game is not in joinable state")
    })
    public ResponseEntity<GameResponse> joinGame(
            @Parameter(description = "ID of the game to join") @PathVariable Long gameId,
            @Valid @RequestBody JoinGameRequest request) {
        log.debug("POST /game/join/{} - player: {}", gameId, request.getPlayerName());
        GameResponse response = gameService.joinGame(gameId, request);
        return ResponseEntity.ok(response);
    }

    // ── POST /game/move ───────────────────────────────────────

    @PostMapping("/move")
    @Operation(summary = "Make a move", description = "A player places their mark (X or O) on the board.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Move executed successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid move"),
        @ApiResponse(responseCode = "404", description = "Game not found"),
        @ApiResponse(responseCode = "409", description = "Not your turn or game not in progress")
    })
    public ResponseEntity<GameResponse> makeMove(@Valid @RequestBody MoveRequest request) {
        log.debug("POST /game/move - gameId: {}, player: {}, position: {}",
                request.getGameId(), request.getPlayer(), request.getPosition());
        GameResponse response = gameService.makeMove(request);
        return ResponseEntity.ok(response);
    }

    // ── GET /game/{gameId} ────────────────────────────────────

    @GetMapping("/{gameId}")
    @Operation(summary = "Get game state", description = "Fetch the current state of a game.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Game state retrieved"),
        @ApiResponse(responseCode = "404", description = "Game not found")
    })
    public ResponseEntity<GameResponse> getGame(
            @Parameter(description = "ID of the game") @PathVariable Long gameId) {
        log.debug("GET /game/{}", gameId);
        GameResponse response = gameService.getGame(gameId);
        return ResponseEntity.ok(response);
    }

    // ── GET /game/{gameId}/history ────────────────────────────

    @GetMapping("/{gameId}/history")
    @Operation(summary = "Get move history", description = "Retrieve the complete move-by-move history of a game.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Move history retrieved"),
        @ApiResponse(responseCode = "404", description = "Game not found")
    })
    public ResponseEntity<List<MoveHistoryResponse>> getGameHistory(
            @Parameter(description = "ID of the game") @PathVariable Long gameId) {
        log.debug("GET /game/{}/history", gameId);
        List<MoveHistoryResponse> history = gameService.getGameHistory(gameId);
        return ResponseEntity.ok(history);
    }

    // ── POST /game/{gameId}/restart ───────────────────────────

    @PostMapping("/{gameId}/restart")
    @Operation(summary = "Restart a game", description = "Reset the board for a finished game (same players).")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Game restarted"),
        @ApiResponse(responseCode = "404", description = "Game not found"),
        @ApiResponse(responseCode = "409", description = "Game is not in a restartable state")
    })
    public ResponseEntity<GameResponse> restartGame(
            @Parameter(description = "ID of the game to restart") @PathVariable Long gameId) {
        log.debug("POST /game/{}/restart", gameId);
        GameResponse response = gameService.restartGame(gameId);
        return ResponseEntity.ok(response);
    }

    // ── GET /game/available ───────────────────────────────────

    @GetMapping("/available")
    @Operation(summary = "List available games", description = "List all games waiting for a second player.")
    @ApiResponse(responseCode = "200", description = "Available games retrieved")
    public ResponseEntity<List<GameResponse>> listAvailableGames() {
        log.debug("GET /game/available");
        List<GameResponse> games = gameService.listAvailableGames();
        return ResponseEntity.ok(games);
    }
}
