# Compatibility evidence from Windows, 2027-01-01

## Reproducible Maven checks

Temurin 25.0.5.1+2, Maven 3.9.16, Boot parent 4.2.1, Spring Security JOSE 7.2.1, Nimbus 10.9.1 and BC 1.87 passed three parameterized tests.

SUN imported public keys wrapped using BC ASN.1, verified all three published signatures, rejected modified signing inputs and completed fresh sign/verify round trips. Nimbus rejected individual AKP JWKs and retained only RSA from mixed sets. Spring SignatureAlgorithm inspection found RS256 and no ML-DSA constants. No live Spring token path has been tested. Repeat probes on upgrades.

## Exploratory checks outside Maven

| Probe | Result | Decision |
|---|---|---|
| [Nimbus 10.11.1](https://repo.maven.apache.org/maven2/com/nimbusds/nimbus-jose-jwt/10.11.1/) in JShell with the Appendix A.1 ML-DSA-65 public key | JWK.parse rejected AKP. JWKSet.parse retained only the generated RSA key | An upgrade alone does not provide AKP parsing |
| Temurin SUN KeyFactory exporting generated public keys as EncodedKeySpec and importing via RAW | All three keys round-tripped, with lengths 1312, 1952 and 2592 respectively | Keep BC test-only. Capture RAW behavior in regression tests in Task 3 |

These probes are separate from CI. A parser that skips AKP preserves classical key lookup in this sample but cannot verify PQ tokens. Other consumers require their own tests.

## Research and decision

- [JOSE ecosystem](research/jose-library-evaluation.md)
- [Spring Security integration](research/spring-security-integration.md)
- [Java cryptography](research/java-cryptography-evaluation.md)
- [Integration decision and remaining gates](adr/0005.md)
