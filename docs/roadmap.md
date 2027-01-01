# Delivery gates

**Next — Task 2.** Implement `MlDsaAlgorithm` in `jose-pqc`. Test exact RFC 9964 identifiers, public key and signature sizes for all three parameter sets, and rejection of unsupported identifiers.

- E0 Completed the architecture, requirements and ADR reviews. Confirm the security disclosure contact before publication.
- E1 Task 1 research is complete and [ADR 0005](adr/0005.md) is accepted. Provider, RFC and Nimbus probes pass. Spring token integration and independent bidirectional verification remain open.
- E2 Wrapper and Linux and Windows CI workflow available. Confirm hosted builds and add a dependency inventory and SBOM.
- E3 Prove RS256 client credentials, JWKS and protected resource behavior.
- E4 Implement public AKP integration and PQ issuance. Require independent verification.
- E5 Demonstrate profile isolation, cutover and explicit rollback.
- E6 Exercise overlapping, concurrent and emergency rotation.
- E7 Publish reproducible JMH and HTTP results.
- E8 Repeat the tutorial from a clean checkout and map security controls to passing regression tests.
