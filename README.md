
# 📅 ScheduleProject - 일정 관리 API

## 1. 프로젝트 소개

Spring Boot와 JPA, MySQL을 활용한 일정 관리 REST API 프로젝트입니다.

일정의 생성, 조회, 수정, 삭제 기능을 제공하며, 일정별 댓글 작성 및 조회 기능을 구현하였습니다.

3 Layer Architecture를 적용하여 각 계층의 역할을 분리하고, DTO를 활용하여 응답 데이터에서 비밀번호가 노출되지 않도록 구현하였습니다.

---

## 2. 개발 환경

| 구분 | 기술 |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot 4.0.10 |
| Build Tool | Gradle |
| Database | MySQL 8.0.46 |
| ORM | Spring Data JPA |
| IDE | IntelliJ IDEA |
| API Test | Postman |
| Library | Lombok |
| Version Control | Git, GitHub |

---

## 3. 구현 기능

### Lv 1. 일정 생성

- 일정 제목, 내용, 작성자명, 비밀번호 저장
- 일정 고유 식별자 ID 자동 생성
- JPA Auditing을 활용한 작성일 및 수정일 자동 관리
- 최초 작성일과 수정일 동일하게 설정
- 응답 데이터에서 비밀번호 제외

### Lv 2. 일정 조회

- 전체 일정 조회
- 작성자명에 따른 선택적 조회
- 수정일 기준 내림차순 정렬
- ID를 이용한 단건 일정 조회
- 응답 데이터에서 비밀번호 제외

### Lv 3. 일정 수정

- 일정 제목과 작성자명 수정
- 비밀번호 일치 여부 검증
- 기존 작성일 유지
- 수정일 자동 갱신

### Lv 4. 일정 삭제

- ID를 이용한 일정 삭제
- 비밀번호 일치 여부 검증
- 일정 삭제 시 해당 일정의 댓글도 함께 삭제

### Lv 5. 댓글 생성

- 특정 일정에 댓글 작성
- 댓글 내용, 작성자명, 비밀번호, 일정 ID 저장
- 댓글 고유 식별자 자동 생성
- JPA Auditing 적용
- 일정당 최대 10개 댓글 작성 제한
- 존재하지 않는 일정에 대한 댓글 작성 차단
- 응답 데이터에서 비밀번호 제외

### Lv 6. 일정 단건 조회 업그레이드

- 일정 단건 조회 시 댓글 목록 함께 반환
- 댓글 작성일 기준 오름차순 정렬
- JPA 연관관계 매핑 없이 scheduleId를 활용하여 조회

### Lv 7. 입력값 검증

- 일정 제목 최대 30자 제한
- 일정 내용 최대 200자 제한
- 댓글 내용 최대 100자 제한
- 작성자명 및 비밀번호 필수 입력
- null, 빈 문자열 및 공백 검증
- Bean Validation 없이 조건문을 활용하여 검증

---

## 4. 프로젝트 구조

```text
com.example.schedule
├── controller
│   ├── ScheduleController.java
│   └── CommentController.java
├── service
│   ├── ScheduleService.java
│   └── CommentService.java
├── repository
│   ├── ScheduleRepository.java
│   └── CommentRepository.java
├── entity
│   ├── Schedule.java
│   └── Comment.java
├── dto
│   ├── ScheduleRequestDto.java
│   ├── ScheduleResponseDto.java
│   ├── ScheduleUpdateRequestDto.java
│   ├── ScheduleDeleteRequestDto.java
│   ├── CommentRequestDto.java
│   └── CommentResponseDto.java
└── ScheduleProjectApplication.java
```

---

## 5. API 명세서

### Base URL

```text
http://localhost:8080
```

### API 목록

| 기능 | Method | URL | 성공 상태 코드 |
|---|---|---|---|
| 일정 생성 | POST | /schedules | 201 Created |
| 전체 일정 조회 | GET | /schedules | 200 OK |
| 작성자별 일정 조회 | GET | /schedules?author={author} | 200 OK |
| 선택 일정 조회 | GET | /schedules/{id} | 200 OK |
| 일정 수정 | PATCH | /schedules/{id} | 200 OK |
| 일정 삭제 | DELETE | /schedules/{id} | 204 No Content |
| 댓글 생성 | POST | /schedules/{scheduleId}/comments | 201 Created |

