package com.game.tictactoe.service;

import com.game.tictactoe.dto.*;
import com.game.tictactoe.exception.*;
import com.game.tictactoe.model.*;
import com.game.tictactoe.repository.GameMoveRepository;
import com.game.tictactoe.repository.GameRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Core business logic for the Tic-Tac-Toe game.
 * Handles game creation, joining, move validation, win/draw detection, and history.
 */
@Service
public class GameService {

    private static final Logger log = LoggerFactory.getLogger(GameService.class);

    /**
     * All 8 winning combinations (indices into the 9-cell board).
     */
    private static final int[][] WIN_CONDITIONS = {
        {0, 1, 2}, // top row
        {3, 4, 5}, // middle row
        {6, 7, 8}, // bottom row
        {0, 3, 6}, // left column
        {1, 4, 7}, // middle column
        {2, 5, 8}, // right column
        {0, 4, 8}, // diagonal top-left to bottom-right
        {2, 4, 6}  // diagonal top-right to bottom-left
    };

    private final GameRepository gameRepository;
    private final GameMoveRepository gameMoveRepository;

    public GameService(GameRepository gameRepository, GameMoveRepository gameMoveRepository) {
        this.gameRepository = gameRepository;
        this.gameMoveRepository = gameMoveRepository;
    }

    // ── Create Game ───────────────────────────────────────────

    @Transactional
    public GameResponse createGame(CreateGameRequest request) {
        Game game = new Game();
        game.setPlayer1(request.getPlayerName().trim());
        game.setCurrentTurn(request.getPlayerName().trim());
        game.setStatus(GameStatus.WAITING_FOR_PLAYER);

        Game saved = gameRepository.save(game);
        log.info("Game created [id={}] by player '{}'", saved.getId(), saved.getPlayer1());

        return GameResponse.fromEntity(saved,
                "Game created successfully. Share game ID " + saved.getId() + " with Player 2.");
    }

    // ── Join Game ─────────────────────────────────────────────

    @Transactional
    public GameResponse joinGame(Long gameId, JoinGameRequest request) {
        Game game = findGameOrThrow(gameId);
        String player2Name = request.getPlayerName().trim();

        if (game.getStatus() != GameStatus.WAITING_FOR_PLAYER) {
            throw new InvalidGameStateException(
                    "Cannot join game " + gameId + ". Current status: " + game.getStatus());
        }

        if (game.getPlayer1().equalsIgnoreCase(player2Name)) {
            throw new InvalidGameStateException(
                    "Player 2 cannot have the same name as Player 1.");
        }

        game.setPlayer2(player2Name);
        game.setStatus(GameStatus.ONGOING);
        game.setUpdatedAt(LocalDateTime.now());

        Game saved = gameRepository.save(game);
        log.info("Player '{}' joined game [id={}]", player2Name, gameId);

        return GameResponse.fromEntity(saved,
                player2Name + " joined the game. " + game.getCurrentTurn() + "'s turn (X).");
    }

    // ── Make Move ─────────────────────────────────────────────

    @Transactional
    public GameResponse makeMove(MoveRequest request) {
        Game game = findGameOrThrow(request.getGameId());
        String player = request.getPlayer().trim();
        int position = request.getPosition();

        // ── Validations ───────────────────────────────────────
        validateGameOngoing(game);
        validatePlayerBelongsToGame(game, player);
        validatePlayerTurn(game, player);
        validatePosition(game, position);

        // ── Determine mark (X or O) ──────────────────────────
        char mark = player.equalsIgnoreCase(game.getPlayer1()) ? 'X' : 'O';

        // ── Apply move to board ──────────────────────────────
        char[] boardChars = game.getBoard().toCharArray();
        boardChars[position] = mark;
        String newBoard = new String(boardChars);
        game.setBoard(newBoard);
        game.setMoveCount(game.getMoveCount() + 1);

        // ── Record move in history ───────────────────────────
        GameMove move = new GameMove(
                game.getId(), player, position, mark,
                game.getMoveCount(), newBoard
        );
        gameMoveRepository.save(move);

        // ── Check for winner ─────────────────────────────────
        String message;
        if (checkWin(newBoard, mark)) {
            game.setStatus(GameStatus.WIN);
            game.setWinner(player);
            message = player + " wins the game!";
            log.info("Game [id={}] won by '{}'", game.getId(), player);
        }
        // ── Check for draw ───────────────────────────────────
        else if (game.getMoveCount() == 9) {
            game.setStatus(GameStatus.DRAW);
            message = "It's a draw!";
            log.info("Game [id={}] ended in a draw", game.getId());
        }
        // ── Continue game ────────────────────────────────────
        else {
            String nextPlayer = player.equalsIgnoreCase(game.getPlayer1())
                    ? game.getPlayer2()
                    : game.getPlayer1();
            game.setCurrentTurn(nextPlayer);
            char nextMark = nextPlayer.equalsIgnoreCase(game.getPlayer1()) ? 'X' : 'O';
            message = nextPlayer + "'s turn (" + nextMark + ").";
        }

        game.setUpdatedAt(LocalDateTime.now());
        Game saved = gameRepository.save(game);

        return GameResponse.fromEntity(saved, message);
    }

