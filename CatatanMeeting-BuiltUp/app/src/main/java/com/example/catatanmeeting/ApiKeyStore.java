package com.example.catatanmeeting;

import android.content.Context;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.AtomicFile;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.KeyStore;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

final class ApiKeyStore {
    private static final String ALIAS = "meeting.openrouter.v1";
    private static final String PROVIDER = "AndroidKeyStore";
    private static final String MODE = "AES/GCM/NoPadding";
    private final AtomicFile file;

    ApiKeyStore(Context context) {
        file = new AtomicFile(new File(context.getNoBackupFilesDir(), "openrouter.bin"));
    }

    boolean exists() { return file.getBaseFile().exists(); }

    private KeyStore store() throws GeneralSecurityException, IOException {
        KeyStore store = KeyStore.getInstance(PROVIDER);
        store.load(null);
        return store;
    }

    void save(String value) throws GeneralSecurityException, IOException {
        SecretKey key = (SecretKey) store().getKey(ALIAS, null);
        if (key == null) {
            KeyGenerator generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, PROVIDER);
            generator.init(new KeyGenParameterSpec.Builder(ALIAS,
                    KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
                    .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                    .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).build());
            key = generator.generateKey();
        }
        Cipher cipher = Cipher.getInstance(MODE);
        cipher.init(Cipher.ENCRYPT_MODE, key);
        byte[] data = cipher.doFinal(value.getBytes(StandardCharsets.UTF_8));
        byte[] iv = cipher.getIV();
        if (iv.length != 12) throw new IOException();
        FileOutputStream out = file.startWrite();
        try {
            out.write(iv);
            out.write(data);
            file.finishWrite(out);
        } catch (IOException e) {
            file.failWrite(out);
            throw e;
        }
    }

    String read() throws GeneralSecurityException, IOException {
        byte[] data = file.readFully();
        if (data.length <= 28) throw new IOException();
        Cipher cipher = Cipher.getInstance(MODE);
        cipher.init(Cipher.DECRYPT_MODE, store().getKey(ALIAS, null), new GCMParameterSpec(128, data, 0, 12));
        return new String(cipher.doFinal(data, 12, data.length - 12), StandardCharsets.UTF_8);
    }

    void clear() throws GeneralSecurityException, IOException {
        file.delete();
        store().deleteEntry(ALIAS);
    }
}