요청 및 응답 데이터는 JSON 형식을 사용합니다.

별도의 로그인 및 토큰 인증 기능은 구현하지 않았으며, 일정 수정 및 삭제 시 요청 본문으로 전달된 비밀번호를 검증합니다.

---

### 5-1. 일정 생성

- Method: POST
- URL: /schedules
- Content-Type: application/json

#### Request Body

```json
{
    "title": "공부하기",
    "content": "Java 복습하기",
    "author": "강동석",
    "password": "test1234"
}
```

#### Response Body

Status: 201 Created

```json
{
    "id": 2,
    "title": "공부하기",
    "content": "Java 복습하기",
    "author": "강동석",
    "createdAt": "2026-11-30T04:39:51",
    "modifiedAt": "2026-11-30T04:39:51",
    "comments": []
}
```

---

### 5-2. 전체 일정 조회

- Method: GET
- URL: /schedules

#### Query Parameter

| 이름 | 타입 | 필수 여부 | 설명 |
|---|---|---|---|
| author | String | 선택 | 작성자명 |

작성자명이 입력되지 않으면 전체 일정을 조회합니다.

작성자명이 입력되면 해당 작성자의 일정만 조회합니다.

모든 조회 결과는 수정일 기준 내림차순으로 정렬합니다.

#### Response Body

Status: 200 OK

```json
[
    {
        "id": 3,
        "title": "운동하기",
        "content": "헬스장 방문하기",
        "author": "강동석2",
        "createdAt": "2026-11-30T04:39:53",
        "modifiedAt": "2026-11-30T04:39:53",
        "comments": []
    },
    {
        "id": 2,
        "title": "공부하기",
        "content": "Java 복습하기",
        "author": "강동석",
        "createdAt": "2026-11-30T04:39:51",
        "modifiedAt": "2026-11-30T04:39:51",
        "comments": []
    }
]
```

---

### 5-3. 작성자별 일정 조회

- Method: GET
- URL: /schedules?author=강동석

전체 일정 조회 API의 선택적 Query Parameter를 활용합니다.

#### Response Body

Status: 200 OK

```json
[
    {
        "id": 2,
        "title": "공부하기",
        "content": "Java 복습하기",
        "author": "강동석",
        "createdAt": "2026-11-30T04:39:51",
        "modifiedAt": "2026-11-30T04:39:51",
        "comments": []
    }
]
```

---

### 5-4. 선택 일정 조회

- Method: GET
- URL: /schedules/{id}

#### Path Variable

| 이름 | 타입 | 필수 여부 | 설명 |
|---|---|---|---|
| id | Long | 필수 | 일정 고유 식별자 |

#### Response Body

Status: 200 OK

```json
{
    "id": 2,
    "title": "공부하기 수정",
    "content": "Java 복습하기",
    "author": "강동석",
    "createdAt": "2026-11-30T04:39:51",
    "modifiedAt": "2026-11-30T04:41:22",
    "comments": [
        {
            "id": 1,
            "scheduleId": 2,
            "content": "첫 번째 댓글입니다.",
            "author": "강동석",
            "createdAt": "2026-11-30T04:55:50",
            "modifiedAt": "2026-11-30T04:55:50"
        }
    ]
}
```

댓글이 존재하지 않는 경우 빈 배열을 반환합니다.

존재하지 않는 일정은 404 Not Found를 반환합니다.

---

### 5-5. 일정 수정

- Method: PATCH
- URL: /schedules/{id}
- Content-Type: application/json

#### Request Body

```json
{
    "title": "공부하기 수정",
    "author": "강동석",
    "password": "test1234"
}
```

#### Response Body

Status: 200 OK

```json
{
    "id": 2,
    "title": "공부하기 수정",
    "content": "Java 복습하기",
    "author": "강동석",
    "createdAt": "2026-11-30T04:39:51",
    "modifiedAt": "2026-11-30T04:41:22",
    "comments": []
}
```

일정 제목과 작성자명만 수정할 수 있습니다.

비밀번호가 일치하지 않으면 403 Forbidden을 반환합니다.

