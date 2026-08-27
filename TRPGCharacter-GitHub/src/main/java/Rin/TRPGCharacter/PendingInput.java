package Rin.TRPGCharacter;

public record PendingInput(Type type, String id, String displayName) {

    public enum Type {
        STAT,
        SKILL
    }
}
