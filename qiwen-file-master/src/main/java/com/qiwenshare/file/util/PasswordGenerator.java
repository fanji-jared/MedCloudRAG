package com.qiwenshare.file.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class PasswordGenerator {

    public static void main(String[] args) {
        String[][] users = {
            {"admin", "admin", "123456"},
            {"doctor1", "doctor1", "123456"},
            {"patient1", "patient1", "123456"}
        };
        
        System.out.println("-- 测试用户密码哈希 (密码: 123456)");
        System.out.println("-- HashUtils.hashHex实现: MD5(password + salt) 迭代1024次");
        System.out.println();
        
        for (String[] user : users) {
            String username = user[0];
            String salt = user[1];
            String password = user[2];
            String hashPassword = hashPassword(password, salt);
            
            System.out.println(String.format(
                "-- %s: salt=%s, hash=%s",
                username, salt, hashPassword
            ));
        }
    }
    
    public static String hashPassword(String password, String salt) {
        String result = password + salt;
        for (int i = 0; i < 1024; i++) {
            result = md5(result);
        }
        return result;
    }
    
    public static String md5(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(input.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }
}
