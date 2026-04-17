package com.qiwenshare.file.config.security;

import com.qiwenshare.common.util.HashUtils;
import org.springframework.security.crypto.password.PasswordEncoder;

public class Md5SaltPasswordEncoder implements PasswordEncoder {

    @Override
    public String encode(CharSequence rawPassword) {
        return rawPassword.toString();
    }

    @Override
    public boolean matches(CharSequence rawPassword, String encodedPassword) {
        return encodedPassword.equals(rawPassword.toString());
    }
}
