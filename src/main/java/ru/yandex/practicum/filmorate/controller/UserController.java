package ru.yandex.practicum.filmorate.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;
import ru.yandex.practicum.filmorate.exception.ValidationException;
import ru.yandex.practicum.filmorate.model.User;

import java.time.LocalDate;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/users")
public class UserController {
    private final Map<Long, User> users = new HashMap<>();

    private static final Logger log =
            LoggerFactory.getLogger(UserController.class);

    @GetMapping
    public Collection<User> findAll() {
        return users.values();
    }

    @PostMapping
    public User create(@RequestBody User user) {
        validateUser(user);

        if (isEmailExist(user.getEmail(), null)) {
            log.warn("Ошибка валидации: этот имейл уже используется");
            throw new ValidationException("Этот имейл уже используется");
        }

        user.setId(getNextId());
        if (user.getName() == null || user.getName().isBlank()) {
            user.setName(user.getLogin());
        }
        users.put(user.getId(), user);

        log.info("Создан пользователь с id {}", user.getId());

        return user;
    }

    @PutMapping
    public User update(@RequestBody User newUser) {
        if (newUser.getId() == null) {
            log.warn("Ошибка валидации: id должен быть указан");
            throw new ValidationException("Id должен быть указан");
        }

        if (!users.containsKey(newUser.getId())) {
            log.warn("Ошибка валидации: пользователь с таким id не найден");
            throw new ValidationException("Пользователь с таким id не найден");
        }

        User oldUser = users.get(newUser.getId());
        User updatedUser = new User();
        updatedUser.setId(oldUser.getId());

        updatedUser.setEmail(newUser.getEmail() != null
                ? newUser.getEmail() : oldUser.getEmail());
        updatedUser.setLogin(newUser.getLogin() != null
                ? newUser.getLogin() : oldUser.getLogin());
        updatedUser.setName(newUser.getName() != null
                ? newUser.getName() : oldUser.getName());
        updatedUser.setBirthday(newUser.getBirthday() != null
                ? newUser.getBirthday() : oldUser.getBirthday());

        if (updatedUser.getName() == null || updatedUser.getName().isBlank()) {
            updatedUser.setName(updatedUser.getLogin());
        }

        validateUser(updatedUser);

        if (isEmailExist(updatedUser.getEmail(), updatedUser.getId())) {
            log.warn("Ошибка валидации: этот имейл уже используется");
            throw new ValidationException("Этот имейл уже используется");
        }

        users.put(updatedUser.getId(), updatedUser);
        log.info("Обновлен пользователь с id {}", updatedUser.getId());

        return updatedUser;
    }

    private long getNextId() {
        long curMaxId = users.keySet().stream()
                .mapToLong(id -> id)
                .max()
                .orElse(0);
        return ++curMaxId;
    }

    private boolean isEmailExist(String email, Long userId) {
        for (User user : users.values()) {
            if (user.getEmail().equals(email) && !user.getId().equals(userId)) {
                return true;
            }
        }
        return false;
    }

    private void validateUser(User user) {
        if (user.getEmail() == null || user.getEmail().isBlank()) {
            log.warn("Ошибка валидации: электронная почта "
                    + "не может быть пустой");
            throw new ValidationException("Электронная почта "
                    + "не может быть пустой");
        }
        if (!user.getEmail().contains("@")) {
            log.warn("Ошибка валидации: электронная почта "
                    + "должна содержать @");
            throw new ValidationException("Электронная почта должна "
                    + "содержать символ @");
        }
        if (user.getLogin() == null || user.getLogin().isBlank()) {
            log.warn("Ошибка валидации: логин не может быть пустым");
            throw new ValidationException("Логин не может быть пустым");
        }
        if (user.getLogin().contains(" ")) {
            log.warn("Ошибка валидации: логин содержит пробелы");
            throw new ValidationException("Логин не может содержать пробелов");
        }
        if (user.getBirthday() != null
                && user.getBirthday().isAfter(LocalDate.now())) {
            log.warn("Ошибка валидации: дата рождения находится в будущем");
            throw new ValidationException("Дата рождения "
                    + "не может быть в будущем");
        }
    }
}
