# Acceptance criteria

| Requirements | Observable evidence |
|---|---|
| FR01–03 | Registered clients obtain independently verifiable RS256 and ML-DSA-65 tokens |
| FR04–06 | Published public JWKS contains correct AKP and RSA keys with no private fields. Configuration selects issuance without business logic changes |
| FR07–08 | Wrong issuer, audience, type, signature or expiry yields 401. Missing scope yields 403 |
| FR09–10 | Rotation preserves valid tokens. Classical tokens fail on the PQ route |
| FR11–14 | Bidirectional independent verification, all three RFC examples, machine-readable benchmarks and measured header limits |
| NFR01–04 | Wrapper build, established providers, fail-closed policy and isolated JOSE code |
| NFR05–08 | Windows and Linux CI, redacted metrics, SBOM and independently runnable tests |
| NFR09–12 | Runnable documentation, benchmark uncertainty, secret-free logs and classical JWKS compatibility evidence |
