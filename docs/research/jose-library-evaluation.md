# Java JOSE library evaluation

Reviewed 2027-01-01 for [ADR 0005](../adr/0005.md).

**Keep the resolved Nimbus 10.9.1 for the integration spike.** Upgrading solely for RFC 9964 would leave the key representation gap open. None of the four reviewed Java libraries demonstrated both native ML-DSA JWS and public AKP interchange. Reassess patch and security updates separately before release.

## Evidence and scope

The [existing Java probe](../../jose-pqc/src/test/java/org/example/CompatibilityTest.java) exercises Nimbus 10.9.1 parsing and verifies published signatures with JCA. It does not exercise a Nimbus ML-DSA signer. In addition to the runtime probes, the remaining findings are static inspections of published source archives and POMs from Maven Central. Check the linked release directories for sources and license metadata. Dates in the table are Maven metadata update months, a maintenance signal only.

| Library and release | License and metadata | RFC 9964 findings | Extension cost |
|---|---|---|---|
| Nimbus [10.9.1](https://repo.maven.apache.org/maven2/com/nimbusds/nimbus-jose-jwt/10.9.1/) and latest [10.11.1](https://repo.maven.apache.org/maven2/com/nimbusds/nimbus-jose-jwt/10.11.1/) | Apache-2.0, [2026-12](https://repo.maven.apache.org/maven2/com/nimbusds/nimbus-jose-jwt/maven-metadata.xml) | Both reject unsupported key types in JWK.parse and skip those entries in JWKSet.parse. No AKP dispatch or ML-DSA signer found. Mixed-set behavior confirmed on both versions in the [runtime probes](../compatibility.md). | Reuse compact JWS processing with explicit JWSSigner and JWSVerifier. Read AKP separately. |
| JJWT [API](https://repo.maven.apache.org/maven2/io/jsonwebtoken/jjwt-api/0.13.0/) and [implementation](https://repo.maven.apache.org/maven2/io/jsonwebtoken/jjwt-impl/0.13.0/) 0.13.0 | [Apache-2.0](https://repo.maven.apache.org/maven2/io/jsonwebtoken/jjwt-root/0.13.0/), [2025-08](https://repo.maven.apache.org/maven2/io/jsonwebtoken/jjwt-api/maven-metadata.xml) | No native ML-DSA or AKP support found in either archive. | Implement io.jsonwebtoken.security.SignatureAlgorithm plus AKP handling. This adds a second JWT stack. |
| jose4j [0.9.7](https://repo.maven.apache.org/maven2/org/bitbucket/b_c/jose4j/0.9.7/) | Apache-2.0, [2026-09](https://repo.maven.apache.org/maven2/org/bitbucket/b_c/jose4j/maven-metadata.xml) | No native ML-DSA found. JsonWebKey.Factory rejects unknown key types. | AlgorithmFactory.registerAlgorithm offers a registration hook. Still requires AKP handling and isolation of registry changes. |
| Auth0 java-jwt [4.6.2](https://repo.maven.apache.org/maven2/com/auth0/java-jwt/4.6.2/) | MIT, [2026-10](https://repo.maven.apache.org/maven2/com/auth0/java-jwt/maven-metadata.xml) | No native ML-DSA or AKP implementation found in this artifact. Separate key retrieval libraries were outside the review. | Algorithm exposes a protected constructor and signature methods. A custom algorithm still needs external key conversion. |

[JJWT issue 1042](https://github.com/jwtk/jjwt/issues/1042) records the custom signature suggestion and a closure as unplanned in June 2026. This is historical evidence. No delivery commitment for native support was verified for any candidate. The [published RFC](https://www.rfc-editor.org/rfc/rfc9964.html) governs the wire format regardless of issue commentary.

## Recommended feasibility test

1. Use Nimbus JWSAlgorithm with an explicit allowlist. Both inspected versions preserve unfamiliar algorithm names. JWSObject delegates the original signing input to the supplied signer or verifier. Verify that path with all three Appendix A.1 examples and fresh independent signatures before accepting it.
2. Resolve a public key from a trusted, bounded JWKS document before the Nimbus JWKSet conversion discards AKP entries. Keep the public AKP codec separate. Bind the expected algorithm, key type, parameter set and unique key identifier to local policy. Reject unsupported critical headers, ambiguous matches and mismatches without trying RSA.
3. Keep the classical flow unchanged. Check both raw mixed JWKS publication and actual Spring consumer behavior. Direct Nimbus parsing does not establish Spring endpoint compatibility.

If future releases pass native key import, export, thumbprint and bidirectional signature tests, delete the corresponding adapter code. No library was added or upgraded in this review.
