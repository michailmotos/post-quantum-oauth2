# Conformance

CompatibilityTest reads public pub, kid and compact jws values from RFC 9964 Appendix A.1 with line wrapping removed. No seed is required. Check the SHA-256 thumbprint of the ordered alg, kty, pub members and verify the original ASCII signing input with empty context.

Pending independent test: use jose 6.3.1 with a pinned Node runtime supporting ML-DSA WebCrypto. Exchange only public AKP keys and compact signatures in each direction for all three parameter sets. Compare verified payload bytes and reject changed inputs. Record exact runtime versions.
