package com.joysistvi.printingapp.service;

import com.joysistvi.printingapp.model.User;
import com.joysistvi.printingapp.repository.UserRepository;
import java.util.List;
import java.nio.charset.StandardCharsets;
import org.mindrot.jbcrypt.BCrypt;

public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;

    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public User login(String username, String password) {
        if (username == null || username.isBlank() || !validPassword(password)) return null;
        User user = userRepository.findByUsername(username.trim());
        if (user == null || user.isArchived() || user.getPassword() == null) return null;
        try {
            return BCrypt.checkpw(password, user.getPassword()) ? user : null;
        } catch (IllegalArgumentException | IndexOutOfBoundsException e) {
            return null;
        }
    }

    private boolean validPassword(String password) {
        return password != null && !password.isBlank() && password.length() >= 6
                && password.getBytes(StandardCharsets.UTF_8).length <= 72;
    }

    @Override
    public boolean createStaff(String username, String password, String email) {
        if (username == null || username.isBlank() || username.trim().length() > 50) {
            return invalid("Enter a username of 1 to 50 characters.");
        }
        if (!validPassword(password)) return invalid("Use at least 6 characters and at most 72 UTF-8 bytes.");
        if (email == null || email.trim().length() > 100 || !email.trim().matches("[^ @]+@[^ @]+[.][^ @]+")) {
            return invalid("Enter a valid email address.");
        }
        if (userRepository.findByUsername(username.trim()) != null) return invalid("Username already exists.");
        String hash = BCrypt.hashpw(password, BCrypt.gensalt());
        return userRepository.save(new User(0, username.trim(), hash, email.trim(), "STAFF", null, false));
    }

    @Override
    public void createDefaultAdminIfNone() {
        if (userRepository.adminExists()) return;
        String password = System.getenv("PRINTING_ADMIN_PASSWORD");
        if (password == null || password.isBlank()) return;
        if (!validPassword(password)) {
            throw new IllegalStateException("PRINTING_ADMIN_PASSWORD must be 6 characters minimum and 72 bytes maximum.");
        }
        String hash = BCrypt.hashpw(password, BCrypt.gensalt());
        User admin = new User(0, "admin", hash, "admin@printing.local", "ADMIN", null, false);
        if (!userRepository.save(admin) && !userRepository.adminExists()) {
            throw new IllegalStateException("Admin creation failed. Check the database and reserved admin username and email.");
        }
    }

    @Override
    public List<User> listActive() {
        return userRepository.findAllActive();
    }

    @Override
    public List<User> listArchived() {
        return userRepository.findAllArchived();
    }

    @Override
    public boolean archive(int id) {
        User user = userRepository.findById(id);
        if (user == null || user.isArchived() || !"STAFF".equals(user.getRole())) {
            return invalid("Choose an active staff account.");
        }
        return userRepository.archiveById(id);
    }

    @Override
    public boolean restore(int id) {
        User user = userRepository.findById(id);
        if (user == null || !user.isArchived()) return invalid("Choose an archived account.");
        return userRepository.restoreById(id);
    }

    private boolean invalid(String message) {
        System.out.println("Validation Error: " + message);
        return false;
    }
}
