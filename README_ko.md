# Server OID4VC Formatter SDK

Server OID4VC Formatter SDK Repository에 오신 것을 환영합니다. <br>이 Repository는 OID4VCI/OID4VP 흐름에서 Verifiable Credentials를 포맷팅하고 검증하기 위한 SDK를 제공하며, SD-JWT 및 OpenDID VC 등 포맷을 모두 지원합니다.

## 폴더 구조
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

|  이름 |         역할                    |
| ------- | ------------------------------------ |
| source  |  SDK 소스코드 프로젝트             |
| docs  |   문서            |
| ┖ api  |  API 가이드 문서          |
| README.md  |  프로젝트의 전체적인 개요 설명     |
| CLA.md             | Contributor License Agreement|
| CHANGELOG.md| 프로젝트 버전별 변경사항           |
| CODE_OF_CONDUCT.md| 기여자의 행동강령            |
| CONTRIBUTING.md| 기여 절차 및 방법           |
| LICENSE                 | Apache 2.0                                      |
| dependencies-license.md| 프로젝트 의존성 라이브러리에 대한 라이선스  |
| MAINTAINERS.md          | 유지관리 가이드      |
| RELEASE-PROCESS.md      | 릴리즈 절차       |
| SECURITY.md| 보안취약점 보고 및 보안정책  |

## 빌드 방법
: 본 SDK 프로젝트의 build.gradle 파일을 기반으로 JAR 파일을 생성한다.
1. 프로젝트의 `build.gradle` 파일을 열고 아래와 같은 구성파일의 태스크를 추가한다.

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

2. IDE에서 `Gradle` 창을 열고, 프로젝트의 `Tasks > build > clean & build` 태스크를 실행 또는 `./gradlew clean build` 를 터미널 창에 입력한다.
3. 실행이 완료되면 `{projectPath}/build/libs/` 폴더에 `did-oid4vc-formatter-sdk-server-3.0.0.jar` 파일이 생성된다.

<br>

## 라이브러리

라이브러리는 [Releases](https://github.com/OmniOneID/did-oid4vc-formatter-sdk-server/releases) 에서 찾을 수 있습니다.

## OID4VC Formatter SDK
1. 서버 프로젝트의 build.gradle에 아래 의존성을 추가한다.

```groovy
    api 'org.bouncycastle:bcprov-jdk18on:1.77'
    api 'com.fasterxml.jackson.core:jackson-databind:2.17.0'
    api 'org.slf4j:slf4j-api:2.0.12'

    compileOnly 'org.springframework:spring-context:6.1.5'
    compileOnly 'org.projectlombok:lombok:1.18.30'
    annotationProcessor 'org.projectlombok:lombok:1.18.30'
```
2. 필요한 라이브러리 JAR 파일(`did-sd-jwt-vc-sdk-server-3.0.0.jar`, `opendid-vc-sdk-server-1.0.0.jar`)을 `libs` 디렉토리에 배치한다.
3. `Gradle`을 동기화하여 의존성이 제대로 추가되었는지 확인한다.

## API 참조

API 참조는 [여기](docs/api/OID4VC_FORMATTER_SDK_SERVER_API_ko.md)에서 확인할 수 있습니다.

## Change Log

Change Log에는 버전별 변경 사항과 업데이트가 자세히 기록되어 있습니다. 다음에서 확인할 수 있습니다:
- [Change Log](./CHANGELOG.md)

## 데모 영상 <br>
OpenDID 시스템의 실제 동작을 보여주는 데모 영상은 [Demo Repository](https://github.com/OmniOneID/did-demo-server)에서 확인하실 수 있습니다. <br>
사용자 등록, VC 발급, VP 제출 등 주요 기능들을 영상으로 확인하실 수 있습니다.

## 기여

Contributing 및 pull request 제출 절차에 대한 자세한 내용은 [CONTRIBUTING.md](CONTRIBUTING.md)와 [CODE_OF_CONDUCT.md](CODE_OF_CONDUCT.md) 를 참조하세요.

## 라이선스
[Apache 2.0](LICENSE)
