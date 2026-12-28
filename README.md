# 스쿠리 마인크래프트 채팅 플러그인

마인크래프트 서버와 스쿠리 Spring 백엔드 간의 실시간 채팅, 서버 상태, 화이트리스트 동기화를 제공하는 Paper 플러그인입니다.

## 주요 기능

### 📱 실시간 채팅 연동
- 마인크래프트 서버와 앱 간 양방향 채팅
- 앱에서 보낸 메시지가 서버에 실시간으로 표시
- 서버 채팅/시스템 메시지가 백엔드를 통해 앱에 실시간 전송

### 💀 사망 메시지 처리
- 플레이어 사망 메시지를 한국어로 번역하여 앱에 전송
- 엔티티(주민, 길들여진 동물 등) 사망 메시지 포맷팅
- Minecraft Java Edition 26.1.2 공식 언어 리소스 기준 사망 메시지 번역 제공
- 엔더 드래곤 처치 시 스쿠리 채팅에 처치 알림 전송

### 발전 과제
- 게임 채팅에 공지된 발전 과제를 스쿠리 채팅에 전송합니다. 엔더 드래곤 처치와 엔드 해방 달성이 겹치면 두 소식을 모두 전송합니다.

### 네더 천장 복귀
- 인증된 BE 플레이어가 네더 Y 128 이상에 진입하면 즉시 한 번, 이후 100틱마다(정상 속도에서 5초) 개인 채팅으로 안내합니다.
- 해당 위치에서 `/resque`를 입력하면 오버월드 월드 스폰 블록 중앙으로 이동합니다. 자리가 막혀 있으면 각 축 3블록 이내에서 가장 가까운 안전한 자리를 찾습니다.
- 복귀할 자리가 없으면 관리자에게 문의하라는 메시지를 표시합니다.

### ⚙️ 서버 상태 동기화
- 서버 온라인/오프라인 상태 실시간 업데이트
- 접속 중인 플레이어 목록 및 인원수 동기화
- 10초마다 자동 하트비트 전송

### 🔒 화이트리스트 관리
- Spring 백엔드 SSE를 통한 화이트리스트 실시간 동기화
- 앱에서 화이트리스트 추가/제거 시 서버에 즉시 반영
- Java Edition (JE) 플레이어: 화이트리스트 미등록 시 접속 차단
- Bedrock Edition (BE) 플레이어: 계정 미등록 시 접속은 허용하되 모든 행동 제한 (이동, 블록 설치/파괴, 채팅, 상호작용 등 불가)
- Bukkit 기본 화이트리스트는 끄고, 플러그인이 Java/Bedrock 접속 정책을 직접 처리

## 요구사항

- **Minecraft 버전**: Java Edition 26.1.x
- **검증 서버**: Paper 26.1.2 build 67
- **Java 버전**: 25 이상
- **Backend**: 스쿠리 Spring 서버 internal Minecraft bridge API 필요

> Paper 1.21.10까지는 Java 21로 실행할 수 있지만, Paper 26.1 이상은 Java 25 이상으로 서버를 실행해야 합니다.

## 설치 방법

1. **프로젝트 클론**
   ```bash
   git clone https://github.com/jisung-louis/skuri-mc-chat-plugin.git
   cd skuri-mc-chat-plugin
   ```

2. **빌드**
   ```bash
   ./gradlew build
   ```
   빌드된 JAR 파일은 `build/libs/` 디렉토리에 생성됩니다. 
   `build` 태스크는 자동으로 `shadowJar`를 실행하여 모든 의존성을 포함한 fat JAR를 생성합니다.

3. **플러그인 설치**
   - 서버를 종료하고 기존 플러그인 JAR을 `build/libs/skurimcchat-1.4.0-all.jar`로 교체
   - Java 25 이상으로 Paper 26.1.2 서버 재시작

4. **Spring bridge 설정**
   - `config.yml`에 Spring 서버 주소와 shared secret 설정
   - backend의 `/internal/minecraft/**` 엔드포인트에 접근 가능해야 함

## 설정

### config.yml

```yaml
springBridge:
  baseUrl: "http://127.0.0.1:8080"
  sharedSecret: "change-me"
  serverAddress: "mc.skuri.app"
  mapUrl: "https://map.skuri.app"
  serverVersion: ""
  connectTimeoutMillis: 5000
  requestTimeoutMillis: 10000
  sseReconnectDelayMillis: 3000
  heartbeatIntervalTicks: 200
```

## 빌드

```bash
./gradlew build
```

또는 Shadow JAR만 빌드하려면:

```bash
./gradlew shadowJar
```

빌드된 JAR 파일은 `build/libs/` 디렉토리에 생성되며, 모든 의존성을 포함한 fat JAR로 생성됩니다.

## 개발 환경

- **Gradle**: 프로젝트 빌드 시스템
- **Java 25**: 최소 요구 버전
- **Paper API**: 26.1.2.build.67-stable
- **HTTP/SSE**: Java HttpClient 기반 Spring bridge 연동

## 프로젝트 구조

```
src/main/java/com/jisung/skurimcchat/
├── Skurimcchat.java                  # 메인 플러그인 클래스
├── bridge/                          # Spring bridge HTTP/SSE 클라이언트
├── listener/                        # Bukkit 이벤트 리스너
├── restriction/                     # 미인증 BE 플레이어 제한
├── service/                         # 채팅/서버상태 서비스
├── whitelist/                       # 화이트리스트 동기화/검증
├── DeathMessageMapper.java          # 사망 메시지 번역 유틸리티
└── EntityDeathMessageFormatter.java # 엔티티 사망 메시지 포맷터
```

## 라이선스

이 프로젝트는 개인 프로젝트입니다.
