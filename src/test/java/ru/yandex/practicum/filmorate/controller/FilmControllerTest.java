package ru.yandex.practicum.filmorate.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.yandex.practicum.filmorate.exception.ValidationException;
import ru.yandex.practicum.filmorate.model.Film;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class FilmControllerTest {
    private final FilmController filmController = new FilmController();

    @Test
    @DisplayName("Фильм с валидными данными создается успешно")
    void createFilmWithValidData() {
        Film film = new Film();
        film.setName("Матрица");
        film.setDescription("Научная фантастика");
        film.setReleaseDate(LocalDate.of(1999, 10, 14));
        film.setDuration(136);

        Film createdFilm = filmController.create(film);

        assertEquals(1L, createdFilm.getId());
        assertEquals("Матрица", createdFilm.getName());
        assertEquals(1, filmController.findAll().size());
    }

    @Test
    @DisplayName("При пустом названии выбрасывает исключение")
    void throwExceptionWhenFilmNameIsBlank() {
        Film film = new Film();
        film.setName(" ");
        film.setDescription("Научная фантастика");
        film.setReleaseDate(LocalDate.of(1999, 10, 14));
        film.setDuration(136);

        ValidationException exception = assertThrows(
                ValidationException.class,
                () -> filmController.create(film)
        );
        assertEquals(
                "Название фильма не может быть пустым",
                exception.getMessage()
        );
    }

    @Test
    @DisplayName("Выбрасывает исключение при слишком длинном названии")
    void throwExceptionWhenDescriptionIsTooLong() {
        Film film = new Film();
        film.setName("Матрица");
        film.setDescription("а".repeat(201));
        film.setReleaseDate(LocalDate.of(1999, 10, 14));
        film.setDuration(136);

        ValidationException exception = assertThrows(
                ValidationException.class,
                () -> filmController.create(film)
        );
        assertEquals(
                "Максимальная длина описания (200 символов) превышена."
                        + " Длина вашего описания - 201",
                exception.getMessage()
        );
    }

    @Test
    @DisplayName("Фильм с описанием из двухсот символов успешно создается")
    void createFilmWithTwoHundredSymbolsInDescription() {
        Film film = new Film();
        film.setName("Матрица");
        film.setDescription("а".repeat(200));
        film.setReleaseDate(LocalDate.of(1999, 10, 14));
        film.setDuration(136);

        Film createdFilm = filmController.create(film);

        assertEquals(1L, createdFilm.getId());
        assertEquals("Матрица", createdFilm.getName());
        assertEquals(1, filmController.findAll().size());
    }

    @Test
    @DisplayName("При дате релиза раньше 28 декабря 1895 года "
            + "выбрасывается исключение")
    void throwExceptionWhenReleaseDateIsBeforeMinimum() {
        Film film = new Film();
        film.setName("Матрица");
        film.setDescription("Научная фантастика");
        film.setReleaseDate(LocalDate.of(1895, 12, 27));
        film.setDuration(136);

        ValidationException exception = assertThrows(
                ValidationException.class,
                () -> filmController.create(film)
        );

        assertEquals(
                "Указана неверная дата релиза. Дата релиза должна "
                        + "быть не раньше 28 декабря 1895 года. "
                        + "Ваша дата релиза - 1895-12-27",
                exception.getMessage()
        );
    }

    @Test
    @DisplayName("Фильм с датой релиза 28 декабря 1895 года создается успешно")
    void createFilmWithMinimumReleaseDate() {
        Film film = new Film();
        film.setName("Первый фильм");
        film.setDescription("История кинематографа");
        film.setReleaseDate(LocalDate.of(1895, 12, 28));
        film.setDuration(1);

        Film createdFilm = filmController.create(film);

        assertEquals(1L, createdFilm.getId());
        assertEquals(LocalDate.of(1895, 12, 28),
                createdFilm.getReleaseDate());
        assertEquals(1, filmController.findAll().size());
    }

    @Test
    @DisplayName("При нулевой продолжительности фильма "
            + "выбрасывается исключение")
    void throwExceptionWhenDurationIsZero() {
        Film film = new Film();
        film.setName("Матрица");
        film.setDescription("Научная фантастика");
        film.setReleaseDate(LocalDate.of(1999, 10, 14));
        film.setDuration(0);

        ValidationException exception = assertThrows(
                ValidationException.class,
                () -> filmController.create(film)
        );

        assertEquals(
                "Продолжительность фильма должна"
                        + " быть положительным числом",
                exception.getMessage()
        );
    }

    @Test
    @DisplayName("При отрицательной продолжительности фильма"
            + " выбрасывается исключение")
    void throwExceptionWhenDurationIsNegative() {
        Film film = new Film();
        film.setName("Матрица");
        film.setDescription("Научная фантастика");
        film.setReleaseDate(LocalDate.of(1999, 10, 14));
        film.setDuration(-10);

        ValidationException exception = assertThrows(
                ValidationException.class,
                () -> filmController.create(film)
        );

        assertEquals(
                "Продолжительность фильма должна"
                        + " быть положительным числом",
                exception.getMessage()
        );
    }

    @Test
    @DisplayName("Фильм с положительной продолжительностью создается успешно")
    void createFilmWithPositiveDuration() {
        Film film = new Film();
        film.setName("Матрица");
        film.setDescription("Научная фантастика");
        film.setReleaseDate(LocalDate.of(1999, 10, 14));
        film.setDuration(1);

        Film createdFilm = filmController.create(film);

        assertEquals(1L, createdFilm.getId());
        assertEquals(1, createdFilm.getDuration());
        assertEquals(1, filmController.findAll().size());
    }

    @Test
    @DisplayName("Существующий фильм успешно обновляется")
    void updateExistingFilm() {
        Film film = new Film();
        film.setName("Матрица");
        film.setDescription("Старое описание");
        film.setReleaseDate(LocalDate.of(1999, 10, 14));
        film.setDuration(136);

        Film createdFilm = filmController.create(film);

        Film newFilm = new Film();
        newFilm.setId(createdFilm.getId());
        newFilm.setDescription("Новое описание");

        Film updatedFilm = filmController.update(newFilm);

        assertEquals("Матрица", updatedFilm.getName());
        assertEquals("Новое описание", updatedFilm.getDescription());
        assertEquals(136, updatedFilm.getDuration());
        assertEquals(1, filmController.findAll().size());
    }

    @Test
    @DisplayName("При обновлении несуществующего фильма "
            + "выбрасывается исключение")
    void throwExceptionWhenUpdatingNonExistingFilm() {
        Film film = new Film();
        film.setId(100L);
        film.setName("Матрица");
        film.setDescription("Научная фантастика");
        film.setReleaseDate(LocalDate.of(1999, 10, 14));
        film.setDuration(136);

        ValidationException exception = assertThrows(
                ValidationException.class,
                () -> filmController.update(film)
        );

        assertEquals(
                "Фильм с таким id не найден",
                exception.getMessage()
        );
    }

    @Test
    @DisplayName("При обновлении фильма без ID выбрасывается исключение")
    void throwExceptionWhenFilmIdIsNull() {
        Film film = new Film();
        film.setName("Матрица");
        film.setDescription("Научная фантастика");
        film.setReleaseDate(LocalDate.of(1999, 10, 14));
        film.setDuration(136);

        ValidationException exception = assertThrows(
                ValidationException.class,
                () -> filmController.update(film)
        );

        assertEquals(
                "Id должен быть указан",
                exception.getMessage()
        );
    }
}
