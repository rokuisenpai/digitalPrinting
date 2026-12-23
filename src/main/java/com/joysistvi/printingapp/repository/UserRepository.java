package com.joysistvi.printingapp.repository;

import com.joysistvi.printingapp.model.User;
import java.util.List;

public interface UserRepository {
    boolean save(User user);
    User findByUsername(String username);
    boolean adminExists();
    User findById(int id);
    List<User> findAllActive();
    List<User> findAllArchived();
    boolean archiveById(int id);
    boolean restoreById(int id);
}
