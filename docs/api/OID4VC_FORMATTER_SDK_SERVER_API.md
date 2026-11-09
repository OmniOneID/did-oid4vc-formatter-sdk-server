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
- Date: 2026-11-09
- Version: v3.0.0

| Version | Date       | History                 |
|---------|------------| ----------------------- |
| v1.0.0  | 2026-02-13 | Initial version         |
| v1.0.0  | 2026-06-19 | Added DID-based mDoc generator introduced in SDK v3.0.0 |
| v1.0.0  | 2026-10-27 | Added DID-native (kid-based) mso_mdoc verification and DeviceAuth binding for encrypted responses |
| v3.0.0 | 2026-11-03 | Aligned the document version with the SDK version |
| v3.0.0 | 2026-11-09 | Documented all public APIs and corrected signatures |

<div style="page-break-after: always;"></div>

# Table of Contents

- [1. VcGenerator API](#1-vcgenerator-api)
  - [1.1. VcGenerator Interface](#11-vcgenerator-interface)
  - [1.2. OpenDidVcGenerator](#12-opendidvcgenerator)
  - [1.3. SdJwtGenerator](#13-sdjwtgenerator)
  - [1.4. SdJwtGeneratorWithDID](#14-sdjwtgeneratorwithdid)
  - [1.5. MDocGenerator](#15-mdocgenerator)
  - [1.6. MDocGeneratorWithDID](#16-mdocgeneratorwithdid)
  - [1.7. CompactSigner](#17-compactsigner)
  - [1.8. VcFormat](#18-vcformat)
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
  - [4.3. IssuerKeyInfo](#43-issuerkeyinfo)
  - [4.4. CredentialStatusInfo](#44-credentialstatusinfo)
- [5. Utility API](#5-utility-api)
  - [5.1. KeyUtil](#51-keyutil)
- [6. Error Handling](#6-error-handling)
  - [6.1. FormatterException](#61-formatterexception)
  - [6.2. FormatterErrorCode](#62-formattererrorcode)
- [7. Auxiliary Utilities](#7-auxiliary-utilities)
  - [7.1. SignatureUtil](#71-signatureutil)

<div style="page-break-after: always;"></div>

# 1. VcGenerator API

## 1.1. VcGenerator Interface

### Description

`VcGenerator` is the common interface for generating Verifiable Credentials. Each implementation handles a specific credential format (e.g., SD-JWT, OpenDID VC) and is registered with the `@VcFormat` annotation (see 1.8).

### Declaration

```java
public interface VcGenerator {
    String generate(Map<String, Object> claims, IssuerKeyInfo keyInfo) throws FormatterException;
    default String generate(Map<String, Object> claims, IssuerKeyInfo keyInfo, CredentialStatusInfo status) throws FormatterException;
}
```

### Method

#### generate

Generates a Verifiable Credential string from the given claims and key information.

| Parameter | Type                    | Description                                    | **M/O** |
| --------- | ----------------------- | ---------------------------------------------- | ------- |
| claims    | Map\<String, Object\>  | Claims to include in the credential            | M       |
| keyInfo   | IssuerKeyInfo          | Key and signing information DTO (see 4.3)      | M       |

**Returns:** `String` - The generated credential string

**Throws:** `FormatterException` - If credential generation fails

#### generate (with credential status)

Generates a credential that also carries an issuer-signed status list reference. The default method throws `FormatterException` with `SSDKOVF01000` ("Credential status is not supported by this format"). `SdJwtGenerator`, `SdJwtGeneratorWithDID`, `MDocGenerator` and `MDocGeneratorWithDID` override it; `OpenDidVcGenerator` does not.

| Parameter | Type                    | Description                                    | **M/O** |
| --------- | ----------------------- | ---------------------------------------------- | ------- |
| claims    | Map\<String, Object\>  | Claims to include in the credential            | M       |
| keyInfo   | IssuerKeyInfo          | Key and signing information DTO (see 4.3)      | M       |
| status    | CredentialStatusInfo   | Status list URI and index (see 4.4). Must not be null; the overriding generators call `status.asStatusClaim()` before generation, so `null` causes `NullPointerException` | M       |

The overriding generators add `{"status": {"status_list": {"uri": ..., "idx": ...}}}`. SD-JWT generators put it in the issuer JWT as a claim that is not selectively disclosable; mso_mdoc generators put it in the Mobile Security Object, so it is covered by IssuerAuth.

**Returns:** `String` - The generated credential string

**Throws:** `FormatterException` - With error code `SSDKOVF01000` if the format does not support status or generation fails

<div style="page-break-after: always;"></div>

## 1.2. OpenDidVcGenerator

### Description

Generates OpenDID format Verifiable Credentials. Extracts a pre-formatted VC string from the claims map. `OpenDidVcGenerator` implements `VcGenerator`; see 1.1. It does not override the status overload, so calling it throws `SSDKOVF01000`.

### Declaration

```java
@VcFormat("open-did-vc")
public class OpenDidVcGenerator implements VcGenerator
```

### generate

Extracts the `"vc"` key from the claims map and returns it as the credential string. No signing or validation is performed.

**Claims Parameter:**

| Key | Type   | Description                           | **M/O** |
| --- | ------ | ------------------------------------- | ------- |
| vc  | String | Pre-formatted OpenDID VC string       | M       |

**KeyInfo Parameter:** Not used for this implementation.

**Returns:** `String` - The OpenDID VC string, or `null` if `vc` is absent. A non-String value causes `ClassCastException`.

<div style="page-break-after: always;"></div>

## 1.3. SdJwtGenerator

### Description

Generates SD-JWT format Verifiable Credentials using the SD-JWT VC SDK. The issuer JWT carries the issuer X.509 chain in the `x5c` header, and the holder key is bound through the `cnf.jwk` claim. Signing is delegated to `CompactSigner`. `SdJwtGenerator` implements `VcGenerator` and overrides both `generate` overloads; see 1.1.

### Declaration

```java
@VcFormat("dc+sd-jwt")
public class SdJwtGenerator implements VcGenerator
```

### generate

Generates an SD-JWT credential with issuer signing and holder public key binding. The header has `typ` `dc+sd-jwt` and `x5c`; the payload has `iss`, `iat`, `exp` (365 days after issuance), `vct` and `cnf`. The `iss` claim is always `https://opendid-issuer.dev`, a value fixed in this generator.

**Claims Parameter:** The claims to include in the SD-JWT payload. Every entry becomes a selectively disclosable claim.

**KeyInfo Parameter:**

| Key                 | Type          | Description                                          | **M/O** |
| ------------------- | ------------- | ---------------------------------------------------- | ------- |
| compactSigner       | CompactSigner | Signs the SHA-256 hash of the JWS signing input. It is always called with the key ID `assert` | M       |
| issuerKeyAlgorithm  | String        | Signing key algorithm. `Secp256r1`, `P-256`, `ES256` or `EC` select `ES256`; `Secp256k1` or `ES256K` select `ES256K`. There is no default | M       |
| credentialSchemaUrl | String        | Value of the `vct` claim                             | M       |
| x5cList             | List\<String\> | Issuer X.509 chain (Base64 DER, leaf first) for the `x5c` header. If null or empty, `issuer.crt` and `intermediate.crt` are read from the working directory (see getX5cHeader) | O       |
| proofJwk            | Map\<String, Object\> | Holder JWK from the proof, placed in `cnf.jwk`. Must contain `kty` | O       |
| holderX5c           | List\<String\> | Holder X.509 chain used when `proofJwk` is null. The key of the first certificate is placed in `cnf.jwk` together with the chain. If null or empty, `holder.crt` is read from the working directory (see getHolderX5cHeader) | O       |

`privateKey`, `publicKey` and `issuerKid` are ignored by this generator.

**Returns:** `String` - The serialized SD-JWT credential

**Throws:** `FormatterException` - With error code `SSDKOVF01000` if generation fails, including a missing certificate file or a signer error

### getX5cHeader

Reads the PEM files `issuer.crt` and `intermediate.crt` from the process working directory and returns their Base64 DER bodies in that order. `generate` calls it when `x5cList` is empty.

```java
public List<String> getX5cHeader() throws Exception
```

**Returns:** `List<String>` - The issuer certificate followed by the intermediate certificate

**Throws:** `Exception` - If a file cannot be read (for example `NoSuchFileException`)

### getHolderX5cHeader

Reads the PEM file `holder.crt` from the process working directory and returns its Base64 DER body. `generate` calls it when both `proofJwk` and `holderX5c` are empty.

```java
public List<String> getHolderX5cHeader() throws Exception
```

**Returns:** `List<String>` - A one-element list with the holder certificate

**Throws:** `Exception` - If the file cannot be read

<div style="page-break-after: always;"></div>

## 1.4. SdJwtGeneratorWithDID

### Description

Generates SD-JWT format Verifiable Credentials that identify the issuer by a DID URL in the `kid` header instead of an X.509 chain. The holder key is bound through `cnf.jwk`. `SdJwtGeneratorWithDID` implements `VcGenerator` and overrides both `generate` overloads; see 1.1.

### Declaration

```java
@VcFormat("dc+sd-jwt-did")
public class SdJwtGeneratorWithDID implements VcGenerator
```

### generate

Generates an SD-JWT credential whose header has `kid` = `issuerKid` and `typ` `dc+sd-jwt-did`.

**Claims Parameter:** The claims to include in the SD-JWT payload. Every entry becomes a selectively disclosable claim.

**KeyInfo Parameter:**

| Key                 | Type                   | Description                                          | **M/O** |
| ------------------- | ---------------------- | ---------------------------------------------------- | ------- |
| compactSigner       | CompactSigner          | Signs the SHA-256 hash of the JWS signing input. It is called with the fragment of `issuerKid` (the part after `#`) as the key ID | M       |
| issuerKid           | String                 | Issuer DID URL with a key fragment, e.g. `did:omn:issuer?versionId=1#assert` | M       |
| issuerKeyAlgorithm  | String                 | Signing key algorithm, same values as in 1.3         | M       |
| credentialSchemaUrl | String                 | Value of the `vct` claim                             | M       |
| proofJwk            | Map\<String, Object\>  | Holder EC P-256 JWK (`kty`=`EC`, `crv`=`P-256`, `x`, `y`), placed in `cnf.jwk` | M       |
| publicKey           | String                 | Issuer DID public key. Must not be empty, but the SD-JWT SDK does not otherwise use it | M       |

**Behavior:**
- The `iss` claim is the DID part of `issuerKid` (query and fragment removed).
- `iat` and `exp` (365 days after issuance) are added.
- `privateKey`, `x5cList` and `holderX5c` are ignored.

**Returns:** `String` - The serialized SD-JWT credential with a `kid` header

**Throws:** `FormatterException` - With error code `SSDKOVF01000` if generation fails, including an `issuerKid` without `#` or an unsupported JWK

## 1.5. MDocGenerator

### Description

Generates mso_mdoc format Verifiable Credentials by delegating to the mDoc SDK's `OID4VCIssuer`. Registered with `@VcFormat("mso_mdoc")`. IssuerAuth carries the issuer X.509 chain in the COSE `x5chain` header (label 33). `MDocGenerator` implements `VcGenerator` and overrides both `generate` overloads; see 1.1.

### Declaration

```java
@VcFormat("mso_mdoc")
public class MDocGenerator implements VcGenerator
```

### generate

Generates an mDoc credential using claims and key information from `IssuerKeyInfo`. `compactSigner` is used when set; otherwise `privateKey` is used.

**Claims Parameter:** The claims to include in the mDoc as elementIdentifiers. `birth_date` and `expiry_date` are tagged as full-date (CBOR tag 1004) and `issue_date` as tdate (tag 0); nested maps and lists are supported. The MSO validity is 365 days from issuance.

**IssuerKeyInfo Fields Used:**

| Field            | Type          | Description                                          | **M/O** |
| ---------------- | ------------- | ---------------------------------------------------- | ------- |
| compactSigner    | CompactSigner | Wallet/HSM-based signing interface. It is called with the fragment of `issuerKid` as the key ID and the SHA-256 hash of the COSE Sig_structure | O       |
| privateKey       | String        | Base64-encoded PKCS8 EC private key of the issuer. Used only when `compactSigner` is null | O       |
| publicKey        | String        | Base64-encoded compressed P-256 holder public key, used for DeviceKeyInfo when `proofJwk` is null. It is decoded on every call, so it must be valid even when `proofJwk` is set | M       |
| issuerKid        | String        | With `compactSigner`: issuer DID URL that must contain a `#` fragment. With `privateKey`: any non-empty issuer identifier | M       |
| x5cList          | List\<String\>| Issuer X.509 certificate chain (Base64 DER, leaf first) | M       |
| proofJwk         | Map\<String, Object\> | Holder JWK from the proof (`kty`=`EC`, `x`, `y`, optional `crv` P-256/P-384/P-521, default P-256). Takes precedence over `publicKey` | O       |
| issuerKeyAlgorithm | String      | Must not be empty when `compactSigner` is used. IssuerAuth always uses ES256 (COSE alg -7) | M for CompactSigner |
| credentialSchemaUrl | String     | mDoc docType. `eu.europa.ec.eudi.pid.1` and `org.iso.18013.5.1.mDL` use the namespaces `eu.europa.ec.eudi.pid.1` and `org.iso.18013.5.1`; any other value is used as both docType and namespace | M |

**Returns:** `String` - Base64URL-encoded (no padding) IssuerSigned CBOR with `issuerAuth` and `nameSpaces`. It is not wrapped in a DeviceResponse; the holder builds the DeviceResponse at presentation time.

At least one of `compactSigner` and `privateKey` must be supplied.

**Throws:** `FormatterException` - With error code `SSDKOVF01000` if generation fails, including when neither signer is supplied

## 1.6. MDocGeneratorWithDID

### Description

Generates DID-based mDoc credentials with a COSE `kid` IssuerAuth header (label 4) instead of `x5chain`. It is registered as `@VcFormat("mso_mdoc-did")` and delegates signing to the configured `CompactSigner`. `MDocGeneratorWithDID` implements `VcGenerator` and overrides both `generate` overloads; see 1.1. Claims are encoded as in 1.5.

### Declaration

```java
@VcFormat("mso_mdoc-did")
public class MDocGeneratorWithDID implements VcGenerator
```

**IssuerKeyInfo Fields Used:**

| Field | Type | Description | **M/O** |
|-------|------|-------------|---------|
| compactSigner | CompactSigner | Wallet/HSM signer used for IssuerAuth. It is called with the fragment of `issuerKid` as the key ID | M |
| publicKey | String | Issuer DID public key (Base64 or Base64URL; compressed or uncompressed P-256 point, or X.509 SubjectPublicKeyInfo). Used to normalize the signer output to raw R‖S | M |
| issuerKid | String | Issuer DID verification method, including fragment. Written to the COSE `kid` header | M |
| issuerKeyAlgorithm | String | Issuer signing-key algorithm. Must not be empty; IssuerAuth always uses ES256 | M |
| credentialSchemaUrl | String | mDoc docType, mapped to a namespace as in 1.5 | M |
| proofJwk | Map\<String, Object\> | Holder EC P-256 JWK (`kty`=`EC`, `crv`=`P-256`, `x`, `y`) used for DeviceKeyInfo | M |

**Returns:** `String` - DID-based mDoc credential (Base64URL IssuerSigned CBOR)

**Throws:** `FormatterException` with `SSDKOVF01000` when generation fails.

<div style="page-break-after: always;"></div>

## 1.7. CompactSigner

### Description

`CompactSigner` is the signing callback that the generators use instead of a private key, so the issuer key can stay in a wallet or HSM. The generators adapt it to the signer interfaces of the SD-JWT and mDoc SDKs.

### Declaration

```java
@FunctionalInterface
public interface CompactSigner {
    byte[] sign(String keyId, byte[] hash) throws Exception;
}
```

### Method

#### sign

Signs a SHA-256 hash with the key identified by `keyId`.

| Parameter | Type   | Description                                    | **M/O** |
| --------- | ------ | ---------------------------------------------- | ------- |
| keyId     | String | Key ID. `SdJwtGenerator` passes `assert`; the other generators pass the fragment of `issuerKid` | M       |
| hash      | byte[] | SHA-256 hash of the JWS signing input (SD-JWT) or of the COSE Sig_structure (mso_mdoc) | M       |

**Returns:** `byte[]` - ECDSA signature. Raw R‖S (64 bytes) is recommended. SD-JWT generators also accept DER and 65-byte values with a leading `0x1F` or `0x20` byte. mso_mdoc generators also accept DER, 65-byte values with a leading or trailing recovery byte, and swapped R/S.

**Throws:** `Exception` - Any exception is wrapped by the generator into `FormatterException` with `SSDKOVF01000`

### Usage Example

```java
CompactSigner signer = (keyId, hash) -> {
    byte[] signature = ...; // sign hash with the wallet or HSM key named keyId
    return signature;
};

IssuerKeyInfo keyInfo = new IssuerKeyInfo();
keyInfo.setCompactSigner(signer);
```

## 1.8. VcFormat

### Description

Annotation that declares the credential format a `VcGenerator` produces. It is meta-annotated with Spring `@Component`, so annotated generators become Spring beans when their package is component-scanned. A generator registry, such as the one in the OID4VCI SDK, reads `value()` to choose the generator for a requested format.

### Declaration

```java
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Component
public @interface VcFormat {
    String value();
}
```

### Properties

| Name  | Type   | Description                                         | **M/O** |
| ----- | ------ | --------------------------------------------------- | ------- |
| value | String | Format identifier                                   | M       |

The generators in this SDK use the following values:

| Format          | Generator             |
| --------------- | --------------------- |
| `open-did-vc`   | OpenDidVcGenerator    |
| `dc+sd-jwt`     | SdJwtGenerator        |
| `dc+sd-jwt-did` | SdJwtGeneratorWithDID |
| `mso_mdoc`      | MDocGenerator         |
| `mso_mdoc-did`  | MDocGeneratorWithDID  |

<div style="page-break-after: always;"></div>

# 2. VPTokenVerifier API

## 2.1. VPTokenVerifier Interface

### Description

`VPTokenVerifier` is the common interface for verifying VP Tokens in OID4VP flows. Implementations handle specific credential formats (SD-JWT, OpenDID VP, mDoc, etc.). The behavior of each implementation is described in chapter 3.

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
| boolean | `true` if this verifier supports the credential format. `false` for null or empty input |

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

Extracts the issuer identifier from the credential. The extraction rule depends on the format (see chapter 3). For SD-JWT the priority is:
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

Validates that the credential's presentation binding matches the expected values. For SD-JWT, validates `aud` and `nonce` in Key Binding JWT. For W3C VC/VP, validates `domain` and `challenge` in VP proof. For mso_mdoc, use the overloads with `responseUri` described in 3.3.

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

Validates the cryptographic signatures of the credential using provided public keys, without checking presentation binding.

### Declaration

```java
boolean validateSignature(String credential, String issuerPublicKey, String holderPublicKey) throws FormatterException;
```

### Parameters

| Parameter       | Type   | Description                                          | **M/O** |
| --------------- | ------ | ---------------------------------------------------- | ------- |
| credential      | String | The credential string                                | M       |
| issuerPublicKey | String | Base64-encoded compressed public key for issuer      | M       |
| holderPublicKey | String | Base64-encoded compressed public key for holder. Required by OpenDIDVPVerifier | O       |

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
| FormatterException | SSDKOVF02004 | Signature or certificate chain validation failed     |
| FormatterException | SSDKOVF02005 | X.509 validation not supported for this format         |

## 2.10. extractBoundClientId

### Description

Extracts the bound client ID from the credential (e.g., `aud` from KB-JWT, `domain` from VP proof).

### Declaration

```java
String extractBoundClientId(String credential);
```

### Parameters

| Parameter  | Type   | Description              | **M/O** |
| ---------- | ------ | ------------------------ | ------- |
| credential | String | The credential string    | M       |

### Returns

| Type   | Description                                         |
| ------ | --------------------------------------------------- |
| String | The bound client ID, or `null` if not present       |

## 2.11. extractBoundNonce

### Description

Extracts the bound nonce from the credential (e.g., `nonce` from KB-JWT, `challenge` from VP proof).

### Declaration

```java
String extractBoundNonce(String credential);
```

### Parameters

| Parameter  | Type   | Description              | **M/O** |
| ---------- | ------ | ------------------------ | ------- |
| credential | String | The credential string    | M       |

### Returns

| Type   | Description                                         |
| ------ | --------------------------------------------------- |
| String | The bound nonce, or `null` if not present           |

<div style="page-break-after: always;"></div>

# 3. VPTokenVerifier Implementations

## 3.1. SDJWTVPVerifier

### Description

Verifies SD-JWT format credentials with optional Key Binding per RFC 9901. Registered as a Spring `@Component`. `SDJWTVPVerifier` implements `VPTokenVerifier`; see 2.1 to 2.11 for the method contracts. It adds no public methods. `getFormat()` returns `FORMAT_TYPE` (`dc+sd-jwt`).

**Supported Formats:** `dc+sd-jwt`, `vc+sd-jwt`, `sd-jwt`

**Format Detection:** Checks for `~` separator character and SD-JWT type indicators.

**Key Features:**
- Issuer JWT signature verification
- Optional Key Binding JWT verification
- Identifier extraction from JWT header (`kid`, `x5c`) and payload (`cnf`)
- X.509 certificate chain validation support

**Format-specific Behavior:**

| Method | Behavior |
| ------ | -------- |
| `supports` | `true` if the string contains `~`, the part before the first `~` is a three-part JWT, and its header contains `dc+sd-jwt`, `vc+sd-jwt`, `"sd-jwt"` or `_sd_alg` |
| `verifyVerifiablePresentation` | Uses `issuerPublicKey`, and `holderPublicKey` if set (otherwise `cnf.jwk`). Requires a KB-JWT whose `aud` equals `clientId` and whose `nonce` equals `nonce`, and requires `exp` and `iat` in the issuer JWT |
| `extractIssuerIdentifier` | Header `kid` (`SD_JWT_KID`), else SHA-256 thumbprint of the first `x5c` certificate (`SD_JWT_X5C`), else `null`. Throws `SSDKOVF02000` for empty input, `SSDKOVF02002` for a malformed JWT and `SSDKOVF02001` for an undecodable header |
| `extractHolderIdentifier` | `cnf.kid` (`SD_JWT_KID`), else thumbprint of the first `cnf.x5c` certificate (`SD_JWT_X5C`), else `null`. A `cnf` with only `jwk`, as produced by the generators in this SDK, returns `null` |
| `validatePresentationBinding` | Compares KB-JWT `aud` and `nonce`; `false` if there is no KB-JWT |
| `validateSignature` | Verifies the issuer JWT with `issuerPublicKey` and requires `exp` and `iat`. The KB-JWT is required and verified only when `holderPublicKey` is given. `aud` and `nonce` are not checked |
| `validateSignatureWithX5c` | Validates the `x5c` chain against `trustedRoots`, verifies the issuer JWT with the leaf key, and checks the KB-JWT signature if present. `aud` and `nonce` are not checked |
| `extractBoundClientId`, `extractBoundNonce` | `aud` or `nonce` of the KB-JWT (the part after the last `~`); `null` if there is no KB-JWT or it cannot be parsed |

## 3.2. OpenDIDVPVerifier

### Description

Verifies OpenDID JSON-LD based Verifiable Presentations. Registered as a Spring `@Component`. `OpenDIDVPVerifier` implements `VPTokenVerifier`; see 2.1 to 2.11. It adds no public methods. `getFormat()` returns `FORMAT_TYPE` (`opendid_vc`).

**Format Detection:** Checks for `@context` and `type` fields indicating a W3C-style VP.

**Key Features:**
- VP proof signature verification
- VC proof signature verification
- DID-based identifier extraction
- Domain and challenge validation for presentation binding

**Limitations:**
- `validateSignatureWithX5c()` is not supported (throws `FormatterException` with `SSDKOVF02005`)

**Format-specific Behavior:**

| Method | Behavior |
| ------ | -------- |
| `supports` | `true` for a JSON object whose `type` list contains `VerifiablePresentation` and whose `@context` list contains a `www.w3.org/ns/credentials` URL |
| `verifyVerifiablePresentation` | Requires both `holderPublicKey` and `issuerPublicKey`. Verifies the VP and VC proofs and compares proof `domain` with `clientId` and `challenge` with `nonce`. Returns `false` when the OpenDID VC SDK reports an invalid result |
| `extractIssuerIdentifier` | `proof.verificationMethod` of the first VC (`LD_VC_DID`). Throws `SSDKOVF02002` if there is no VC or no verification method |
| `extractHolderIdentifier` | `proof.verificationMethod` of the VP (`LD_VC_DID`) |
| `validatePresentationBinding` | Compares VP proof `domain` and `challenge`; `false` if either is missing |
| `validateSignature` | Verifies VP and VC proofs without binding checks. `holderPublicKey` is required for this format |
| `extractBoundClientId`, `extractBoundNonce` | VP proof `domain` or `challenge`; `null` if absent or the JSON cannot be parsed |

## 3.3. MDocVPVerifier

### Description

Verifies ISO 18013-5 mso_mdoc (mdoc/mDL) credentials. Delegates core verification and parsing to SDK classes from did-mso-mdoc-sdk-server. Registered as a Spring `@Component`. `MDocVPVerifier` implements `VPTokenVerifier`; see 2.1 to 2.11. `getFormat()` returns `FORMAT_TYPE` (`mso_mdoc`). The additional public methods are listed below.

**Supported Format:** `mso_mdoc`

**Format Detection:** Decodes Base64URL (falling back to Base64) and accepts a CBOR map, optionally wrapped in tag 24, with a non-empty `documents` array.

**Key Features:**
- Issuer identifier extraction via x5chain SHA-256 thumbprint, or the issuer kid (COSE header label 4) for DID-native mso_mdoc. When a kid is present it takes precedence and the type is `MSO_MDOC_KID`
- Holder identifier extraction via deviceKey COSE_Key SHA-256 thumbprint
- DeviceAuth presentation binding validation (requires `responseUri` parameter). For DID-native mso_mdoc only DeviceAuth is checked, since there is no x5chain
- X.509 certificate chain signature validation via `validateSignatureWithX5c()`
- DID-native signature validation via `validateSignature()` with the issuer public key resolved from the kid (IssuerAuth signature and IssuerSignedItem digests). `holderPublicKey` is not used

**Limitations:**
- `verifyVerifiablePresentation()` is not supported (requires x5c-based verification)
- `extractBoundClientId()` and `extractBoundNonce()` always return null
- The 3-parameter `validatePresentationBinding()` calls the 4-parameter overload with `responseUri` = null, which returns `true` without checking DeviceAuth

**Format-specific Behavior:**

| Method | Behavior |
| ------ | -------- |
| `verifyVerifiablePresentation` | Always throws `SSDKOVF02004` |
| `extractIssuerIdentifier` | Issuer kid (`MSO_MDOC_KID`) if present, else the Base64URL SHA-256 thumbprint of the first x5chain certificate (`MSO_MDOC_X5C`), else `null` |
| `extractHolderIdentifier` | Base64URL SHA-256 thumbprint of the CBOR-encoded deviceKey, reported with type `MSO_MDOC_X5C`; `null` if the MSO has no deviceKey |
| `validateSignature` | Requires `issuerPublicKey` (`SSDKOVF02004` if empty) and verifies the IssuerAuth signature and IssuerSignedItem digests with it |
| `validateSignatureWithX5c` | Validates the x5chain against `trustedRoots` with PKIX (no revocation check), then verifies IssuerAuth with the leaf key and the item digests |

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

This 4-parameter overload is required for mDoc because the OID4VP SessionTranscript includes the responseUri. It calls the 5-parameter overload with `jwkThumbprint` = null.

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

Both overloads require DeviceAuth to be present. They return `true` when DeviceAuth verifies and `false` when verification fails; if `responseUri` is null they return `true` without verification. For DID-native mso_mdoc (issuer kid present) only DeviceAuth is checked; otherwise the IssuerAuth signature and digests are also verified with the x5chain leaf key, without chain validation.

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

## 4.3. IssuerKeyInfo

### Description

Key and signing input passed to `VcGenerator.generate`. It is a mutable class with Lombok getters and setters. Each generator reads only some of the fields; the required fields are listed in 1.2 to 1.6.

### Declaration

```java
@Getter
@Setter
public class IssuerKeyInfo {
    private CompactSigner compactSigner;
    private String privateKey;
    private String publicKey;
    private String issuerKid;
    private List<String> x5cList;
    private List<String> holderX5c;
    private String issuerKeyAlgorithm;
    private String credentialSchemaUrl;
    private Map<String, Object> proofJwk;
}
```

### Properties

| Name                | Type                  | Description                                                    | **M/O** |
| ------------------- | --------------------- | -------------------------------------------------------------- | ------- |
| compactSigner       | CompactSigner         | Issuer signer backed by a wallet or HSM (see 1.7)              | O       |
| privateKey          | String                | Base64-encoded PKCS8 EC issuer private key (MDocGenerator only) | O       |
| publicKey           | String                | Holder public key for MDocGenerator; issuer DID public key for the `-did` generators | O       |
| issuerKid           | String                | Issuer DID URL with a key fragment                             | O       |
| x5cList             | List\<String\>        | Issuer X.509 chain, Base64 DER, leaf first                     | O       |
| holderX5c           | List\<String\>        | Holder X.509 chain for `cnf` binding (SdJwtGenerator only)     | O       |
| issuerKeyAlgorithm  | String                | Issuer signing key algorithm, e.g. `Secp256r1`                 | O       |
| credentialSchemaUrl | String                | `vct` for SD-JWT, docType for mso_mdoc                         | O       |
| proofJwk            | Map\<String, Object\> | Holder JWK from the credential request proof                   | O       |

### Usage Example

```java
IssuerKeyInfo keyInfo = new IssuerKeyInfo();
keyInfo.setCompactSigner(signer);
keyInfo.setIssuerKid("did:omn:issuer?versionId=1#assert");
keyInfo.setIssuerKeyAlgorithm("Secp256r1");
keyInfo.setCredentialSchemaUrl("eu.europa.ec.eudi.pid.1");
keyInfo.setPublicKey(issuerDidPublicKey);
keyInfo.setProofJwk(proofJwk);

String credential = new MDocGeneratorWithDID().generate(claims, keyInfo);
```

## 4.4. CredentialStatusInfo

### Description

Status list reference passed to `VcGenerator.generate(claims, keyInfo, status)`. It is a Java record. The constructor throws `IllegalArgumentException` when `uri` is null or blank or when `index` is negative.

### Declaration

```java
public record CredentialStatusInfo(String uri, long index) {
    public Map<String, Object> asStatusClaim();
}
```

### Properties

| Name  | Type   | Description                                           | **M/O** |
| ----- | ------ | ----------------------------------------------------- | ------- |
| uri   | String | URI of the status list                                | M       |
| index | long   | Index of this credential in the status list (0 or greater) | M       |

### Method

#### asStatusClaim

Returns `{"status_list": {"uri": uri, "idx": index}}`, the value that the generators place under the `status` key.

**Returns:** `Map<String, Object>` - Immutable status claim value

### Usage Example

```java
CredentialStatusInfo status = new CredentialStatusInfo("https://issuer.example.com/status-lists/1", 42);
String credential = new SdJwtGenerator().generate(claims, keyInfo, status);
```

<div style="page-break-after: always;"></div>

# 5. Utility API

## 5.1. KeyUtil

### Description

Utility class for cryptographic key operations. Uses the Secp256r1 (P-256) elliptic curve. Conversion failures are thrown as unchecked exceptions (`RuntimeException`, or `IllegalArgumentException` for `calculateX5tS256`).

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

<div style="page-break-after: always;"></div>

# 7. Auxiliary Utilities

These are auxiliary classes that support the SDK implementation. If a main API does the same job, using the main API is recommended.

## 7.1. SignatureUtil

| Method | Description |
| ------ | ----------- |
| `public static byte[] convertSignature(byte[] signature) throws FormatterException` | Converts a P-256 ECDSA signature to raw R‖S (64 bytes). A 64-byte input is returned unchanged. A 65-byte input loses its first byte, or its last byte when only the last byte looks like a recovery ID (0x1B to 0x22). An input longer than 65 bytes that starts with `0x30` is parsed as DER. Throws `SSDKOVF99001` for `null` and `SSDKOVF03002` for any other length or malformed DER |
