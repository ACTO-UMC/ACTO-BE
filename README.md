# 🎭 ACTO

일상 속 다양한 역할을 설정하고, 역할에 따른 일정과 목표를 관리하며  
자신의 일상을 하나의 무대처럼 만들어가는 **역할 기반 연극형 일정 관리 서비스**입니다.

---

## ✨ 주요 기능

### 역할 설정
- 사용자별 역할 생성 및 관리

### 캘린더
- 일정 등록, 조회, 수정 및 삭제
- 역할별 일정 관리

### 오늘의 무대
- 오늘의 역할 및 일정 확인
- 일상 활동 기록 및 관리

### 리포트
- 사용자 활동 기록 및 리포트 조회

### 대기실
- 대기실 관련 콘텐츠 조회 및 관리

---

## 🛠️ Tech Stack

### Backend

- Java 21
- Spring Boot
- Spring Data JPA
- Spring Security
- JWT
- QueryDSL
- Flyway
- Gradle

### Database & Cache

- MySQL
- Redis

### Infrastructure

- AWS EC2
- Amazon RDS
- Amazon S3
- Nginx
- Docker
- Docker Compose
- Docker Hub

### CI/CD

- GitHub Actions

---

## 🔀 Git Convention

Git Flow를 기반으로 브랜치를 관리합니다.

### Branch

| Branch | Description |
| --- | --- |
| `main` | 배포 및 안정성이 확인된 코드 |
| `develop` | 개발 코드 통합 |
| `feat/*` | 새로운 기능 개발 |
| `fix/*` | 버그 수정 |
| `hotfix/*` | 긴급 오류 수정 |
| `refactor/*` | 코드 리팩토링 |
| `docs/*` | 문서 작성 및 수정 |
| `test/*` | 테스트 코드 작성 |
| `chore/*` | 환경 설정 및 기타 작업 |

### Branch Naming

```text
타입/이슈번호-작업내용
```

예시

```text
feat/1-social-login
feat/2-role-create
fix/3-login-error
refactor/4-schedule-service
docs/5-readme
chore/6-project-init
```

---

## 💬 Commit Convention

### Commit Message

```text
타입: 작업 내용 #이슈번호
```

예시

```text
feat: 소셜 로그인 기능 구현 #1
feat: 역할 생성 API 구현 #2
fix: 로그인 오류 수정 #3
refactor: 일정 서비스 로직 개선 #4
docs: README 작성 #5
chore: 프로젝트 초기 세팅 #6
```

### Commit Type

| Type | Description |
| --- | --- |
| `feat` | 새로운 기능 추가 |
| `fix` | 버그 수정 |
| `hotfix` | 긴급 오류 수정 |
| `refactor` | 기능 변경 없는 코드 구조 개선 |
| `docs` | 문서 작성 및 수정 |
| `test` | 테스트 코드 작성 및 수정 |
| `style` | 코드 포맷 및 스타일 수정 |
| `chore` | 환경 설정 및 기타 작업 |
| `rename` | 파일 또는 폴더 이름 변경 |
| `remove` | 파일 삭제 |

---

## 🔃 Development Flow

```text
Issue 생성
    ↓
Branch 생성
    ↓
기능 개발
    ↓
Commit & Push
    ↓
Pull Request 생성
    ↓
Code Review
    ↓
Merge
    ↓
Branch 삭제
```

### Development Rules

- 작업 시작 전 Issue를 생성합니다.
- Issue를 기반으로 작업 브랜치를 생성합니다.
- `main`, `develop` 브랜치에는 직접 Push하지 않습니다.
- 작업 완료 후 `develop`을 대상으로 PR을 생성합니다.
- 최소 1명 이상의 Approve를 받은 후 Merge합니다.
- Merge 완료 후 작업 브랜치를 삭제합니다.
- PR에는 관련 Issue 번호를 연결합니다.
