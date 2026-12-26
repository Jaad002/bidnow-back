package com.daj.backend.infra.dto.userdto;

/** Las mismas reglas al registrarse, al cambiar la contraseña y al recuperarla. */
public final class PasswordRules {

    public static final int MIN = 8;
    /** El cifrado que usamos (BCrypt) no admite mas de 72. */
    public static final int MAX = 72;
    public static final String SIZE_MESSAGE = "La contraseña debe tener entre 8 y 72 caracteres";
    public static final String PATTERN = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).*$";
    public static final String PATTERN_MESSAGE =
            "La contraseña debe tener al menos una mayúscula, una minúscula y un número";

    private PasswordRules() {
    }
}
