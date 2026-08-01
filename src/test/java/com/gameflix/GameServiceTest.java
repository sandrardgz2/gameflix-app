package com.gameflix;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GameServiceTest {

    @Mock
    private GameRepository gameRepository;

    @InjectMocks
    private GameService gameService;

    @Test
    void findAll_ShouldReturnEverything_WhenNoFiltersGiven() {
        when(gameRepository.findAll())
                .thenReturn(List.of(new Game("Celeste", "Platformer", "desc")));

        List<Game> result = gameService.findAll(null, null);

        Assertions.assertEquals(1, result.size());
        verify(gameRepository, never()).findByTitleContainingIgnoreCase(any());
    }

    @Test
    void findAll_ShouldSearchByTitle_WhenSearchGiven() {
        when(gameRepository.findByTitleContainingIgnoreCase("hollow"))
                .thenReturn(List.of(new Game("Hollow Knight", "Metroidvania", "desc")));

        List<Game> result = gameService.findAll("hollow", null);

        Assertions.assertEquals("Hollow Knight", result.get(0).getTitle());
        verify(gameRepository, never()).findAll();
    }

    @Test
    void findAll_ShouldFilterByGenre_WhenOnlyGenreGiven() {
        when(gameRepository.findByGenreIgnoreCase("Roguelike"))
                .thenReturn(List.of(new Game("Hades", "Roguelike", "desc")));

        List<Game> result = gameService.findAll(null, "Roguelike");

        Assertions.assertEquals("Hades", result.get(0).getTitle());
    }

    @Test
    void update_ShouldChangeFields_WhenGameExists() {
        Game existing = new Game("Old Title", "Old Genre", "old description");
        when(gameRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(gameRepository.save(any(Game.class))).thenAnswer(call -> call.getArgument(0));

        Optional<Game> result = gameService.update(1L, "New Title", "New Genre", "new description");

        Assertions.assertTrue(result.isPresent());
        Assertions.assertEquals("New Title", result.get().getTitle());
        Assertions.assertEquals("New Genre", result.get().getGenre());
    }

    @Test
    void update_ShouldReturnEmpty_WhenGameDoesNotExist() {
        when(gameRepository.findById(99L)).thenReturn(Optional.empty());

        Optional<Game> result = gameService.update(99L, "Title", "Genre", "desc");

        Assertions.assertTrue(result.isEmpty());
        verify(gameRepository, never()).save(any(Game.class));
    }

    @Test
    void delete_ShouldReturnFalse_WhenGameDoesNotExist() {
        when(gameRepository.existsById(99L)).thenReturn(false);

        Assertions.assertFalse(gameService.delete(99L));
        verify(gameRepository, never()).deleteById(99L);
    }

    @Test
    void delete_ShouldReturnTrue_WhenGameExists() {
        when(gameRepository.existsById(1L)).thenReturn(true);

        Assertions.assertTrue(gameService.delete(1L));
        verify(gameRepository).deleteById(1L);
    }

    @Test
    void create_ShouldSaveGameWithGivenValues() {
        when(gameRepository.save(any(Game.class))).thenAnswer(call -> call.getArgument(0));

        gameService.create("Hades", "Roguelike", "Escape the Underworld.");

        ArgumentCaptor<Game> captor = ArgumentCaptor.forClass(Game.class);
        verify(gameRepository).save(captor.capture());
        Assertions.assertEquals("Hades", captor.getValue().getTitle());
        Assertions.assertEquals("Roguelike", captor.getValue().getGenre());
    }
}
