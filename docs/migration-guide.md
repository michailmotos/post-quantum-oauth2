# Planned migration exercise

1. Confirm RS256 issuance and record existing consumer and gateway limits.
2. Deploy PQ verification first. Confirm mixed JWKS behavior on each consumer.
3. Enable a separate PQ client and audience. Verify each client succeeds only on its designated resource.
4. Move callers to the PQ profile. Disable classical issuance and drain outstanding tokens before retiring the legacy route.
5. Roll back only by explicitly restoring the authorized legacy profile. Keep the PQ endpoint strict throughout.
