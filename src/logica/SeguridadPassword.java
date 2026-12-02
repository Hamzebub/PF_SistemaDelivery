package logica;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class SeguridadPassword {
    private static final int ITERACIONES = 120000;
    private static final int LONGITUD_HASH = 256;
    private static final int LONGITUD_SALT = 16;

    public static String generarHash(String password) {

        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("La contraseña es obligatoria.");
        }

        try {
            byte[] salt = new byte[LONGITUD_SALT];
            new SecureRandom().nextBytes(salt);

            byte[] hash = generar(
                    password.toCharArray(), salt, ITERACIONES
            );

            return "PBKDF2$" + ITERACIONES + "$"
                    + Base64.getEncoder().encodeToString(salt) + "$"
                    + Base64.getEncoder().encodeToString(hash);

        } catch (Exception e) {
            throw new RuntimeException("Error al generar el hash.", e);
        }
    }

    public static boolean verificarPassword(
            String password, String passwordHash) {

        if (password == null || passwordHash == null) {
            return false;
        }

        try {
            String[] partes = passwordHash.split("\\$");

            if (partes.length != 4 || !partes[0].equals("PBKDF2")) {
                return false;
            }

            int iteraciones = Integer.parseInt(partes[1]);
            byte[] salt = Base64.getDecoder().decode(partes[2]);
            byte[] hashGuardado = Base64.getDecoder().decode(partes[3]);

            byte[] hashCalculado = generar(
                    password.toCharArray(), salt, iteraciones
            );

            return MessageDigest.isEqual(hashGuardado, hashCalculado);

        } catch (Exception e) {
            return false;
        }
    }

    private static byte[] generar(
            char[] password, byte[] salt, int iteraciones)
            throws Exception {

        PBEKeySpec spec = new PBEKeySpec(
                password, salt, iteraciones, LONGITUD_HASH
        );

        try {
            SecretKeyFactory factory = SecretKeyFactory.getInstance(
                    "PBKDF2WithHmacSHA256"
            );

            return factory.generateSecret(spec).getEncoded();

        } finally {
            spec.clearPassword();
        }
    }
}
