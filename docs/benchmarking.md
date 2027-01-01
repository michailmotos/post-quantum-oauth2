# Planned measurement protocol

Compare RSA-2048 RS256, ES256 and ML-DSA-44/65/87 with JMH 1.37. Separate key generation, signing, verification, JWT encoding, decoding and JWK export. Prepare keys outside steady-state measurements. Use identical claims and consume outputs.

Use three forks, five one-second warmups and ten one-second measurements. Retain JSON scores, errors, allocation data, JVM flags, CPU, OS, provider, JDK and commit. Separately report compact token bytes, request header bytes, gateway rejection thresholds, HTTP throughput and latency percentiles. No measurements yet.
