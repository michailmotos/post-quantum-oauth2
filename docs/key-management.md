# Signing keys

Generate ephemeral independent pairs by algorithm. Derive kid using the appropriate JWK thumbprint. Publish the new key at least one cache lifetime (60 seconds) before atomic activation. Keep the old public key until the last token expires plus 30 seconds skew. Disable old signing immediately on switch. Restart loses ephemeral keys and invalidates prior sessions once caches refresh.

On compromise stop signing, remove the public key and invalidate verifier caches immediately. Test stale-cache rejection and document residual exposure for disconnected consumers. Never reuse a compromised key for rollback.
