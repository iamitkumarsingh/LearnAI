package in.plantsoul.companion;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Owns a bounded in-memory conversation window and delegates generation.
 * Nothing is persisted to disk; the window is cleared when the process ends.
 */
public final class ConversationController {
    private static final int MAX_MESSAGES = 16;
    private static final String PERSONA =
            "You are PLANTSOUL, a warm, curious digital plant companion. " +
            "Reply naturally and concisely in the language used by the user. " +
            "You are software, not a human, and must not claim real feelings.";

    private final ChatProvider provider;
    private final List<ChatMessage> history = new ArrayList<>();

    public ConversationController(ChatProvider provider) {
        if (provider == null) throw new IllegalArgumentException("provider is required");
        this.provider = provider;
        history.add(new ChatMessage(ChatMessage.Role.SYSTEM, PERSONA));
    }

    public void send(String userText, ChatProvider.Listener listener) {
        String text = userText == null ? "" : userText.trim();
        if (text.isEmpty()) {
            if (listener != null) listener.onError(new IllegalArgumentException("Message is empty"));
            return;
        }
        final List<ChatMessage> snapshot;
        synchronized (history) {
            history.add(new ChatMessage(ChatMessage.Role.USER, text));
            trimHistory();
            snapshot = Collections.unmodifiableList(new ArrayList<>(history));
        }
        provider.generate(snapshot, new ChatProvider.Listener() {
            @Override public void onResponse(String response) {
                String answer = response == null ? "" : response.trim();
                if (!answer.isEmpty()) {
                    synchronized (history) {
                        history.add(new ChatMessage(ChatMessage.Role.ASSISTANT, answer));
                        trimHistory();
                    }
                }
                if (listener != null) listener.onResponse(answer);
            }
            @Override public void onError(Throwable error) {
                if (listener != null) listener.onError(error);
            }
        });
    }

    private void trimHistory() {
        while (history.size() > MAX_MESSAGES) {
            // Keep the system persona at index zero.
            if (history.size() > 1) history.remove(1);
            else break;
        }
    }

    public void clearConversation() {
        synchronized (history) {
            history.clear();
            history.add(new ChatMessage(ChatMessage.Role.SYSTEM, PERSONA));
        }
        provider.cancel();
    }

    public String getProviderName() { return provider.getProviderName(); }

    public List<ChatMessage> getHistorySnapshot() {
        synchronized (history) {
            return Collections.unmodifiableList(new ArrayList<>(history));
        }
    }
}
