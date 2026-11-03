---
puppeteer:
    pdf:
        format: A4
        displayHeaderFooter: true
        landscape: false
        scale: 0.8
        margin:
            top: 1.2cm
            right: 1cm
            bottom: 1cm
            left: 1cm
    image:
        quality: 100
        fullPage: false
---

OID4VC Formatter SDK Server API
==

- Subject: OID4VC Formatter SDK Server API
- Author: OpenSource Development Team
- Date: 2026-11-03
- Version: v3.0.0

| Version | Date       | History                 |
|---------|------------| ----------------------- |
| v1.0.0  | 2026-02-13 | Initial version         |
| v1.0.0  | 2026-06-19 | Added DID-based mDoc generator introduced in SDK v3.0.0 |
| v1.0.0  | 2026-10-27 | Added DID-native (kid-based) mso_mdoc verification and DeviceAuth binding for encrypted responses |
| v3.0.0 | 2026-11-03 | Aligned the document version with the SDK version |

<div style="page-break-after: always;"></div>

# Table of Contents

- [1. VcGenerator API](#1-vcgenerator-api)
  - [1.1. VcGenerator Interface](#11-vcgenerator-interface)
  - [1.2. OpenDidVcGenerator](#12-opendidvcgenerator)
  - [1.3. SdJwtGenerator](#13-sdjwtgenerator)
  - [1.4. SdJwtGeneratorWithDID](#14-sdjwtgeneratorwithdid)
  - [1.5. MDocGenerator](#15-mdocgenerator)
  - [1.6. MDocGeneratorWithDID](#16-mdocgeneratorwithdid)
- [2. VPTokenVerifier API](#2-vptokenverifier-api)
  - [2.1. VPTokenVerifier Interface](#21-vptokenverifier-interface)
  - [2.2. verifyVerifiablePresentation](#22-verifyverifiablepresentation)
  - [2.3. supports](#23-supports)
  - [2.4. getFormat](#24-getformat)
  - [2.5. extractIssuerIdentifier](#25-extractissueridentifier)
  - [2.6. extractHolderIdentifier](#26-extractholderidentifier)
  - [2.7. validatePresentationBinding](#27-validatepresentationbinding)
  - [2.8. validateSignature](#28-validatesignature)
  - [2.9. validateSignatureWithX5c](#29-validatesignaturewithx5c)
  - [2.10. extractBoundClientId](#210-extractboundclientid)
  - [2.11. extractBoundNonce](#211-extractboundnonce)
- [3. VPTokenVerifier Implementations](#3-vptokenverifier-implementations)
  - [3.1. SDJWTVPVerifier](#31-sdjwtvpverifier)
  - [3.2. OpenDIDVPVerifier](#32-opendidvpverifier)
  - [3.3. MDocVPVerifier](#33-mdocvpverifier)
- [4. Data Models](#4-data-models)
  - [4.1. VerificationConfig](#41-verificationconfig)
  - [4.2. IdentifierResult](#42-identifierresult)
- [5. Utility API](#5-utility-api)
  - [5.1. KeyUtil](#51-keyutil)
- [6. Error Handling](#6-error-handling)
  - [6.1. FormatterException](#61-formatterexception)
  - [6.2. FormatterErrorCode](#62-formattererrorcode)

<div style="page-break-after: always;"></div>

# 1. VcGenerator API

## 1.1. VcGenerator Interface

### Description

`VcGenerator` is the common interface for generating Verifiable Credentials. Each implementation handles a specific credential format (e.g., SD-JWT, OpenDID VC).

### Declaration

```java
public interface VcGenerator {
    String generate(Map<String, Object> claims, IssuerKeyInfo keyInfo) throws FormatterException;
}
```

### Method

#### generate

Generates a Verifiable Credential string from the given claims and key information.

| Parameter | Type                    | Description                                    | **M/O** |
| --------- | ----------------------- | ---------------------------------------------- | ------- |
| claims    | Map\<String, Object\>  | Claims to include in the credential            | M       |
| keyInfo   | IssuerKeyInfo          | Key and signing information DTO                | M       |

**Returns:** `String` - The generated credential string

**Throws:** `FormatterException` - If credential generation fails

<div style="page-break-after: always;"></div>

## 1.2. OpenDidVcGenerator

### Description

Generates OpenDID format Verifiable Credentials. Extracts a pre-formatted VC string from the claims map.

### Declaration

```java
public class OpenDidVcGenerator implements VcGenerator
```

### generate

Extracts the `"vc"` key from the claims map and returns it as the credential string.

**Claims Parameter:**

| Key | Type   | Description                           | **M/O** |
| --- | ------ | ------------------------------------- | ------- |
| vc  | String | Pre-formatted OpenDID VC string       | M       |

**KeyInfo Parameter:** Not used for this implementation.

**Returns:** `String` - The OpenDID VC string

<div style="page-break-after: always;"></div>

## 1.3. SdJwtGenerator

### Description

Generates SD-JWT format Verifiable Credentials using the SD-JWT VC SDK. Supports issuer key binding with public key confirmation (`cnf` claim).

### Declaration

```java
public class SdJwtGenerator implements VcGenerator
```

### generate

Generates an SD-JWT credential with issuer signing and holder public key binding.

**Claims Parameter:** The claims to include in the SD-JWT payload.

**KeyInfo Parameter:**

| Key                 | Type          | Description                                          | **M/O** |
| ------------------- | ------------- | ---------------------------------------------------- | ------- |
| privateKey          | String        | Base64-encoded PKCS8 private key of the issuer       | M       |
| publicKey           | String        | Base64-encoded compressed public key of the holder   | M       |
| issuerKid           | String        | Issuer key ID (default: `did:omn:issuer?versionId=1#assert`) | O       |
| issuerKeyAlgorithm  | String        | Key algorithm (default: `Secp256r1`)                 | O       |
| credentialSchemaUrl | String        | Credential schema URL (default: `https://credentials.gov.kr/identity_credential`) | O       |
| compactSigner       | CompactSigner | Custom signer implementation                         | M       |

**Returns:** `String` - The SD-JWT credential string

**Throws:** `FormatterException` - With error code `SSDKOVF01000` if generation fails

<div style="page-break-after: always;"></div>

## 1.4. SdJwtGeneratorWithDID

### Description

Generates SD-JWT format Verifiable Credentials with X.509 certificate chain support. Uses `x5c` header for issuer identification and supports holder binding via X.509 certificates or JWK.

### Declaration

```java
public class SdJwtGeneratorWithDID implements VcGenerator
```

### generate

Generates an SD-JWT credential with X.509 certificate chain in the `x5c` header.

**Claims Parameter:** The claims to include in the SD-JWT payload.

**KeyInfo Parameter:**

| Key                 | Type                   | Description                                          | **M/O** |
| ------------------- | ---------------------- | ---------------------------------------------------- | ------- |
| privateKey          | String                 | Base64-encoded PKCS8 private key of the issuer       | M       |
| publicKey           | String                 | Base64-encoded compressed public key of the holder   | M       |
| issuerKeyAlgorithm  | String                 | Key algorithm (default: `Secp256r1`)                 | O       |
| credentialSchemaUrl | String                 | Credential schema URL                                | O       |
| compactSigner       | CompactSigner          | Custom signer implementation                         | M       |
| proofJwk            | Map\<String, Object\>  | JWK from holder's proof (optional, used for holder binding) | O       |

**Behavior:**
- If `proofJwk` is provided, it is used for holder binding in the `cnf` claim.
- If `proofJwk` is not provided, the holder's X.509 certificate (`holder.crt`) is loaded and used for binding.
- Issuer X.509 chain is loaded from `issuer.crt` and `intermediate.crt`.

**Returns:** `String` - The SD-JWT credential string with x5c header

**Throws:** `FormatterException` - With error code `SSDKOVF01000` if generation fails

## 1.5. MDocGenerator

### Description

Generates mso_mdoc format Verifiable Credentials by delegating to the mDoc SDK's `OID4VCIssuer`. Registered with `@VcFormat("mso_mdoc")`.

### Declaration

```java
@VcFormat("mso_mdoc")
public class MDocGenerator implements VcGenerator
```

### generate

Generates an mDoc credential using claims and key information from `IssuerKeyInfo`.

**Claims Parameter:** The claims to include in the mDoc as elementIdentifiers.

**IssuerKeyInfo Fields Used:**

| Field            | Type          | Description                                          | **M/O** |
| ---------------- | ------------- | ---------------------------------------------------- | ------- |
| compactSigner    | CompactSigner | Wallet/HSM-based signing interface                   | O       |
| privateKey       | String        | Base64-encoded PKCS8 private key of the issuer       | O       |
| publicKey        | String        | Base64-encoded compressed holder public key          | M       |
| issuerKid        | String        | Issuer key identifier (DID URL)                      | M       |
| x5cList          | List\<String\>| Issuer X.509 certificate chain (Base64)              | M       |
| proofJwk         | Map           | Holder's JWK from proof                              | O       |
| issuerKeyAlgorithm | String      | Key algorithm (e.g., "Secp256r1")                    | M for CompactSigner |
| credentialSchemaUrl | String     | mDoc credential type, such as `org.iso.18013.5.1.mDL` or `urn.eu.europa.ec.eudi.pid.1` | M |

**Returns:** `String` - Base64URL-encoded IssuerSigned CBOR wrapped in DeviceResponse

At least one of `compactSigner` and `privateKey` must be supplied.

## 1.6. MDocGeneratorWithDID

### Description

Generates DID-based mDoc credentials with a COSE `kid` IssuerAuth header. It is registered as `@VcFormat("mso_mdoc-did")` and delegates signing to the configured `CompactSigner`.

```java
@VcFormat("mso_mdoc-did")
public class MDocGeneratorWithDID implements VcGenerator
```

**IssuerKeyInfo Fields Used:**

| Field | Type | Description | **M/O** |
|-------|------|-------------|---------|
| compactSigner | CompactSigner | Wallet/HSM signer used for IssuerAuth | M |
| publicKey | String | Base64-encoded compressed public key used for holder DeviceKeyInfo and DID signature normalization | M |
| issuerKid | String | Issuer DID verification method, including fragment | M |
| issuerKeyAlgorithm | String | Issuer signing-key algorithm | M |
| credentialSchemaUrl | String | Supported mDoc credential type | M |

**Returns:** `String` - DID-based mDoc credential

**Throws:** `FormatterException` with `SSDKOVF01000` when generation fails.

<div style="page-break-after: always;"></div>

# 2. VPTokenVerifier API

## 2.1. VPTokenVerifier Interface

### Description

`VPTokenVerifier` is the common interface for verifying VP Tokens in OID4VP flows. Implementations handle specific credential formats (SD-JWT, OpenDID VP, mDoc, etc.).

### Declaration

```java
public interface VPTokenVerifier {
    boolean verifyVerifiablePresentation(String credential, VerificationConfig config) throws FormatterException;
    boolean supports(String credential);
    String getFormat();
    IdentifierResult extractIssuerIdentifier(String credential) throws FormatterException;
    IdentifierResult extractHolderIdentifier(String credential) throws FormatterException;
    boolean validatePresentationBinding(String credential, String expectedClientId, String expectedNonce);
    boolean validateSignature(String credential, String issuerPublicKey, String holderPublicKey) throws FormatterException;
    boolean validateSignatureWithX5c(String credential, List<X509Certificate> trustedRoots) throws FormatterException;
    String extractBoundClientId(String credential);
    String extractBoundNonce(String credential);
}
```

<div style="page-break-after: always;"></div>

## 2.2. verifyVerifiablePresentation

### Description

Performs complete OID4VP VP Token verification including signature validation and presentation binding checks.

### Declaration

```java
boolean verifyVerifiablePresentation(String credential, VerificationConfig verificationConfig) throws FormatterException;
```

### Parameters

| Parameter          | Type               | Description                                | **M/O** |
| ------------------ | ------------------ | ------------------------------------------ | ------- |
| credential         | String             | The VP Token (credential) string to verify | M       |
| verificationConfig | VerificationConfig | Configuration with keys and expected values| M       |

### Returns

| Type    | Description                                   |
| ------- | --------------------------------------------- |
| boolean | `true` if the credential is valid             |

### Throws

| Exception          | Error Code | Description                                |
| ------------------ | ---------- | ------------------------------------------ |
| FormatterException | SSDKOVF02004 | VP verification failed                     |

<div style="page-break-after: always;"></div>

## 2.3. supports

### Description

Checks whether this verifier implementation can handle the given credential format.

### Declaration

```java
boolean supports(String credential);
```

### Parameters

| Parameter  | Type   | Description                     | **M/O** |
| ---------- | ------ | ------------------------------- | ------- |
| credential | String | The credential string to check  | M       |

### Returns

| Type    | Description                                              |
| ------- | -------------------------------------------------------- |
| boolean | `true` if this verifier supports the credential format   |

## 2.4. getFormat

### Description

Returns the format type string for this verifier implementation.

### Declaration

```java
String getFormat();
```

### Returns

| Type   | Description                                                  |
| ------ | ------------------------------------------------------------ |
| String | Format identifier (e.g., `"dc+sd-jwt"`, `"opendid_vc"`, `"mso_mdoc"`) |

<div style="page-break-after: always;"></div>

## 2.5. extractIssuerIdentifier

### Description

Extracts the issuer identifier from the credential. The extraction priority varies by format:
1. `kid` (Key ID) from JWT header
2. `x5c` (X.509 Certificate Chain) - returns SHA-256 thumbprint of first certificate

### Declaration

```java
IdentifierResult extractIssuerIdentifier(String credential) throws FormatterException;
```

### Parameters

| Parameter  | Type   | Description              | **M/O** |
| ---------- | ------ | ------------------------ | ------- |
| credential | String | The credential string    | M       |

### Returns

| Type             | Description                                                |
| ---------------- | ---------------------------------------------------------- |
| IdentifierResult | Contains type (SD_JWT_KID, SD_JWT_X5C, LD_VC_DID, MSO_MDOC_X5C, MSO_MDOC_KID) and value, or `null` if not present |

## 2.6. extractHolderIdentifier

### Description

Extracts the holder identifier from the credential. For SD-JWT, checks `cnf.kid` then `cnf.x5c`. The `cnf` claim is optional per RFC 9901.

### Declaration

```java
IdentifierResult extractHolderIdentifier(String credential) throws FormatterException;
```

### Parameters

| Parameter  | Type   | Description              | **M/O** |
| ---------- | ------ | ------------------------ | ------- |
| credential | String | The credential string    | M       |

### Returns

| Type             | Description                                                |
| ---------------- | ---------------------------------------------------------- |
| IdentifierResult | Contains type and value, or `null` if cnf is not present   |

<div style="page-break-after: always;"></div>

## 2.7. validatePresentationBinding

### Description

Validates that the credential's presentation binding matches the expected values. For SD-JWT, validates `aud` and `nonce` in Key Binding JWT. For W3C VC/VP, validates `domain` and `challenge` in VP proof.

### Declaration

```java
boolean validatePresentationBinding(String credential, String expectedClientId, String expectedNonce);
```

### Parameters

| Parameter        | Type   | Description                             | **M/O** |
| ---------------- | ------ | --------------------------------------- | ------- |
| credential       | String | The credential string                   | M       |
| expectedClientId | String | Expected client ID (aud/domain)         | M       |
| expectedNonce    | String | Expected nonce (nonce/challenge)        | M       |

### Returns

| Type    | Description                                    |
| ------- | ---------------------------------------------- |
| boolean | `true` if both values match, `false` otherwise |

## 2.8. validateSignature

### Description

Validates the cryptographic signatures of the credential using provided public keys.

### Declaration

```java
boolean validateSignature(String credential, String issuerPublicKey, String holderPublicKey) throws FormatterException;
```

### Parameters

| Parameter       | Type   | Description                                          | **M/O** |
| --------------- | ------ | ---------------------------------------------------- | ------- |
| credential      | String | The credential string                                | M       |
| issuerPublicKey | String | Base64-encoded compressed public key for issuer      | M       |
| holderPublicKey | String | Base64-encoded compressed public key for holder      | O       |

### Returns

| Type    | Description                          |
| ------- | ------------------------------------ |
| boolean | `true` if all signatures are valid   |

<div style="page-break-after: always;"></div>

## 2.9. validateSignatureWithX5c

### Description

Validates signatures using X.509 certificate chain validation. Not all formats support this method.

### Declaration

```java
boolean validateSignatureWithX5c(String credential, List<X509Certificate> trustedRoots) throws FormatterException;
```

### Parameters

| Parameter    | Type                      | Description                                  | **M/O** |
| ------------ | ------------------------- | -------------------------------------------- | ------- |
| credential   | String                    | The credential string                        | M       |
| trustedRoots | List\<X509Certificate\>   | Trusted root certificates for chain validation | M     |

### Returns

| Type    | Description                          |
| ------- | ------------------------------------ |
| boolean | `true` if all signatures are valid   |

### Throws

| Exception          | Error Code | Description                                            |
| ------------------ | ---------- | ------------------------------------------------------ |
| FormatterException | SSDKOVF02005 | X.509 validation not supported for this format         |

## 2.10. extractBoundClientId

### Description

Extracts the bound client ID from the credential (e.g., `aud` from KB-JWT, `domain` from VP proof).

### Declaration

```java
String extractBoundClientId(String credential);
```

## 2.11. extractBoundNonce

### Description

Extracts the bound nonce from the credential (e.g., `nonce` from KB-JWT, `challenge` from VP proof).

### Declaration

```java
String extractBoundNonce(String credential);
```

<div style="page-break-after: always;"></div>

# 3. VPTokenVerifier Implementations

## 3.1. SDJWTVPVerifier

### Description

Verifies SD-JWT format credentials with optional Key Binding per RFC 9901. Registered as a Spring `@Component`.

**Supported Formats:** `dc+sd-jwt`, `vc+sd-jwt`, `sd-jwt`

**Format Detection:** Checks for `~` separator character and SD-JWT type indicators.

**Key Features:**
- Issuer JWT signature verification
- Optional Key Binding JWT verification
- Identifier extraction from JWT header (`kid`, `x5c`) and payload (`cnf`)
- X.509 certificate chain validation support

## 3.2. OpenDIDVPVerifier

### Description

Verifies OpenDID JSON-LD based Verifiable Presentations. Registered as a Spring `@Component`.

**Format Detection:** Checks for `@context` and `type` fields indicating a W3C-style VP.

**Key Features:**
- VP proof signature verification
- VC proof signature verification
- DID-based identifier extraction
- Domain and challenge validation for presentation binding

**Limitations:**
- `validateSignatureWithX5c()` is not supported (throws `FormatterException` with `SSDKOVF02005`)

## 3.3. MDocVPVerifier

### Description

Verifies ISO 18013-5 mso_mdoc (mdoc/mDL) credentials. Delegates core verification and parsing to SDK classes from did-mso-mdoc-sdk-server. Registered as a Spring `@Component`.

**Supported Format:** `mso_mdoc`

**Format Detection:** Decodes Base64 and checks for CBOR DeviceResponse structure (tag 24, "documents", or "version" keys).

**Key Features:**
- Issuer identifier extraction via x5chain SHA-256 thumbprint, or the issuer kid (COSE header label 4) for DID-native mso_mdoc. When a kid is present it takes precedence and the type is `MSO_MDOC_KID`
- Holder identifier extraction via deviceKey COSE_Key SHA-256 thumbprint
- DeviceAuth presentation binding validation (requires `responseUri` parameter). For DID-native mso_mdoc only DeviceAuth is checked, since there is no x5chain
- X.509 certificate chain signature validation via `validateSignatureWithX5c()`
- DID-native signature validation via `validateSignature()` with the issuer public key resolved from the kid (IssuerAuth signature and IssuerSignedItem digests). `holderPublicKey` is not used

**Limitations:**
- `verifyVerifiablePresentation()` is not supported (requires x5c-based verification)
- `extractBoundClientId()` and `extractBoundNonce()` always return null

**Additional Method:**

```java
public boolean validatePresentationBinding(String credential, String expectedClientId, String expectedNonce, String responseUri)
```

| Parameter    | Type   | Description                                   | **M/O** |
| ------------ | ------ | --------------------------------------------- | ------- |
| credential   | String | Base64URL-encoded mDoc DeviceResponse          | M       |
| expectedClientId | String | Expected verifier client ID              | M       |
| expectedNonce | String | Expected nonce                                | M       |
| responseUri  | String | Verifier's response URI for SessionTranscript  | M       |

This 4-parameter overload is required for mDoc because the OID4VP SessionTranscript includes the responseUri.

```java
public boolean validatePresentationBinding(String credential, String expectedClientId, String expectedNonce, String responseUri, byte[] jwkThumbprint)
```

| Parameter    | Type   | Description                                   | **M/O** |
| ------------ | ------ | --------------------------------------------- | ------- |
| credential   | String | Base64URL-encoded mDoc DeviceResponse          | M       |
| expectedClientId | String | Expected verifier client ID              | M       |
| expectedNonce | String | Expected nonce                                | M       |
| responseUri  | String | Verifier's response URI for SessionTranscript  | M       |
| jwkThumbprint | byte[] | SHA-256 JWK Thumbprint (RFC 7638) of the Verifier's response encryption public key | O |

Use this overload when the Authorization Response is encrypted (e.g. `direct_post.jwt`). The wallet puts the thumbprint into OpenID4VPHandoverInfo, so DeviceAuth fails if it is missing or different. Pass `null` for a plaintext response; the 4-parameter overload does the same.

<div style="page-break-after: always;"></div>

# 4. Data Models

## 4.1. VerificationConfig

### Description

Configuration object for VP Token verification. Built using the Builder pattern.

### Declaration

```java
@Getter
@Builder
public class VerificationConfig {
    private final String issuerPublicKey;
    private final String holderPublicKey;
    private final String clientId;
    private final String nonce;
}
```

### Properties

| Name            | Type   | Description                                                    | **M/O** |
| --------------- | ------ | -------------------------------------------------------------- | ------- |
| issuerPublicKey | String | Base64-encoded compressed issuer public key                    | M       |
| holderPublicKey | String | Base64-encoded compressed holder public key (null to auto-extract from cnf.jwk) | O       |
| clientId        | String | Verifier's client_id per OID4VP (used as `aud` in KB-JWT)     | M       |
| nonce           | String | Expected nonce value                                           | M       |

### Usage Example

```java
VerificationConfig config = VerificationConfig.builder()
    .issuerPublicKey("Base64EncodedCompressedKey...")
    .holderPublicKey("Base64EncodedCompressedKey...")
    .clientId("https://verifier.example.com")
    .nonce("random-nonce-value")
    .build();
```

<div style="page-break-after: always;"></div>

## 4.2. IdentifierResult

### Description

Holds the result of identifier extraction with type information.

### Declaration

```java
@Getter
@AllArgsConstructor
public class IdentifierResult {
    public enum Type {
        SD_JWT_KID,
        SD_JWT_X5C,
        LD_VC_DID,
        MSO_MDOC_X5C,
        MSO_MDOC_KID,
    }

    private final Type type;
    private final String value;
}
```

### Properties

| Name  | Type                  | Description                                         |
| ----- | --------------------- | --------------------------------------------------- |
| type  | IdentifierResult.Type | Identifier type (SD_JWT_KID, SD_JWT_X5C, LD_VC_DID, MSO_MDOC_X5C, MSO_MDOC_KID) |
| value | String                | The actual identifier value                         |

<div style="page-break-after: always;"></div>

# 5. Utility API

## 5.1. KeyUtil

### Description

Utility class for cryptographic key operations. Uses the Secp256r1 (P-256) elliptic curve.

### Methods

#### getPrivateKeyObject

Creates an EC `PrivateKey` object from PKCS8-encoded bytes.

```java
public static PrivateKey getPrivateKeyObject(byte[] key)
```

| Parameter | Type   | Description                  | **M/O** |
| --------- | ------ | ---------------------------- | ------- |
| key       | byte[] | PKCS8-encoded private key    | M       |

#### getPublicKeyObject

Creates an EC `PublicKey` object from X509-encoded bytes.

```java
public static PublicKey getPublicKeyObject(byte[] publicKeyBytes)
```

| Parameter      | Type   | Description                  | **M/O** |
| -------------- | ------ | ---------------------------- | ------- |
| publicKeyBytes | byte[] | X509-encoded public key      | M       |

The JWK overload creates a P-256 public key directly from an EC proof JWK. The
map must contain `kty=EC`, `crv=P-256`, and Base64url-encoded `x` and `y`
coordinates. Unsupported curves and incomplete JWKs are rejected.

```java
public static PublicKey getPublicKeyObject(Map<String, Object> jwk)
```

| Parameter | Type                | Description                    | **M/O** |
| --------- | ------------------- | ------------------------------ | ------- |
| jwk       | Map<String, Object> | Holder proof JWK (EC, P-256)   | M       |

#### unCompressPublicKey

Decompresses a compressed EC public key (Secp256r1).

```java
public static byte[] unCompressPublicKey(byte[] compressedPublicKey)
```

| Parameter           | Type   | Description                    | **M/O** |
| ------------------- | ------ | ------------------------------ | ------- |
| compressedPublicKey | byte[] | 33-byte compressed public key  | M       |

**Returns:** X509-encoded uncompressed public key bytes

#### calculateX5tS256

Calculates the SHA-256 thumbprint of an X.509 certificate.

```java
public static String calculateX5tS256(String base64Cert)
```

| Parameter  | Type   | Description                                  | **M/O** |
| ---------- | ------ | -------------------------------------------- | ------- |
| base64Cert | String | Base64-encoded DER certificate (from x5c)    | M       |

**Returns:** Base64url-encoded SHA-256 thumbprint

<div style="page-break-after: always;"></div>

# 6. Error Handling

## 6.1. FormatterException

### Description

Base checked exception for the OID4VC Formatter SDK. See [OID4VCFormatterSDKError.md](OID4VCFormatterSDKError.md) for the full error code reference.

## 6.2. FormatterErrorCode

### Description

Enum defining all error codes. See [OID4VCFormatterSDKError.md](OID4VCFormatterSDKError.md) for details.

| Category             | Code Range   | Description                          |
| -------------------- | ------------ | ------------------------------------ |
| VC Generation        | SSDKOVF01xxx   | VC generation errors                 |
| VP Token Processing  | SSDKOVF02xxx   | VP verification errors               |
| Crypto / Key         | SSDKOVF03xxx   | Cryptographic operation errors       |
| General              | SSDKOVF99xxx   | General errors                       |
