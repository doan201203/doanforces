# API Examples

These examples reflect the current controller mappings and DTOs in the backend. IDs, timestamps, tokens, and some nested fields are example values.

Base URL: `http://localhost:8080`

## Response Envelope

Most endpoints return the shared `ApiResponse<T>` shape:

```json
{
  "code": 200,
  "message": "Success",
  "data": {},
  "timestamp": "2026-04-14T09:30:00Z"
}
```

## Auth

### Register

`POST /auth/register`

```json
{
  "username": "alice",
  "email": "alice@example.com",
  "password": "secret123",
  "confirmPassword": "secret123"
}
```

Example response:

```json
{
  "code": 200,
  "message": "Success",
  "data": {
    "id": "usr_123",
    "username": "alice",
    "userAvatar": null,
    "bio": null,
    "activated": false,
    "roles": [
      {
        "id": "role_user",
        "role": "USER"
      }
    ]
  },
  "timestamp": "2026-04-14T09:30:00Z"
}
```

### Verify OTP

`PUT /auth/verify?email=alice@example.com&code=123456`

Example response:

```json
{
  "code": 200,
  "message": "Success",
  "data": null,
  "timestamp": "2026-04-14T09:31:00Z"
}
```

### Login

`POST /auth/login`

```json
{
  "username": "alice",
  "password": "secret123"
}
```

Example response:

```json
{
  "code": 200,
  "message": "Success",
  "data": {
    "username": "alice@example.com",
    "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "refreshToken": "eyJhbGciOiJIUzI1NiJ9..."
  },
  "timestamp": "2026-04-14T09:32:00Z"
}
```

Notes:

- the server also sets a `refreshToken` HTTP-only cookie
- `username` in `LoginResponse` currently contains the user email

### Exchange Google OAuth Code

`POST /auth/login-google/exchange?code=oauth_exchange_code`

Example response:

```json
{
  "code": 200,
  "message": "Success",
  "data": {
    "username": "alice@example.com",
    "accessToken": "eyJhbGciOi...",
    "refreshToken": "eyJhbGciOi..."
  },
  "timestamp": "2026-04-14T09:33:00Z"
}
```

### Refresh

`POST /auth/refresh`

Example response:

```json
{
  "code": 200,
  "message": "Success",
  "data": {
    "username": "alice@example.com",
    "accessToken": "eyJhbGciOi...",
    "refreshToken": "eyJhbGciOi..."
  },
  "timestamp": "2026-04-14T09:34:00Z"
}
```

### Logout

`POST /auth/logout`

Headers:

```http
Authorization: Bearer <access-token>
```

Example response:

```json
{
  "code": 200,
  "message": "Success",
  "data": null,
  "timestamp": "2026-04-14T09:35:00Z"
}
```

## Users

### Get Current User

`GET /users/me`

Example response:

```json
{
  "code": 200,
  "message": "Success",
  "data": {
    "id": "usr_123",
    "username": "alice",
    "userAvatar": null,
    "bio": "Competitive programmer",
    "activated": true,
    "roles": [
      {
        "id": "role_user",
        "role": "USER"
      }
    ]
  },
  "timestamp": "2026-04-14T09:36:00Z"
}
```

### Update Current User

`POST /users/me`

```json
{
  "bio": "Competitive programmer"
}
```

Example response:

```json
{
  "code": 200,
  "message": "Success",
  "data": {
    "id": "usr_123",
    "username": "alice",
    "userAvatar": null,
    "bio": "Competitive programmer",
    "activated": true,
    "roles": [
      {
        "id": "role_user",
        "role": "USER"
      }
    ]
  },
  "timestamp": "2026-04-14T09:37:00Z"
}
```

## Problems

### List Problems

`GET /problems?page=0&size=10&keyword=graph&tags=DP&tags=GREEDY`

Example response:

```json
{
  "code": 200,
  "message": "Success",
  "data": {
    "content": [
      {
        "id": "prob_001",
        "title": "Shortest Path Basics",
        "content": "Given a weighted graph...",
        "inputDescription": "n m followed by edges",
        "outputDescription": "Print the shortest distance",
        "difficulty": 1200,
        "timeLimit": 1000,
        "memoryLimit": 262144,
        "problemTags": [
          "GRAPH",
          "DIJKSTRA"
        ],
        "private": false,
        "createdBy": "admin",
        "createdAt": "2026-04-10T08:00:00Z",
        "updatedAt": "2026-04-10T08:30:00Z",
        "status": "ACCEPTED"
      }
    ],
    "page": {
      "size": 10,
      "number": 0,
      "totalElements": 1,
      "totalPages": 1
    }
  },
  "timestamp": "2026-04-14T09:40:00Z"
}
```

