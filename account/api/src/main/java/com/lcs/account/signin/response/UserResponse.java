package com.lcs.account.signin.response;

import com.lcs.account.user.model.User;

public record UserResponse(long id, String email, String name) {

    public static UserResponse from(User user) {
        return new UserResponse(user.id(), user.email(), user.name());
    }
}
