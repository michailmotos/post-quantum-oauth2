# Java 25 ML-DSA and public AKP conversion

Research date 2027-01-01. Scope covers public keys and pure ML-DSA signatures.

## Recommendation for ADRs 0003 and 0005

Use the SUN provider and parameter-specific JCA names. Keep Bouncy Castle 1.87 test-scoped for a second encoding path. The tested SUN implementation supports raw import and export through public JCA APIs, so the AKP path can avoid DER conversion entirely. Isolate that provider-specific behavior inside the public-key converter. Require a startup capability check for each enabled profile. Fail closed if RAW is unsupported, the format differs, or the parameter set or length is wrong. Avoid internal JDK packages, global provider registration and automatic provider fallback.

This recommendation applies to the tested runtime. If another provider is required, evaluate the SPKI path below before adding a runtime dependency. Keep the public API expressed in JCA public keys and JOSE types.

## Evidence

The [Java 25 SUN service tables](https://docs.oracle.com/en/java/javase/25/security/oracle-providers.html) document KeyFactory, KeyPairGenerator and Signature for each parameter set. The generic generator defaults to ML-DSA-65. Select by trusted local policy explicitly. The [EncodedKeySpec API](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/security/spec/EncodedKeySpec.html) and [KeyFactory API](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/security/KeyFactory.html) permit provider-specific encodings. RAW availability across providers remains unverified.

An in-memory JShell probe on Windows, Temurin 25.0.5.1+2, SUN, with no external classpath produced these results.

| Algorithm | RAW bytes | Exact fixture export | RFC JWS verified | Fresh public key reimport equals original |
|---|---:|---|---|---|
| ML-DSA-44 | 1312 | yes | yes | yes |
| ML-DSA-65 | 1952 | yes | yes | yes |
| ML-DSA-87 | 2592 | yes | yes | yes |

To reproduce, use the three properties files under jose-pqc/src/test/resources. For each parameter set select the corresponding SUN factory and signature engine.

1. Decode the fixture's pub with the URL-safe Base64 decoder. Pass a subclass of EncodedKeySpec holding those bytes and reporting RAW from getFormat() to generatePublic.
2. Request getKeySpec(publicKey, EncodedKeySpec.class), check its format equals RAW and compare getEncoded() byte-for-byte to the fixture.
3. Verify the decoded final JWS segment over the exact ASCII substring preceding the final dot.
4. Generate a fresh pair with the matching SUN generator, export the public key as in step 2 and pass that specification back to generatePublic. Compare public keys.

The probe was ephemeral. The [existing Maven tests](../../jose-pqc/src/test/java/org/example/CompatibilityTest.java) exercise the SPKI route with [BC 1.87](https://www.bouncycastle.org/resources/new-release-bouncy-castle-java-1-87/) ASN.1, thumbprints, changed signing inputs and fresh JCA round trips. Both paths use SUN for signature verification. Neither proves interoperability with another implementation.

## Encoding contract

[RFC 9964 sections 3–7 and Appendix A.1](https://www.rfc-editor.org/rfc/rfc9964.html) define AKP, algorithm binding, public test examples and thumbprints. Publish kty AKP, explicit alg and unpadded base64url pub containing the raw public bytes. Exclude priv. Derive the project kid with SHA-256 over the canonical alg, kty, pub members. Verify the original compact [JWS signing input](https://www.rfc-editor.org/rfc/rfc7515.html#section-5.2) with pure [FIPS 204 ML-DSA](https://csrc.nist.gov/pubs/fips/204/final) and empty context. Enforce signature sizes 2420, 3309 and 4627 bytes respectively.

For [RFC 9881](https://www.rfc-editor.org/rfc/rfc9881.html) SubjectPublicKeyInfo import, encode the raw bytes in an octet-aligned subjectPublicKey BIT STRING. The algorithm OIDs end in 17, 18 and 19 respectively under 2.16.840.1.101.3.4.3. Omit parameters entirely. Supply the DER structure to X509EncodedKeySpec. For export via SPKI validate the OID, absent parameters, alignment and length before extracting the BIT STRING contents. Never publish the complete SPKI as pub.

## Remaining checks

Promote RAW probe results into regression tests and cross-check fresh exports against the SPKI representation. Test mismatched parameters, malformed or noncanonical base64url, wrong lengths, private fields, unsupported formats and wrong keys. Verify each direction with an independent JOSE implementation. Additional providers, other JDK distributions and hardware-backed keys remain untested.