### Get Problem Detail

`GET /problems/prob_001`

Example response:

```json
{
  "code": 200,
  "message": "Success",
  "data": {
    "id": "prob_001",
    "title": "Shortest Path Basics",
    "content": "Given a weighted graph...",
    "inputDescription": "n m followed by edges",
    "outputDescription": "Print the shortest distance",
    "difficulty": 1200,
    "timeLimit": 1000,
    "memoryLimit": 262144,
    "problemTags": [
      "GRAPH",
      "DIJKSTRA"
    ],
    "private": false,
    "createdBy": "admin",
    "createdAt": "2026-04-10T08:00:00Z",
    "updatedAt": "2026-04-10T08:30:00Z",
    "status": null
  },
  "timestamp": "2026-04-14T09:41:00Z"
}
```

### Create Problem

`POST /problems`

```json
{
  "title": "A + B",
  "content": "Given two integers a and b, output a + b.",
  "inputDesc": "Two integers a and b",
  "outputDesc": "One integer",
  "timeLimit": 1000,
  "memoryLimit": 262144,
  "tags": [
    "IMPLEMENTATION"
  ]
}
```

Example response:

```json
{
  "code": 200,
  "message": "Success",
  "data": {
    "id": "prob_002",
    "title": "A + B",
    "content": "Given two integers a and b, output a + b.",
    "inputDescription": "Two integers a and b",
    "outputDescription": "One integer",
    "difficulty": null,
    "timeLimit": 1000,
    "memoryLimit": 262144,
    "problemTags": [
      "IMPLEMENTATION"
    ],
    "private": true,
    "createdBy": "admin",
    "createdAt": "2026-04-14T09:42:00Z",
    "updatedAt": "2026-04-14T09:42:00Z",
    "status": null
  },
  "timestamp": "2026-04-14T09:42:00Z"
}
```

### Update Problem And Upload Testcases

`PUT /problems/prob_002`

Content type: `multipart/form-data`

Example fields:

```text
title=A + B
content=Given two integers a and b, output a + b.
inputDesc=Two integers a and b
outputDesc=One integer
timeLimit=1000
memoryLimit=262144
tags=IMPLEMENTATION
rawTestCaseFile=@testcases.zip
```

Example response:

```json
{
  "code": 200,
  "message": "Success",
  "data": "job_123456",
  "timestamp": "2026-04-14T09:43:00Z"
}
```

The returned string is the testcase processing job ID.

### Check Testcase Processing Job

`GET /problems/jobs/job_123456/status`

Example response:

```json
{
  "code": 200,
  "message": "Success",
  "data": {
    "jobId": "job_123456",
    "status": "SUCCESS",
    "message": "Testcase have been update"
  },
  "timestamp": "2026-04-14T09:44:00Z"
}
```

## Submissions

### Submit Practice Code

`POST /submissions`

```json
{
  "problemId": "prob_001",
  "language": "CPP",
  "sourceCode": "#include <bits/stdc++.h>\nusing namespace std;\nint main(){long long a,b;cin>>a>>b;cout<<a+b;}"
}
```

Example response:

```json
{
  "code": 200,
  "message": "Success",
  "data": {
    "id": "sub_001",
    "userId": "usr_123",
    "problemId": "prob_001",
    "language": "CPP",
    "sourceCode": "#include <bits/stdc++.h>...",
    "status": "PENDING",
    "timePassed": null,
    "memoryPassed": null,
    "errorMessage": null,
    "createdAt": "2026-04-14T09:45:00Z"
  },
  "timestamp": "2026-04-14T09:45:00Z"
}
```

### Get Submission

`GET /submissions/sub_001`

Example response after judging:

```json
{
  "code": 200,
  "message": "Success",
  "data": {
    "id": "sub_001",
    "userId": "usr_123",
    "problemId": "prob_001",
    "language": "CPP",
    "sourceCode": "#include <bits/stdc++.h>...",
    "status": "ACCEPTED",
    "timePassed": 15,
    "memoryPassed": 2048,
    "errorMessage": null,
    "createdAt": "2026-04-14T09:45:00Z"
  },
  "timestamp": "2026-04-14T09:46:00Z"
}
```

### List Submissions

`GET /submissions?problemId=prob_001&userId=usr_123&page=0&size=10`

Example response:

