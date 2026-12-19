package com.shipovskijkorp.ic2modernadapter.storage;

import java.util.UUID;

/** Ownership uses player identity, never a mutable display name. */
final class PersonalSafeAccess {
    private UUID owner;
    private String ownerName = "";

    boolean permits(UUID player, boolean operator) {
        return player != null && (owner == null || operator || owner.equals(player));
    }

    boolean claim(UUID player, String name) {
        if (owner != null || player == null) return false;
        restore(player, name);
        return true;
    }

    static boolean canRemove(boolean permitted, boolean empty) {
        return permitted && empty;
    }

    UUID owner() { return owner; }
    String ownerName() { return ownerName; }

    void restore(UUID id, String name) {
        owner = id;
        ownerName = id == null || name == null ? "" : name;
    }
}
