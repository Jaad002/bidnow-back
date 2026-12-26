package com.daj.backend.domain.ports.userports.in;

import com.daj.backend.domain.models.ImageData;
import com.daj.backend.domain.models.User;

public interface UserUpdate {
    User apply(Long id, User user, ImageData imageData);
}
