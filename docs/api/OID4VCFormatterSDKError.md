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

OID4VC Formatter SDK Error
==

- Subject: OID4VCFormatterSDKError
- Author: OpenSource Development Team
- Date: 2026-11-03
- Version: v3.0.0

| Version | Date       | Changes         |
|---------|------------| --------------- |
| v1.0.0  | 2026-02-13 | Initial version |
| v3.0.0 | 2026-11-03 | Aligned the document version with the SDK version |

<div style="page-break-after: always;"></div>

# Table of Contents
- [Model](#model)
  - [Error Response](#error-response)
- [Error Code](#error-code)
  - [1. OID4VC Formatter SDK](#1-oid4vc-formatter-sdk)
    - [1.1. VC Generation (01xxx)](#11-vc-generation-01xxx)
    - [1.2. VP Token Processing (02xxx)](#12-vp-token-processing-02xxx)
    - [1.3. Crypto / Key (03xxx)](#13-crypto--key-03xxx)
    - [1.4. General (99xxx)](#14-general-99xxx)

# Model

## Error Response

### Description

`FormatterException` is a checked exception class thrown when an error occurs within the OID4VC Formatter SDK. It extends `Exception` and carries structured error information including an error code, message, and optional reason. Error codes are defined in the `FormatterErrorCode` enum, which implements the `FormatterErrorCodeInterface`.

### Declaration

```java
public class FormatterException extends Exception {
    public FormatterException(FormatterErrorCodeInterface errorEnum);
    public FormatterException(FormatterErrorCodeInterface errorEnum, String errorReason);
    public FormatterException(FormatterErrorCodeInterface errorEnum, Throwable cause);
    public FormatterException(FormatterErrorCodeInterface errorEnum, String errorReason, Throwable cause);
    public FormatterException(String errorCode, String errorMsg);
    public FormatterException(String errorCode, String errorMsg, String errorReason);
}
```

### Property

| Name        | Type   | Description                            | **M/O** | **Note**                                      |
| ----------- | ------ | -------------------------------------- | ------- | --------------------------------------------- |
| errorCode   | String | Error code                             | M       | Error code (e.g., "SSDKOVF01000")               |
| errorMsg    | String | Error message                          | M       | Human-readable description of the error        |
| errorReason | String | Additional error reason/details        | O       | More specific reason for the error             |

### Error Code Format

The error code is composed of a prefix, category, and detail code:

> **Format:** `{prefix}{category}{detail}` (e.g., `SSDKOVF01000`)

| Component | Description                          | Example  |
| --------- | ------------------------------------ | -------- |
| prefix    | Module identifier                    | `SSDKOVF`  |
| category  | 2-digit category code                | `01`     |
| detail    | 3-digit numeric detail code          | `000`    |

<div style="page-break-after: always;"></div>

# Error Code

## 1. OID4VC Formatter SDK

### 1.1. VC Generation (01xxx)

Errors related to Verifiable Credential generation.

| Error Code   | Error Message                                      | Description                                                   | Action Required                                              |
| ------------ | -------------------------------------------------- | ------------------------------------------------------------- | ------------------------------------------------------------ |
| SSDKOVF01000   | VC generation failed                               | The VC generation process failed.                             | Verify the claims and key information. Review the cause exception for specific details. |
| SSDKOVF01001   | Invalid parameter provided for VC generation       | A provided parameter for VC generation is invalid.            | Check that all required claims and key info parameters are correct and properly formatted. |
| SSDKOVF01002   | Unsupported VC format                              | The requested VC format is not supported.                     | Use a supported VC format (e.g., SD-JWT, OpenDID VC). Refer to SDK documentation for supported formats. |

### 1.2. VP Token Processing (02xxx)

Errors related to VP Token verification and processing.

| Error Code   | Error Message                                                       | Description                                                   | Action Required                                              |
| ------------ | ------------------------------------------------------------------- | ------------------------------------------------------------- | ------------------------------------------------------------ |
| SSDKOVF02000   | VP Token cannot be null or empty                                    | The VP Token string is null or empty.                         | Provide a non-null, non-empty VP Token string.               |
| SSDKOVF02001   | Failed to parse VP Token                                            | Failed to parse the VP Token from its serialized form.        | Ensure the VP Token string is valid and not corrupted. Check the credential format. |
| SSDKOVF02002   | Invalid credential format                                           | The credential in the VP Token has an invalid format.         | Verify the credential conforms to the expected format (SD-JWT or OpenDID VP). |
| SSDKOVF02003   | No suitable verifier found                                          | No registered verifier supports the given credential format.  | Ensure the appropriate VPTokenVerifier implementation is registered for the credential format. |
| SSDKOVF02004   | VP verification failed                                              | The VP verification process did not succeed.                  | Check issuer/holder public keys, presentation binding parameters (clientId, nonce), and credential integrity. |
| SSDKOVF02005   | X.509 certificate chain validation is not supported for this format | X.509 chain validation is not available for the credential format. | Use `validateSignature()` with public keys instead, or use a format that supports X.509 validation (e.g., SD-JWT). |

### 1.3. Crypto / Key (03xxx)

Errors related to cryptographic operations and key management.

| Error Code   | Error Message                         | Description                                                   | Action Required                                              |
| ------------ | ------------------------------------- | ------------------------------------------------------------- | ------------------------------------------------------------ |
| SSDKOVF03000   | Cryptographic algorithm not available | The requested cryptographic algorithm is not available.        | Ensure the required security provider (e.g., BouncyCastle) is installed and properly configured. |
| SSDKOVF03001   | Invalid key                           | The provided cryptographic key is invalid or malformed.       | Verify the key format, encoding, and algorithm compatibility. Ensure compressed public keys are properly encoded. |
| SSDKOVF03002   | Failed to decode data                 | A data decoding operation failed (e.g., Base64 decoding).     | Verify the input data is properly encoded and not corrupted. |

### 1.4. General (99xxx)

General errors not specific to any particular category.

| Error Code   | Error Message             | Description                                                   | Action Required                                              |
| ------------ | ------------------------- | ------------------------------------------------------------- | ------------------------------------------------------------ |
| SSDKOVF99000   | Invalid parameter         | A general parameter validation error occurred.                | Review the parameter value and format.                       |
| SSDKOVF99001   | Parameter cannot be null  | A required parameter was passed as null.                      | Ensure all required parameters are non-null.                 |
| SSDKOVF99999   | Unexpected error occurred | An unexpected error occurred within the SDK.                  | Review the cause exception and stack trace for diagnostic details. |