```json
{
  "code": 200,
  "message": "Success",
  "data": {
    "content": [
      {
        "id": "sub_001",
        "userId": "usr_123",
        "problemId": "prob_001",
        "language": "CPP",
        "sourceCode": "#include <bits/stdc++.h>...",
        "status": "ACCEPTED",
        "timePassed": 15,
        "memoryPassed": 2048,
        "errorMessage": null,
        "createdAt": "2026-04-14T09:45:00Z"
      }
    ],
    "page": {
      "size": 10,
      "number": 0,
      "totalElements": 1,
      "totalPages": 1
    }
  },
  "timestamp": "2026-04-14T09:47:00Z"
}
```

## Contests

### Create Contest

`POST /contests`

```json
{
  "title": "Weekly Round 1",
  "description": "Three OI-style problems",
  "startTime": "2026-04-20T12:00:00Z",
  "endTime": "2026-04-20T15:00:00Z"
}
```

Example response:

```json
{
  "code": 200,
  "message": "Success",
  "data": {
    "id": "contest_001",
    "title": "Weekly Round 1",
    "description": "Three OI-style problems",
    "startTime": "2026-04-20T12:00:00Z",
    "endTime": "2026-04-20T15:00:00Z",
    "private": false,
    "author": "alice"
  },
  "timestamp": "2026-04-14T09:50:00Z"
}
```

### List Contests

`GET /contests?page=0&size=20`

Example response:

```json
{
  "code": 200,
  "message": "Success",
  "data": {
    "content": [
      {
        "id": "contest_001",
        "title": "Weekly Round 1",
        "description": "Three OI-style problems",
        "startTime": "2026-04-20T12:00:00Z",
        "endTime": "2026-04-20T15:00:00Z",
        "private": false,
        "author": "alice"
      }
    ],
    "page": {
      "size": 20,
      "number": 0,
      "totalElements": 1,
      "totalPages": 1
    }
  },
  "timestamp": "2026-04-14T09:51:00Z"
}
```

### Get Contest Detail

`GET /contests/contest_001`

Example response:

```json
{
  "code": 200,
  "message": "Success",
  "data": {
    "id": "contest_001",
    "title": "Weekly Round 1",
    "description": "Three OI-style problems",
    "startTime": "2026-04-20T12:00:00Z",
    "endTime": "2026-04-20T15:00:00Z",
    "private": false,
    "problems": [
      {
        "id": "contest_problem_001",
        "problemId": "prob_001",
        "displayId": "A",
        "problemTitle": "Shortest Path Basics",
        "score": 100
      }
    ],
    "isRegistered": true
  },
  "timestamp": "2026-04-14T09:52:00Z"
}
```

### Register For Contest

`POST /contests/contest_001/register`

Example response:

```json
{
  "code": 200,
  "message": "Success",
  "data": {
    "contestId": "contest_001",
    "username": "alice",
    "official": true
  },
  "timestamp": "2026-04-14T09:53:00Z"
}
```

### Submit Code In Contest

`POST /contests/contest_001/problem/A`

```json
{
  "problemId": "prob_001",
  "language": "CPP",
  "sourceCode": "#include <bits/stdc++.h>\nusing namespace std;\nint main(){...}"
}
```

Example response:

```json
{
  "code": 200,
  "message": "Success",
  "data": {
    "id": "sub_010",
    "userId": "usr_123",
    "problemId": "prob_001",
    "language": "CPP",
    "sourceCode": "#include <bits/stdc++.h>...",
    "status": "PENDING",
    "timePassed": null,
    "memoryPassed": null,
    "errorMessage": null,
    "createdAt": "2026-04-14T09:54:00Z"
  },
  "timestamp": "2026-04-14T09:54:00Z"
}
```

## WebSocket Examples

Endpoint:

- `/ws-judge`

Subscribe to:

- `/topic/submission/sub_001`

Example event:

```json
{
  "submissionId": "sub_001",
  "userId": "usr_123",
  "eventType": "STATUS_CHANGED",
  "status": "JUDGING",
  "timePassed": null,
  "memoryPassed": null,
  "errorMessage": null,
  "progress": 50
}
```

Final event example:

```json
{
  "submissionId": "sub_001",
  "userId": "usr_123",
  "eventType": "FINALIZED",
  "status": "ACCEPTED",
  "timePassed": 15,
  "memoryPassed": 2048,
  "errorMessage": null,
  "progress": 100
}
```

## Notes And Caveats

- Some response examples simplify nested objects, especially paginated responses and role objects.
- Contest-related response examples are representative and may contain additional fields depending on mapper output.
- Field names in JSON follow Jackson serialization of the current DTOs, so boolean fields may appear as `private` even when the Java field is named `isPrivate`.
