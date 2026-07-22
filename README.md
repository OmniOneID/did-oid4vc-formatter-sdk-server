# Server OID4VC Formatter SDK

Welcome to the Server OID4VC Formatter SDK Repository. <br>
This repository provides an SDK for formatting and verifying Verifiable Credentials in OID4VCI/OID4VP flows, supporting SD-JWT, OpenDID VC, and mso_mdoc (mDL) formats.

## Folder Structure
```
did-oid4vc-formatter-sdk-server
├── CHANGELOG.md
├── CLA.md
├── CODE_OF_CONDUCT.md
├── CONTRIBUTING.md
├── LICENSE
├── dependencies-license.md
├── MAINTAINERS.md
├── README_ko.md
├── README.md
├── RELEASE-PROCESS.md
├── SECURITY.md
├── docs
│   └── api
│        ├── OID4VC_FORMATTER_SDK_SERVER_API.md
│        ├── OID4VC_FORMATTER_SDK_SERVER_API_ko.md
│        └── OID4VCFormatterSDKError.md
└── source
    └── did-oid4vc-formatter-sdk-server
        ├── .gitignore
        ├── build.gradle
        ├── gradle
        │    └── wrapper
        ├── gradlew
        ├── gradlew.bat
        ├── libs
        ├── README.md
        ├── settings.gradle
        └── src
```

| Name                    | Description                                     |
| ----------------------- | ----------------------------------------------- |
| source                  | SDK source code project                         |
| docs                    | Documentation                                   |
| ┖ api                   | API guide documentation                         |
| README.md               | Overview and description of the project         |
| CLA.md                  | Contributor License Agreement                   |
| CHANGELOG.md            | Version-specific changes in the project         |
| CODE_OF_CONDUCT.md      | Code of conduct for contributors                |
| CONTRIBUTING.md         | Contribution guidelines and procedures          |
| LICENSE                 | Apache 2.0                                      |
| dependencies-license.md | Licenses for the project's dependency libraries |
| MAINTAINERS.md          | General guidelines for maintaining              |
| RELEASE-PROCESS.md      | Release process                                 |
| SECURITY.md             | Security policies and vulnerability reporting   |

## Build Method
: Create a JAR file based on the build.gradle file of this SDK project.
1. Open the `build.gradle` file of your project and add a task from the configuration file as shown below.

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
version = '3.0.0'

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

dependencies {
    api 'org.bouncycastle:bcprov-jdk18on:1.77'
    api 'com.fasterxml.jackson.core:jackson-databind:2.17.0'
    api 'org.slf4j:slf4j-api:2.0.12'

    compileOnly 'org.springframework:spring-context:6.1.5'
    compileOnly 'org.projectlombok:lombok:1.18.30'
    annotationProcessor 'org.projectlombok:lombok:1.18.30'

    api fileTree(dir: 'libs', include: ['*.jar'])
}
```

2. Open the `Gradle` tab in IDE and run the project's `Task > Build > Clean and Build` task, or type `./gradlew clean build` in a terminal.
3. Once the execution is complete, the `did-oid4vc-formatter-sdk-server-3.0.0.jar` file will be generated in the `{projectPath}/build/libs/` folder.

<br>

## Libraries

Libraries can be found in the [Releases](https://github.com/OmniOneID/did-oid4vc-formatter-sdk-server/releases).

## OID4VC Formatter SDK
1. Add the following dependencies to the build.gradle of the server project.

```groovy
    api 'org.bouncycastle:bcprov-jdk18on:1.77'
    api 'com.fasterxml.jackson.core:jackson-databind:2.17.0'
    api 'org.slf4j:slf4j-api:2.0.12'

    compileOnly 'org.springframework:spring-context:6.1.5'
    compileOnly 'org.projectlombok:lombok:1.18.30'
    annotationProcessor 'org.projectlombok:lombok:1.18.30'
```
2. Place the required library JAR files (`did-sd-jwt-vc-sdk-server-3.0.0.jar`, `opendid-vc-sdk-server-1.0.0.jar`, `did-mso-mdoc-sdk-server-3.0.0.jar`) into the `libs` directory.
3. Sync `Gradle` to ensure the dependencies are properly added.

## API Reference

API Reference can be found [here](docs/api/OID4VC_FORMATTER_SDK_SERVER_API.md)

## Change Log

The Change Log provides a detailed record of version-specific changes and updates. You can find it here:
- [Change Log](./CHANGELOG.md)

## OpenDID Demonstration Videos <br>
To watch our demonstration videos of the OpenDID system in action, please visit our [Demo Repository](https://github.com/OmniOneID/did-demo-server). <br>

These videos showcase key features including user registration, VC issuance, and VP submission processes.

## Contributing

Please read [CONTRIBUTING.md](CONTRIBUTING.md) and [CODE_OF_CONDUCT.md](CODE_OF_CONDUCT.md) for details on our code of conduct, and the process for submitting pull requests to us.


## License
[Apache 2.0](LICENSE)
