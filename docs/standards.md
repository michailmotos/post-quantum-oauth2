# Standards and policy

RFC 9964 standardizes AKP and ML-DSA-44/65/87. Encode raw public bytes as unpadded base64url pub with required alg. Never publish priv. Use pure ML-DSA with empty context. RFC 9881 defines the SPKI wrapper for JCA import. RFC 9068 requires RS256 support and access-token typing.

The profile mapping, key lifecycle timings and migration sequence are project policy. Hybrid signatures and post-quantum transport are outside the demonstration. See [sources](references.md).
