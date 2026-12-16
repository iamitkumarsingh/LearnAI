package in.plantsoul.companion;

/** Immutable message used by the conversation layer. */
public final class ChatMessage {
    public enum Role { SYSTEM, USER, ASSISTANT }

    private final Role role;
    private final String content;
    private final long timestampMillis;

    public ChatMessage(Role role, String content) {
        if (role == null) throw new IllegalArgumentException("role is required");
        this.role = role;
        this.content = content == null ? "" : content.trim();
        this.timestampMillis = System.currentTimeMillis();
    }

    public Role getRole() { return role; }
    public String getContent() { return content; }
    public long getTimestampMillis() { return timestampMillis; }
}
