package com.daj.backend.domain.ports.userports.in;

import com.daj.backend.domain.models.User;

import java.util.List;
import java.util.function.Supplier;

public interface UserGetAll extends Supplier<List<User>> {
}
