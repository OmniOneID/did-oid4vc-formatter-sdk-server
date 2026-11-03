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

- 주제: OID4VC Formatter SDK Server API
- 작성: 오픈소스개발팀
- 일자: 2026-11-03
- 버전: v3.0.0

| 버전     | 일자         | 변경 내용                 |
|--------|------------| ------------------------ |
| v1.0.0 | 2026-02-13 | 초안 작성                |
| v1.0.0 | 2026-06-19 | SDK v3.0.0의 DID 기반 mDoc Generator 추가 |
| v1.0.0 | 2026-10-27 | DID 기반(kid) mso_mdoc 검증 및 암호화 응답용 DeviceAuth 바인딩 추가 |
| v3.0.0 | 2026-11-03 | 문서 버전을 SDK 버전에 맞춤 |

<div style="page-break-after: always;"></div>

# 목차

- [1. VcGenerator API](#1-vcgenerator-api)
  - [1.1. VcGenerator 인터페이스](#11-vcgenerator-인터페이스)
  - [1.2. OpenDidVcGenerator](#12-opendidvcgenerator)
  - [1.3. SdJwtGenerator](#13-sdjwtgenerator)
  - [1.4. SdJwtGeneratorWithDID](#14-sdjwtgeneratorwithdid)
  - [1.5. MDocGenerator](#15-mdocgenerator)
  - [1.6. MDocGeneratorWithDID](#16-mdocgeneratorwithdid)
- [2. VPTokenVerifier API](#2-vptokenverifier-api)
  - [2.1. VPTokenVerifier 인터페이스](#21-vptokenverifier-인터페이스)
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
- [3. VPTokenVerifier 구현체](#3-vptokenverifier-구현체)
  - [3.1. SDJWTVPVerifier](#31-sdjwtvpverifier)
  - [3.2. OpenDIDVPVerifier](#32-opendidvpverifier)
  - [3.3. MDocVPVerifier](#33-mdocvpverifier)
- [4. 데이터 모델](#4-데이터-모델)
  - [4.1. VerificationConfig](#41-verificationconfig)
  - [4.2. IdentifierResult](#42-identifierresult)
- [5. 유틸리티 API](#5-유틸리티-api)
  - [5.1. KeyUtil](#51-keyutil)
- [6. 에러 처리](#6-에러-처리)
  - [6.1. FormatterException](#61-formatterexception)
  - [6.2. FormatterErrorCode](#62-formattererrorcode)

<div style="page-break-after: always;"></div>

# 1. VcGenerator API

## 1.1. VcGenerator 인터페이스

### 설명

`VcGenerator`는 Verifiable Credential 생성을 위한 공통 인터페이스이다. 각 구현체는 특정 자격증명 포맷(SD-JWT, OpenDID VC 등)을 처리한다.

### 선언

```java
public interface VcGenerator {
    String generate(Map<String, Object> claims, IssuerKeyInfo keyInfo) throws FormatterException;
}
```

### 메서드

#### generate

주어진 클레임과 키 정보로 Verifiable Credential 문자열을 생성한다.

| 파라미터 | 타입                    | 설명                              | **M/O** |
| -------- | ----------------------- | --------------------------------- | ------- |
| claims   | Map\<String, Object\>  | 자격증명에 포함할 클레임          | M       |
| keyInfo  | IssuerKeyInfo          | 키 및 서명 정보 DTO               | M       |

**반환값:** `String` - 생성된 자격증명 문자열

**예외:** `FormatterException` - 자격증명 생성 실패 시

<div style="page-break-after: always;"></div>

## 1.2. OpenDidVcGenerator

### 설명

OpenDID 포맷의 Verifiable Credential을 생성한다. 클레임 맵에서 사전 포맷된 VC 문자열을 추출한다.

### 선언

```java
public class OpenDidVcGenerator implements VcGenerator
```

### generate

클레임 맵에서 `"vc"` 키의 값을 추출하여 자격증명 문자열로 반환한다.

**Claims 파라미터:**

| 키  | 타입   | 설명                               | **M/O** |
| --- | ------ | ---------------------------------- | ------- |
| vc  | String | 사전 포맷된 OpenDID VC 문자열      | M       |

**KeyInfo 파라미터:** 이 구현체에서는 사용하지 않음.

**반환값:** `String` - OpenDID VC 문자열

<div style="page-break-after: always;"></div>

## 1.3. SdJwtGenerator

### 설명

SD-JWT VC SDK를 사용하여 SD-JWT 포맷의 Verifiable Credential을 생성한다. 공개키 확인(`cnf` 클레임)을 통한 발급자 키 바인딩을 지원한다.

### 선언

```java
public class SdJwtGenerator implements VcGenerator
```

### generate

발급자 서명과 보유자 공개키 바인딩을 포함한 SD-JWT 자격증명을 생성한다.

**KeyInfo 파라미터:**

| 키                  | 타입          | 설명                                                   | **M/O** |
| ------------------- | ------------- | ------------------------------------------------------ | ------- |
| privateKey          | String        | 발급자의 Base64 인코딩된 PKCS8 개인키                  | M       |
| publicKey           | String        | 보유자의 Base64 인코딩된 압축 공개키                   | M       |
| issuerKid           | String        | 발급자 키 ID (기본값: `did:omn:issuer?versionId=1#assert`) | O       |
| issuerKeyAlgorithm  | String        | 키 알고리즘 (기본값: `Secp256r1`)                      | O       |
| credentialSchemaUrl | String        | 자격증명 스키마 URL (기본값: `https://credentials.gov.kr/identity_credential`) | O       |
| compactSigner       | CompactSigner | 커스텀 서명 구현체                                     | M       |

**반환값:** `String` - SD-JWT 자격증명 문자열

**예외:** `FormatterException` - 에러코드 `SSDKOVF01000`으로 생성 실패 시 발생

<div style="page-break-after: always;"></div>

## 1.4. SdJwtGeneratorWithDID

### 설명

X.509 인증서 체인을 지원하는 SD-JWT 포맷의 Verifiable Credential을 생성한다. 발급자 식별을 위해 `x5c` 헤더를 사용하고, X.509 인증서 또는 JWK를 통한 보유자 바인딩을 지원한다.

### 선언

```java
public class SdJwtGeneratorWithDID implements VcGenerator
```

### generate

`x5c` 헤더에 X.509 인증서 체인을 포함한 SD-JWT 자격증명을 생성한다.

**KeyInfo 파라미터:**

| 키                  | 타입                   | 설명                                                   | **M/O** |
| ------------------- | ---------------------- | ------------------------------------------------------ | ------- |
| privateKey          | String                 | 발급자의 Base64 인코딩된 PKCS8 개인키                  | M       |
| publicKey           | String                 | 보유자의 Base64 인코딩된 압축 공개키                   | M       |
| issuerKeyAlgorithm  | String                 | 키 알고리즘 (기본값: `Secp256r1`)                      | O       |
| credentialSchemaUrl | String                 | 자격증명 스키마 URL                                    | O       |
| compactSigner       | CompactSigner          | 커스텀 서명 구현체                                     | M       |
| proofJwk            | Map\<String, Object\>  | 보유자 증명의 JWK (선택, 보유자 바인딩에 사용)         | O       |

**동작 방식:**
- `proofJwk`가 제공되면 `cnf` 클레임의 보유자 바인딩에 사용된다.
- `proofJwk`가 제공되지 않으면 보유자의 X.509 인증서(`holder.crt`)를 로드하여 바인딩에 사용한다.
- 발급자 X.509 체인은 `issuer.crt`와 `intermediate.crt`에서 로드한다.

**반환값:** `String` - x5c 헤더가 포함된 SD-JWT 자격증명 문자열

**예외:** `FormatterException` - 에러코드 `SSDKOVF01000`으로 생성 실패 시 발생

## 1.5. MDocGenerator

### 설명

mDoc SDK의 `OID4VCIssuer`에 위임하여 mso_mdoc 포맷의 Verifiable Credential을 생성한다. `@VcFormat("mso_mdoc")`으로 등록된다.

### 선언

```java
@VcFormat("mso_mdoc")
public class MDocGenerator implements VcGenerator
```

### generate

`IssuerKeyInfo`의 클레임과 키 정보를 사용하여 mDoc 자격증명을 생성한다.

**Claims 파라미터:** mDoc의 elementIdentifier로 포함할 클레임.

**IssuerKeyInfo 사용 필드:**

| 필드             | 타입          | 설명                                                 | **M/O** |
| ---------------- | ------------- | ---------------------------------------------------- | ------- |
| compactSigner    | CompactSigner | 월렛/HSM 기반 서명 인터페이스                        | O       |
| privateKey       | String        | 발급자의 Base64 인코딩된 PKCS8 개인키                | O       |
| publicKey        | String        | Base64 인코딩된 압축 Holder Public Key               | M       |
| issuerKid        | String        | 발급자 키 식별자 (DID URL)                           | M       |
| x5cList          | List\<String\>| 발급자 X.509 인증서 체인 (Base64)                    | M       |
| proofJwk         | Map           | 보유자 증명의 JWK                                    | O       |
| issuerKeyAlgorithm | String      | 키 알고리즘 (예: "Secp256r1")                        | CompactSigner 사용 시 M |
| credentialSchemaUrl | String     | `org.iso.18013.5.1.mDL`, `urn.eu.europa.ec.eudi.pid.1` 등의 mDoc Credential Type | M |

**반환값:** `String` - DeviceResponse로 래핑된 Base64URL 인코딩 IssuerSigned CBOR

`compactSigner` 또는 `privateKey` 중 하나는 반드시 제공해야 한다.

## 1.6. MDocGeneratorWithDID

### 설명

COSE `kid` IssuerAuth Header를 사용하는 DID 기반 mDoc을 생성한다. `@VcFormat("mso_mdoc-did")`으로 등록되며 설정된 `CompactSigner`에 서명을 위임한다.

```java
@VcFormat("mso_mdoc-did")
public class MDocGeneratorWithDID implements VcGenerator
```

**IssuerKeyInfo 사용 필드:**

| 필드 | 타입 | 설명 | **M/O** |
|------|------|------|---------|
| compactSigner | CompactSigner | IssuerAuth에 사용하는 Wallet/HSM Signer | M |
| publicKey | String | Holder DeviceKeyInfo 및 DID 서명 정규화에 사용하는 Base64 압축 Public Key | M |
| issuerKid | String | Fragment를 포함한 Issuer DID Verification Method | M |
| issuerKeyAlgorithm | String | Issuer Signing Key 알고리즘 | M |
| credentialSchemaUrl | String | 지원되는 mDoc Credential Type | M |

**반환값:** `String` - DID 기반 mDoc Credential

**예외:** 생성 실패 시 `SSDKOVF01000`의 `FormatterException`이 발생한다.

<div style="page-break-after: always;"></div>

# 2. VPTokenVerifier API

## 2.1. VPTokenVerifier 인터페이스

### 설명

`VPTokenVerifier`는 OID4VP 흐름에서 VP Token을 검증하기 위한 공통 인터페이스이다. 구현체는 특정 자격증명 포맷(SD-JWT, OpenDID VP, mDoc 등)을 처리한다.

### 선언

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

### 설명

서명 검증과 프레젠테이션 바인딩 확인을 포함한 완전한 OID4VP VP Token 검증을 수행한다.

### 선언

```java
boolean verifyVerifiablePresentation(String credential, VerificationConfig verificationConfig) throws FormatterException;
```

### 파라미터

| 파라미터           | 타입               | 설명                                    | **M/O** |
| ------------------ | ------------------ | --------------------------------------- | ------- |
| credential         | String             | 검증할 VP Token(자격증명) 문자열        | M       |
| verificationConfig | VerificationConfig | 키와 기대값이 포함된 검증 설정          | M       |

### 반환값

| 타입    | 설명                                   |
| ------- | -------------------------------------- |
| boolean | 자격증명이 유효하면 `true`             |

### 예외

| 예외               | 에러코드   | 설명                                |
| ------------------ | ---------- | ----------------------------------- |
| FormatterException | SSDKOVF02004 | VP 검증 실패                        |

## 2.3. supports

### 설명

이 검증기 구현체가 주어진 자격증명 포맷을 처리할 수 있는지 확인한다.

```java
boolean supports(String credential);
```

## 2.4. getFormat

### 설명

이 검증기 구현체의 포맷 타입 문자열을 반환한다.

```java
String getFormat();
```

<div style="page-break-after: always;"></div>

## 2.5. extractIssuerIdentifier

### 설명

자격증명에서 발급자 식별자를 추출한다. 추출 우선순위:
1. JWT 헤더의 `kid` (Key ID)
2. `x5c` (X.509 인증서 체인) - 첫 번째 인증서의 SHA-256 thumbprint 반환

```java
IdentifierResult extractIssuerIdentifier(String credential) throws FormatterException;
```

| 파라미터   | 타입   | 설명              | **M/O** |
| ---------- | ------ | ----------------- | ------- |
| credential | String | 자격증명 문자열   | M       |

**반환값:** `IdentifierResult` - 타입(SD_JWT_KID, SD_JWT_X5C, LD_VC_DID, MSO_MDOC_X5C, MSO_MDOC_KID)과 값을 포함, 없으면 `null`

## 2.6. extractHolderIdentifier

### 설명

자격증명에서 보유자 식별자를 추출한다. SD-JWT의 경우 `cnf.kid` 후 `cnf.x5c`를 확인한다. RFC 9901에 따라 `cnf` 클레임은 선택적이다.

```java
IdentifierResult extractHolderIdentifier(String credential) throws FormatterException;
```

## 2.7. validatePresentationBinding

### 설명

자격증명의 프레젠테이션 바인딩이 기대값과 일치하는지 검증한다.

```java
boolean validatePresentationBinding(String credential, String expectedClientId, String expectedNonce);
```

| 파라미터         | 타입   | 설명                              | **M/O** |
| ---------------- | ------ | --------------------------------- | ------- |
| credential       | String | 자격증명 문자열                   | M       |
| expectedClientId | String | 기대 클라이언트 ID (aud/domain)   | M       |
| expectedNonce    | String | 기대 nonce (nonce/challenge)      | M       |

<div style="page-break-after: always;"></div>

## 2.8. validateSignature

### 설명

제공된 공개키를 사용하여 자격증명의 암호화 서명을 검증한다.

```java
boolean validateSignature(String credential, String issuerPublicKey, String holderPublicKey) throws FormatterException;
```

| 파라미터        | 타입   | 설명                                           | **M/O** |
| --------------- | ------ | ---------------------------------------------- | ------- |
| credential      | String | 자격증명 문자열                                | M       |
| issuerPublicKey | String | 발급자의 Base64 인코딩된 압축 공개키           | M       |
| holderPublicKey | String | 보유자의 Base64 인코딩된 압축 공개키           | O       |

## 2.9. validateSignatureWithX5c

### 설명

X.509 인증서 체인 검증을 통해 서명을 검증한다. 모든 포맷이 이 메서드를 지원하지는 않는다.

```java
boolean validateSignatureWithX5c(String credential, List<X509Certificate> trustedRoots) throws FormatterException;
```

| 파라미터     | 타입                      | 설명                                    | **M/O** |
| ------------ | ------------------------- | --------------------------------------- | ------- |
| credential   | String                    | 자격증명 문자열                         | M       |
| trustedRoots | List\<X509Certificate\>   | 체인 검증을 위한 신뢰 루트 인증서       | M       |

**예외:** `FormatterException` - 에러코드 `SSDKOVF02005`로 해당 포맷에서 X.509 검증 미지원 시

## 2.10. extractBoundClientId

### 설명

자격증명에서 바인딩된 클라이언트 ID를 추출한다 (KB-JWT의 `aud`, VP proof의 `domain` 등).

```java
String extractBoundClientId(String credential);
```

## 2.11. extractBoundNonce

### 설명

자격증명에서 바인딩된 nonce를 추출한다 (KB-JWT의 `nonce`, VP proof의 `challenge` 등).

```java
String extractBoundNonce(String credential);
```

<div style="page-break-after: always;"></div>

# 3. VPTokenVerifier 구현체

## 3.1. SDJWTVPVerifier

### 설명

RFC 9901에 따라 선택적 Key Binding을 지원하는 SD-JWT 포맷 자격증명을 검증한다. Spring `@Component`로 등록된다.

**지원 포맷:** `dc+sd-jwt`, `vc+sd-jwt`, `sd-jwt`

**포맷 감지:** `~` 구분자와 SD-JWT 타입 지시자를 확인한다.

**주요 기능:**
- 발급자 JWT 서명 검증
- 선택적 Key Binding JWT 검증
- JWT 헤더(`kid`, `x5c`) 및 페이로드(`cnf`)에서 식별자 추출
- X.509 인증서 체인 검증 지원

## 3.2. OpenDIDVPVerifier

### 설명

OpenDID JSON-LD 기반 Verifiable Presentation을 검증한다. Spring `@Component`로 등록된다.

**포맷 감지:** W3C 스타일 VP를 나타내는 `@context`와 `type` 필드를 확인한다.

**주요 기능:**
- VP proof 서명 검증
- VC proof 서명 검증
- DID 기반 식별자 추출
- 프레젠테이션 바인딩을 위한 domain, challenge 검증

**제한사항:**
- `validateSignatureWithX5c()`는 지원되지 않음 (에러코드 `SSDKOVF02005`의 `FormatterException` 발생)

## 3.3. MDocVPVerifier

### 설명

ISO 18013-5 mso_mdoc (mdoc/mDL) 자격증명을 검증한다. did-mso-mdoc-sdk-server의 SDK 클래스에 핵심 검증 및 파싱을 위임한다. Spring `@Component`로 등록된다.

**지원 포맷:** `mso_mdoc`

**포맷 감지:** Base64를 디코딩하여 CBOR DeviceResponse 구조(tag 24, "documents" 또는 "version" 키)를 확인한다.

**주요 기능:**
- x5chain SHA-256 thumbprint를 통한 발급자 식별자 추출. DID 기반 mso_mdoc은 Issuer kid(COSE 헤더 label 4)로 추출하며, kid가 있으면 우선하고 타입은 `MSO_MDOC_KID`
- deviceKey COSE_Key SHA-256 thumbprint를 통한 보유자 식별자 추출
- DeviceAuth 프레젠테이션 바인딩 검증 (`responseUri` 파라미터 필요). DID 기반 mso_mdoc은 x5chain이 없으므로 DeviceAuth만 검증
- `validateSignatureWithX5c()`를 통한 X.509 인증서 체인 서명 검증
- kid로 조회한 Issuer 공개키를 사용하는 `validateSignature()`로 DID 기반 서명 검증 (IssuerAuth 서명과 IssuerSignedItem digest). `holderPublicKey`는 사용하지 않음

**제한사항:**
- `verifyVerifiablePresentation()`은 지원되지 않음 (x5c 기반 검증 필요)
- `extractBoundClientId()`와 `extractBoundNonce()`는 항상 null을 반환

**추가 메서드:**

```java
public boolean validatePresentationBinding(String credential, String expectedClientId, String expectedNonce, String responseUri)
```

| 파라미터     | 타입   | 설명                                          | **M/O** |
| ------------ | ------ | --------------------------------------------- | ------- |
| credential   | String | Base64URL 인코딩된 mDoc DeviceResponse         | M       |
| expectedClientId | String | 기대 검증자 클라이언트 ID                 | M       |
| expectedNonce | String | 기대 nonce                                    | M       |
| responseUri  | String | SessionTranscript를 위한 검증자의 response URI | M       |

이 4-파라미터 오버로드는 OID4VP SessionTranscript에 responseUri가 포함되기 때문에 mDoc에 필요하다.

```java
public boolean validatePresentationBinding(String credential, String expectedClientId, String expectedNonce, String responseUri, byte[] jwkThumbprint)
```

| 파라미터     | 타입   | 설명                                          | **M/O** |
| ------------ | ------ | --------------------------------------------- | ------- |
| credential   | String | Base64URL 인코딩된 mDoc DeviceResponse         | M       |
| expectedClientId | String | 기대 검증자 클라이언트 ID                 | M       |
| expectedNonce | String | 기대 nonce                                    | M       |
| responseUri  | String | SessionTranscript를 위한 검증자의 response URI | M       |
| jwkThumbprint | byte[] | 검증자 응답 암호화 공개키의 SHA-256 JWK Thumbprint (RFC 7638) | O |

Authorization Response가 암호화된 경우(예: `direct_post.jwt`) 이 오버로드를 사용한다. Wallet이 thumbprint를 OpenID4VPHandoverInfo에 넣으므로 값이 없거나 다르면 DeviceAuth 검증이 실패한다. 평문 응답이면 `null`을 전달하며, 4-파라미터 오버로드와 같다.

<div style="page-break-after: always;"></div>

# 4. 데이터 모델

## 4.1. VerificationConfig

### 설명

VP Token 검증을 위한 설정 객체. Builder 패턴으로 생성한다.

### 선언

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

### 속성

| 이름            | 타입   | 설명                                                           | **M/O** |
| --------------- | ------ | -------------------------------------------------------------- | ------- |
| issuerPublicKey | String | Base64 인코딩된 발급자 압축 공개키                             | M       |
| holderPublicKey | String | Base64 인코딩된 보유자 압축 공개키 (null이면 cnf.jwk에서 자동 추출) | O       |
| clientId        | String | OID4VP 사양에 따른 검증자의 client_id (KB-JWT의 `aud`로 사용)  | M       |
| nonce           | String | 기대 nonce 값                                                  | M       |

### 사용 예시

```java
VerificationConfig config = VerificationConfig.builder()
    .issuerPublicKey("Base64인코딩된압축키...")
    .holderPublicKey("Base64인코딩된압축키...")
    .clientId("https://verifier.example.com")
    .nonce("random-nonce-value")
    .build();
```

<div style="page-break-after: always;"></div>

## 4.2. IdentifierResult

### 설명

식별자 추출 결과를 타입 정보와 함께 보유하는 객체.

### 선언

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

### 속성

| 이름  | 타입                  | 설명                                          |
| ----- | --------------------- | --------------------------------------------- |
| type  | IdentifierResult.Type | 식별자 타입 (SD_JWT_KID, SD_JWT_X5C, LD_VC_DID, MSO_MDOC_X5C, MSO_MDOC_KID) |
| value | String                | 실제 식별자 값                                |

<div style="page-break-after: always;"></div>

# 5. 유틸리티 API

## 5.1. KeyUtil

### 설명

암호화 키 작업을 위한 유틸리티 클래스. Secp256r1 (P-256) 타원 곡선을 사용한다.

### 메서드

#### getPrivateKeyObject

PKCS8 인코딩된 바이트로부터 EC `PrivateKey` 객체를 생성한다.

```java
public static PrivateKey getPrivateKeyObject(byte[] key)
```

| 파라미터 | 타입   | 설명                    | **M/O** |
| -------- | ------ | ----------------------- | ------- |
| key      | byte[] | PKCS8 인코딩된 개인키   | M       |

#### getPublicKeyObject

X509 인코딩된 바이트로부터 EC `PublicKey` 객체를 생성한다.

```java
public static PublicKey getPublicKeyObject(byte[] publicKeyBytes)
```

| 파라미터       | 타입   | 설명                    | **M/O** |
| -------------- | ------ | ----------------------- | ------- |
| publicKeyBytes | byte[] | X509 인코딩된 공개키    | M       |

JWK 오버로드는 EC proof JWK에서 P-256 공개키를 직접 생성한다. Map에는
`kty=EC`, `crv=P-256`, Base64url 인코딩된 `x`, `y` 좌표가 필요하며,
지원하지 않는 Curve 또는 불완전한 JWK는 거부된다.

```java
public static PublicKey getPublicKeyObject(Map<String, Object> jwk)
```

| 파라미터 | 타입                | 설명                         | **M/O** |
| -------- | ------------------- | ---------------------------- | ------- |
| jwk      | Map<String, Object> | Holder proof JWK (EC, P-256) | M       |

#### unCompressPublicKey

압축된 EC 공개키(Secp256r1)를 비압축한다.

```java
public static byte[] unCompressPublicKey(byte[] compressedPublicKey)
```

| 파라미터            | 타입   | 설명                      | **M/O** |
| ------------------- | ------ | ------------------------- | ------- |
| compressedPublicKey | byte[] | 33바이트 압축 공개키      | M       |

**반환값:** X509 인코딩된 비압축 공개키 바이트

#### calculateX5tS256

X.509 인증서의 SHA-256 thumbprint를 계산한다.

```java
public static String calculateX5tS256(String base64Cert)
```

| 파라미터   | 타입   | 설명                                    | **M/O** |
| ---------- | ------ | --------------------------------------- | ------- |
| base64Cert | String | Base64 인코딩된 DER 인증서 (x5c에서)   | M       |

**반환값:** Base64url 인코딩된 SHA-256 thumbprint

<div style="page-break-after: always;"></div>

# 6. 에러 처리

## 6.1. FormatterException

### 설명

OID4VC Formatter SDK의 기본 체크 예외. 전체 에러코드 참조는 [OID4VCFormatterSDKError.md](OID4VCFormatterSDKError.md)를 참조한다.

## 6.2. FormatterErrorCode

### 설명

모든 에러코드를 정의하는 Enum. 상세 내용은 [OID4VCFormatterSDKError.md](OID4VCFormatterSDKError.md)를 참조한다.

| 카테고리            | 코드 범위    | 설명                         |
| ------------------- | ------------ | ---------------------------- |
| VC 생성             | SSDKOVF01xxx   | VC 생성 관련 에러            |
| VP Token 처리       | SSDKOVF02xxx   | VP 검증 관련 에러            |
| 암호화 / 키         | SSDKOVF03xxx   | 암호화 작업 관련 에러        |
| 일반                | SSDKOVF99xxx   | 일반 에러                    |
