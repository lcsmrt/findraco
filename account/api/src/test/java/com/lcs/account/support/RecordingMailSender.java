package com.lcs.account.support;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSenderImpl;

/** The in-memory mail fake: records what would have been sent. Tests that need mail import {@link InMemoryMailConfig}. */
public final class RecordingMailSender extends JavaMailSenderImpl {

    private static final Duration WAIT = Duration.ofSeconds(10);

    public final List<SimpleMailMessage> sent = new CopyOnWriteArrayList<>();

    @Override
    public void send(SimpleMailMessage message) {
        sent.add(message);
    }

    /** The messages sent to {@code email}, once {@code expected} have arrived (mail goes out asynchronously). */
    public List<SimpleMailMessage> sentTo(String email, int expected) throws InterruptedException {
        Instant deadline = Instant.now().plus(WAIT);
        while (messagesTo(email).size() < expected && Instant.now().isBefore(deadline)) {
            Thread.sleep(20);
        }
        return messagesTo(email);
    }

    /** The link of a mailed message, from its text. */
    public static String linkOf(SimpleMailMessage message) {
        String text = message.getText();
        int start = text.indexOf("http");
        int end = text.indexOf('\n', start);
        return text.substring(start, end < 0 ? text.length() : end).strip();
    }

    private List<SimpleMailMessage> messagesTo(String email) {
        return sent.stream()
                .filter(message ->
                        message.getTo() != null && List.of(message.getTo()).contains(email))
                .toList();
    }
}
