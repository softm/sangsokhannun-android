## 한눈·해요 공통 개발 기준 (작업 전 필수 참조)

- 모든 신규 개발·수정·검토 작업을 시작하기 전에 [중앙 AGENTS.md](https://github.com/softm/hannun-development-standards/blob/main/AGENTS.md), [COMMON-LIBRARIES.md](https://github.com/softm/hannun-development-standards/blob/main/COMMON-LIBRARIES.md), [library-inventory.json](https://github.com/softm/hannun-development-standards/blob/main/library-inventory.json), [ANDROID.md](https://github.com/softm/hannun-development-standards/blob/main/ANDROID.md) 및 해당 분야의 세부 지침을 우선 확인한다.
- 대상 서비스 최신 main과 현재 적용된 공통 라이브러리의 실제 버전/commit, 공개 API, 호환성 및 중복 구현을 먼저 확인한다. 재사용 기능은 독립 공통 모듈을 우선 사용하며 전체 앱 템플릿이나 공통 소스를 복제하지 않는다.
- 중앙 기준을 접근할 수 없으면 해당 사실을 기록하고 기존 pin과 서비스 동작을 유지한다. 사용자 최신 지시 및 서비스별 승인된 예외를 우선하며 고유 기능·데이터·테마·운영 설정은 보존한다.
- 공통 라이브러리 변경은 호환성, 고정 버전, 검증 및 롤백을 기록한다. main 병합·운영 배포·릴리스·앱 게시·광고/인증 변경은 별도 요청 범위에서만 수행한다.

# 상속한눈 Android

- 앱 전체 템플릿을 복제하지 않는다. 반복 광고·업데이트 기능은 독립 공통 라이브러리를 사용한다.
- softm/hannun-admob-android 및 softm/hannun-in-app-update-android의 공개 API를 사용한다. 공통 Java 소스를 앱에 복사하지 않는다.
- 공통 AdMob: 하단 컴팩트 네이티브 1개와 같은 지면 적응형 배너 폴백, 시간 기반 전면 1개, 종료창 300×250 MREC 1개. 광고 로드 실패·미동의·오프라인에도 앱을 종료할 수 있어야 한다.
- Debug는 Google 공식 테스트 ID만 사용한다. Release 앱 ID 및 4개 광고 단위는 이 앱용으로 발급한다. 다른 앱 운영 ID 및 서명키를 커밋하지 않는다.
- UMP 동의/개인정보 설정, 생명주기 연결, 빈 광고 지면 제거를 유지한다.
- WebView UA AdMobNative/1을 유지하고 AdFit 요청·빈 컨테이너를 차단한다. AdFit을 공통 필수 지면으로 추가하지 않는다.
- WebView 내부 탐색은 HTTPS의 softm.github.io/sangsokhannun/ 경로만 허용한다. 외부 HTTPS는 사용자 동작 시 브라우저로 연다.
- JS 메시지는 정확한 origin·main frame·현재 경로·action whitelist·크기 제한을 검사한다. addJavascriptInterface로 임의 기능을 노출하지 않는다.
- 가족·재산 데이터 및 비밀번호를 로그·분석·광고 SDK·서버로 전송하지 않는다. 백업 브리지는 암호화 envelope만 저장한다.
- compileSdk/targetSdk 36, minSdk 24, Java 17. 변경 시 debug 테스트 및 APK 빌드를 검증한다.
- GitHub Actions artifact 보관은 1일이며 불필요한 캐시 적재를 피한다.
