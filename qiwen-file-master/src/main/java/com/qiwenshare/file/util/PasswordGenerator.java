package com.qiwenshare.file.util;

import com.qiwenshare.common.util.HashUtils;

public class PasswordGenerator {

    public static void main(String[] args) {
        String[][] users = {
            {"admin", "admin", "123456"},
            {"doctor1", "2931812035370799", "123456"},
            {"patient1", "2931812035370799", "123456"}
        };

        for (String[] user : users) {
            String username = user[0];
            String salt = user[1];
            String password = user[2];
            String hashPassword = HashUtils.hashHex("MD5", password, salt, 1024);

            System.out.println(String.format(
                "UPDATE user SET password = '%s', salt = '%s' WHERE username = '%s';",
                hashPassword, salt, username
            ));
        }
    }
}
