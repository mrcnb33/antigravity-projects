package com.game.tictactoe.repository;

import com.game.tictactoe.model.GameMove;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for GameMove entity (move history).
 */
@Repository
public interface GameMoveRepository extends JpaRepository<GameMove, Long> {

    List<GameMove> findByGameIdOrderByMoveNumberAsc(Long gameId);
}
