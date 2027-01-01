# مدیریت کارهای روزانه | To-Do List

**درس:** اصول طراحی نرم‌افزار – میان‌ترم عملی فردی  
**دانشجو:** زینب رئیسی  
**شماره دانشجویی:** ۴۰۲۱۱۰۸۴  
** GitHub:** https://github.com/zeireaisi/software_todo_list_management.git

## معرفی

برنامه یک ابزار خط فرمان برای مدیریت حساب کاربری، فهرست‌ها و کارهای روزانه است. داده‌ها در حافظه نگهداری می‌شوند؛ بنابراین با پایان برنامه از بین می‌روند. هر کاربر فقط به فهرست‌ها و کارهای متعلق به خودش دسترسی دارد.

## پیش‌نیاز و اجرا

- JDK 17 یا بالاتر
- ترمینال با پشتیبانی UTF-8

اجرای پروژه :

```bash
javac -encoding UTF-8 -d out $(find src -name '*.java')
java -cp out todo.Main
```

در Windows PowerShell می‌توان فایل‌ها را با این فرمان کامپایل کرد:

```powershell
$files = Get-ChildItem -Recurse src -Filter *.java | ForEach-Object { $_.FullName }
javac -encoding UTF-8 -d out $files
java -cp out todo.Main
```

## اجرای آزمون‌های پذیرش

آزمون‌ها مستقل اند و به JUnit یا کتابخانه بیرونی نیاز ندارند:

```bash
javac -encoding UTF-8 -d out $(find src -name '*.java')
javac -encoding UTF-8 -cp out -d test-out $(find test -name '*.java')
java -ea -cp out:test-out todo.AcceptanceTests
```

خروجی اجرای نهایی: `PASS: 34 assertions`.

## قابلیت‌ها

1. ثبت‌نام با نام کاربری یکتا و رمز حداقل ۸ نویسه
2. ورود و خروج
3. ایجاد، مشاهده و حذف فهرست خالی
4. افزودن، مشاهده، ویرایش، تغییر وضعیت و حذف کار
5. مشاهده کارهای عقب‌افتاده
6. کنترل مالکیت برای تمام عملیات پس از ورود

## معماری و مسئولیت‌ها

`CLI → Service → Repository Interface ← InMemory Repository`

- `model`: رکوردهای تغییرناپذیر `User`، `TodoList` و `Task` و مقادیر `Priority` و `Status`
- `cli`: دریافت ورودی و نمایش خروجی؛ فاقد منطق دسترسی مستقیم به مخزن
- `service`: قواعد کسب‌وکار و اعتبارسنجی
- `repository`: قرارداد دسترسی به داده و پیاده‌سازی درون‌حافظه‌ای
- `Main`: ساخت وابستگی‌ها و تزریق آن‌ها از طریق سازنده

### نگاشت داستان‌ها

| داستان | گزینه CLI | سرویس | مخزن‌های مورد استفاده |
|---|---:|---|---|
| ۱ ثبت‌نام | ۱ | AuthService | UserRepository |
| ۲ ورود | ۲ | AuthService | UserRepository |
| ۳ خروج | ۳ | AuthService | — |
| ۴ ایجاد فهرست | ۴ | ListService | TodoListRepository |
| ۵ مشاهده فهرست‌ها | ۵ | ListService | TodoListRepository, TaskRepository |
| ۶ حذف فهرست | ۶ | ListService | TodoListRepository, TaskRepository |
| ۷ افزودن کار | ۷ | TaskService | TaskRepository, TodoListRepository |
| ۸ مشاهده کارها | ۸ | TaskService | TaskRepository, TodoListRepository |
| ۹ ویرایش کار | ۹ | TaskService | TaskRepository, TodoListRepository |
| ۱۰ تغییر وضعیت | ۱۰ | TaskService | TaskRepository, TodoListRepository |
| ۱۱ حذف کار | ۱۱ | TaskService | TaskRepository, TodoListRepository |
| ۱۲ کارهای عقب‌افتاده | ۱۲ | TaskService | TaskRepository, TodoListRepository |

## تصمیم‌های طراحی و SOLID

- **SRP:** رابط خط فرمان، احراز هویت، مدیریت فهرست، مدیریت کار، کنترل مالکیت و هش رمز مسئولیت‌های جدا دارند.
- **OCP و DIP:** سرویس‌ها به واسط مخزن و `PasswordHasher` وابسته‌اند؛ پیاده‌سازی‌ها در `Main` ساخته و از سازنده تزریق می‌شوند.
- **LSP:** پیاده‌سازی مخزن باید قراردادهای واسط را حفظ کند: `Optional.empty()` یا فهرست خالی برای نبود داده و `DataAccessException` برای خطای واقعی دسترسی.
- **ISP:** واسط‌های مخزن بر اساس موجودیت تفکیک شده‌اند.
- **امنیت رمز:** `PBKDF2WithHmacSHA256` با salt تصادفی و مقایسه امن خروجی مشتق‌شده.
- **تغییر اتمیک:** رکوردهای مدل تغییرناپذیرند و مقادیر ویرایش پیش از ذخیره اعتبارسنجی می‌شوند.
- **زمان آزمون‌پذیر:** `Clock` به `TaskService` تزریق می‌شود تا تاریخ امروز در آزمون‌ها ثابت باشد.
- **مهلت اختیاری:** `null` در `Task.dueDate` به معنی «بدون مهلت» است.

## فایل‌های پروژه

- `src/`: کد برنامه
- `test/`: آزمون‌های پذیرش
- `docs/diagrams.md`: کد منبع نمودارهای Mermaid
- `docs/`: مستندات تکمیلی

# software_todo_list_management
