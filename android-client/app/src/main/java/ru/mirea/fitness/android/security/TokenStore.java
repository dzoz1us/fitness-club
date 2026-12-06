package ru.mirea.fitness.android.security;

import android.content.Context;
import android.content.SharedPreferences;

import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;

import android.util.Base64;

import java.nio.charset.StandardCharsets;

import java.security.KeyStore;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

public class TokenStore {

    private static final String PREFS = "fitness_secure_storage";
    private static final String TOKEN_KEY = "refresh_token";

    private static final String KEYSTORE = "AndroidKeyStore";
    private static final String AES_KEY = "fitness_refresh_key";

    private final SharedPreferences preferences;

    public TokenStore(Context context) {
        preferences = context.getSharedPreferences(
                PREFS,
                Context.MODE_PRIVATE
        );
    }

    private SecretKey getOrCreateKey() throws Exception {

        KeyStore keyStore = KeyStore.getInstance(KEYSTORE);
        keyStore.load(null);

        if (keyStore.containsAlias(AES_KEY)) {
            return (SecretKey) keyStore.getKey(AES_KEY, null);
        }

        KeyGenerator generator = KeyGenerator.getInstance(
                KeyProperties.KEY_ALGORITHM_AES,
                KEYSTORE
        );

        generator.init(
                new KeyGenParameterSpec.Builder(
                        AES_KEY,
                        KeyProperties.PURPOSE_ENCRYPT
                                | KeyProperties.PURPOSE_DECRYPT
                )
                        .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                        .setEncryptionPaddings(
                                KeyProperties.ENCRYPTION_PADDING_NONE
                        )
                        .setRandomizedEncryptionRequired(true)
                        .build()
        );

        return generator.generateKey();
    }

    public synchronized void saveRefreshToken(String token) {

        if (token == null || token.isEmpty()) {
            clear();
            return;
        }

        try {

            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");

            cipher.init(
                    Cipher.ENCRYPT_MODE,
                    getOrCreateKey()
            );

            byte[] encrypted = cipher.doFinal(
                    token.getBytes(StandardCharsets.UTF_8)
            );

            String iv = Base64.encodeToString(
                    cipher.getIV(),
                    Base64.NO_WRAP
            );

            String data = Base64.encodeToString(
                    encrypted,
                    Base64.NO_WRAP
            );

            preferences.edit()
                    .putString(TOKEN_KEY, iv + ":" + data)
                    .apply();

        } catch (Exception exception) {
            clear();
            throw new IllegalStateException(
                    "Не удалось сохранить токен",
                    exception
            );
        }
    }

    public synchronized String getRefreshToken() {

        String stored = preferences.getString(TOKEN_KEY, null);

        if (stored == null) {
            return null;
        }

        try {

            String[] parts = stored.split(":", 2);

            if (parts.length != 2) {
                clear();
                return null;
            }

            byte[] iv = Base64.decode(
                    parts[0],
                    Base64.NO_WRAP
            );

            byte[] encrypted = Base64.decode(
                    parts[1],
                    Base64.NO_WRAP
            );

            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");

            cipher.init(
                    Cipher.DECRYPT_MODE,
                    getOrCreateKey(),
                    new GCMParameterSpec(128, iv)
            );

            byte[] decrypted = cipher.doFinal(encrypted);

            return new String(
                    decrypted,
                    StandardCharsets.UTF_8
            );

        } catch (Exception exception) {
            clear();
            return null;
        }
    }

    public synchronized void clear() {

        preferences.edit()
                .remove(TOKEN_KEY)
                .apply();
    }
}
