package com.example.dashboard;

import java.util.ArrayList;

public class PolynomialObfuscator {
    public static String encryptObfuscated(String text) {
        StringBuilder encrypted = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            int asciiVal = (int) c;
            if (asciiVal < 32 || asciiVal > 126) {
                throw new IllegalArgumentException("Character at position " + i + " (ASCII " + asciiVal + ") is not in printable range (32-126)");
            }
            int power = i + 1;
            int coefficient = asciiVal * power;
            int newPower = power - 1;

            if (i == 0) {
                encrypted.append(coefficient);
            } else {
                StringBuilder part = new StringBuilder();
                part.append(coefficient);
                part.append("x");
                if (newPower != 0) {
                    part.append(newPower);
                }
                encrypted.append(part.toString());
            }
        }
        return encrypted.toString();
    }

    public static String decryptObfuscated(String obfText) throws Exception {
        StringBuilder decrypted = new StringBuilder();
        int pos = 0;
        boolean hasInvalidCharacter = false;
        StringBuilder invalidDetails = new StringBuilder();

        if (obfText == null || obfText.length() == 0) {
            return "";
        }

        // First character
        int asciiVal;
        if (obfText.charAt(0) == '1' && obfText.length() >= 3) {
            String num = obfText.substring(0, 3);
            if (!num.matches("\\d+")) {
                throw new Exception("Expected 3-digit number for first character");
            }
            asciiVal = Integer.parseInt(num);
            pos = 3;
        } else {
            if (obfText.length() >= 2) {
                String num = obfText.substring(0, 2);
                if (!num.matches("\\d+")) {
                    throw new Exception("Expected 2-digit number for first character");
                }
                asciiVal = Integer.parseInt(num);
                pos = 2;
            } else {
                throw new Exception("Insufficient characters for first character");
            }
        }
        if (asciiVal < 32 || asciiVal > 126) {
            throw new Exception("First ASCII value " + asciiVal + " out of printable range (32-126)");
        }
        decrypted.append((char) asciiVal);

        // Parse remaining parts
        ArrayList<String> parts = new ArrayList<>();
        StringBuilder currentPart = new StringBuilder();
        int powerIndex = 1;

        while (pos < obfText.length()) {
            if (obfText.charAt(pos) == 'x') {
                if (currentPart.length() > 0) {
                    parts.add(currentPart.toString());
                    currentPart = new StringBuilder();
                }
                parts.add("x");
                pos++;

                if (pos < obfText.length() && Character.isDigit(obfText.charAt(pos))) {
                    StringBuilder powerStr = new StringBuilder();
                    while (pos < obfText.length() && Character.isDigit(obfText.charAt(pos))) {
                        powerStr.append(obfText.charAt(pos++));
                    }
                    parts.add(powerStr.toString());
                    int power = Integer.parseInt(powerStr.toString());
                    if (power != powerIndex - 1) {
                        System.err.println("Warning: Expected power " + (powerIndex - 1) + ", got " + power + " in cypher: " + obfText);
                    }
                    powerIndex++;
                }
            } else {
                currentPart.append(obfText.charAt(pos));
                pos++;
            }
        }
        if (currentPart.length() > 0) {
            parts.add(currentPart.toString());
        }

        // Process parts
        int i = 0;
        int partPosition = 1;

        while (i < parts.size()) {
            if (parts.get(i).equals("x") && i + 1 < parts.size() && parts.get(i + 1).matches("\\d+")) {
                if (i - 1 < 0 || !parts.get(i - 1).matches("\\d+")) {
                    throw new Exception("Missing or invalid coefficient before 'x' at part position " + partPosition);
                }
                int coefficient = Integer.parseInt(parts.get(i - 1));
                int power = Integer.parseInt(parts.get(i + 1));

                // Compute integrated coefficient
                int integratedCoeff = coefficient / (power + 1);
                // Check for remainder to ensure accurate decryption
                if (coefficient % (power + 1) != 0) {
                    hasInvalidCharacter = true;
                    invalidDetails.append("Position ").append(partPosition)
                            .append(": Term ").append(coefficient).append("x").append(power)
                            .append(" does not integrate to a whole number (computed ").append(integratedCoeff)
                            .append(" with remainder)\n");
                    i += 2;
                    partPosition++;
                    continue;
                }
                // Check printable range
                if (integratedCoeff < 32 || integratedCoeff > 126) {
                    hasInvalidCharacter = true;
                    invalidDetails.append("Position ").append(partPosition)
                            .append(": Computed ASCII value ").append(integratedCoeff)
                            .append(" from term ").append(coefficient).append("x").append(power)
                            .append(" out of printable range (32-126)\n");
                    i += 2;
                    partPosition++;
                    continue;
                }
                decrypted.append((char) integratedCoeff);
                i += 2;
                partPosition++;
            } else {
                i++;
            }
        }

        if (hasInvalidCharacter) {
            throw new Exception("Invalid characters in cypher: " + obfText + "\nDetails:\n" + invalidDetails.toString());
        }

        return decrypted.toString();
    }
}