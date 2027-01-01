# Target architecture

A confidential client authenticates to Spring Security at POST /oauth2/token using client_credentials. A registered client maps to one grant profile and allowed scopes. The issuer creates a five-minute at+jwt with iss, sub, aud, exp, iat, jti, client_id and scope. Use the client identity as subject for this grant.

| Client profile | Audience | Algorithm | Protected GET |
|---|---|---|---|
| classical | urn:example:classical-api | RS256 | /api/classical/messages |
| pq | urn:example:pq-api | ML-DSA-65 | /api/pq/messages |

A separate resource server selects policy by route before reading the bearer token. Require messages.read after authentication. Return 401 for invalid tokens and 403 for insufficient scope. Use trusted issuer metadata at /.well-known/oauth-authorization-server and GET /oauth2/jwks. Keep the signing registry local to the issuer. Share only public representation and verification code.

Prefer Spring's standard RSA path. Investigate OAuth2TokenGenerator and JwtDecoder boundaries for PQ. Keep the adapter isolated from grant logic. See adr/0005.md.
