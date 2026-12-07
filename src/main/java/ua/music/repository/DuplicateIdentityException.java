package ua.music.repository;

public class DuplicateIdentityException extends IllegalStateException {

    private final String identity;
    private final String entityTypeName;

    public DuplicateIdentityException(String identity, String entityTypeName) {
        super("Duplicate identity '" + identity + "' for entity type " + entityTypeName);
        this.identity = identity;
        this.entityTypeName = entityTypeName;
    }

    public String getIdentity() {
        return identity;
    }

    public String getEntityTypeName() {
        return entityTypeName;
    }
}