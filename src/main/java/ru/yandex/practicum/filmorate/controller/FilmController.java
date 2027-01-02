package ru.yandex.practicum.filmorate.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;
import ru.yandex.practicum.filmorate.exception.ValidationException;
import ru.yandex.practicum.filmorate.model.Film;

import java.time.LocalDate;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/films")
public class FilmController {
    private final Map<Long, Film> films = new HashMap<>();

    private static final int MAX_DESCRIPTION_LENGTH = 200;
    private static final LocalDate MIN_RELEASE_DATE =
            LocalDate.of(1895, 12, 28);
    private static final Logger log =
            LoggerFactory.getLogger(FilmController.class);

    @GetMapping
    public Collection<Film> findAll() {
        return films.values();
    }

    @PostMapping
    public Film create(@RequestBody Film film) {
        validateFilm(film);

        film.setId(getNextId());
        films.put(film.getId(), film);

        log.info("Создан фильм с id {}", film.getId());

        return film;
    }

    @PutMapping
    public Film update(@RequestBody Film newFilm) {
        if (newFilm.getId() == null) {
            log.warn("Ошибка валидации: id должен быть указан");
            throw new ValidationException("Id должен быть указан");
        }

        if (!films.containsKey(newFilm.getId())) {
            log.warn("Ошибка валидации: фильм с таким id не найден");
            throw new ValidationException("Фильм с таким id не найден");
        }

        Film oldFilm = films.get(newFilm.getId());
        Film updatedFilm = new Film();
        updatedFilm.setId(oldFilm.getId());

        updatedFilm.setName(newFilm.getName() != null
                ? newFilm.getName() : oldFilm.getName());
        updatedFilm.setDescription(newFilm.getDescription() != null
                ? newFilm.getDescription() : oldFilm.getDescription());
        updatedFilm.setReleaseDate(newFilm.getReleaseDate() != null
                ? newFilm.getReleaseDate() : oldFilm.getReleaseDate());
        updatedFilm.setDuration(newFilm.getDuration() != null
                ? newFilm.getDuration() : oldFilm.getDuration());

        validateFilm(updatedFilm);

        films.put(updatedFilm.getId(), updatedFilm);
        log.info("Обновлен фильм с id {}", oldFilm.getId());

        return updatedFilm;
    }

    private long getNextId() {
        long curMaxId = films.keySet().stream()
                .mapToLong(id -> id)
                .max()
                .orElse(0);
        return ++curMaxId;
    }

    private void validateFilm(Film film) {
        if (film.getName() == null || film.getName().isBlank()) {
            log.warn("Ошибка валидации: название фильма не может быть пустым");
            throw new ValidationException("Название фильма "
                    + "не может быть пустым");
        }
        if (film.getDescription() != null
                && film.getDescription().length() > MAX_DESCRIPTION_LENGTH) {
            log.warn("Ошибка валидации: длина описания фильма "
                    + "больше 200 символов");
            throw new ValidationException("Максимальная длина "
                    + "описания (200 символов) превышена. Длина вашего "
                    + "описания - " + film.getDescription().length());
        }
        if (film.getReleaseDate() == null || film.getReleaseDate()
                .isBefore(MIN_RELEASE_DATE)) {
            log.warn("Ошибка валидации: указанная дата релиза "
                    + "раньше 28 декабря 1895 года");
            throw new ValidationException("Указана неверная дата релиза. "
                    + "Дата релиза должна быть не " + "раньше 28 декабря 1895 "
                    + "года. Ваша дата релиза - " + film.getReleaseDate());
        }
        if (film.getDuration() == null || film.getDuration() <= 0) {
            log.warn("Ошибка валидации: указанная продолжительность"
                    + " фильма - отрицательное число или ноль");
            throw new ValidationException("Продолжительность фильма должна "
                    + "быть положительным числом");
        }
    }
}
