package com.mdtlabs.coreplatform.authservice.authenticationserver;

import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyFactory;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;

import com.mdtlabs.coreplatform.commonservice.common.Constants;

/**
 * Loads the RSA keypair used to encrypt/decrypt the JWE auth token from a filesystem path
 * (the {@code app.private-key-path} / {@code app.public-key-path} properties, backed by the
 * {@code PRIVATE_KEY_PATH} / {@code PUBLIC_KEY_PATH} env vars, e.g. a Kubernetes Secret volume
 * mount) rather than from the classpath, so the key material never needs to be committed to the
 * repo (UHIS-3462).
 */
final class RsaKeyFileLoader {

    private RsaKeyFileLoader() {
    }

    static RSAPrivateKey loadPrivateKey(String path) throws Exception {
        byte[] bytes = Files.readAllBytes(Path.of(path));
        KeyFactory keyFactory = KeyFactory.getInstance(Constants.RSA);
        return (RSAPrivateKey) keyFactory.generatePrivate(new PKCS8EncodedKeySpec(bytes));
    }

    static RSAPublicKey loadPublicKey(String path) throws Exception {
        byte[] bytes = Files.readAllBytes(Path.of(path));
        KeyFactory keyFactory = KeyFactory.getInstance(Constants.RSA);
        return (RSAPublicKey) keyFactory.generatePublic(new X509EncodedKeySpec(bytes));
    }
}
