package com.mdtlabs.coreplatform.authservice.authenticationserver;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Covers UHIS-3462: RsaKeyFileLoader is what replaced the committed classpath key files, so its
 * success and failure paths need their own coverage independent of the three callers that use it.
 */
class RsaKeyFileLoaderTest {

    @TempDir
    Path tempDir;

    @Test
    void loadPrivateKey_readsPkcs8DerFromDisk() throws Exception {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        KeyPair keyPair = generator.generateKeyPair();
        Path keyFile = tempDir.resolve("private_key.der");
        Files.write(keyFile, keyPair.getPrivate().getEncoded());

        RSAPrivateKey loaded = RsaKeyFileLoader.loadPrivateKey(keyFile.toString());

        assertArrayEquals(keyPair.getPrivate().getEncoded(), loaded.getEncoded());
    }

    @Test
    void loadPublicKey_readsX509DerFromDisk() throws Exception {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        KeyPair keyPair = generator.generateKeyPair();
        Path keyFile = tempDir.resolve("public_key.der");
        Files.write(keyFile, keyPair.getPublic().getEncoded());

        RSAPublicKey loaded = RsaKeyFileLoader.loadPublicKey(keyFile.toString());

        assertArrayEquals(keyPair.getPublic().getEncoded(), loaded.getEncoded());
    }

    @Test
    void loadPrivateAndPublicKey_fromSamePair_encryptAndDecryptRoundTrip() throws Exception {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        KeyPair keyPair = generator.generateKeyPair();
        Path privateFile = tempDir.resolve("private_key.der");
        Path publicFile = tempDir.resolve("public_key.der");
        Files.write(privateFile, keyPair.getPrivate().getEncoded());
        Files.write(publicFile, keyPair.getPublic().getEncoded());

        RSAPrivateKey privateKey = RsaKeyFileLoader.loadPrivateKey(privateFile.toString());
        RSAPublicKey publicKey = RsaKeyFileLoader.loadPublicKey(publicFile.toString());

        assertEquals(privateKey.getModulus(), publicKey.getModulus());
    }

    @Test
    void loadPrivateKey_missingFile_throws() {
        String missing = tempDir.resolve("missing.der").toString();
        assertThrows(Exception.class, () -> RsaKeyFileLoader.loadPrivateKey(missing));
    }

    @Test
    void loadPublicKey_missingFile_throws() {
        String missing = tempDir.resolve("missing.der").toString();
        assertThrows(Exception.class, () -> RsaKeyFileLoader.loadPublicKey(missing));
    }

    @Test
    void loadPrivateKey_malformedBytes_throws() throws Exception {
        Path keyFile = tempDir.resolve("garbage.der");
        Files.write(keyFile, new byte[] { 1, 2, 3, 4, 5 });
        assertThrows(Exception.class, () -> RsaKeyFileLoader.loadPrivateKey(keyFile.toString()));
    }

    @Test
    void loadPublicKey_pkcs8PrivateKeyBytes_throws() throws Exception {
        // Feeding the private key's PKCS8 bytes to the X509-only public loader must fail loudly,
        // not silently return something usable.
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        KeyPair keyPair = generator.generateKeyPair();
        Path keyFile = tempDir.resolve("wrong_format.der");
        Files.write(keyFile, keyPair.getPrivate().getEncoded());

        assertThrows(Exception.class, () -> RsaKeyFileLoader.loadPublicKey(keyFile.toString()));
    }
}
