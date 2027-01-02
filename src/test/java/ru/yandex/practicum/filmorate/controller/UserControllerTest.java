package ru.yandex.practicum.filmorate.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.yandex.practicum.filmorate.exception.ValidationException;
import ru.yandex.practicum.filmorate.model.User;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class UserControllerTest {

    private final UserController userController = new UserController();

    @Test
    @DisplayName("При пустом email выбрасывается исключение")
    void throwExceptionWhenEmailIsBlank() {
        User user = new User();
        user.setEmail(" ");
        user.setLogin("matrix");
        user.setName("Neo");
        user.setBirthday(LocalDate.of(1990, 1, 1));

        ValidationException exception = assertThrows(
                ValidationException.class,
                () -> userController.create(user)
        );

        assertEquals(
                "Электронная почта не может быть пустой",
                exception.getMessage()
        );
    }

    @Test
    @DisplayName("При email без символа @ выбрасывается исключение")
    void throwExceptionWhenEmailDoesNotContainAt() {
        User user = new User();
        user.setEmail("matrixmail.ru");
        user.setLogin("matrix");
        user.setName("Neo");
        user.setBirthday(LocalDate.of(1990, 1, 1));

        ValidationException exception = assertThrows(
                ValidationException.class,
                () -> userController.create(user)
        );

        assertEquals(
                "Электронная почта должна содержать символ @",
                exception.getMessage()
        );
    }

    @Test
    @DisplayName("При пустом логине выбрасывается исключение")
    void throwExceptionWhenLoginIsBlank() {
        User user = new User();
        user.setEmail("matrix@mail.ru");
        user.setLogin(" ");
        user.setName("Neo");
        user.setBirthday(LocalDate.of(1990, 1, 1));

        ValidationException exception = assertThrows(
                ValidationException.class,
                () -> userController.create(user)
        );

        assertEquals(
                "Логин не может быть пустым",
                exception.getMessage()
        );
    }

    @Test
    @DisplayName("При наличии пробелов в логине выбрасывается исключение")
    void throwExceptionWhenLoginContainsSpaces() {
        User user = new User();
        user.setEmail("matrix@mail.ru");
        user.setLogin("neo matrix");
        user.setName("Neo");
        user.setBirthday(LocalDate.of(1990, 1, 1));

        ValidationException exception = assertThrows(
                ValidationException.class,
                () -> userController.create(user)
        );

        assertEquals(
                "Логин не может содержать пробелов",
                exception.getMessage()
        );
    }

    @Test
    @DisplayName("При дате рождения в будущем выбрасывается исключение")
    void throwExceptionWhenBirthdayIsInFuture() {
        User user = new User();
        user.setEmail("matrix@mail.ru");
        user.setLogin("matrix");
        user.setName("Neo");
        user.setBirthday(LocalDate.now().plusDays(1));

        ValidationException exception = assertThrows(
                ValidationException.class,
                () -> userController.create(user)
        );

        assertEquals(
                "Дата рождения не может быть в будущем",
                exception.getMessage()
        );
    }

    @Test
    @DisplayName("При пустом имени пользователя вместо"
            + " него устанавливается логин")
    void setLoginAsNameWhenNameIsBlank() {
        User user = new User();
        user.setEmail("matrix@mail.ru");
        user.setLogin("matrix");
        user.setName(" ");
        user.setBirthday(LocalDate.of(1990, 1, 1));

        User createdUser = userController.create(user);

        assertEquals("matrix", createdUser.getName());
        assertEquals("matrix", createdUser.getLogin());
        assertEquals(1L, createdUser.getId());
    }

    @Test
    @DisplayName("При создании пользователя с уже существующим"
            + " email выбрасывается исключение")
    void throwExceptionWhenEmailAlreadyExists() {
        User firstUser = new User();
        firstUser.setEmail("matrix@mail.ru");
        firstUser.setLogin("matrix");
        firstUser.setName("Neo");
        firstUser.setBirthday(LocalDate.of(1990, 1, 1));

        userController.create(firstUser);

        User secondUser = new User();
        secondUser.setEmail("matrix@mail.ru");
        secondUser.setLogin("trinity");
        secondUser.setName("Trinity");
        secondUser.setBirthday(LocalDate.of(1991, 2, 2));

        ValidationException exception = assertThrows(
                ValidationException.class,
                () -> userController.create(secondUser)
        );

        assertEquals(
                "Этот имейл уже используется",
                exception.getMessage()
        );
    }

    @Test
    @DisplayName("Существующий пользователь успешно обновляется")
    void updateExistingUser() {
        User user = new User();
        user.setEmail("matrix@mail.ru");
        user.setLogin("matrix");
        user.setName("Neo");
        user.setBirthday(LocalDate.of(1990, 1, 1));

        User createdUser = userController.create(user);

        User newUser = new User();
        newUser.setId(createdUser.getId());
        newUser.setName("New Neo");

        User updatedUser = userController.update(newUser);

        assertEquals("New Neo", updatedUser.getName());
        assertEquals("matrix", updatedUser.getLogin());
        assertEquals("matrix@mail.ru", updatedUser.getEmail());
        assertEquals(1, userController.findAll().size());
    }

    @Test
    @DisplayName("При обновлении пользователя без ID выбрасывается исключение")
    void throwExceptionWhenUserIdIsNull() {
        User user = new User();
        user.setEmail("matrix@mail.ru");
        user.setLogin("matrix");
        user.setName("Neo");
        user.setBirthday(LocalDate.of(1990, 1, 1));

        ValidationException exception = assertThrows(
                ValidationException.class,
                () -> userController.update(user)
        );

        assertEquals(
                "Id должен быть указан",
                exception.getMessage()
        );
    }

    @Test
    @DisplayName("При обновлении несуществующего пользователя "
            + "выбрасывается исключение")
    void throwExceptionWhenUpdatingNonExistingUser() {
        User user = new User();
        user.setId(100L);
        user.setEmail("matrix@mail.ru");
        user.setLogin("matrix");
        user.setName("Neo");
        user.setBirthday(LocalDate.of(1990, 1, 1));

        ValidationException exception = assertThrows(
                ValidationException.class,
                () -> userController.update(user)
        );

        assertEquals(
                "Пользователь с таким id не найден",
                exception.getMessage()
        );
    }
}
