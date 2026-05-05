package com.game.tictactoe.repository;

import com.game.tictactoe.model.Game;
import com.game.tictactoe.model.GameStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for Game entity CRUD operations.
 */
@Repository
public interface GameRepository extends JpaRepository<Game, Long> {

    List<Game> findByStatus(GameStatus status);

    List<Game> findByPlayer1OrPlayer2(String player1, String player2);
}
