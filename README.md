# 자바웹프로그래밍 2주차

Java 25와 Spring Boot 4.1.1로 만든 Maven 프로젝트입니다. VS Code에서 이 폴더를 열고 DemoApplication.java에서 Ctrl+F5를 누르세요. 터미널에서는 `.\mvnw.cmd spring-boot:run`으로 실행할 수 있습니다.

1. [메인 화면](http://localhost:8080/)에서 **홈페이지 메인**을 누릅니다.
2. 인사말 아래의 **두번째 헬로 페이지**를 누릅니다.
3. 다섯 줄의 문장을 확인하고 **홈페이지 메인**으로 돌아옵니다.

[메인 화면 소스](src/main/resources/templates/index.html) · [컨트롤러](src/main/java/com/example/demo/DemoController.java)

## 3주차 포트폴리오

[메인 템플릿](src/main/resources/templates/index.html)은 TemplateMo 578과 Bootstrap 5.1.3을 사용한다. 프로필에는 템플릿에 포함된 샘플 이미지를 사용했다. 웹 개발, 인공지능, 게임 개발, 게임 UX 카드에서 각 상세 페이지가 새 탭으로 열린다. [웹 상세 페이지](src/main/resources/public/detailed_web.html)는 강의 추가 자료의 화면 구성을 활용했다. 문의 폼은 작성한 초안을 로컬 파일로 저장한다. 2주차 메인 화면은 /week2에서 확인할 수 있다.

성능 측정은 Chrome 개발자 도구의 Lighthouse에서 Performance와 Navigation을 선택한 뒤 Desktop과 Mobile을 각각 실행한다. 두 환경의 LCP와 TBT, 렌더링을 지연시키는 요청 및 이미지 전송량을 비교한다. 실제 점수와 원인 순위는 실행 환경에 따라 달라진다.

### 반응형·성능 점검

Chrome에서 렌더링한 메인 화면을 확인했다. 390×844와 1440×900 모두 문서 너비가 화면 너비와 일치했고 5개 섹션의 이미지가 모두 로드됐다. 폼의 모든 label이 입력 요소와 연결됐다.

Lighthouse 성능 점수는 미측정이다. 코드에서 확인한 점검 후보는 창의 load 이벤트 후 1초 동안 사라지는 전체 화면 로더와, 첫 화면 밖의 프로젝트 이미지도 초기에 요청하는 구성이다. 모바일에서 지연이 커지는지는 실제 보고서의 LCP와 네트워크 워터폴로 확인한다. Lighthouse CLI를 설치한 PC에서는 서버 실행 후 PowerShell에서 `.\tools\performance.ps1`을 실행한다. PC와 모바일 보고서(HTML·JSON)는 target/lighthouse에 저장되며, 절감 시간 추정치가 있는 상위 두 항목을 콘솔에 출력한다.

## 4주차 MySQL 연동과 사용자 조회

이 버전의 기본 화면은 3주차 포트폴리오다. 실행 환경은 JDK 25, MySQL Server 8.x이며 기본 DB 주소는 localhost:3306이다.

### Windows에서 실행

1. MySQL 서버를 시작한다. VS Code에서 pom.xml이 보이는 프로젝트 폴더를 연다.
2. PowerShell 터미널에서 아래 명령을 실행하고 로컬 MySQL 암호를 입력한다. 초기 계정은 root이며 다른 계정은 먼저 $env:DB_USER를 지정한다. 해당 계정에는 spring DB와 실습 테이블을 만들고 데이터를 읽고 쓸 권한이 필요하다.
3. 로그에 HikariPool의 Start completed와 Started DemoApplication이 출력되면 브라우저로 http://localhost:8080/testdb 에 접속한다. 첫 Maven 실행에는 의존성 다운로드를 위한 인터넷 연결이 필요하다.

```powershell
powershell -NoProfile -File .\start-lab.ps1
```

실행 스크립트는 lab 프로필로 spring DB를 만들고 엔티티로 테이블을 생성한 뒤, [예시 INSERT와 SELECT](sql/02-users.sql)를 실행한다. 실습 데이터 네 건이 이미 있으면 같은 이름을 다시 삽입하지 않는다. 암호는 소스에 저장하지 않는다.

### 강의 순서대로 직접 실행

1. VS Code Database Client의 MySQL 연결에 localhost, 3306, 자신의 사용자명과 암호를 입력하고 연결한다. [DB 생성 SQL](sql/01-create.sql)을 먼저 실행한다. 계정 권한을 바꾸지 않으므로 FLUSH PRIVILEGES는 필요하지 않다.
2. 기본 프로필로 터미널에서 계정 환경 변수 DB_USER, DB_PASSWORD를 설정한 뒤 `.\mvnw.cmd spring-boot:run`을 실행한다. JPA가 testdb를 생성한다.
3. DB 확장에서 spring 스키마를 새로 고친다. 빈 목록과 단일 조회 화면을 확인한 후 sql/02-users.sql을 열어 실행한다. SELECT 결과와 웹 목록을 비교한다. DB가 비어 있을 때 최초로 입력한 경우 기본키는 통상 1부터 시작하며 기존 데이터가 있으면 번호가 다를 수 있다.

| 주소 | 확인할 내용 |
| --- | --- |
| / | 포트폴리오와 기술별 상세 링크 |
| /week2, /hello, /hello2 | 2주차 예제 |
| /testdb/single | 홍길동 한 명의 기본키와 이름 |
| /testdb | 기본키 순서로 이름, 나이, 성별 출력 |

[컨트롤러](src/main/java/com/example/demo/controller/DemoController.java) → [서비스](src/main/java/com/example/demo/model/service/TestService.java) → [리포지토리](src/main/java/com/example/demo/model/repository/TestRepository.java) → [엔티티](src/main/java/com/example/demo/model/domain/TestDB.java). 목록은 [testdb.html](src/main/resources/templates/testdb.html)의 th:each로 렌더링한다.

### 검증 결과

JDK 25 컴파일과 Lombok 처리를 확인했다. 격리된 MySQL 8.0.44에 예시 INSERT를 두 번 실행하고 다음 네 행을 조회했다.

| 아이디 | 이름 | 나이 | 성별 |
| --- | --- | --- | --- |
| 1 | 홍길동 | 25 | 남 |
| 2 | 아저씨 | 40 | 남 |
| 3 | 김영희 | 30 | 여 |
| 4 | 이철수 | 22 | 남 |

이 조회 결과를 테스트용 리포지토리에 공급해 서비스·컨트롤러·Thymeleaf를 검증했다. 포트폴리오, 2주차 화면 세 개, 기술 상세 네 개, 단일·전체 조회 두 개가 모두 200을 반환했다. 실제 PC의 MySQL과 Spring 사이의 JDBC 연결은 작업 환경의 로컬 네트워크 제한으로 확인하지 못했다.

## 5주차 회원 인증

기존 start-week4.cmd로 현재 버전을 실행한다. /signup에서 회원을 만들고 /login에서 로그인한다. 비밀번호 불일치와 중복 아이디는 저장 전에 검사한다. 신규 회원은 USER이며 DB에는 BCrypt 해시를 저장한다. 로그인하기 전에 /testdb에 접근하면 로그인 성공 후 원래 페이지로 돌아온다. 로그아웃은 POST 폼으로 처리한다.

로그인 상태 유지는 7일이다. 같은 서버에서 브라우저를 닫고 다시 열어 확인한다. 서버 재시작 뒤에도 쿠키를 유지하려면 프로젝트 루트의 application-secret.properties에 app.remember-key를 개인 난수 키로 설정하거나 REMEMBER_ME_KEY 환경 변수를 지정한다. 미지정 시 실행할 때마다 임시 키를 사용한다. DB 계정은 같은 비공개 파일의 spring.datasource.username, spring.datasource.password 또는 DB_USER, DB_PASSWORD 환경 변수로 설정할 수 있다. 개인 설정 파일은 Git과 배포 ZIP에서 제외한다.

제공된 login.html·signup.html과 POM 의존성을 사용했다. 기존 메인에는 제공된 내비게이션과 스타일을 적용했다.
