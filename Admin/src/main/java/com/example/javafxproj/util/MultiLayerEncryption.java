package com.example.javafxproj.util;

import java.util.*;

/**
 * Utility class for multi-layer password encryption.
 * Provides methods for encrypting and verifying passwords using a combination
 * of tree-based shuffling and character-position metadata encoding.
 */
public class MultiLayerEncryption {

    /* Character sets used in the encryption process */
    static final String DIGITS = "0123456789";
    static final String SPECIAL = "!@#%^&*()/ ${}[]=+-_";
    static final int C = 26 + DIGITS.length() + SPECIAL.length();

    /**
     * Character-position metadata encryption.
     * Internal method used by encryptPassword().
     * 
     * @param plain The plain text to encrypt
     * @return Encrypted string
     */
    public static String encryptt(String plain) {
        int n = plain.length();
        List<List<int[]>> occurrences = new ArrayList<>();
        for (int i = 0; i < C; ++i)
            occurrences.add(new ArrayList<>());

        for (int i = 0; i < n; ++i) {
            char c = plain.charAt(i);
            if (Character.isAlphabetic(c)) {
                int idx = Character.toLowerCase(c) - 'a';
                int flag = Character.isUpperCase(c) ? 1 : 0;
                occurrences.get(idx).add(new int[]{i, flag});
            } else if (Character.isDigit(c)) {
                int idx = 26 + (c - '0');
                occurrences.get(idx).add(new int[]{i, 0});
            } else {
                int pos = SPECIAL.indexOf(c);
                if (pos == -1)
                    throw new IllegalArgumentException("Unsupported character: " + c);
                int idx = 26 + DIGITS.length() + pos;
                occurrences.get(idx).add(new int[]{i, 0});
            }
        }

        List<String> tokens = new ArrayList<>();
        tokens.add(String.valueOf(n));
        for (int i = 0; i < C; ++i) {
            List<int[]> list = occurrences.get(i);
            tokens.add(String.valueOf(list.size()));
            for (int[] pr : list) {
                tokens.add(String.valueOf(pr[0]));
                tokens.add(String.valueOf(pr[1]));
            }
        }

        return String.join("#", tokens);
    }

    /**
     * Character-position metadata decryption.
     * Internal method used by verifyPassword().
     * 
     * @param cipher The encrypted string
     * @return Decrypted string
     */
    public static String decryptt(String cipher) {
        String[] tokens = cipher.split("#");
        int idx = 0;
        int n = Integer.parseInt(tokens[idx++]);
        char[] result = new char[n];

        for (int cat = 0; cat < C; ++cat) {
            int freq = Integer.parseInt(tokens[idx++]);
            for (int j = 0; j < freq; ++j) {
                int position = Integer.parseInt(tokens[idx++]);
                int flag = Integer.parseInt(tokens[idx++]);

                if (cat < 26) {
                    char base = (char) ('a' + cat);
                    result[position] = (flag == 1) ? Character.toUpperCase(base) : base;
                } else if (cat < 26 + DIGITS.length()) {
                    result[position] = DIGITS.charAt(cat - 26);
                } else {
                    result[position] = SPECIAL.charAt(cat - 26 - DIGITS.length());
                }
            }
        }
        return new String(result);
    }

    /**
     * Tree node class for tree-based shuffling.
     */
    static class TreeNode {
        char data;
        TreeNode left, right;

        TreeNode(char data) {
            this.data = data;
        }
    }

    /**
     * Builds a binary tree in level-order from a string.
     * Internal helper method for encrypt() and decrypt().
     * 
     * @param text The text to convert to a tree
     * @return Root node of the tree
     */
    static TreeNode buildTree(String text) {
        if (text.isEmpty()) return null;
        TreeNode root = new TreeNode(text.charAt(0));
        Queue<TreeNode> queue = new LinkedList<>();
        queue.offer(root);
        int i = 1;
        while (i < text.length()) {
            TreeNode curr = queue.poll();
            if (i < text.length()) {
                curr.left = new TreeNode(text.charAt(i++));
                queue.offer(curr.left);
            }
            if (i < text.length()) {
                curr.right = new TreeNode(text.charAt(i++));
                queue.offer(curr.right);
            }
        }
        return root;
    }

    /**
     * Shuffles a tree by swapping children at each node.
     * Internal helper method for encrypt() and decrypt().
     * 
     * @param node The root node of the tree to shuffle
     */
    static void shuffleTree(TreeNode node) {
        if (node == null) return;
        TreeNode tmp = node.left;
        node.left = node.right;
        node.right = tmp;
        shuffleTree(node.left);
        shuffleTree(node.right);
    }

    /**
     * Performs level-order traversal of a tree to get a string.
     * Internal helper method for encrypt() and decrypt().
     * 
     * @param root The root node of the tree
     * @return String representation of the tree
     */
    static String levelOrder(TreeNode root) {
        if (root == null) return "";
        StringBuilder sb = new StringBuilder();
        Queue<TreeNode> queue = new LinkedList<>();
        queue.offer(root);
        while (!queue.isEmpty()) {
            TreeNode curr = queue.poll();
            sb.append(curr.data);
            if (curr.left != null) queue.offer(curr.left);
            if (curr.right != null) queue.offer(curr.right);
        }
        return sb.toString();
    }

    /**
     * Tree-based shuffle encryption.
     * Internal method used by encryptPassword().
     * 
     * @param text The text to encrypt
     * @return Encrypted string
     */
    static String encrypt(String text) {
        TreeNode root = buildTree(text);
        shuffleTree(root);
        return levelOrder(root);
    }

    /**
     * Tree-based decryption (reverses shuffle).
     * Internal method used by verifyPassword().
     * 
     * @param encrypted The encrypted string
     * @return Decrypted string
     */
    static String decrypt(String encrypted) {
        TreeNode root = buildTree(encrypted);
        shuffleTree(root);
        return levelOrder(root);
    }

    /**
     * Main method for testing.
     * Not used in production, kept for testing purposes.
     * 
     * @param args Command line arguments (not used)
     */
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.println("Enter text to encrypt:");
        String plain = sc.nextLine();

        String plain2 = encrypt(plain);       // Shuffle tree
        String cipher = encryptt(plain2);     // Metadata encoding

        System.out.println("Encrypted: " + cipher);

        String decoded = decryptt(cipher);    // Decode metadata
        String original = decrypt(decoded);   // Reverse shuffle

        System.out.println("Decrypted: " + original);
        sc.close();
    }
    
    /**
     * Encrypt a password for storage.
     * Used in AdminApplication.main() to generate admin password hash.
     * 
     * @param password The password to encrypt
     * @return Encrypted password string
     */
    public static String encryptPassword(String password) {
        String shuffled = encrypt(password);
        return encryptt(shuffled);
    }
    
    /**
     * Verify a password against an encrypted version.
     * Used in LoginController.validateLogin() to verify user credentials.
     * 
     * @param inputPassword The password to check
     * @param encryptedPassword The encrypted password to verify against
     * @return True if the password matches
     */
    public static boolean verifyPassword(String inputPassword, String encryptedPassword) {
        try {
            String decoded = decryptt(encryptedPassword);
            String original = decrypt(decoded);
            return original.equals(inputPassword);
        } catch (Exception e) {
            return false;
        }
    }
} 