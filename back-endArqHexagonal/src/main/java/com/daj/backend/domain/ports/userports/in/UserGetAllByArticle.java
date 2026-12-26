package com.daj.backend.domain.ports.userports.in;

import com.daj.backend.domain.models.User;

import java.util.List;
import java.util.function.Function;

public interface UserGetAllByArticle extends Function<Long, List<User>> {
}