---

### 5-6. 일정 삭제

- Method: DELETE
- URL: /schedules/{id}
- Content-Type: application/json

#### Request Body

```json
{
    "password": "test1234"
}
```

#### Response

Status: 204 No Content

응답 본문은 존재하지 않습니다.

비밀번호가 일치하지 않으면 403 Forbidden을 반환합니다.

존재하지 않는 일정은 404 Not Found를 반환합니다.

---

### 5-7. 댓글 생성

- Method: POST
- URL: /schedules/{scheduleId}/comments
- Content-Type: application/json

#### Path Variable

| 이름 | 타입 | 필수 여부 | 설명 |
|---|---|---|---|
| scheduleId | Long | 필수 | 댓글을 작성할 일정 ID |

#### Request Body

```json
{
    "content": "첫 번째 댓글입니다.",
    "author": "강동석",
    "password": "comment1234"
}
```

#### Response Body

Status: 201 Created

```json
{
    "id": 1,
    "scheduleId": 2,
    "content": "첫 번째 댓글입니다.",
    "author": "강동석",
    "createdAt": "2026-11-30T04:55:56",
    "modifiedAt": "2026-11-30T04:55:56"
}
```

하나의 일정에는 최대 10개의 댓글만 작성할 수 있습니다.

댓글 개수를 초과하면 400 Bad Request를 반환합니다.

---

## 6. ERD

```mermaid
erDiagram
    SCHEDULES ||--o{ COMMENTS : contains

    SCHEDULES {
        BIGINT id PK
        VARCHAR255 title
        VARCHAR255 content
        VARCHAR255 author
        VARCHAR255 password
        DATETIME created_at
        DATETIME modified_at
    }

    COMMENTS {
        BIGINT id PK
        BIGINT schedule_id
        VARCHAR255 content
        VARCHAR255 author
        VARCHAR255 password
        DATETIME created_at
        DATETIME modified_at
    }
```

### 테이블 설계

#### schedules

| 컬럼명 | 데이터 타입 | 설명 |
|---|---|---|
| id | BIGINT | 기본키, 자동 증가 |
| title | VARCHAR(255) | 일정 제목 |
| content | VARCHAR(255) | 일정 내용 |
| author | VARCHAR(255) | 작성자명 |
| password | VARCHAR(255) | 일정 비밀번호 |
| created_at | DATETIME(6) | 작성일 |
| modified_at | DATETIME(6) | 수정일 |

#### comments

| 컬럼명 | 데이터 타입 | 설명 |
|---|---|---|
| id | BIGINT | 기본키, 자동 증가 |
| schedule_id | BIGINT | 일정 식별자 |
| content | VARCHAR(255) | 댓글 내용 |
| author | VARCHAR(255) | 작성자명 |
| password | VARCHAR(255) | 댓글 비밀번호 |
| created_at | DATETIME(6) | 작성일 |
| modified_at | DATETIME(6) | 수정일 |

### 관계 설명

- 일정과 댓글은 논리적으로 1:N 관계입니다.
- 하나의 일정에는 0~10개의 댓글을 작성할 수 있습니다.
- schedule_id를 사용하여 일정과 댓글을 연결합니다.
- JPA 연관관계 매핑 및 물리적 외래키 제약조건은 사용하지 않았습니다.
- 일정의 존재 여부와 댓글 삭제는 Service 계층에서 관리합니다.
- 글자 수 제한은 Service 계층에서 검증합니다.

---

## 7. 예외 처리

| 상태 코드 | 발생 조건 |
|---|---|
| 200 OK | 일정 조회 및 수정 성공 |
| 201 Created | 일정 및 댓글 생성 성공 |
| 204 No Content | 일정 삭제 성공 |
| 400 Bad Request | 필수 입력값 누락 |
| 400 Bad Request | 입력값 길이 제한 초과 |
| 400 Bad Request | 댓글 최대 개수 초과 |
| 403 Forbidden | 비밀번호 불일치 |
| 404 Not Found | 존재하지 않는 일정 |

### 예외 응답 예시

```json
{
    "timestamp": "2026-11-29T20:03:08Z",
    "status": 400,
    "error": "Bad Request",
    "path": "/schedules"
}
```

