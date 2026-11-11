package vn.edu.sporthub.service;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.core.task.TaskRejectedException;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.security.core.session.SessionRegistryImpl;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.SimpleTransactionStatus;
import vn.edu.sporthub.entity.Role;
import vn.edu.sporthub.entity.User;
import vn.edu.sporthub.exception.ApiException;
import vn.edu.sporthub.repository.UserRepository;
import vn.edu.sporthub.security.AccountPrincipal;

class AuthServiceTest {
    private final UserRepository users = mock(UserRepository.class);
    private final JavaMailSender mail = mock(JavaMailSender.class);
    private final ThreadPoolTaskExecutor executor = mock(ThreadPoolTaskExecutor.class);
    private final PlatformTransactionManager manager = mock(PlatformTransactionManager.class);
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(4);
    private final SessionRegistryImpl sessions = new SessionRegistryImpl();
    private final Instant now = Instant.parse("2026-11-11T05:00:00Z");
    private User user;
    private AuthService service;

    @BeforeEach
    void prepare() {
        user = new User("Customer", "customer@example.test", encoder.encode("old-password"), Role.CUSTOMER, now);
        ReflectionTestUtils.setField(user, "id", 7L);
        when(manager.getTransaction(any())).thenAnswer(invocation -> new SimpleTransactionStatus());
        when(users.lockByEmail(user.getEmail())).thenReturn(Optional.of(user));
        when(users.lockById(7L)).thenReturn(Optional.of(user));
        doAnswer(invocation -> { invocation.getArgument(0, Runnable.class).run(); return null; })
                .when(executor).execute(any(Runnable.class));
        service = new AuthService(users, encoder, Clock.fixed(now, ZoneOffset.UTC), mail, executor, sessions, manager);
        ReflectionTestUtils.setField(service, "mailFrom", "noreply@example.test");
        ReflectionTestUtils.setField(service, "publicBaseUrl", "https://sporthub.example.test/");
    }

    @Test
    void generatedPasswordIsMailedAndStoredAsHash() {
        service.forgotPassword(" CUSTOMER@EXAMPLE.TEST ");
        var capture = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mail).send(capture.capture());
        var message = capture.getValue();
        assertThat(message.getTo()).containsExactly(user.getEmail());
        var password = message.getText().split("\n")[0].split(": ")[1];
        assertThat(password).matches("[A-Za-z0-9_-]{24}");
        assertThat(user.getPasswordHash()).isNotEqualTo(password);
        assertThat(encoder.matches(password, user.getPasswordHash())).isTrue();
        assertThat(encoder.matches("old-password", user.getPasswordHash())).isFalse();
        assertThat(message.getText()).contains("https://sporthub.example.test/change-password", "Đổi mật khẩu");
        var ordered = inOrder(users, mail, manager);
        ordered.verify(users).flush();
        ordered.verify(mail).send(any(SimpleMailMessage.class));
        ordered.verify(manager).commit(any());
    }

    @Test
    void emailLookupRunsInBackground() {
        var work = new AtomicReference<Runnable>();
        doAnswer(invocation -> { work.set(invocation.getArgument(0)); return null; })
                .when(executor).execute(any(Runnable.class));
        service.forgotPassword(user.getEmail());
        verifyNoInteractions(mail);
        verify(users, never()).lockByEmail(any());
        work.get().run();
        verify(mail).send(any(SimpleMailMessage.class));
    }

    @Test
    void unknownAndInactiveAccountsDoNotReceiveMail() {
        service.forgotPassword("unknown@example.test");
        ReflectionTestUtils.setField(user, "active", false);
        service.forgotPassword(user.getEmail());
        verifyNoInteractions(mail);
        assertThat(encoder.matches("old-password", user.getPasswordHash())).isTrue();
    }

    @Test
    void duplicateRecoveryWithinOneMinuteDoesNotReplacePasswordAgain() {
        service.forgotPassword(user.getEmail());
        var passwordHash = user.getPasswordHash();
        service.forgotPassword(user.getEmail());
        verify(mail, times(1)).send(any(SimpleMailMessage.class));
        assertThat(user.getPasswordHash()).isEqualTo(passwordHash);
    }

    @Test
    void smtpFailureRollsBackAndPreservesSessions() {
        sessions.registerNewSession("session", AccountPrincipal.from(user));
        doThrow(new MailSendException("private SMTP details")).when(mail).send(any(SimpleMailMessage.class));
        assertThatCode(() -> service.forgotPassword(user.getEmail())).doesNotThrowAnyException();
        verify(manager).rollback(any());
        verify(manager, never()).commit(any());
        assertThat(sessions.getSessionInformation("session").isExpired()).isFalse();
    }

    @Test
    void passwordChangeVerifiesCurrentPasswordAndExpiresOnlyOwnersSessions() {
        sessions.registerNewSession("owner", AccountPrincipal.from(user));
        sessions.registerNewSession("other", new AccountPrincipal(8L, "Other", "other@example.test", "hash", Role.CUSTOMER, true));
        assertThatThrownBy(() -> service.changePassword(7L, "wrong-password", "new-password"))
                .isInstanceOf(ApiException.class);
        assertThat(encoder.matches("old-password", user.getPasswordHash())).isTrue();
        service.changePassword(7L, "old-password", "new-password");
        assertThat(encoder.matches("new-password", user.getPasswordHash())).isTrue();
        assertThat(sessions.getSessionInformation("owner").isExpired()).isTrue();
        assertThat(sessions.getSessionInformation("other").isExpired()).isFalse();
    }

    @Test
    void rejectsUnchangedOrOverlongPassword() {
        assertThatThrownBy(() -> service.changePassword(7L, "old-password", "old-password"))
                .isInstanceOf(ApiException.class);
        assertThatThrownBy(() -> service.changePassword(7L, "old-password", "ắ".repeat(25)))
                .isInstanceOf(ApiException.class);
        assertThat(encoder.matches("old-password", user.getPasswordHash())).isTrue();
    }

    @Test
    void queueFailureDoesNotExposeAccountDetails() {
        doThrow(new TaskRejectedException("full")).when(executor).execute(any(Runnable.class));
        assertThatCode(() -> service.forgotPassword(user.getEmail())).doesNotThrowAnyException();
        verifyNoInteractions(mail);
    }
}
