package com.gameflix;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Data-access layer for games. Spring Data builds the queries from the method names.
 */
public interface GameRepository extends JpaRepository<Game, Long> {

    List<Game> findByTitleContainingIgnoreCase(String title);

    List<Game> findByGenreIgnoreCase(String genre);
}
