package com.daj.backend.domain.ports.userports.in;

import com.daj.backend.domain.models.User;

import java.util.function.Function;

public interface UserCreate extends Function<User,User> {
}
