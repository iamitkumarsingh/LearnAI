package in.plantsoul.companion;

import java.util.List;

/** Safe fallback until a licensed inference runtime is integrated. */
public final class RuleBasedFallbackProvider implements ChatProvider {
    @Override public void generate(List<ChatMessage> messages, Listener listener) {
        if (listener == null) return;
        String prompt = "";
        if (messages != null) {
            for (int i = messages.size() - 1; i >= 0; i--) {
                ChatMessage message = messages.get(i);
                if (message.getRole() == ChatMessage.Role.USER) {
                    prompt = message.getContent();
                    break;
                }
            }
        }
        ChatBrain.reply(prompt, listener::onResponse);
    }

    @Override public void cancel() { /* synchronous fallback has no work to cancel */ }
    @Override public String getProviderName() { return "Built-in fallback (not an LLM)"; }
}
