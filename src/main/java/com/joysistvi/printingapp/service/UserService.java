package com.joysistvi.printingapp.service;

import com.joysistvi.printingapp.model.User;
import java.util.List;

public interface UserService {
    User login(String username, String password);

    boolean createStaff(String username, String password, String email);

    void createDefaultAdminIfNone();

    List<User> listActive();

    List<User> listArchived();

    boolean archive(int id);

    boolean restore(int id);
}
