package capstone.user_api.migration;

import capstone.user_api.entity.User;
import capstone.user_api.entity.UserRole;
import capstone.user_api.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.DefaultApplicationArguments;

import java.sql.SQLException;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserMigrationRunnerTest {

    @Mock private MySQLUserReader mysqlReader;
    @Mock private UserRepository mongoRepository;
    @Mock private MigrationLogger migrationLog;

    @InjectMocks private UserMigrationRunner runner;

    private User mockUser(String id, String login) {
        return User.builder()
                .id(id)
                .name("Test User")
                .login(login)
                .password("hashed")
                .active(true)
                .role(UserRole.USER)
                .build();
    }

    private DefaultApplicationArguments emptyArgs() {
        return new DefaultApplicationArguments();
    }

    // ==== happy path ===================================

    @Test
    @DisplayName("Should insert user when not exists in MongoDB")
    void mustInsertUserWhenNotExists() throws Exception {
        var user = mockUser("1", "pedro@test.com");

        when(mysqlReader.readAll()).thenReturn(List.of(user));
        when(mongoRepository.existsByLogin("pedro@test.com")).thenReturn(false);
        when(mongoRepository.save(user)).thenReturn(user);
        when(mongoRepository.count()).thenReturn(1L);
        when(mongoRepository.findByLogin("pedro@test.com")).thenReturn(Optional.of(user));

        runner.run(emptyArgs());

        verify(mongoRepository, times(1)).save(user);
    }

    @Test
    @DisplayName("Should skip user when already exists in MongoDB")
    void mustSkipUserWhenAlreadyExists() throws Exception {
        var user = mockUser("1", "pedro@test.com");

        when(mysqlReader.readAll()).thenReturn(List.of(user));
        when(mongoRepository.existsByLogin("pedro@test.com")).thenReturn(true);
        when(mongoRepository.count()).thenReturn(1L);
        when(mongoRepository.findByLogin("pedro@test.com")).thenReturn(Optional.of(user));

        runner.run(emptyArgs());

        verify(mongoRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should handle multiple users — insert new, skip existing")
    void mustHandleMixedUsers() throws Exception {
        var user1 = mockUser("1", "pedro@test.com");
        var user2 = mockUser("2", "miguel@test.com");

        when(mysqlReader.readAll()).thenReturn(List.of(user1, user2));
        when(mongoRepository.existsByLogin("pedro@test.com")).thenReturn(true);
        when(mongoRepository.existsByLogin("miguel@test.com")).thenReturn(false);
        when(mongoRepository.save(user2)).thenReturn(user2);
        when(mongoRepository.count()).thenReturn(2L);
        when(mongoRepository.findByLogin("pedro@test.com")).thenReturn(Optional.of(user1));
        when(mongoRepository.findByLogin("miguel@test.com")).thenReturn(Optional.of(user2));

        runner.run(emptyArgs());

        verify(mongoRepository, never()).save(user1);
        verify(mongoRepository, times(1)).save(user2);
    }

    // ==== edge cases ===================================

    @Test
    @DisplayName("Should abort when MySQL connection fails")
    void mustAbortWhenMySQLFails() throws Exception {
        when(mysqlReader.readAll()).thenThrow(new SQLException("Connection refused"));

        runner.run(emptyArgs());

        verify(mongoRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should do nothing when MySQL has no users")
    void mustDoNothingWhenNoUsers() throws Exception {
        when(mysqlReader.readAll()).thenReturn(Collections.emptyList());

        runner.run(emptyArgs());

        verify(mongoRepository, never()).save(any());
        verify(mongoRepository, never()).existsByLogin(any());
    }

    @Test
    @DisplayName("Should count failed when save throws exception")
    void mustHandleSaveException() throws Exception {
        var user = mockUser("1", "pedro@test.com");

        when(mysqlReader.readAll()).thenReturn(List.of(user));
        when(mongoRepository.existsByLogin("pedro@test.com")).thenReturn(false);
        when(mongoRepository.save(user)).thenThrow(new RuntimeException("MongoDB error"));
        when(mongoRepository.count()).thenReturn(0L);
        when(mongoRepository.findByLogin("pedro@test.com")).thenReturn(Optional.empty());

        runner.run(emptyArgs());

        verify(migrationLog, atLeastOnce()).failure(anyString(), any());
    }

    // ======= validation ===================================

    @Test
    @DisplayName("Should warn when MongoDB count is less than MySQL count")
    void mustWarnWhenCountMismatch() throws Exception {
        var user1 = mockUser("1", "pedro@test.com");
        var user2 = mockUser("2", "miguel@test.com");

        when(mysqlReader.readAll()).thenReturn(List.of(user1, user2));
        when(mongoRepository.existsByLogin(any())).thenReturn(false);
        when(mongoRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        when(mongoRepository.count()).thenReturn(1L);
        when(mongoRepository.findByLogin("pedro@test.com")).thenReturn(Optional.of(user1));
        when(mongoRepository.findByLogin("miguel@test.com")).thenReturn(Optional.empty());

        runner.run(emptyArgs());

        // verifica que algum warn foi chamado — sem verificar args exatos
        verify(migrationLog, atLeastOnce()).warn(anyString(), (Object[]) any());
        verify(migrationLog, atLeastOnce()).failure(anyString(), (Object[]) any());
    }

    @Test
    @DisplayName("Should log success when all logins are present in MongoDB")
    void mustLogSuccessWhenAllLoginsPresent() throws Exception {
        var user = mockUser("1", "pedro@test.com");

        when(mysqlReader.readAll()).thenReturn(List.of(user));
        when(mongoRepository.existsByLogin("pedro@test.com")).thenReturn(false);
        when(mongoRepository.save(user)).thenReturn(user);
        when(mongoRepository.count()).thenReturn(1L);
        when(mongoRepository.findByLogin("pedro@test.com")).thenReturn(Optional.of(user));

        runner.run(emptyArgs());

        verify(migrationLog, atLeastOnce()).success(anyString(), (Object[]) any());
    }
}