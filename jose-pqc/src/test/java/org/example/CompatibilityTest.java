package org.example;

import com.nimbusds.jose.jwk.JWK;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.gen.RSAKeyGenerator;
import org.bouncycastle.asn1.nist.NISTObjectIdentifiers;
import org.bouncycastle.asn1.x509.AlgorithmIdentifier;
import org.bouncycastle.asn1.x509.SubjectPublicKeyInfo;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.security.*;
import java.security.spec.X509EncodedKeySpec;
import java.text.ParseException;
import java.util.Base64;
import java.util.Properties;

import static java.nio.charset.StandardCharsets.US_ASCII;
import static org.junit.jupiter.api.Assertions.*;

class CompatibilityTest {
    // Public examples from RFC 9964 Appendix A.1, with RFC line wrapping removed.
    @ParameterizedTest
    @ValueSource(strings = {"ML-DSA-44", "ML-DSA-65", "ML-DSA-87"})
    void verifyExample(String alg) throws Exception {
        var vector = new Properties();
        try (var stream = getClass().getResourceAsStream("/" + alg + ".properties")) {
            vector.load(stream);
        }
        var pub = vector.getProperty("pub");
        var canonical = "{\"alg\":\"" + alg + "\",\"kty\":\"AKP\",\"pub\":\"" + pub + "\"}";
        var digest = MessageDigest.getInstance("SHA-256").digest(canonical.getBytes(US_ASCII));
        assertEquals(vector.getProperty("kid"), Base64.getUrlEncoder().withoutPadding().encodeToString(digest));

        var oid = switch (alg) {
            case "ML-DSA-44" -> NISTObjectIdentifiers.id_ml_dsa_44;
            case "ML-DSA-65" -> NISTObjectIdentifiers.id_ml_dsa_65;
            case "ML-DSA-87" -> NISTObjectIdentifiers.id_ml_dsa_87;
            default -> throw new IllegalArgumentException(alg);
        };
        var decoder = Base64.getUrlDecoder();
        var info = new SubjectPublicKeyInfo(new AlgorithmIdentifier(oid), decoder.decode(pub));
        var key = KeyFactory.getInstance(alg, "SUN").generatePublic(new X509EncodedKeySpec(info.getEncoded()));
        var jws = vector.getProperty("jws");
        int split = jws.lastIndexOf('.');
        var input = jws.substring(0, split).getBytes(US_ASCII);
        var signature = decoder.decode(jws.substring(split + 1));
        var engine = Signature.getInstance(alg, "SUN");
        engine.initVerify(key);
        engine.update(input);
        assertTrue(engine.verify(signature));
        engine.update(input);
        engine.update((byte) 1);
        assertFalse(engine.verify(signature));

        var pair = KeyPairGenerator.getInstance(alg, "SUN").generateKeyPair();
        engine.initSign(pair.getPrivate());
        engine.update(input);
        var fresh = engine.sign();
        engine.initVerify(pair.getPublic());
        engine.update(input);
        assertTrue(engine.verify(fresh));

        // Characterize this dependency version. Revisit the adapter on any behavior change.
        assertThrows(ParseException.class, () -> JWK.parse(canonical));
        var rsa = new RSAKeyGenerator(2048).generate().toPublicJWK();
        var mixed = JWKSet.parse("{\"keys\":[" + canonical + "," + rsa + "]}");
        assertEquals(java.util.List.of(rsa), mixed.getKeys());
    }
}
