# Threat model

Trust the host, JDK, configured issuer and authenticated transport. Treat clients, JWT headers, claims and downloaded key material as untrusted. Protect signing authority, client credentials, tokens and access decisions.

| Risk | Control and verification target |
|---|---|
| Critical spoofing or downgrade | Bind route, issuer, audience, algorithm, key type and kid. Reject ambiguous keys and mismatches |
| Critical tampering | Verify exact signed bytes before trusting claims. Reject changed inputs and unexpected token types |
| Critical key disclosure | Publish explicit public fields only. Check logs, responses and repository fixtures |
| High key substitution | Pin trusted JWKS location. Ignore token-directed URLs. Reject unknown keys |
| High replay | TLS and five-minute expiry limit exposure. Stolen bearer tokens remain usable until expiry |
| High stale trust | Exercise emergency invalidation separately from scheduled rotation |
| High denial of service | Bound request and JWKS sizes. Coalesce and rate-limit refresh. Measure oversized headers |
| High privilege escalation | Check scope and audience separately. Test cross-profile requests |
| Repudiation and supply chain | Audit rotation events without tokens. Review dependency and SBOM changes |

These are design controls. Current evidence covers signed input integrity and library behavior only. No FIPS validation or production assurance is claimed.
