package com.monetcarlos.monetsu.manager.adb;

import org.junit.Test;

import java.math.BigInteger;
import java.security.KeyFactory;
import java.security.KeyPairGenerator;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.RSAKeyGenParameterSpec;
import java.security.spec.RSAPublicKeySpec;
import java.util.Date;

import static org.junit.Assert.*;

public class AdbCertificatesTest {
    @Test public void certificatePreservesAdbIdentityAndValidSignature() throws Exception {
        var generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(new RSAKeyGenParameterSpec(2048, RSAKeyGenParameterSpec.F4));
        var keys = generator.generateKeyPair();
        var cert = AdbCertificates.create((RSAPrivateKey) keys.getPrivate(), (RSAPublicKey) keys.getPublic());
        assertEquals("CN=00", cert.getSubjectX500Principal().getName());
        assertEquals("CN=00", cert.getIssuerX500Principal().getName());
        assertEquals(BigInteger.ONE, cert.getSerialNumber());
        assertEquals(new Date(0), cert.getNotBefore());
        assertEquals(new Date(2461449600L * 1000L), cert.getNotAfter());
        assertArrayEquals(keys.getPublic().getEncoded(), cert.getPublicKey().getEncoded());
        assertEquals("1.2.840.113549.1.1.11", cert.getSigAlgOID());
        cert.verify(keys.getPublic());
    }

    @Test public void restoredExistingPrivateKeyCreatesSameCertificate() throws Exception {
        var generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(new RSAKeyGenParameterSpec(2048, RSAKeyGenParameterSpec.F4));
        var keys = generator.generateKeyPair();
        var original = AdbCertificates.create((RSAPrivateKey) keys.getPrivate(), (RSAPublicKey) keys.getPublic());
        // Simulate reading an existing ADB key from the existing PKCS#8 storage format.
        // The test uses a generated disposable key, never the release signing key.
        var factory = KeyFactory.getInstance("RSA");
        var privateKey = (RSAPrivateKey) factory.generatePrivate(new PKCS8EncodedKeySpec(keys.getPrivate().getEncoded()));
        var publicKey = (RSAPublicKey) factory.generatePublic(new RSAPublicKeySpec(privateKey.getModulus(), RSAKeyGenParameterSpec.F4));
        var restored = AdbCertificates.create(privateKey, publicKey);
        assertArrayEquals(original.getEncoded(), restored.getEncoded());
        restored.verify(keys.getPublic());
    }
}