ResponseStatusException을 활용하여 잘못된 요청에 적절한 HTTP 상태 코드를 반환하도록 구현하였습니다.

---

## 8. 주요 구현 방식

### DTO 사용

Entity를 그대로 반환할 경우 비밀번호와 같은 내부 데이터가 노출될 수 있습니다.

Request DTO와 Response DTO를 분리하여 필요한 데이터만 전달하도록 구현하였습니다.

### JPA Auditing

@EnableJpaAuditing, @CreatedDate, @LastModifiedDate를 활용하여 작성일과 수정일을 자동으로 관리하였습니다.

### Dirty Checking

@Transactional이 적용된 상태에서 조회한 Entity의 값을 변경하여 JPA의 변경 감지 기능을 활용하였습니다.

수정 응답에 변경된 수정일이 반영되도록 flush()를 호출하였습니다.

### 댓글 작성 제한

countByScheduleId()를 활용하여 댓글의 개수를 확인하고, 10개 이상인 경우 추가 작성을 제한하였습니다.

동시 요청으로 인해 댓글 개수 제한을 초과하는 문제를 방지하기 위해 비관적 쓰기 잠금(PESSIMISTIC_WRITE)을 적용하였습니다.

### 입력값 검증

Bean Validation 대신 Java의 if 조건문, isBlank(), length()를 활용하여 입력값을 검증하였습니다.

### 데이터베이스 비밀번호 관리

MySQL 접속 비밀번호는 소스코드에 직접 작성하지 않고 DB_PASSWORD 환경변수를 통해 관리하였습니다.

---

## 9. 실행 방법

### 1. MySQL 데이터베이스 생성

```sql
CREATE DATABASE IF NOT EXISTS schedule;
```

### 2. application.properties 설정

```properties
spring.application.name=schedule

spring.datasource.url=jdbc:mysql://localhost:3306/schedule
spring.datasource.username=root
spring.datasource.password=${DB_PASSWORD}

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
```

### 3. 환경변수 설정

IntelliJ 실행 구성의 환경 변수에 DB_PASSWORD를 추가하고 본인의 MySQL 비밀번호를 입력합니다.

### 4. 서버 실행

ScheduleProjectApplication.java를 실행합니다.

### 5. API 테스트

Postman을 이용하여 localhost:8080으로 요청을 전달합니다.

---

## 10. 과제 필수 질문

### Q1. 3 Layer Architecture를 적절히 적용했는가? 왜 이러한 구조가 필요한가?

이번 프로젝트에서는 Controller, Service, Repository의 역할을 분리하여 3 Layer Architecture를 적용하였습니다.

Controller는 클라이언트의 HTTP 요청을 받아 필요한 데이터를 Service에 전달하고, 처리 결과를 ResponseEntity를 통해 반환합니다.

Service는 일정 생성, 조회, 수정, 삭제, 비밀번호 검증, 댓글 개수 제한 및 입력값 검증과 같은 비즈니스 로직을 처리합니다.

Repository는 JpaRepository를 상속받아 데이터베이스에 접근하고 데이터를 저장하거나 조회하는 역할을 담당합니다.

이러한 구조를 사용하는 이유는 각 계층의 책임을 분리하여 코드의 가독성과 유지보수성을 높이기 위해서입니다.

모든 기능을 하나의 클래스에서 처리하면 코드가 복잡해지고, 특정 기능을 수정할 때 다른 기능에도 영향을 줄 수 있습니다.

반면 각 계층의 역할을 분리하면 문제가 발생했을 때 어느 부분에서 문제가 발생했는지 파악하기 쉬우며, 기능 추가 및 수정도 편리해집니다.

### Q2. @RequestParam, @PathVariable, @RequestBody의 특징은 무엇인가?

#### @RequestParam

URL의 Query Parameter를 통해 전달된 값을 받는 어노테이션입니다.

이번 프로젝트에서는 작성자명을 기준으로 일정을 선택적으로 조회할 때 사용하였습니다.

```java
@RequestParam(required = false) String author
```

요청 예시:

```text
GET /schedules?author=강동석
```

