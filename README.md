# Post-quantum OAuth 2.0

Can an OAuth 2.0 authorization server introduce post-quantum JWT signatures while existing services continue to verify RSA tokens?

This project explores that migration with Java 25, Spring Security and [RFC 9964](https://www.rfc-editor.org/rfc/rfc9964.html), which defines how to represent ML-DSA keys and signatures in JOSE. The first experiment examines what happens when classical and post-quantum public keys share a JSON Web Key Set (JWKS).

**Current status** — The repository contains executable compatibility tests and an accepted integration design. There are no runnable OAuth servers, published libraries or benchmark results yet.

## What we found

Temurin 25 verified the published ML-DSA signatures for all three parameter sets. The key distribution step exposed a separate problem. Nimbus JOSE + JWT rejected a single Algorithm Key Pair (`AKP`) key. When parsing a set containing both RSA and AKP keys, it returned only the RSA key.

That behavior lets a classical consumer find its RSA key in our sample. A post-quantum verifier needs access to the original key set before Nimbus drops the AKP entry. We observed this with Nimbus 10.9.1 in Maven tests and 10.11.1 in a separate probe. See [compatibility evidence](docs/compatibility.md) for the limits of these findings.

## Run the experiment

Set `JAVA_HOME` to a JDK 25 installation. We tested Eclipse Temurin. The included Maven Wrapper downloads Maven 3.9.16 and dependencies on the first run. No running services or credentials are required.

**Windows PowerShell**

```powershell
.\mvnw.cmd verify
```

**Linux or macOS**

```sh
sh mvnw verify
```

Expect three passing cases, one each for ML-DSA-44, ML-DSA-65 and ML-DSA-87. [CompatibilityTest](jose-pqc/src/test/java/org/example/CompatibilityTest.java) checks the following for each case.

- Recompute the public key thumbprint and verify the [RFC 9964 Appendix A.1](https://www.rfc-editor.org/rfc/rfc9964.html#appendix-A.1) signature.
- Reject a changed signing input and verify a fresh signature using an in-memory key pair.
- Confirm how Nimbus handles individual AKP keys and mixed key sets.

Reports are written to `jose-pqc/target/surefire-reports/`. The fixtures contain published public keys, key identifiers and signed examples. No private seeds are needed. A future Nimbus release that supports AKP may change the expected parser results.

## Planned migration demonstration

The [architecture](docs/architecture.md) uses the Client Credentials grant and a separate resource server. The issuer selects a signing profile from the registered client. Each resource enforces its own audience and algorithm policy.

| Profile | JWT signature | Required audience |
|---|---|---|
| Classical | RS256 | `urn:example:classical-api` |
| Post-quantum | ML-DSA-65 | `urn:example:pq-api` |

The [integration decision](docs/adr/0005.md) keeps Spring's token generator and isolates public AKP conversion and ML-DSA signing in `jose-pqc`. The [roadmap](docs/roadmap.md) covers independent [interoperability tests](docs/interoperability.md), [key rotation](docs/key-management.md) and [reproducible benchmarks](docs/benchmarking.md).

## Security and contributions

This is research software. Changing the JWT signature algorithm leaves TLS, client authentication and bearer-token replay as separate security concerns. Review the [threat model](docs/threat-model.md), [security guidance](SECURITY.md) and [contribution guide](CONTRIBUTING.md) before using or extending the project.

## License

This project is licensed under the [Apache License 2.0](LICENSE).
