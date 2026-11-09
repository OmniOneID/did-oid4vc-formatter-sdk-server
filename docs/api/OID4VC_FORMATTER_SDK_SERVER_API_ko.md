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
- 일자: 2026-11-09
- 버전: v3.0.0

| 버전     | 일자         | 변경 내용                 |
|--------|------------| ------------------------ |
| v1.0.0 | 2026-02-13 | 초안 작성                |
| v1.0.0 | 2026-06-19 | SDK v3.0.0의 DID 기반 mDoc Generator 추가 |
| v1.0.0 | 2026-10-27 | DID 기반(kid) mso_mdoc 검증 및 암호화 응답용 DeviceAuth 바인딩 추가 |
| v3.0.0 | 2026-11-03 | 문서 버전을 SDK 버전에 맞춤 |
| v3.0.0 | 2026-11-09 | 공개 API 전체 문서화, 시그니처 정정 |

<div style="page-break-after: always;"></div>

# 목차

- [1. VcGenerator API](#1-vcgenerator-api)
  - [1.1. VcGenerator 인터페이스](#11-vcgenerator-인터페이스)
  - [1.2. OpenDidVcGenerator](#12-opendidvcgenerator)
  - [1.3. SdJwtGenerator](#13-sdjwtgenerator)
  - [1.4. SdJwtGeneratorWithDID](#14-sdjwtgeneratorwithdid)
  - [1.5. MDocGenerator](#15-mdocgenerator)
  - [1.6. MDocGeneratorWithDID](#16-mdocgeneratorwithdid)
  - [1.7. CompactSigner](#17-compactsigner)
  - [1.8. VcFormat](#18-vcformat)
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
  - [4.3. IssuerKeyInfo](#43-issuerkeyinfo)
  - [4.4. CredentialStatusInfo](#44-credentialstatusinfo)
- [5. 유틸리티 API](#5-유틸리티-api)
  - [5.1. KeyUtil](#51-keyutil)
- [6. 에러 처리](#6-에러-처리)
  - [6.1. FormatterException](#61-formatterexception)
  - [6.2. FormatterErrorCode](#62-formattererrorcode)
- [7. 보조 유틸리티](#7-보조-유틸리티)
  - [7.1. SignatureUtil](#71-signatureutil)

<div style="page-break-after: always;"></div>

# 1. VcGenerator API

## 1.1. VcGenerator 인터페이스

### 설명

`VcGenerator`는 Verifiable Credential 생성을 위한 공통 인터페이스이다. 각 구현체는 특정 자격증명 포맷(SD-JWT, OpenDID VC 등)을 처리하며 `@VcFormat` 어노테이션으로 등록된다(1.8 참조).

### 선언

```java
public interface VcGenerator {
    String generate(Map<String, Object> claims, IssuerKeyInfo keyInfo) throws FormatterException;
    default String generate(Map<String, Object> claims, IssuerKeyInfo keyInfo, CredentialStatusInfo status) throws FormatterException;
}
```

### 메서드

#### generate

주어진 클레임과 키 정보로 Verifiable Credential 문자열을 생성한다.

| 파라미터 | 타입                    | 설명                              | **M/O** |
| -------- | ----------------------- | --------------------------------- | ------- |
| claims   | Map\<String, Object\>  | 자격증명에 포함할 클레임          | M       |
| keyInfo  | IssuerKeyInfo          | 키 및 서명 정보 DTO (4.3 참조)    | M       |

**반환값:** `String` - 생성된 자격증명 문자열

**예외:** `FormatterException` - 자격증명 생성 실패 시

#### generate (상태 정보 포함)

발급자가 서명한 상태 목록(status list) 참조를 함께 담은 자격증명을 생성한다. 기본 메서드는 `SSDKOVF01000`("Credential status is not supported by this format")의 `FormatterException`을 던진다. `SdJwtGenerator`, `SdJwtGeneratorWithDID`, `MDocGenerator`, `MDocGeneratorWithDID`는 이 메서드를 재정의하고, `OpenDidVcGenerator`는 재정의하지 않는다.

| 파라미터 | 타입                    | 설명                              | **M/O** |
| -------- | ----------------------- | --------------------------------- | ------- |
| claims   | Map\<String, Object\>  | 자격증명에 포함할 클레임          | M       |
| keyInfo  | IssuerKeyInfo          | 키 및 서명 정보 DTO (4.3 참조)    | M       |
| status   | CredentialStatusInfo   | 상태 목록 URI와 인덱스 (4.4 참조). null 불가. 재정의한 Generator는 생성 전에 `status.asStatusClaim()`을 호출하므로 `null`이면 `NullPointerException`이 발생한다 | M       |

재정의한 Generator는 `{"status": {"status_list": {"uri": ..., "idx": ...}}}`를 추가한다. SD-JWT Generator는 선택적 공개 대상이 아닌 클레임으로 발급자 JWT에 넣고, mso_mdoc Generator는 Mobile Security Object에 넣으므로 IssuerAuth 서명 범위에 포함된다.

**반환값:** `String` - 생성된 자격증명 문자열

**예외:** `FormatterException` - 포맷이 상태 정보를 지원하지 않거나 생성에 실패하면 에러코드 `SSDKOVF01000`으로 발생

<div style="page-break-after: always;"></div>

## 1.2. OpenDidVcGenerator

### 설명

OpenDID 포맷의 Verifiable Credential을 생성한다. 클레임 맵에서 사전 포맷된 VC 문자열을 추출한다. `OpenDidVcGenerator`는 `VcGenerator`를 구현한다. 1.1 참조. 상태 정보 오버로드를 재정의하지 않으므로 호출하면 `SSDKOVF01000`이 발생한다.

### 선언

```java
@VcFormat("open-did-vc")
public class OpenDidVcGenerator implements VcGenerator
```

### generate

클레임 맵에서 `"vc"` 키의 값을 추출하여 자격증명 문자열로 반환한다. 서명이나 검증은 하지 않는다.

**Claims 파라미터:**

| 키  | 타입   | 설명                               | **M/O** |
| --- | ------ | ---------------------------------- | ------- |
| vc  | String | 사전 포맷된 OpenDID VC 문자열      | M       |

**KeyInfo 파라미터:** 이 구현체에서는 사용하지 않음.

**반환값:** `String` - OpenDID VC 문자열. `vc`가 없으면 `null`. 문자열이 아닌 값이면 `ClassCastException`이 발생한다.

<div style="page-break-after: always;"></div>

## 1.3. SdJwtGenerator

### 설명

SD-JWT VC SDK를 사용하여 SD-JWT 포맷의 Verifiable Credential을 생성한다. 발급자 JWT의 `x5c` 헤더에 발급자 X.509 인증서 체인을 넣고, `cnf.jwk` 클레임으로 보유자 키를 바인딩한다. 서명은 `CompactSigner`에 위임한다. `SdJwtGenerator`는 `VcGenerator`를 구현하며 두 `generate` 오버로드를 모두 재정의한다. 1.1 참조.

### 선언

```java
@VcFormat("dc+sd-jwt")
public class SdJwtGenerator implements VcGenerator
```

### generate

발급자 서명과 보유자 공개키 바인딩을 포함한 SD-JWT 자격증명을 생성한다. 헤더에는 `typ` `dc+sd-jwt`와 `x5c`가, 페이로드에는 `iss`, `iat`, `exp`(발급 후 365일), `vct`, `cnf`가 들어간다. `iss` 클레임은 이 Generator에 고정된 값 `https://opendid-issuer.dev`이다.

**Claims 파라미터:** SD-JWT 페이로드에 포함할 클레임. 모든 항목이 선택적 공개 클레임이 된다.

**KeyInfo 파라미터:**

| 키                  | 타입          | 설명                                                   | **M/O** |
| ------------------- | ------------- | ------------------------------------------------------ | ------- |
| compactSigner       | CompactSigner | JWS 서명 입력의 SHA-256 해시에 서명한다. 키 ID는 항상 `assert`로 호출된다 | M       |
| issuerKeyAlgorithm  | String        | 서명 키 알고리즘. `Secp256r1`, `P-256`, `ES256`, `EC`는 `ES256`, `Secp256k1`, `ES256K`는 `ES256K`를 선택한다. 기본값 없음 | M       |
| credentialSchemaUrl | String        | `vct` 클레임 값                                        | M       |
| x5cList             | List\<String\> | `x5c` 헤더에 넣을 발급자 X.509 체인 (Base64 DER, 리프 먼저). null이거나 비어 있으면 작업 디렉터리의 `issuer.crt`, `intermediate.crt`를 읽는다 (getX5cHeader 참조) | O       |
| proofJwk            | Map\<String, Object\> | 증명(proof)의 보유자 JWK. `cnf.jwk`에 들어간다. `kty` 필수 | O       |
| holderX5c           | List\<String\> | `proofJwk`가 null일 때 사용하는 보유자 X.509 체인. 첫 번째 인증서의 키를 체인과 함께 `cnf.jwk`에 넣는다. null이거나 비어 있으면 작업 디렉터리의 `holder.crt`를 읽는다 (getHolderX5cHeader 참조) | O       |

`privateKey`, `publicKey`, `issuerKid`는 이 Generator에서 사용하지 않는다.

**반환값:** `String` - 직렬화된 SD-JWT 자격증명 문자열

**예외:** `FormatterException` - 인증서 파일 누락, Signer 오류를 포함해 생성 실패 시 에러코드 `SSDKOVF01000`으로 발생

### getX5cHeader

프로세스 작업 디렉터리에서 PEM 파일 `issuer.crt`, `intermediate.crt`를 읽어 Base64 DER 본문을 이 순서로 반환한다. `generate`는 `x5cList`가 비어 있을 때 이 메서드를 호출한다.

```java
public List<String> getX5cHeader() throws Exception
```

**반환값:** `List<String>` - 발급자 인증서, 중간 인증서 순서의 목록

**예외:** `Exception` - 파일을 읽지 못한 경우 (예: `NoSuchFileException`)

### getHolderX5cHeader

프로세스 작업 디렉터리에서 PEM 파일 `holder.crt`를 읽어 Base64 DER 본문을 반환한다. `generate`는 `proofJwk`와 `holderX5c`가 모두 비어 있을 때 이 메서드를 호출한다.

```java
public List<String> getHolderX5cHeader() throws Exception
```

**반환값:** `List<String>` - 보유자 인증서 하나를 담은 목록

**예외:** `Exception` - 파일을 읽지 못한 경우

<div style="page-break-after: always;"></div>

## 1.4. SdJwtGeneratorWithDID

### 설명

X.509 인증서 체인 대신 `kid` 헤더의 DID URL로 발급자를 식별하는 SD-JWT 포맷의 Verifiable Credential을 생성한다. 보유자 키는 `cnf.jwk`로 바인딩한다. `SdJwtGeneratorWithDID`는 `VcGenerator`를 구현하며 두 `generate` 오버로드를 모두 재정의한다. 1.1 참조.

### 선언

```java
@VcFormat("dc+sd-jwt-did")
public class SdJwtGeneratorWithDID implements VcGenerator
```

### generate

헤더에 `kid` = `issuerKid`, `typ` `dc+sd-jwt-did`를 넣은 SD-JWT 자격증명을 생성한다.

**Claims 파라미터:** SD-JWT 페이로드에 포함할 클레임. 모든 항목이 선택적 공개 클레임이 된다.

**KeyInfo 파라미터:**

| 키                  | 타입                   | 설명                                                   | **M/O** |
| ------------------- | ---------------------- | ------------------------------------------------------ | ------- |
| compactSigner       | CompactSigner          | JWS 서명 입력의 SHA-256 해시에 서명한다. `issuerKid`의 fragment(`#` 뒤 부분)를 키 ID로 호출된다 | M       |
| issuerKid           | String                 | 키 fragment를 포함한 발급자 DID URL (예: `did:omn:issuer?versionId=1#assert`) | M       |
| issuerKeyAlgorithm  | String                 | 서명 키 알고리즘. 1.3과 같은 값을 사용한다             | M       |
| credentialSchemaUrl | String                 | `vct` 클레임 값                                        | M       |
| proofJwk            | Map\<String, Object\>  | 보유자 EC P-256 JWK (`kty`=`EC`, `crv`=`P-256`, `x`, `y`). `cnf.jwk`에 들어간다 | M       |
| publicKey           | String                 | 발급자 DID 공개키. 비어 있으면 안 되지만 SD-JWT SDK가 그 외에는 사용하지 않는다 | M       |

**동작 방식:**
- `iss` 클레임은 `issuerKid`에서 query와 fragment를 뺀 DID이다.
- `iat`와 `exp`(발급 후 365일)를 추가한다.
- `privateKey`, `x5cList`, `holderX5c`는 사용하지 않는다.

**반환값:** `String` - `kid` 헤더가 포함된 SD-JWT 자격증명 문자열

**예외:** `FormatterException` - `#`이 없는 `issuerKid`나 지원하지 않는 JWK를 포함해 생성 실패 시 에러코드 `SSDKOVF01000`으로 발생

## 1.5. MDocGenerator

### 설명

mDoc SDK의 `OID4VCIssuer`에 위임하여 mso_mdoc 포맷의 Verifiable Credential을 생성한다. `@VcFormat("mso_mdoc")`으로 등록된다. IssuerAuth는 COSE `x5chain` 헤더(label 33)에 발급자 X.509 체인을 담는다. `MDocGenerator`는 `VcGenerator`를 구현하며 두 `generate` 오버로드를 모두 재정의한다. 1.1 참조.

### 선언

```java
@VcFormat("mso_mdoc")
public class MDocGenerator implements VcGenerator
```

### generate

`IssuerKeyInfo`의 클레임과 키 정보를 사용하여 mDoc 자격증명을 생성한다. `compactSigner`가 있으면 그것을, 없으면 `privateKey`를 사용한다.

**Claims 파라미터:** mDoc의 elementIdentifier로 포함할 클레임. `birth_date`, `expiry_date`는 full-date(CBOR tag 1004), `issue_date`는 tdate(tag 0)로 태그되며 중첩 Map과 List를 지원한다. MSO 유효 기간은 발급 후 365일이다.

**IssuerKeyInfo 사용 필드:**

| 필드             | 타입          | 설명                                                 | **M/O** |
| ---------------- | ------------- | ---------------------------------------------------- | ------- |
| compactSigner    | CompactSigner | 월렛/HSM 기반 서명 인터페이스. `issuerKid`의 fragment를 키 ID로, COSE Sig_structure의 SHA-256 해시를 입력으로 호출된다 | O       |
| privateKey       | String        | 발급자의 Base64 인코딩된 PKCS8 EC 개인키. `compactSigner`가 null일 때만 사용 | O       |
| publicKey        | String        | Base64 인코딩된 압축 P-256 Holder Public Key. `proofJwk`가 null이면 DeviceKeyInfo에 사용한다. 호출할 때마다 디코딩하므로 `proofJwk`가 있어도 올바른 값이어야 한다 | M       |
| issuerKid        | String        | `compactSigner` 사용 시 `#` fragment가 있는 발급자 DID URL. `privateKey` 사용 시 비어 있지 않은 임의의 발급자 식별자 | M       |
| x5cList          | List\<String\>| 발급자 X.509 인증서 체인 (Base64 DER, 리프 먼저)     | M       |
| proofJwk         | Map\<String, Object\> | 증명의 보유자 JWK (`kty`=`EC`, `x`, `y`, 선택 `crv` P-256/P-384/P-521, 기본 P-256). `publicKey`보다 우선 | O       |
| issuerKeyAlgorithm | String      | `compactSigner` 사용 시 비어 있으면 안 된다. IssuerAuth는 항상 ES256(COSE alg -7)을 사용 | CompactSigner 사용 시 M |
| credentialSchemaUrl | String     | mDoc docType. `eu.europa.ec.eudi.pid.1`, `org.iso.18013.5.1.mDL`은 각각 네임스페이스 `eu.europa.ec.eudi.pid.1`, `org.iso.18013.5.1`을 사용하고, 그 밖의 값은 docType과 네임스페이스에 그대로 쓰인다 | M |

**반환값:** `String` - `issuerAuth`와 `nameSpaces`를 담은 Base64URL(패딩 없음) 인코딩 IssuerSigned CBOR. DeviceResponse로 감싸지 않으며, DeviceResponse는 제출 시점에 Holder가 만든다.

`compactSigner` 또는 `privateKey` 중 하나는 반드시 제공해야 한다.

**예외:** `FormatterException` - 두 서명 수단이 모두 없는 경우를 포함해 생성 실패 시 에러코드 `SSDKOVF01000`으로 발생

## 1.6. MDocGeneratorWithDID

### 설명

`x5chain` 대신 COSE `kid` IssuerAuth Header(label 4)를 사용하는 DID 기반 mDoc을 생성한다. `@VcFormat("mso_mdoc-did")`으로 등록되며 설정된 `CompactSigner`에 서명을 위임한다. `MDocGeneratorWithDID`는 `VcGenerator`를 구현하며 두 `generate` 오버로드를 모두 재정의한다. 1.1 참조. 클레임 인코딩은 1.5와 같다.

### 선언

```java
@VcFormat("mso_mdoc-did")
public class MDocGeneratorWithDID implements VcGenerator
```

**IssuerKeyInfo 사용 필드:**

| 필드 | 타입 | 설명 | **M/O** |
|------|------|------|---------|
| compactSigner | CompactSigner | IssuerAuth에 사용하는 Wallet/HSM Signer. `issuerKid`의 fragment를 키 ID로 호출된다 | M |
| publicKey | String | 발급자 DID 공개키 (Base64 또는 Base64URL, 압축/비압축 P-256 point 또는 X.509 SubjectPublicKeyInfo). Signer 출력을 raw R‖S로 정규화하는 데 사용 | M |
| issuerKid | String | Fragment를 포함한 Issuer DID Verification Method. COSE `kid` 헤더에 들어간다 | M |
| issuerKeyAlgorithm | String | Issuer Signing Key 알고리즘. 비어 있으면 안 되며 IssuerAuth는 항상 ES256을 사용 | M |
| credentialSchemaUrl | String | mDoc docType. 네임스페이스 매핑은 1.5와 같다 | M |
| proofJwk | Map\<String, Object\> | DeviceKeyInfo에 사용하는 보유자 EC P-256 JWK (`kty`=`EC`, `crv`=`P-256`, `x`, `y`) | M |

**반환값:** `String` - DID 기반 mDoc Credential (Base64URL IssuerSigned CBOR)

**예외:** 생성 실패 시 `SSDKOVF01000`의 `FormatterException`이 발생한다.

<div style="page-break-after: always;"></div>

## 1.7. CompactSigner

### 설명

`CompactSigner`는 Generator가 개인키 대신 사용하는 서명 콜백이다. 발급자 키를 월렛이나 HSM 안에 둘 수 있다. Generator는 이를 SD-JWT SDK와 mDoc SDK의 Signer 인터페이스에 맞춰 연결한다.

### 선언

```java
@FunctionalInterface
public interface CompactSigner {
    byte[] sign(String keyId, byte[] hash) throws Exception;
}
```

### 메서드

#### sign

`keyId`로 식별되는 키로 SHA-256 해시에 서명한다.

| 파라미터 | 타입   | 설명                              | **M/O** |
| -------- | ------ | --------------------------------- | ------- |
| keyId    | String | 키 ID. `SdJwtGenerator`는 `assert`를, 나머지 Generator는 `issuerKid`의 fragment를 전달한다 | M       |
| hash     | byte[] | JWS 서명 입력(SD-JWT) 또는 COSE Sig_structure(mso_mdoc)의 SHA-256 해시 | M       |

**반환값:** `byte[]` - ECDSA 서명. raw R‖S(64바이트)를 권장한다. SD-JWT Generator는 DER, 앞 바이트가 `0x1F` 또는 `0x20`인 65바이트 값도 받는다. mso_mdoc Generator는 DER, 앞이나 뒤에 recovery 바이트가 붙은 65바이트 값, R/S 순서가 바뀐 값도 받는다.

**예외:** `Exception` - 어떤 예외든 Generator가 `SSDKOVF01000`의 `FormatterException`으로 감싼다

### 사용 예시

```java
CompactSigner signer = (keyId, hash) -> {
    byte[] signature = ...; // keyId에 해당하는 월렛/HSM 키로 hash에 서명
    return signature;
};

IssuerKeyInfo keyInfo = new IssuerKeyInfo();
keyInfo.setCompactSigner(signer);
```

## 1.8. VcFormat

### 설명

`VcGenerator`가 생성하는 자격증명 포맷을 선언하는 어노테이션이다. Spring `@Component`가 메타 어노테이션으로 붙어 있어, 패키지가 component scan 대상이면 어노테이션을 붙인 Generator가 Spring Bean이 된다. OID4VCI SDK의 Generator 레지스트리 같은 사용처는 `value()`를 읽어 요청 포맷에 맞는 Generator를 고른다.

### 선언

```java
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Component
public @interface VcFormat {
    String value();
}
```

### 속성

| 이름  | 타입   | 설명                                                | **M/O** |
| ----- | ------ | --------------------------------------------------- | ------- |
| value | String | 포맷 식별자                                         | M       |

이 SDK의 Generator는 다음 값을 사용한다.

| 포맷            | Generator             |
| --------------- | --------------------- |
| `open-did-vc`   | OpenDidVcGenerator    |
| `dc+sd-jwt`     | SdJwtGenerator        |
| `dc+sd-jwt-did` | SdJwtGeneratorWithDID |
| `mso_mdoc`      | MDocGenerator         |
| `mso_mdoc-did`  | MDocGeneratorWithDID  |

<div style="page-break-after: always;"></div>

# 2. VPTokenVerifier API

## 2.1. VPTokenVerifier 인터페이스

### 설명

`VPTokenVerifier`는 OID4VP 흐름에서 VP Token을 검증하기 위한 공통 인터페이스이다. 구현체는 특정 자격증명 포맷(SD-JWT, OpenDID VP, mDoc 등)을 처리한다. 구현체별 동작은 3장에 있다.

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

<div style="page-break-after: always;"></div>

## 2.3. supports

### 설명

이 검증기 구현체가 주어진 자격증명 포맷을 처리할 수 있는지 확인한다.

### 선언

```java
boolean supports(String credential);
```

### 파라미터

| 파라미터   | 타입   | 설명                      | **M/O** |
| ---------- | ------ | ------------------------- | ------- |
| credential | String | 확인할 자격증명 문자열    | M       |

### 반환값

| 타입    | 설명                                                     |
| ------- | -------------------------------------------------------- |
| boolean | 이 검증기가 해당 포맷을 지원하면 `true`. null이거나 빈 입력이면 `false` |

## 2.4. getFormat

### 설명

이 검증기 구현체의 포맷 타입 문자열을 반환한다.

### 선언

```java
String getFormat();
```

### 반환값

| 타입   | 설명                                                         |
| ------ | ------------------------------------------------------------ |
| String | 포맷 식별자 (예: `"dc+sd-jwt"`, `"opendid_vc"`, `"mso_mdoc"`) |

<div style="page-break-after: always;"></div>

## 2.5. extractIssuerIdentifier

### 설명

자격증명에서 발급자 식별자를 추출한다. 추출 규칙은 포맷마다 다르다(3장 참조). SD-JWT의 우선순위는 다음과 같다.
1. JWT 헤더의 `kid` (Key ID)
2. `x5c` (X.509 인증서 체인) - 첫 번째 인증서의 SHA-256 thumbprint 반환

### 선언

```java
IdentifierResult extractIssuerIdentifier(String credential) throws FormatterException;
```

### 파라미터

| 파라미터   | 타입   | 설명              | **M/O** |
| ---------- | ------ | ----------------- | ------- |
| credential | String | 자격증명 문자열   | M       |

### 반환값

| 타입             | 설명                                                       |
| ---------------- | ---------------------------------------------------------- |
| IdentifierResult | 타입(SD_JWT_KID, SD_JWT_X5C, LD_VC_DID, MSO_MDOC_X5C, MSO_MDOC_KID)과 값을 포함, 없으면 `null` |

## 2.6. extractHolderIdentifier

### 설명

자격증명에서 보유자 식별자를 추출한다. SD-JWT의 경우 `cnf.kid` 후 `cnf.x5c`를 확인한다. RFC 9901에 따라 `cnf` 클레임은 선택적이다.

### 선언

```java
IdentifierResult extractHolderIdentifier(String credential) throws FormatterException;
```

### 파라미터

| 파라미터   | 타입   | 설명              | **M/O** |
| ---------- | ------ | ----------------- | ------- |
| credential | String | 자격증명 문자열   | M       |

### 반환값

| 타입             | 설명                                                       |
| ---------------- | ---------------------------------------------------------- |
| IdentifierResult | 타입과 값을 포함, cnf가 없으면 `null`                      |

<div style="page-break-after: always;"></div>

## 2.7. validatePresentationBinding

### 설명

자격증명의 프레젠테이션 바인딩이 기대값과 일치하는지 검증한다. SD-JWT는 Key Binding JWT의 `aud`, `nonce`를, W3C VC/VP는 VP proof의 `domain`, `challenge`를 검증한다. mso_mdoc은 3.3의 `responseUri` 오버로드를 사용한다.

### 선언

```java
boolean validatePresentationBinding(String credential, String expectedClientId, String expectedNonce);
```

### 파라미터

| 파라미터         | 타입   | 설명                              | **M/O** |
| ---------------- | ------ | --------------------------------- | ------- |
| credential       | String | 자격증명 문자열                   | M       |
| expectedClientId | String | 기대 클라이언트 ID (aud/domain)   | M       |
| expectedNonce    | String | 기대 nonce (nonce/challenge)      | M       |

### 반환값

| 타입    | 설명                                           |
| ------- | ---------------------------------------------- |
| boolean | 두 값이 모두 일치하면 `true`, 아니면 `false`   |

## 2.8. validateSignature

### 설명

제공된 공개키를 사용하여 자격증명의 암호화 서명을 검증한다. 프레젠테이션 바인딩은 확인하지 않는다.

### 선언

```java
boolean validateSignature(String credential, String issuerPublicKey, String holderPublicKey) throws FormatterException;
```

### 파라미터

| 파라미터        | 타입   | 설명                                           | **M/O** |
| --------------- | ------ | ---------------------------------------------- | ------- |
| credential      | String | 자격증명 문자열                                | M       |
| issuerPublicKey | String | 발급자의 Base64 인코딩된 압축 공개키           | M       |
| holderPublicKey | String | 보유자의 Base64 인코딩된 압축 공개키. OpenDIDVPVerifier는 필수 | O       |

### 반환값

| 타입    | 설명                                 |
| ------- | ------------------------------------ |
| boolean | 모든 서명이 유효하면 `true`          |

<div style="page-break-after: always;"></div>

## 2.9. validateSignatureWithX5c

### 설명

X.509 인증서 체인 검증을 통해 서명을 검증한다. 모든 포맷이 이 메서드를 지원하지는 않는다.

### 선언

```java
boolean validateSignatureWithX5c(String credential, List<X509Certificate> trustedRoots) throws FormatterException;
```

### 파라미터

| 파라미터     | 타입                      | 설명                                    | **M/O** |
| ------------ | ------------------------- | --------------------------------------- | ------- |
| credential   | String                    | 자격증명 문자열                         | M       |
| trustedRoots | List\<X509Certificate\>   | 체인 검증을 위한 신뢰 루트 인증서       | M       |

### 반환값

| 타입    | 설명                                 |
| ------- | ------------------------------------ |
| boolean | 모든 서명이 유효하면 `true`          |

### 예외

| 예외               | 에러코드   | 설명                                            |
| ------------------ | ---------- | ----------------------------------------------- |
| FormatterException | SSDKOVF02004 | 서명 또는 인증서 체인 검증 실패               |
| FormatterException | SSDKOVF02005 | 해당 포맷에서 X.509 검증 미지원               |

## 2.10. extractBoundClientId

### 설명

자격증명에서 바인딩된 클라이언트 ID를 추출한다 (KB-JWT의 `aud`, VP proof의 `domain` 등).

### 선언

```java
String extractBoundClientId(String credential);
```

### 파라미터

| 파라미터   | 타입   | 설명              | **M/O** |
| ---------- | ------ | ----------------- | ------- |
| credential | String | 자격증명 문자열   | M       |

### 반환값

| 타입   | 설명                                                |
| ------ | --------------------------------------------------- |
| String | 바인딩된 클라이언트 ID, 없으면 `null`               |

## 2.11. extractBoundNonce

### 설명

자격증명에서 바인딩된 nonce를 추출한다 (KB-JWT의 `nonce`, VP proof의 `challenge` 등).

### 선언

```java
String extractBoundNonce(String credential);
```

### 파라미터

| 파라미터   | 타입   | 설명              | **M/O** |
| ---------- | ------ | ----------------- | ------- |
| credential | String | 자격증명 문자열   | M       |

### 반환값

| 타입   | 설명                                                |
| ------ | --------------------------------------------------- |
| String | 바인딩된 nonce, 없으면 `null`                       |

<div style="page-break-after: always;"></div>

# 3. VPTokenVerifier 구현체

## 3.1. SDJWTVPVerifier

### 설명

RFC 9901에 따라 선택적 Key Binding을 지원하는 SD-JWT 포맷 자격증명을 검증한다. Spring `@Component`로 등록된다. `SDJWTVPVerifier`는 `VPTokenVerifier`를 구현한다. 메서드 규약은 2.1~2.11 참조. 추가 공개 메서드는 없으며 `getFormat()`은 `FORMAT_TYPE`(`dc+sd-jwt`)을 반환한다.

**지원 포맷:** `dc+sd-jwt`, `vc+sd-jwt`, `sd-jwt`

**포맷 감지:** `~` 구분자와 SD-JWT 타입 지시자를 확인한다.

**주요 기능:**
- 발급자 JWT 서명 검증
- 선택적 Key Binding JWT 검증
- JWT 헤더(`kid`, `x5c`) 및 페이로드(`cnf`)에서 식별자 추출
- X.509 인증서 체인 검증 지원

**포맷별 동작:**

| 메서드 | 동작 |
| ------ | ---- |
| `supports` | 문자열에 `~`가 있고, 첫 `~` 앞부분이 세 부분으로 된 JWT이며, 그 헤더에 `dc+sd-jwt`, `vc+sd-jwt`, `"sd-jwt"`, `_sd_alg` 중 하나가 있으면 `true` |
| `verifyVerifiablePresentation` | `issuerPublicKey`와, 설정된 경우 `holderPublicKey`(없으면 `cnf.jwk`)를 사용한다. `aud`가 `clientId`, `nonce`가 `nonce`와 같은 KB-JWT가 있어야 하고, 발급자 JWT에 `exp`, `iat`가 있어야 한다 |
| `extractIssuerIdentifier` | 헤더 `kid`(`SD_JWT_KID`), 없으면 첫 번째 `x5c` 인증서의 SHA-256 thumbprint(`SD_JWT_X5C`), 둘 다 없으면 `null`. 빈 입력은 `SSDKOVF02000`, 형식이 잘못된 JWT는 `SSDKOVF02002`, 디코딩할 수 없는 헤더는 `SSDKOVF02001` |
| `extractHolderIdentifier` | `cnf.kid`(`SD_JWT_KID`), 없으면 첫 번째 `cnf.x5c` 인증서의 thumbprint(`SD_JWT_X5C`), 둘 다 없으면 `null`. 이 SDK의 Generator가 만드는 것처럼 `cnf`에 `jwk`만 있으면 `null` |
| `validatePresentationBinding` | KB-JWT의 `aud`, `nonce`를 비교한다. KB-JWT가 없으면 `false` |
| `validateSignature` | `issuerPublicKey`로 발급자 JWT를 검증하며 `exp`, `iat`가 필요하다. KB-JWT는 `holderPublicKey`가 주어졌을 때만 필수로 검증한다. `aud`, `nonce`는 확인하지 않는다 |
| `validateSignatureWithX5c` | `x5c` 체인을 `trustedRoots`로 검증하고 리프 키로 발급자 JWT를 검증하며, KB-JWT가 있으면 그 서명도 확인한다. `aud`, `nonce`는 확인하지 않는다 |
| `extractBoundClientId`, `extractBoundNonce` | KB-JWT(마지막 `~` 뒤 부분)의 `aud` 또는 `nonce`. KB-JWT가 없거나 파싱할 수 없으면 `null` |

## 3.2. OpenDIDVPVerifier

### 설명

OpenDID JSON-LD 기반 Verifiable Presentation을 검증한다. Spring `@Component`로 등록된다. `OpenDIDVPVerifier`는 `VPTokenVerifier`를 구현한다. 2.1~2.11 참조. 추가 공개 메서드는 없으며 `getFormat()`은 `FORMAT_TYPE`(`opendid_vc`)을 반환한다.

**포맷 감지:** W3C 스타일 VP를 나타내는 `@context`와 `type` 필드를 확인한다.

**주요 기능:**
- VP proof 서명 검증
- VC proof 서명 검증
- DID 기반 식별자 추출
- 프레젠테이션 바인딩을 위한 domain, challenge 검증

**제한사항:**
- `validateSignatureWithX5c()`는 지원되지 않음 (에러코드 `SSDKOVF02005`의 `FormatterException` 발생)

**포맷별 동작:**

| 메서드 | 동작 |
| ------ | ---- |
| `supports` | `type` 목록에 `VerifiablePresentation`이 있고 `@context` 목록에 `www.w3.org/ns/credentials` URL이 있는 JSON 객체이면 `true` |
| `verifyVerifiablePresentation` | `holderPublicKey`와 `issuerPublicKey`가 모두 필요하다. VP와 VC proof를 검증하고 proof의 `domain`을 `clientId`, `challenge`를 `nonce`와 비교한다. OpenDID VC SDK가 무효 결과를 주면 `false`를 반환한다 |
| `extractIssuerIdentifier` | 첫 번째 VC의 `proof.verificationMethod`(`LD_VC_DID`). VC나 verification method가 없으면 `SSDKOVF02002` |
| `extractHolderIdentifier` | VP의 `proof.verificationMethod`(`LD_VC_DID`) |
| `validatePresentationBinding` | VP proof의 `domain`, `challenge`를 비교한다. 둘 중 하나라도 없으면 `false` |
| `validateSignature` | 바인딩 확인 없이 VP와 VC proof를 검증한다. 이 포맷에서는 `holderPublicKey`가 필수 |
| `extractBoundClientId`, `extractBoundNonce` | VP proof의 `domain` 또는 `challenge`. 없거나 JSON을 파싱할 수 없으면 `null` |

## 3.3. MDocVPVerifier

### 설명

ISO 18013-5 mso_mdoc (mdoc/mDL) 자격증명을 검증한다. did-mso-mdoc-sdk-server의 SDK 클래스에 핵심 검증 및 파싱을 위임한다. Spring `@Component`로 등록된다. `MDocVPVerifier`는 `VPTokenVerifier`를 구현한다. 2.1~2.11 참조. `getFormat()`은 `FORMAT_TYPE`(`mso_mdoc`)을 반환한다. 추가 공개 메서드는 아래에 있다.

**지원 포맷:** `mso_mdoc`

**포맷 감지:** Base64URL로 디코딩하고(실패하면 Base64), tag 24로 감쌀 수 있는 CBOR 맵에 비어 있지 않은 `documents` 배열이 있으면 지원한다.

**주요 기능:**
- x5chain SHA-256 thumbprint를 통한 발급자 식별자 추출. DID 기반 mso_mdoc은 Issuer kid(COSE 헤더 label 4)로 추출하며, kid가 있으면 우선하고 타입은 `MSO_MDOC_KID`
- deviceKey COSE_Key SHA-256 thumbprint를 통한 보유자 식별자 추출
- DeviceAuth 프레젠테이션 바인딩 검증 (`responseUri` 파라미터 필요). DID 기반 mso_mdoc은 x5chain이 없으므로 DeviceAuth만 검증
- `validateSignatureWithX5c()`를 통한 X.509 인증서 체인 서명 검증
- kid로 조회한 Issuer 공개키를 사용하는 `validateSignature()`로 DID 기반 서명 검증 (IssuerAuth 서명과 IssuerSignedItem digest). `holderPublicKey`는 사용하지 않음

**제한사항:**
- `verifyVerifiablePresentation()`은 지원되지 않음 (x5c 기반 검증 필요)
- `extractBoundClientId()`와 `extractBoundNonce()`는 항상 null을 반환
- 3-파라미터 `validatePresentationBinding()`은 `responseUri` = null로 4-파라미터 오버로드를 호출하므로 DeviceAuth를 확인하지 않고 `true`를 반환

**포맷별 동작:**

| 메서드 | 동작 |
| ------ | ---- |
| `verifyVerifiablePresentation` | 항상 `SSDKOVF02004`를 던진다 |
| `extractIssuerIdentifier` | Issuer kid(`MSO_MDOC_KID`), 없으면 첫 번째 x5chain 인증서의 Base64URL SHA-256 thumbprint(`MSO_MDOC_X5C`), 둘 다 없으면 `null` |
| `extractHolderIdentifier` | CBOR 인코딩된 deviceKey의 Base64URL SHA-256 thumbprint. 타입은 `MSO_MDOC_X5C`로 표시된다. MSO에 deviceKey가 없으면 `null` |
| `validateSignature` | `issuerPublicKey`가 필요하며(비어 있으면 `SSDKOVF02004`) 이 키로 IssuerAuth 서명과 IssuerSignedItem digest를 검증한다 |
| `validateSignatureWithX5c` | x5chain을 `trustedRoots`로 PKIX 검증(폐기 확인 없음)한 뒤 리프 키로 IssuerAuth와 항목 digest를 검증한다 |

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

이 4-파라미터 오버로드는 OID4VP SessionTranscript에 responseUri가 포함되기 때문에 mDoc에 필요하다. `jwkThumbprint` = null로 5-파라미터 오버로드를 호출한다.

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

두 오버로드 모두 DeviceAuth가 있어야 한다. DeviceAuth가 검증되면 `true`, 검증에 실패하면 `false`를 반환하며, `responseUri`가 null이면 검증 없이 `true`를 반환한다. DID 기반 mso_mdoc(Issuer kid 있음)은 DeviceAuth만 확인하고, 그 밖에는 체인 검증 없이 x5chain 리프 키로 IssuerAuth 서명과 digest도 검증한다.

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

## 4.3. IssuerKeyInfo

### 설명

`VcGenerator.generate`에 전달하는 키와 서명 입력값. Lombok getter/setter가 있는 가변 클래스이다. Generator마다 일부 필드만 읽으며, 필수 필드는 1.2~1.6에 있다.

### 선언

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

### 속성

| 이름                | 타입                  | 설명                                                           | **M/O** |
| ------------------- | --------------------- | -------------------------------------------------------------- | ------- |
| compactSigner       | CompactSigner         | 월렛 또는 HSM 기반 발급자 Signer (1.7 참조)                    | O       |
| privateKey          | String                | Base64 인코딩된 PKCS8 EC 발급자 개인키 (MDocGenerator 전용)    | O       |
| publicKey           | String                | MDocGenerator는 보유자 공개키, `-did` Generator는 발급자 DID 공개키 | O       |
| issuerKid           | String                | 키 fragment를 포함한 발급자 DID URL                            | O       |
| x5cList             | List\<String\>        | 발급자 X.509 체인 (Base64 DER, 리프 먼저)                      | O       |
| holderX5c           | List\<String\>        | `cnf` 바인딩용 보유자 X.509 체인 (SdJwtGenerator 전용)         | O       |
| issuerKeyAlgorithm  | String                | 발급자 서명 키 알고리즘 (예: `Secp256r1`)                      | O       |
| credentialSchemaUrl | String                | SD-JWT는 `vct`, mso_mdoc은 docType                             | O       |
| proofJwk            | Map\<String, Object\> | 자격증명 요청 proof의 보유자 JWK                               | O       |

### 사용 예시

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

### 설명

`VcGenerator.generate(claims, keyInfo, status)`에 전달하는 상태 목록 참조. Java record이다. 생성자는 `uri`가 null이거나 공백이면, 또는 `index`가 음수이면 `IllegalArgumentException`을 던진다.

### 선언

```java
public record CredentialStatusInfo(String uri, long index) {
    public Map<String, Object> asStatusClaim();
}
```

### 속성

| 이름  | 타입   | 설명                                                  | **M/O** |
| ----- | ------ | ----------------------------------------------------- | ------- |
| uri   | String | 상태 목록 URI                                         | M       |
| index | long   | 상태 목록에서 이 자격증명의 인덱스 (0 이상)           | M       |

### 메서드

#### asStatusClaim

Generator가 `status` 키 아래에 넣는 값 `{"status_list": {"uri": uri, "idx": index}}`를 반환한다.

**반환값:** `Map<String, Object>` - 변경할 수 없는 상태 클레임 값

### 사용 예시

```java
CredentialStatusInfo status = new CredentialStatusInfo("https://issuer.example.com/status-lists/1", 42);
String credential = new SdJwtGenerator().generate(claims, keyInfo, status);
```

<div style="page-break-after: always;"></div>

# 5. 유틸리티 API

## 5.1. KeyUtil

### 설명

암호화 키 작업을 위한 유틸리티 클래스. Secp256r1 (P-256) 타원 곡선을 사용한다. 변환 실패는 unchecked 예외(`RuntimeException`, `calculateX5tS256`은 `IllegalArgumentException`)로 던진다.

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

<div style="page-break-after: always;"></div>

# 7. 보조 유틸리티

SDK 구현을 돕는 보조 클래스다. 같은 일을 하는 주요 API가 있으면 주요 API를 쓰는 것을 권장한다.

## 7.1. SignatureUtil

| 메서드 | 설명 |
| ------ | ---- |
| `public static byte[] convertSignature(byte[] signature) throws FormatterException` | P-256 ECDSA 서명을 raw R‖S(64바이트)로 변환한다. 64바이트 입력은 그대로 반환한다. 65바이트 입력은 첫 바이트를 버리며, 마지막 바이트만 recovery ID(0x1B~0x22)로 보이면 마지막 바이트를 버린다. `0x30`으로 시작하는 65바이트 초과 입력은 DER로 해석한다. `null`이면 `SSDKOVF99001`, 그 밖의 길이나 잘못된 DER이면 `SSDKOVF03002`를 던진다 |
