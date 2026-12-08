package com.lcs.account.user.service;

import com.lcs.account.user.model.User;
import com.lcs.account.user.repository.UserRepository;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** The accounts: who exists and with which credentials. */
@Service
public class UserService {

    private final UserRepository users;

    public UserService(UserRepository users) {
        this.users = users;
    }

    @Transactional(readOnly = true)
    public Optional<User> findById(long id) {
        return users.findById(id);
    }
}
