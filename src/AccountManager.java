/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author user
 */

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;

public class AccountManager {

    private static final String FILE_NAME = "accounts.txt";

    // Register a new account
    public static boolean registerAccount(String fullName, String username,
                                          String email, String password)
            throws IOException {

        // Check if username already exists
        if (usernameExists(username)) {
            return false;
        }

        String encodedName = encode(fullName);
        String encodedUsername = encode(username);
        String encodedEmail = encode(email);
        String hashedPassword = hashPassword(password);

        try (BufferedWriter writer = new BufferedWriter(
                new FileWriter(FILE_NAME, true))) {

            writer.write(encodedName + "," + encodedUsername + ","
                    + encodedEmail + "," + hashedPassword);
            writer.newLine();
        }

        return true;
    }

    // Check if username already exists
    public static boolean usernameExists(String username)
            throws IOException {

        File file = new File(FILE_NAME);

        if (!file.exists()) {
            return false;
        }

        try (BufferedReader reader = new BufferedReader(
                new FileReader(file))) {

            String line;

            while ((line = reader.readLine()) != null) {
                String[] data = line.split(",", -1);

                if (data.length == 4) {
                    String savedUsername = decode(data[1]);

                    if (savedUsername.equalsIgnoreCase(username)) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    // Authenticate login
    public static boolean login(String username, String password)
            throws IOException {

        File file = new File(FILE_NAME);

        if (!file.exists()) {
            return false;
        }

        String enteredPasswordHash = hashPassword(password);

        try (BufferedReader reader = new BufferedReader(
                new FileReader(file))) {

            String line;

            while ((line = reader.readLine()) != null) {
                String[] data = line.split(",", -1);

                if (data.length == 4) {
                    String savedUsername = decode(data[1]);
                    String savedPassword = data[3];

                    if (savedUsername.equalsIgnoreCase(username)
                            && savedPassword.equals(enteredPasswordHash)) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    // Encode text so commas and special characters won't break the file
    private static String encode(String text) {
        return Base64.getEncoder().encodeToString(
                text.getBytes(StandardCharsets.UTF_8));
    }

    private static String decode(String text) {
        return new String(
                Base64.getDecoder().decode(text),
                StandardCharsets.UTF_8);
    }

    // Hash password before saving it
    private static String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(
                    password.getBytes(StandardCharsets.UTF_8));

            StringBuilder result = new StringBuilder();

            for (byte b : hash) {
                result.append(String.format("%02x", b));
            }

            return result.toString();

        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Password hashing error.", e);
        }
    }
}

