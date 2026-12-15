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
## 6~7주차 관리자 화면과 REST API

ADMIN으로 로그인해 /admin/members 에서 ‘API 버전으로 보기’를 선택한다. /admin/members-api 에서 아이디 또는 이름을 검색하고 회원별 조회·등록·권한 변경·삭제를 시험한다. USER와 MANAGER는 관리자 API에 접근할 수 없다. /testdb는 MANAGER와 ADMIN에게 허용된다.

GET /api/admin/members?keyword=student 는 검색 결과를 반환하며 단건 조회는 /api/admin/members/{id}를 사용한다. 등록은 POST 201과 Location, 권한 수정은 PATCH /{id}/role 200, 삭제는 DELETE /{id} 204다. 잘못된 입력과 자기 계정 변경은 400, 없는 회원 조회는 404다. 응답 DTO는 비밀번호를 제외한다. 제공 화면은 세션의 CSRF 토큰을 헤더로 보내며 등록 기록에서 비밀번호를 제외한다. 연습문제의 검색과 공통 오류 처리를 포함했다.

로컬 검증은 MockMvc와 메모리 대역으로 진행했다. 배포용 압축에는 개인 설정 파일을 넣지 않았다.
## 9주차 게시판

메인 메뉴에서 게시판(/board)을 연다. 목록과 숫자 ID 상세는 공개이며, 글쓰기(/board/write)와 내가 쓴 글(/board/my)은 로그인이 필요하다. 제목 100자 제한과 공백 검사는 서버에서도 적용한다. 작성자는 인증된 계정으로 지정한다. 작성자만 수정할 수 있고 삭제는 작성자와 ADMIN에게 허용한다. 다른 계정으로 수정 URL을 직접 요청하면 403, 없는 글은 404가 된다.

상세 GET마다 조회수가 1 증가한다. 수정 화면만 여는 경우에는 증가하지 않는다. 목록은 최신 ID 순이며 작성자도 함께 조회한다. posts.member_id가 member.id를 참조하므로 9주차 단계에서는 게시글을 삭제한 뒤 해당 회원을 삭제한다.

MockMvc로 공개 조회, 입력 오류, 위조된 작성자 입력, 본문 이스케이프, 조회수, 내 글 필터, 수정 및 삭제 권한을 확인했다. 실제 MySQL 연결과 테이블 생성은 별도 확인이 필요하다.

## 10주차 페이징, 검색과 댓글

/board 에서 최신 글을 10개씩 본다. 페이지 번호는 URL에서 0부터 시작한다. 검색 범위는 제목+내용 또는 작성자 이름이며 페이지 이동에도 조건이 유지된다. /board/my 는 로그인한 회원의 글을 같은 방식으로 보여준다.

상세 화면에서 로그인한 회원은 1~500자의 댓글을 입력할 수 있다. 댓글은 오래된 순서로 보인다. 댓글 작성자 또는 관리자가 삭제할 수 있다. 글 삭제는 연결된 댓글도 삭제하며 글이나 댓글이 있는 회원은 삭제를 막는다. 목록의 댓글 수는 현재 페이지 글 번호로 묶어 한 번에 집계한다.

sql/10-seed-posts.sql은 admin 계정과 posts 테이블이 준비된 실습 DB에서 실행한다. 실행할 때마다 105건이 추가되며 그중 13건의 본문에 ‘스터디’가 들어간다.

## 11~13주차 모집과 선착순 신청

프로젝트 루트에서 .\connect-mysql.cmd 를 실행한다. MySQL 사용자 이름으로 root를 사용하면 첫 질문에서 Enter를 누른 뒤 비밀번호를 입력한다. 첫 실행에는 Maven의 WebSocket 의존성 다운로드가 필요하다. Started DemoApplication 메시지가 표시되면 http://127.0.0.1:8080/board 에 접속한다.

- 글쓰기에서 정원을 비우면 일반 글, 1~100을 넣으면 모집글이다. 포스터 파일은 uploads 폴더에 보관한다. 단일 파일은 5MB, 전체 요청은 10MB까지다.
- 모집글 상세에서 바구니에 담고 /cart 에서 일괄 신청한다. 한 글이라도 마감되면 전체가 롤백된다. 본인 신청만 취소할 수 있다. 신청 내역이 있는 회원과 신청자가 남은 모집글은 삭제를 막는다.
- 서로 다른 브라우저 프로필로 작성자와 신청자가 접속한다. 게시판의 실시간 연결 표시를 확인한 뒤 신청·취소와 댓글을 등록한다. 커밋 후 남은 자리가 갱신되고 글쓴이에게 개인 알림이 도착한다. 본인 활동은 개인 알림에서 제외한다.
- 전용 실습 DB에서 admin 회원을 준비하고 sql/11주차_신청테스트.sql 과 sql/13주차_동시성테스트.sql 의 데이터 생성 부분을 한 번씩 실행한다. 제공 SQL에는 공통 비밀번호를 쓰는 테스트 계정과 주석 처리된 초기화 구문이 포함된다. 모집글 번호는 생성 후 직접 확인한다.
- /rush.html 에서 D는 1명, E는 5명, F와 G는 30명을 신청시켜 확인한다. F,G 두 글은 역순 옵션을 사용한다. 같은 회원 실험은 잔여석이 있는 새 모집글에서 진행한다. 13주차 SQL의 확인 쿼리에서 신청 인원과 실제 신청 수가 같고 중복이 0이어야 한다.
