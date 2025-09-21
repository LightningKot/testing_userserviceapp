package test;

import com.example.dao.UserDAO;
import com.example.entity.User;
import com.example.util.ConsoleUtil;
import com.example.util.ScannerWrapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceUnitTest {

    @Mock
    private UserDAO userDao;

    @Mock
    private ScannerWrapper scannerWrapper; // Мокаем интерфейс, а не final класс

    @InjectMocks
    private ConsoleUtil consoleUtil;
    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User("Qwaka Qwe", "qwe@asd.re", 30);
        testUser.setId(1L);

        consoleUtil = new ConsoleUtil(userDao, scannerWrapper);
    }

    @Test
    void shouldCreateUserSuccessfully() {
        // Given
        when(scannerWrapper.nextLine())
                .thenReturn("Qwaka Qwe")
                .thenReturn("qwe@asd.re")
                .thenReturn("30");

        // ТОЛЬКО createUser, без проверки email
        when(userDao.createUser(any(User.class))).thenReturn(Optional.of(testUser.getId()));
        // When
        consoleUtil.createUser();

        // Then - проверяем только createUser
        verify(userDao).createUser(any(User.class));
        verify(userDao, never()).getUserByEmail(anyString()); // или удалите эту проверку
        verify(scannerWrapper, times(3)).nextLine();
    }
    
    @Test
    void shouldGetUserByIdSuccessfully() {
        // Given
        when(scannerWrapper.nextLine()).thenReturn("1");
        when(userDao.getUserById(1L)).thenReturn(Optional.of(testUser));
        // When
        consoleUtil.getUserById();
        // Then
        verify(userDao).getUserById(1L);
    }

    @Test
    void shouldHandleUserNotFound() {
        // Given
        when(scannerWrapper.nextLine()).thenReturn("999");
        when(userDao.getUserById(999L)).thenReturn(Optional.empty());

        // When
        consoleUtil.getUserById();

        // Then
        verify(userDao).getUserById(999L);
    }
//Проверяется взаимодействие: С помощью Mockito мы верифицируем (проверяем), что ожидаемое взаимодействие между объектами действительно произошло.
//
//verify(userDao).getAllUsers() — это утверждение, которое проверяет: "Убедись, что метод getAllUsers() был вызван ровно 1 раз на объекте userDao".
//
//Если метод не был вызван или был вызван 2 и более раз, тест упадет с ошибкой.
    @Test
    void shouldGetAllUsers() {
        // Given
        List<User> users = Arrays.asList(
                testUser,
                new User("Boba", "boba@bo.re", 25)
        );
        when(userDao.getAllUsers()).thenReturn(users); // заглушка userDao — это не реальный объект для работы с БД,\
        // а mock-объект (заглушка), созданный Mockito.

        //Цель этапа: Изолировать тестируемый класс ConsoleUtil от реальной реализации UserDao. Мы не тестируем БД, мы тестируем логику ConsoleUtil.

        // When (Действие) Выполняется тестируемый метод: Это тот самый метод, поведение которого мы проверяем. В этот момент код внутри getAllUsers() класса ConsoleUtil скорее всего вызывает userDao.getAllUsers(). Благодаря настройке на этапе "Given", \
        // он получает наш подготовленный список и продолжает свою работу (например, выводит его в консоль).
        consoleUtil.getAllUsers();
        // Then (Проверка/Утверждения)
        verify(userDao).getAllUsers();
    }

    @Test
    void shouldNotUpdateWithExistingEmail() {
        // Given
        when(scannerWrapper.nextLine())
                .thenReturn("1")
                .thenReturn("")
                .thenReturn("existing@example.com")
                .thenReturn("");
        when(userDao.getUserById(1L)).thenReturn(Optional.of(testUser));
        // When
        consoleUtil.updateUser();
        // Then
        verify(userDao, never()).updateUser(any(Long.class), anyString(), anyString(), anyInt());
    }
    
    @Test
    void shouldFindUserByEmail() {
        // Given
        when(scannerWrapper.nextLine()).thenReturn("qwe@asd.re");
        when(userDao.getUserByEmail("qwe@asd.re")).thenReturn(Optional.of(testUser));
        // When
        consoleUtil.getUserByEmail();
        // Then
        verify(userDao).getUserByEmail("qwe@asd.re");
    }

    @Test
    void shouldHandleInvalidAgeInput() {
        // Given
        when(scannerWrapper.nextLine())
                .thenReturn("Qwaka Qwe")
                .thenReturn("qwe@asd.re")
                .thenReturn("invalid-age");

        // When
        consoleUtil.createUser();
        // Then
        verify(userDao, never()).createUser(any(User.class));
    }

    @Test
    void shouldHandleInvalidIdInput() {
        // Given
        when(scannerWrapper.nextLine()).thenReturn("invalid-id");
        // When
        consoleUtil.getUserById();
        // Then
        verify(userDao, never()).getUserById(any());
    }
}