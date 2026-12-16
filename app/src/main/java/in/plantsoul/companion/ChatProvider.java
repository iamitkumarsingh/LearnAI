package in.plantsoul.companion;

import java.util.List;

/**
 * Provider-neutral interface for conversational models.
 * Implementations may be local or remote. Providers must not retain the
 * supplied message list or invoke callbacks from an unbounded worker thread.
 */
public interface ChatProvider {
    interface Listener {
        void onResponse(String text);
        void onError(Throwable error);
    }

    void generate(List<ChatMessage> messages, Listener listener);
    void cancel();
    String getProviderName();
}
