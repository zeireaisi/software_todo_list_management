package todo;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import todo.model.Status;
import todo.model.Task;
import todo.model.Priority;
import todo.repository.*;
import todo.service.*;

/** آزمون پذیرش خودبسنده؛ بدون وابستگی خارجی و قابل اجرا با JDK 17+. */
public final class AcceptanceTests {
    private static int passed;
    private static final Clock CLOCK = Clock.fixed(Instant.parse("2027-01-01T12:00:00Z"), ZoneOffset.UTC);

    public static void main(String[] args) {
        Fixture f = new Fixture();
        story1Registration(f);
        story2Login(f);
        story3Logout(f);
        story4CreateList(f);
        story5Overview(f);
        story6DeleteList(f);
        story7AddTask(f);
        story8ViewTasks(f);
        story9EditTask(f);
        story10ChangeStatus(f);
        story11DeleteTask(f);
        story12Overdue(f);
        ownershipAndAtomicity(f);
        System.out.println("PASS: " + passed + " assertions");
    }

    private static void story1Registration(Fixture f) {
        expectApp(() -> f.auth.register("  alice  ", "short"));
        f.auth.register("  alice  ", "password8");
        check(f.users.findByUsername("alice").isPresent(), "trimmed username registered");
        check(!f.users.findByUsername("alice").orElseThrow().passwordHash().equals("password8"), "password is hashed");
        expectApp(() -> f.auth.register("alice", "password8"));
    }
    private static void story2Login(Fixture f) {
        expectApp(() -> f.auth.login("alice", "wrongpass"));
        check(!f.session.loggedIn(), "failed login remains guest");
        f.auth.login(" alice ", "password8");
        check(f.session.loggedIn(), "correct login starts session");
    }
    private static void story3Logout(Fixture f) {
        f.auth.logout();
        check(!f.session.loggedIn(), "logout clears session");
        expectApp(() -> f.lists.overview());
    }
    private static void story4CreateList(Fixture f) {
        f.auth.login("alice", "password8");
        expectApp(() -> f.lists.create("   "));
        expectApp(() -> f.lists.create("x".repeat(41)));
        f.list = f.lists.create(" دانشگاه ");
        expectApp(() -> f.lists.create("دانشگاه"));
        check(f.lists.overview().size() == 1, "one list created");
    }
    private static void story5Overview(Fixture f) {
        check(f.lists.overview().get(0).remaining() == 0, "empty list has zero remaining");
    }
    private static void story6DeleteList(Fixture f) {
        long empty = f.lists.create("خالی");
        f.lists.delete(empty);
        check(f.lists.overview().size() == 1, "empty list deleted");
    }
    private static void story7AddTask(Fixture f) {
        expectApp(() -> f.tasks.add(f.list, " ", "1", ""));
        expectApp(() -> f.tasks.add(f.list, "عنوان", "4", ""));
        expectApp(() -> f.tasks.add(f.list, "عنوان", "1", "2026-12-31"));
        expectApp(() -> f.tasks.add(f.list, "عنوان", "1", "2027-02-30"));
        // تاریخ گذشته و نامعتبر در بالا رد شدند؛ تاریخ امروز مجاز است.
        f.task = f.tasks.add(f.list, "مطالعه", "3", "2027-01-01");
        f.noDueTask = f.tasks.add(f.list, "مرور", "2", "");
        check(f.tasks.get(f.noDueTask).dueDate() == null, "optional due date");
    }
    private static void story8ViewTasks(Fixture f) {
        check(f.tasks.tasksOf(f.list).size() == 2, "tasks visible in owned list");
    }
    private static void story9EditTask(Fixture f) {
        long before = f.tasks.get(f.task).id();
        expectApp(() -> f.tasks.edit(f.task, "عنوان تازه", "1", "2026-01-01"));
        check(f.tasks.get(f.task).id() == before && f.tasks.get(f.task).title().equals("مطالعه"), "invalid edit is atomic");
        f.tasks.edit(f.task, " عنوان تازه ", "1", "");
        check(f.tasks.get(f.task).title().equals("عنوان تازه") && f.tasks.get(f.task).dueDate() == null, "valid edit and due removal");
    }
    private static void story10ChangeStatus(Fixture f) {
        f.tasks.changeStatus(f.task, Status.DONE);
        expectApp(() -> f.tasks.changeStatus(f.task, Status.DONE));
        check(f.lists.overview().get(0).remaining() == 1, "remaining count updated");
        expectApp(() -> f.tasks.edit(f.task, "x", null, null));
        f.tasks.changeStatus(f.task, Status.TODO);
        expectApp(() -> f.tasks.changeStatus(f.task, null));
    }
    private static void story11DeleteTask(Fixture f) {
        long extra = f.tasks.add(f.list, "حذف", "1", "");
        f.tasks.delete(extra);
        check(f.tasks.tasksOf(f.list).size() == 2, "task deleted");
        expectApp(() -> f.lists.delete(f.list)); // حتی وجود کار انجام‌شده مانع حذف فهرست است.
    }
    private static void story12Overdue(Fixture f) {
        long overdue = 999;
        f.taskRepo.save(new Task(overdue, f.list, "عقب‌افتاده", Priority.MEDIUM,
                LocalDate.of(2026, 12, 31), Status.TODO));
        f.taskRepo.save(new Task(1000, f.list, "قدیمی‌تر", Priority.LOW,
                LocalDate.of(2026, 12, 30), Status.TODO));
        f.taskRepo.save(new Task(1001, f.list, "هم‌مهلت", Priority.HIGH,
                LocalDate.of(2026, 12, 31), Status.TODO));
        var overdueTasks = f.tasks.overdue();
        check(overdueTasks.size() == 3, "only unfinished past-due tasks are overdue");
        check(overdueTasks.get(0).task().id() == 1000 && overdueTasks.get(1).task().id() == 999
                && overdueTasks.get(2).task().id() == 1001, "overdue tasks sorted by date then id");
        f.tasks.changeStatus(overdue, Status.DONE);
        check(f.tasks.overdue().size() == 2, "completed task excluded from overdue");
    }
    private static void ownershipAndAtomicity(Fixture f) {
        f.auth.logout();
        f.auth.register("bob", "password8");
        f.auth.login("bob", "password8");
        expectApp(() -> f.tasks.get(f.task));
        expectApp(() -> f.lists.delete(f.list));
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
        passed++;
    }
    private static void expectApp(Runnable action) {
        try { action.run(); throw new AssertionError("Expected AppException"); }
        catch (AppException expected) { passed++; }
    }
    private static final class Fixture {
        final InMemoryUserRepository users = new InMemoryUserRepository();
        final InMemoryTodoListRepository listRepo = new InMemoryTodoListRepository();
        final InMemoryTaskRepository taskRepo = new InMemoryTaskRepository();
        final Session session = new Session();
        final AccessGuard guard = new AccessGuard(session, listRepo, taskRepo);
        final AuthService auth = new AuthService(users, new Pbkdf2Hasher(), session);
        final ListService lists = new ListService(listRepo, taskRepo, guard);
        final TaskService tasks = new TaskService(taskRepo, listRepo, guard, CLOCK);
        long list, task, noDueTask;
    }
}
