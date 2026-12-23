package com.joysistvi.printingapp;

import com.joysistvi.printingapp.model.*;
import com.joysistvi.printingapp.repository.*;
import com.joysistvi.printingapp.service.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class UserServiceTest {
    private User account;
    private final UserService users = new UserServiceImpl(new UserRepositoryImpl(null) {
        @Override public boolean save(User value) {
            account = value;
            account.setId(1);
            return true;
        }
        @Override public User findByUsername(String name) {
            return account != null && name.equals(account.getUsername()) ? account : null;
        }
        @Override public User findById(int id) { return id == 1 ? account : null; }
        @Override public boolean archiveById(int id) { account.setArchived(true); return true; }
        @Override public boolean restoreById(int id) { account.setArchived(false); return true; }
        @Override public boolean adminExists() { return account != null && "ADMIN".equals(account.getRole()); }
    });

    private void createStaff() {
        assertTrue(users.createStaff(" clerk ", "sample123", "clerk@example.org"));
    }

    @Test
    void storesHashAndAuthenticatesStaff() {
        createStaff();
        assertEquals("STAFF", account.getRole());
        assertNotEquals("sample123", account.getPassword());
        assertSame(account, users.login("clerk", "sample123"));
        assertNull(users.login("clerk", "wrong123"));
        assertNull(users.login("unknown", "sample123"));
    }

    @Test
    void rejectsInvalidStaffDetails() {
        assertFalse(users.createStaff("clerk", "short", "a@b.com"));
        assertFalse(users.createStaff("clerk", "valid123", "bad"));
        assertFalse(users.createStaff(" ", "valid123", "a@b.com"));
        assertNull(account);
    }

    @Test
    void preventsDuplicateUsername() {
        createStaff();
        assertFalse(users.createStaff("clerk", "other123", "other@example.org"));
    }

    @Test
    void blocksArchivedStaffUntilRestored() {
        createStaff();
        assertTrue(users.archive(1));
        assertNull(users.login("clerk", "sample123"));
        assertTrue(users.restore(1));
        assertNotNull(users.login("clerk", "sample123"));
    }

    @Test
    void protectsExistingAdmin() {
        account = new User(1, "admin", "unused", "a@b.com", "ADMIN", null, false);
        User original = account;
        users.createDefaultAdminIfNone();
        assertSame(original, account);
        assertFalse(users.archive(1));
        assertFalse(account.isArchived());
    }

    @Test
    void handlesMalformedStoredHash() {
        account = new User(1, "clerk", "invalid", "a@b.com", "STAFF", null, false);
        assertNull(users.login("clerk", "sample123"));
    }
}
