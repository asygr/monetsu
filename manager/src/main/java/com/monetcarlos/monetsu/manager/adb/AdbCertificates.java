// Modified for MonetSU by MonetCarlos. See NOTICE.
package com.monetcarlos.monetsu.manager.adb;

import org.bouncycastle.asn1.x500.X500Name;
import org.bouncycastle.asn1.x509.SubjectPublicKeyInfo;
import org.bouncycastle.cert.X509v3CertificateBuilder;
import org.bouncycastle.operator.OperatorCreationException;
import org.bouncycastle.operator.jcajce.JcaContentSignerBuilder;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.math.BigInteger;
import java.security.GeneralSecurityException;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.util.Date;
import java.util.Locale;

/** Certificate construction only; Android KeyStore, ADB key encoding and pairing remain unchanged. */
final class AdbCertificates {
    private AdbCertificates() {}

    static X509Certificate create(RSAPrivateKey privateKey, RSAPublicKey publicKey)
            throws GeneralSecurityException, OperatorCreationException, IOException {
        var signer = new JcaContentSignerBuilder("SHA256withRSA").build(privateKey);
        var certificate = new X509v3CertificateBuilder(new X500Name("CN=00"),
                BigInteger.ONE, new Date(0), new Date(2461449600L * 1000L),
                Locale.ROOT, new X500Name("CN=00"),
                SubjectPublicKeyInfo.getInstance(publicKey.getEncoded())).build(signer);
        return (X509Certificate) CertificateFactory.getInstance("X.509")
                .generateCertificate(new ByteArrayInputStream(certificate.getEncoded()));
    }
}
