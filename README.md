# 자바웹프로그래밍 2주차

Java 25와 Spring Boot 4.1.1로 만든 Maven 프로젝트입니다. VS Code에서 이 폴더를 열고 DemoApplication.java에서 Ctrl+F5를 누르세요. 터미널에서는 `.\mvnw.cmd spring-boot:run`으로 실행할 수 있습니다.

1. [메인 화면](http://localhost:8080/)에서 **홈페이지 메인**을 누릅니다.
2. 인사말 아래의 **두번째 헬로 페이지**를 누릅니다.
3. 다섯 줄의 문장을 확인하고 **홈페이지 메인**으로 돌아옵니다.

[메인 화면 소스](src/main/resources/templates/index.html) · [컨트롤러](src/main/java/com/example/demo/DemoController.java)

## 3주차 포트폴리오

[메인 템플릿](src/main/resources/templates/index.html)은 TemplateMo 578과 Bootstrap 5.1.3을 사용한다. 프로필에는 템플릿에 포함된 샘플 이미지를 사용했다. 웹 개발, 인공지능, 게임 개발, 게임 UX 카드에서 각 상세 페이지가 새 탭으로 열린다. [웹 상세 페이지](src/main/resources/public/detailed_web.html)는 강의 추가 자료의 화면 구성을 활용했다. 문의 폼은 작성한 초안을 로컬 파일로 저장한다. 2주차 메인 화면은 /week2에서 확인할 수 있다.

성능 측정은 Chrome 개발자 도구의 Lighthouse에서 Performance와 Navigation을 선택한 뒤 Desktop과 Mobile을 각각 실행한다. 두 환경의 LCP와 TBT, 렌더링을 지연시키는 요청 및 이미지 전송량을 비교한다. 실제 점수와 원인 순위는 실행 환경에 따라 달라진다.
