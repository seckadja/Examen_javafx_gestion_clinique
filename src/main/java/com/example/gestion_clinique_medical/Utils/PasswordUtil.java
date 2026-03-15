package com.example.gestion_clinique_medical.Utils;

import org.mindrot.jbcrypt.BCrypt;

public class PasswordUtil {


    public static String hasher(String motDePasse) {
        return BCrypt.hashpw(motDePasse, BCrypt.gensalt());
    }


    public static boolean verifier(String motDePasse, String hash) {
        return BCrypt.checkpw(motDePasse, hash);
    }
}
