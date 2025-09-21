package test;

import com.example.dao.UserDAO;
import com.example.dao.UserDAOImpl;


import com.example.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class UserDaoIntegrationTest extends AbstractIntegrationTest {

    private UserDAO userDao;

    @BeforeEach
    void setUp() {
        userDao = new UserDAOImpl();
    }

    @Test
    void shouldSaveAndFindUserById() {
        // Given
        User user = new User("John Doe", "john@example.com", 30);

        // When
        Optional<Long> userId = userDao.createUser(user);
        Optional<User> foundUser = userDao.getUserById(userId.get());

        // Then
        assertTrue(foundUser.isPresent());
        assertEquals("john@example.com", foundUser.get().getEmail());
        assertEquals("John Doe", foundUser.get().getName());
        assertEquals(30, foundUser.get().getAge());
        assertNotNull(foundUser.get().getCreatedAt());
    }

    @Test
    void shouldFindAllUsers() {
        // Given
        userDao.createUser(new User("Alice", "alice@example.com", 25));
        userDao.createUser(new User("Bob", "bob@example.com", 35));

        // When
        List<User> users = userDao.getAllUsers();

        // Then
        assertEquals(2, users.size());
    }

    @Test
    void shouldUpdateUser() {

        User user = new User("Old Name", "old@example.com", 40);
        // Given
        Optional<Long> userId = userDao.createUser(user);

        // When
        user.setName("New Name");
        user.setEmail("new@example.com");
        user.setAge(45);
        userDao.updateUser(user.getId(), user.getName(), user.getEmail(), user.getAge());

        Optional<User> foundUser = userDao.getUserById(user.getId());
        // Then
        assertTrue(foundUser.isPresent());
        assertEquals("new@example.com", foundUser.get().getEmail());
        assertEquals("New Name", foundUser.get().getName());
        assertEquals(45, foundUser.get().getAge());
        assertNotNull(foundUser.get().getCreatedAt());
    }

    @Test
    void shouldDeleteUser() {
        // Given
        Optional<Long> userId = userDao.createUser(new User("Delete", "delete@example.com", 50));

        // When
        userDao.deleteUser(userId.get());
        Optional<User> deletedUser = userDao.getUserById(userId.get());
        // Then
        assertFalse(deletedUser.isPresent());
    }

    @Test
    void shouldFindByEmail() {
        // Given
        userDao.createUser(new User("Find", "find@example.com", 60));

        // When
        Optional<User> user = userDao.getUserByEmail("find@example.com");

        // Then
        assertTrue(user.isPresent());
        assertEquals("find@example.com", user.get().getEmail());
    }


    @Test
    void shouldNotFindNonExistentUser() {
        // When
        Optional<User> user = userDao.getUserById(999L);

        // Then
        assertFalse(user.isPresent());
    }

//    @Test
//    void shouldHandleTransactionRollbackOnError() {
//        // Given
//        User user = new User("Test", "test@example.com", 80);
//        Optional<Long> userId = userDao.createUser(user);
//
//        // When - попытка сохранить пользователя с тем же email (должно вызвать ошибку)
//        User duplicateUser = new User("Duplicate", "test@example.com", 90);
//
//        // Then - должно бросить исключение
//        assertThrows(Exception.class, () -> userDao.createUser(duplicateUser));
//
//        // И оригинальный пользователь должен остаться
//        Optional<User> originalUser = userDao.getUserById(userId.get());
//        assertTrue(originalUser.isPresent());
//    }
}