# Changelog

## v3.0.0 (2026-02-13)

### New Features

- OID4VC Formatter SDK initial release
- VC generation interface with pluggable format support
  - OpenDID VC format generator
  - SD-JWT format generator (with key binding and certificate chain support)
- VP Token verification interface with multi-format support
  - SD-JWT VP verifier (RFC 9901 compliant, with optional Key Binding)
  - OpenDID JSON-LD VP verifier
- Identifier extraction from credentials (issuer/holder)
- Fine-grained verification API (presentation binding, signature, X.509 chain)
- Cryptographic key utilities (EC key handling, public key decompression, X.509 thumbprint)
- Structured error code system (FormatterErrorCode)