    // ── Get Game State ────────────────────────────────────────

    @Transactional(readOnly = true)
    public GameResponse getGame(Long gameId) {
        Game game = findGameOrThrow(gameId);
        String message;
        switch (game.getStatus()) {
            case WAITING_FOR_PLAYER:
                message = "Waiting for Player 2 to join.";
                break;
            case ONGOING:
                message = game.getCurrentTurn() + "'s turn.";
                break;
            case WIN:
                message = game.getWinner() + " won the game!";
                break;
            case DRAW:
                message = "Game ended in a draw.";
                break;
            case ABANDONED:
                message = "Game was abandoned.";
                break;
            default:
                message = "Unknown game state.";
        }
        return GameResponse.fromEntity(game, message);
    }

    // ── Get Move History ──────────────────────────────────────

    @Transactional(readOnly = true)
    public List<MoveHistoryResponse> getGameHistory(Long gameId) {
        findGameOrThrow(gameId);
        List<GameMove> moves = gameMoveRepository.findByGameIdOrderByMoveNumberAsc(gameId);
        log.debug("Fetched {} moves for game [id={}]", moves.size(), gameId);
        List<MoveHistoryResponse> result = new ArrayList<>();
        for (GameMove m : moves) {
            result.add(MoveHistoryResponse.fromEntity(m));
        }
        return result;
    }

    // ── Restart Game ──────────────────────────────────────────

    @Transactional
    public GameResponse restartGame(Long gameId) {
        Game game = findGameOrThrow(gameId);

        if (game.getStatus() != GameStatus.WIN && game.getStatus() != GameStatus.DRAW) {
            throw new InvalidGameStateException(
                    "Can only restart a finished game. Current status: " + game.getStatus());
        }

        game.setBoard("---------");
        game.setStatus(GameStatus.ONGOING);
        game.setCurrentTurn(game.getPlayer1());
        game.setWinner(null);
        game.setMoveCount(0);
        game.setUpdatedAt(LocalDateTime.now());

        Game saved = gameRepository.save(game);
        log.info("Game [id={}] restarted. {}'s turn.", gameId, saved.getCurrentTurn());

        return GameResponse.fromEntity(saved,
                "Game restarted! " + saved.getCurrentTurn() + "'s turn (X).");
    }

    // ── List Available Games ──────────────────────────────────

    @Transactional(readOnly = true)
    public List<GameResponse> listAvailableGames() {
        List<Game> games = gameRepository.findByStatus(GameStatus.WAITING_FOR_PLAYER);
        List<GameResponse> result = new ArrayList<>();
        for (Game g : games) {
            result.add(GameResponse.fromEntity(g, "Waiting for Player 2"));
        }
        return result;
    }

    // ══════════════════════════════════════════════════════════
    //  Private Helpers
    // ══════════════════════════════════════════════════════════

    private Game findGameOrThrow(Long gameId) {
        return gameRepository.findById(gameId)
                .orElseThrow(new java.util.function.Supplier<GameNotFoundException>() {
                    @Override
                    public GameNotFoundException get() {
                        return new GameNotFoundException(gameId);
                    }
                });
    }

    private void validateGameOngoing(Game game) {
        if (game.getStatus() != GameStatus.ONGOING) {
            throw new InvalidGameStateException(
                    "Game is not in progress. Current status: " + game.getStatus());
        }
    }

    private void validatePlayerBelongsToGame(Game game, String player) {
        if (!player.equalsIgnoreCase(game.getPlayer1())
                && !player.equalsIgnoreCase(game.getPlayer2())) {
            throw new InvalidGameStateException(
                    "Player '" + player + "' is not part of this game.");
        }
    }

    private void validatePlayerTurn(Game game, String player) {
        if (!player.equalsIgnoreCase(game.getCurrentTurn())) {
            throw new InvalidGameStateException(
                    "It's not your turn. Waiting for " + game.getCurrentTurn() + ".");
        }
    }

    private void validatePosition(Game game, int position) {
        if (position < 0 || position > 8) {
            throw new InvalidMoveException(
                    "Position must be between 0 and 8. Got: " + position);
        }
        if (game.getBoard().charAt(position) != '-') {
            throw new InvalidMoveException(
                    "Position " + position + " is already occupied by '"
                            + game.getBoard().charAt(position) + "'.");
        }
    }

    private boolean checkWin(String board, char mark) {
        for (int[] combo : WIN_CONDITIONS) {
            if (board.charAt(combo[0]) == mark
                    && board.charAt(combo[1]) == mark
                    && board.charAt(combo[2]) == mark) {
                return true;
            }
        }
        return false;
    }
}
