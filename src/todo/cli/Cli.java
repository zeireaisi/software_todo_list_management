package todo.cli;
import java.util.Scanner;
import todo.model.*;
import todo.repository.DataAccessException;
import todo.service.*;
public class Cli {
    private final AuthService auth;
    private final ListService lists;
    private final TaskService tasks;
    private final Scanner in = new Scanner(System.in, "UTF-8");
    public Cli(AuthService auth, ListService lists, TaskService tasks) {
        this.auth = auth; this.lists = lists; this.tasks = tasks;
    }
    public void run() {
        while (true) {
            System.out.println("\n1)ثبت‌نام 2)ورود 3)خروج 4)فهرست جدید 5)فهرست‌ها 6)حذف فهرست 7)کار جدید 8)کارها 9)ویرایش 10)وضعیت 11)حذف کار 12)عقب‌افتاده 0)پایان");
            try {
                String c = ask("انتخاب");
                if (c.equals("0")) return;
                handle(c);
            } catch (AppException e) { System.out.println(e.getMessage()); }
            catch (DataAccessException e) { System.out.println("خطای دسترسی به داده‌ها"); }
            catch (NumberFormatException e) { System.out.println("مورد یافت نشد"); }
            catch (java.util.NoSuchElementException e) { return; }
        }
    }
    private String ask(String label) { System.out.print(label + ": "); return in.nextLine(); }
    private long id(String label) { return Long.parseLong(ask(label).strip()); }
    private void handle(String c) {
        switch (c) {
            case "1" -> { auth.register(ask("نام کاربری"), ask("رمز")); ok(); }
            case "2" -> { auth.login(ask("نام کاربری"), ask("رمز")); ok(); }
            case "3" -> { auth.logout(); ok(); }
            case "4" -> System.out.println("شناسه: " + lists.create(ask("نام")));
            case "5" -> {
                var all = lists.overview();
                if (all.isEmpty()) System.out.println("فهرستی ندارید");
                all.forEach(l -> System.out.println(l.id() + " | " + l.name() + " | باقی‌مانده: " + l.remaining()));
            }
            case "6" -> { lists.delete(id("شناسه فهرست")); ok(); }
            case "7" -> System.out.println("شناسه: " + tasks.add(id("شناسه فهرست"), ask("عنوان"),
                    ask("اولویت 1کم 2متوسط 3زیاد"), ask("مهلت (خالی=ندارد)")));
            case "8" -> {
                var all = tasks.tasksOf(id("شناسه فهرست"));
                if (all.isEmpty()) System.out.println("این فهرست خالی است");
                all.forEach(t -> System.out.println(show(t)));
            }
            case "9" -> {
                long i = id("شناسه کار");
                tasks.get(i);
                String t = ask("عنوان (خالی=بدون تغییر)"), p = ask("اولویت 1/2/3 (خالی=بدون تغییر)"),
                       d = ask("مهلت (خالی=بدون تغییر، -=حذف)");
                tasks.edit(i, t.isEmpty() ? null : t, p.isEmpty() ? null : p,
                        d.isEmpty() ? null : d.equals("-") ? "" : d);
                ok();
            }
            case "10" -> {
                long i = id("شناسه کار");
                String s = ask("1)انجام‌شده 2)انجام‌نشده");
                if (!s.equals("1") && !s.equals("2")) throw new AppException("گزینه نامعتبر");
                tasks.changeStatus(i, s.equals("1") ? Status.DONE : Status.TODO);
                ok();
            }
            case "11" -> {
                long i = id("شناسه کار");
                tasks.get(i);
                if (ask("حذف شود؟ (y/n)").equalsIgnoreCase("y")) { tasks.delete(i); ok(); }
                else System.out.println("انصراف داده شد");
            }
            case "12" -> {
                var all = tasks.overdue();
                if (all.isEmpty()) System.out.println("کار عقب‌افتاده‌ای ندارید");
                all.forEach(o -> System.out.println(o.listName() + " | " + show(o.task())));
            }
            default -> System.out.println("گزینه نامعتبر");
        }
    }
    private void ok() { System.out.println("انجام شد"); }
    private String show(Task t) {
        String p = switch (t.priority()) { case LOW -> "کم"; case MEDIUM -> "متوسط"; case HIGH -> "زیاد"; };
        return t.id() + " | " + t.title() + " | " + p + " | " + (t.dueDate() == null ? "بدون مهلت" : t.dueDate())
            + " | " + (t.status() == Status.DONE ? "انجام‌شده" : "انجام‌نشده");
    }
}
