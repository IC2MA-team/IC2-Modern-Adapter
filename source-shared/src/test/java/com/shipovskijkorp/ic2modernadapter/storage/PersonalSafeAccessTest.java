package com.shipovskijkorp.ic2modernadapter.storage;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PersonalSafeAccessTest {
    private static final UUID OWNER = new UUID(0, 1);
    private static final UUID OTHER = new UUID(0, 2);

    @Test void firstAccessClaimsSafeAndNeitherNamesNorOperatorsOverwriteOwnership() {
        var access = new PersonalSafeAccess();
        assertNull(access.owner());
        assertFalse(access.permits(null, true));
        assertFalse(access.claim(null, "automaton"));
        assertTrue(access.permits(OWNER, false));
        assertTrue(access.claim(OWNER, "player"));
        assertTrue(access.permits(OWNER, false));
        assertFalse(access.permits(OTHER, false));
        assertTrue(access.permits(OTHER, true));
        assertFalse(access.claim(OTHER, "player"));
        assertFalse(access.claim(OWNER, "renamed"));
        assertEquals(OWNER, access.owner());
        assertEquals("player", access.ownerName());
    }

    @Test void reloadedOwnerUsesExactIdentityAndEmptyRuleAppliesEvenToOperators() {
        var access = new PersonalSafeAccess();
        access.restore(OWNER, "stored player");
        assertTrue(PersonalSafeAccess.canRemove(access.permits(OWNER, false), true));
        assertFalse(PersonalSafeAccess.canRemove(access.permits(OWNER, false), false));
        assertFalse(PersonalSafeAccess.canRemove(access.permits(OTHER, false), true));
        assertTrue(PersonalSafeAccess.canRemove(access.permits(OTHER, true), true));
        assertFalse(PersonalSafeAccess.canRemove(access.permits(OTHER, true), false));
        assertFalse(PersonalSafeAccess.canRemove(access.permits(null, true), true));
    }
}