required = false를 사용하여 작성자명이 전달되지 않아도 전체 일정을 조회할 수 있도록 구현하였습니다.

#### @PathVariable

URL 경로에 포함된 값을 변수로 전달받는 어노테이션입니다.

이번 프로젝트에서는 특정 일정의 ID를 이용하여 조회, 수정, 삭제할 때 사용하였습니다.

```java
@PathVariable Long id
```

요청 예시:

```text
GET /schedules/2
```

위 요청에서 숫자 2가 id 변수로 전달됩니다.

#### @RequestBody

HTTP 요청 본문의 데이터를 Java 객체로 변환하여 전달받는 어노테이션입니다.

이번 프로젝트에서는 JSON 형식으로 전달된 데이터를 Request DTO로 변환할 때 사용하였습니다.

```java
@RequestBody ScheduleRequestDto requestDto
```

요청 예시:

```json
{
    "title": "공부하기",
    "content": "Java 복습하기",
    "author": "강동석",
    "password": "test1234"
}
```

세 어노테이션은 모두 클라이언트의 요청 데이터를 전달받는 역할을 하지만, 데이터를 전달받는 위치와 방식에 차이가 있습니다.

---

## 11. 테스트 및 트러블슈팅

Postman을 이용하여 API의 정상 동작과 예외 상황을 테스트하였습니다.

### 확인한 주요 테스트

- 일정 생성 시 201 Created 반환
- 일정 조회 시 200 OK 반환
- 수정일 기준 내림차순 정렬 확인
- 올바른 비밀번호를 통한 일정 수정
- 잘못된 비밀번호 입력 시 403 Forbidden 반환
- 일정 삭제 시 204 No Content 반환
- 삭제된 일정 재삭제 시 404 Not Found 반환
- 댓글 생성 및 추가 작성 제한 확인
- 존재하지 않는 일정의 댓글 작성 차단
- 일정 단건 조회 시 댓글 목록 반환
- 일정 제목 및 내용 길이 초과 요청 차단
- 필수 입력값 누락 및 빈 문자열 요청 차단

### 트러블슈팅

#### MySQL 명령어 인식 오류

MySQL 명령어를 실행하는 과정에서 CommandNotFoundException이 발생하였습니다.

MySQL 서비스 등록 여부를 확인하고 설치 및 실행 상태를 점검한 뒤 MySQL Command Line Client를 통해 데이터베이스를 생성하였습니다.

#### 환경변수 설정 오류

IntelliJ 실행 구성에서 DB_PASSWORD를 활성화된 프로파일 입력란에 잘못 작성하였습니다.

환경 변수 입력란으로 이동하여 MySQL 연결에 성공하였습니다.

#### Repository 메서드 인식 오류

CommentService에서 findByIdForUpdate()를 호출하는 과정에서 해당 메서드가 아직 ScheduleRepository에 정의되지 않아 오류가 표시되었습니다.

ScheduleRepository에 메서드를 정의한 뒤 서버를 정상적으로 실행할 수 있었습니다.

---

## 12. 향후 개선 사항

- 일정 및 댓글 비밀번호 암호화
- 공통 입력값 검증 로직 분리
- 전역 예외 처리 및 상세 오류 메시지 반환
- JPA 연관관계 매핑 적용
- 데이터베이스 외래키 제약조건 적용
- 자동화 테스트 코드 작성
- 입력값 경계 조건 및 동시 요청 테스트 보완

---

## 13. 프로젝트 회고

이번 프로젝트를 통해 기존 Java 콘솔 프로그램과 달리 HTTP 요청을 기반으로 동작하는 서버 프로그램의 구조를 경험하였습니다.

Spring Boot와 JPA를 활용하여 MySQL과 연결하고, Controller, Service, Repository가 각각 어떤 역할을 담당하는지 학습하였습니다.

특히 DTO를 통한 데이터 전달, JPA Auditing을 통한 시간 관리, 비밀번호 검증 및 HTTP 상태 코드를 활용한 예외 처리에 대해 학습할 수 있었습니다.

아직 Spring Boot와 JPA의 내부 동작 원리에 대해서는 추가적인 학습이 필요하며, 이번 프로젝트를 기반으로 부족한 부분을 복습할 예정입니다.
