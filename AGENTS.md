# Repository instructions

Read docs/architecture.md, docs/threat-model.md and relevant docs/adr decisions before editing. Use Java 25 and the checked-in wrapper. Run the full verify lifecycle and report unexecuted checks.

Keep OAuth protocol behavior in Spring Security and algorithm policy outside untrusted token input. Use JCA and reviewed libraries. Never implement primitives, silently downgrade, log credentials or commit operational keys. Keep private keys out of resource servers. Preserve exact JOSE identifiers and cite the applicable standard when changing encodings.

Add successful and rejection cases for each security change. Update compatibility evidence when dependencies change. Investigate changed probe behavior before changing assertions. Require independent verification for interoperability claims and raw results for performance claims. Record material design changes in docs/adr.
