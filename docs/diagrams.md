# نمودارهای UML و تحلیل دامنه

این فایل منبع قابل ویرایش نمودارهاست. نمودارها با ساختار کد نهایی هم‌راستا هستند.

## ۱. داستان دامنه و فعالیت‌های اصلی

```mermaid
flowchart LR
  Guest((مهمان)) -->|۱ ثبت‌نام| Auth[حساب کاربری]
  Guest -->|۲ ورود| Auth
  User((کاربر واردشده)) -->|۳ خروج| Auth
  User -->|۴ ایجاد| List[فهرست]
  User -->|۵ مشاهده| List
  User -->|۶ حذف فهرست خالی| List
  User -->|۷ افزودن| Task[کار]
  User -->|۸ مشاهده| Task
  User -->|۹ ویرایش| Task
  User -->|۱۰ تغییر وضعیت| Task
  User -->|۱۱ حذف با تأیید| Task
  User -->|۱۲ مشاهده عقب‌افتاده‌ها| Task
  Task -->|تعلق به یک فهرست| List
  List -->|متعلق به یک کاربر| User
```

### مسیرهای جایگزین

```mermaid
flowchart TD
  A[درخواست کاربر] --> B{وضعیت نشست معتبر است؟}
  B -- خیر --> X[رد: ابتدا وارد حساب شوید]
  B -- بله --> C{شناسه وجود دارد و متعلق به کاربر است؟}
  C -- خیر --> Y[رد: مورد یافت نشد]
  C -- بله --> D{ورودی‌ها و قواعد عملیات معتبرند؟}
  D -- خیر --> Z[رد بدون تغییر داده]
  D -- بله --> E{عملیات نیازمند تأیید حذف است؟}
  E -- بله --> F{کاربر تأیید کرد؟}
  F -- خیر --> G[انصراف؛ داده باقی می‌ماند]
  F -- بله --> H[ذخیره تغییر]
  E -- خیر --> H
```

## ۲. مدل دامنه و نمودار کلاس

- موجودیت‌ها: `User`, `TodoList`, `Task`
- مقادیر دامنه: `Priority`, `Status`, و `LocalDate` اختیاری برای مهلت
- رابطه‌ها: هر `User` صفر تا چند `TodoList` دارد؛ هر `TodoList` صفر تا چند `Task` دارد؛ هر `Task` دقیقاً به یک فهرست تعلق دارد.

```mermaid
classDiagram
  class User { +long id; +String username; +String passwordHash }
  class TodoList { +long id; +long ownerId; +String name }
  class Task { +long id; +long listId; +String title; +Priority priority; +LocalDate dueDate; +Status status; +withStatus(Status) Task }
  class Priority { <<enumeration>>; LOW; MEDIUM; HIGH }
  class Status { <<enumeration>>; TODO; DONE }
  class Cli { +run(); -handle(String); -ask(String) String }
  class AuthService { +register(String,String); +login(String,String); +logout() }
  class ListService { +create(String) long; +overview() List; +delete(long) }
  class TaskService { +add(long,String,String,String) long; +tasksOf(long) List; +get(long) Task; +edit(long,String,String,String); +changeStatus(long,Status); +delete(long); +overdue() List }
  class AccessGuard { +userId() long; +list(long) TodoList; +task(long) Task }
  class Session { +loggedIn() boolean; +requireUserId() long }
  class UserRepository { <<interface>>; +nextId() long; +save(User); +findByUsername(String) Optional }
  class TodoListRepository { <<interface>>; +nextId() long; +save(TodoList); +findById(long) Optional; +findByOwner(long) List; +delete(long) }
  class TaskRepository { <<interface>>; +nextId() long; +save(Task); +findById(long) Optional; +findByList(long) List; +delete(long) }
  class PasswordHasher { <<interface>>; +hash(String) String; +matches(String,String) boolean }
  class InMemoryUserRepository
  class InMemoryTodoListRepository
  class InMemoryTaskRepository
  class Pbkdf2Hasher
  User "1" --> "0..*" TodoList : ownerId
  TodoList "1" --> "0..*" Task : listId
  Task --> Priority
  Task --> Status
  Cli --> AuthService
  Cli --> ListService
  Cli --> TaskService
  AuthService --> UserRepository
  AuthService --> PasswordHasher
  AuthService --> Session
  ListService --> TodoListRepository
  ListService --> TaskRepository
  ListService --> AccessGuard
  TaskService --> TaskRepository
  TaskService --> TodoListRepository
  TaskService --> AccessGuard
  AccessGuard --> Session
  AccessGuard --> TodoListRepository
  AccessGuard --> TaskRepository
  UserRepository <|.. InMemoryUserRepository
  TodoListRepository <|.. InMemoryTodoListRepository
  TaskRepository <|.. InMemoryTaskRepository
  PasswordHasher <|.. Pbkdf2Hasher
```

## ۳. نمودار شیء

```mermaid
flowchart LR
  U["u1: User<br/>id=1, username=alice"] --- L["l1: TodoList<br/>id=1, ownerId=1, name=دانشگاه"]
  L --- T["t1: Task<br/>id=1, listId=1, priority=HIGH, status=TODO"]
```

## ۴. نمودار فعالیت – افزودن کار (داستان ۷)

```mermaid
flowchart TD
  S((شروع)) --> A{نشست فعال است؟}
  A -- خیر --> R[رد درخواست]
  A -- بله --> B{فهرست متعلق به کاربر است؟}
  B -- خیر --> R
  B -- بله --> C{عنوان، اولویت و مهلت معتبرند؟}
  C -- خیر --> R
  C -- بله --> D[ساخت Task با وضعیت TODO]
  D --> E[ذخیره از طریق TaskRepository]
  E --> F((پایان))
  R --> F
```

## ۵. نمودار کامپوننت

```mermaid
flowchart LR
  Main[Main / Composition Root] --> CLI[CLI]
  Main --> Services[Service Objects]
  Main --> Memory[In-Memory Repositories]
  CLI --> Services
  Services --> Interfaces[Repository Interfaces]
  Memory -. implements .-> Interfaces
  Services --> Model[Domain Model]
  Memory --> Model
  Auth[AuthService] --> Hasher[PasswordHasher]
  PBKDF[PBKDF2Hasher] -. implements .-> Hasher
```

## ۶. نمودار استقرار

```mermaid
flowchart TB
  subgraph UserDevice[رایانه کاربر]
    Terminal[Terminal]
    subgraph JVM[JVM]
      Main[todo.Main]
      CLI[CLI]
      Service[Services]
      Repo[In-Memory Repositories]
      Data[(Heap Memory)]
      Main --> CLI
      CLI --> Service
      Service --> Repo
      Repo --> Data
    end
    Terminal --> Main
  end
```

## ۷. نمودار توالی – ورود موفق/ناموفق

```mermaid
sequenceDiagram
  actor User
  participant CLI
  participant Auth as AuthService
  participant Repo as UserRepository
  participant Hash as PasswordHasher
  participant Session
  User->>CLI: نام کاربری و رمز
  CLI->>Auth: login(username,password)
  Auth->>Repo: findByUsername(username)
  Repo-->>Auth: Optional<User>
  alt کاربر یافت شد و رمز درست است
    Auth->>Hash: matches(password,passwordHash)
    Hash-->>Auth: true
    Auth->>Session: start(userId)
    Auth-->>CLI: موفق
  else کاربر یافت نشد یا رمز نادرست است
    Auth-->>CLI: AppException
    Note over Session: نشست مهمان باقی می‌ماند
  end
```
