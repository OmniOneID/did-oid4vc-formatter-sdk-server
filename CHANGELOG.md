# Changelog

## [Unreleased] (v3.0.0)

### New Features

- OID4VC Formatter SDK initial release
- VC generation interface with pluggable format support
  - OpenDID VC format generator
  - SD-JWT format generator (with key binding and certificate chain support)
  - mso_mdoc format generator (MDocGenerator)
- VP Token verification interface with multi-format support
  - SD-JWT VP verifier (RFC 9901 compliant, with optional Key Binding)
  - OpenDID JSON-LD VP verifier
  - mso_mdoc VP verifier (MDocVPVerifier) with X.509 chain and DeviceAuth support
- Identifier extraction from credentials (issuer/holder)
- Fine-grained verification API (presentation binding, signature, X.509 chain)
- Cryptographic key utilities (EC key handling, public key decompression, X.509 thumbprint)
- Structured error code system (FormatterErrorCode)
- DID-based mDoc issuance and DID-native (`kid`) mso_mdoc verification
- Fat jar bundles did-sd-jwt-vc-sdk-server 3.0.0, did-mso-mdoc-sdk-server 3.0.0, and opendid-vc-sdk-server 1.0.0
