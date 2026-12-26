package com.daj.backend.domain.ports.adminports.in;

import com.daj.backend.domain.models.PageResult;
import com.daj.backend.domain.models.User;

public interface UserSearch {
    PageResult<User> apply(String text, int page, int size);
}
