# OID4VC-Formatter-Server SDK Guide
This document is a guide for using the OpenDID OID4VC Formatter Server SDK, providing formatting and verification capabilities for Verifiable Credentials in OID4VCI/OID4VP flows, supporting both SD-JWT and OpenDID VC formats.


## S/W Specifications
| Category | Details                |
|------|----------------------------|
| Language  | Java 21|
| Build System  | Gradle 8.8 |

<br>

## Build Instructions
: Since this SDK is a Gradle project, Gradle must be installed
1. Open the `build.gradle` file of the project and add the following content:
```groovy
plugins {
    id 'java-library'
}

repositories {
    mavenCentral()
    google()
    maven { url "https://repo.danubetech.com/repository/maven-public/" }
    maven { url "https://maven.scijava.org/content/repositories/public/" }
    maven { url "https://jitpack.io" }
}

group = 'org.omnione.did.oid4vc.formatter'

jar {
    archiveBaseName.set('did-oid4vc-formatter-sdk-server')
    archiveVersion.set('3.0.0')
    archiveClassifier.set('')
}

java {
    sourceCompatibility = '21'
    targetCompatibility = '21'
}

dependencies {
    api 'org.bouncycastle:bcprov-jdk18on:1.77'
    api 'com.fasterxml.jackson.core:jackson-databind:2.17.0'
    api 'org.slf4j:slf4j-api:2.0.12'
    compileOnly 'org.springframework:spring-context:6.1.5'
    compileOnly 'org.projectlombok:lombok:1.18.30'
    implementation files('libs/did-sd-jwt-vc-sdk-server-3.0.0.jar')
    implementation files('libs/opendid-vc-sdk-server-1.0.0.jar')
    implementation files('libs/did-mso-mdoc-sdk-server-3.0.0.jar')

    annotationProcessor 'org.projectlombok:lombok:1.18.30'
}
```
* The `did-sd-jwt-vc-sdk-server`, `opendid-vc-sdk`, and `did-mso-mdoc-sdk-server` SDKs are required to build this SDK.
2. In the IDE, open the `Gradle task` window and execute the `build > build` task for the project.
3. Once the execution is complete, the `did-oid4vc-formatter-sdk-server-3.0.0.jar` file will be generated in the `{projectPath}/build/libs/` folder.

<br>

## SDK Integration Instructions
1. Copy the `did-oid4vc-formatter-sdk-server-3.0.0.jar`, `did-sd-jwt-vc-sdk-server-3.0.0.jar`, `opendid-vc-sdk-server-1.0.0.jar`, and `did-mso-mdoc-sdk-server-3.0.0.jar` files to the `libs` directory of your app project.
2. Add the following dependencies to the build.gradle file of your app project:

```groovy
    api 'org.bouncycastle:bcprov-jdk18on:1.77'
    api 'com.fasterxml.jackson.core:jackson-databind:2.17.0'
    api 'org.slf4j:slf4j-api:2.0.12'
    compileOnly 'org.springframework:spring-context:6.1.5'
    compileOnly 'org.projectlombok:lombok:1.18.30'
    implementation files('libs/did-oid4vc-formatter-sdk-server-3.0.0.jar')
    implementation files('libs/did-sd-jwt-vc-sdk-server-3.0.0.jar')
    implementation files('libs/opendid-vc-sdk-server-1.0.0.jar')
    implementation files('libs/did-mso-mdoc-sdk-server-3.0.0.jar')

    annotationProcessor 'org.projectlombok:lombok:1.18.30'
```
* The `did-sd-jwt-vc-sdk-server`, `opendid-vc-sdk`, and `did-mso-mdoc-sdk-server` SDKs are required to use this SDK.
3. Synchronize `Gradle` to ensure that the dependencies are added correctly.

<br>

## API Specification
| Category | API Documentation Link |
|------|----------------------------|
| VcGenerator  | [OID4VC Formatter SDK Server - VcGenerator API](../../docs/api/OID4VC_FORMATTER_SDK_SERVER_API.md) |
| VPTokenVerifier  | [OID4VC Formatter SDK Server - VPTokenVerifier API](../../docs/api/OID4VC_FORMATTER_SDK_SERVER_API.md) |

### VcGenerator
The VcGenerator provides functionalities for generating Verifiable Credentials in OID4VCI flows.<br>
Key features include:

* <b>Generate OpenDID VC</b>: Generates a Verifiable Credential in OpenDID format.
* <b>Generate SD-JWT</b>: Generates a Verifiable Credential in SD-JWT (Selective Disclosure JWT) format using base64-encoded keys.
* <b>Generate SD-JWT with Certificate</b>: Generates a Verifiable Credential in SD-JWT format with X.509 certificate chain support for issuer and holder binding.
* <b>Generate mso_mdoc</b>: Generates a Verifiable Credential in mso_mdoc (ISO 18013-5) format using the mDoc SDK.

### VPTokenVerifier
The VPTokenVerifier provides functionalities for verifying Verifiable Presentations in OID4VP flows.<br>
Key features include:

* <b>Verify VP</b>: Verifies the Verifiable Presentation including signature validation and presentation binding checks.
* <b>Extract Issuer Identifier</b>: Extracts the issuer identifier (kid, x5c, or DID) from the credential.
* <b>Extract Holder Identifier</b>: Extracts the holder identifier from the cnf claim or VP proof.
* <b>Validate Presentation Binding</b>: Validates domain/challenge or aud/nonce values for presentation binding.
* <b>Validate Signature</b>: Verifies cryptographic signatures of the credential.
* <b>Validate Signature with X5c</b>: Verifies signatures using X.509 certificate chain validation.
* <b>Verify mso_mdoc</b>: Verifies ISO 18013-5 mso_mdoc credentials with X.509 chain and DeviceAuth support.

<br/>

## Data Class
These are the Data classes used in the OpenDID OID4VC-Formatter-Server SDK, and their main functions are as follows:
* <b>VerificationConfig</b>: Defines the configuration for VP Token verification, including issuer/holder public keys, client ID, and nonce.
* <b>IdentifierResult</b>: Defines the result of issuer/holder identifier extraction, containing the identifier type (SD_JWT_KID, SD_JWT_X5C, LD_VC_DID, MSO_MDOC_X5C) and value.
