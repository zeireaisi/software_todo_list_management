package todo.service;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.*;
import todo.model.*;
import todo.repository.*;
public class TaskService {
    public record Overdue(Task task, String listName) {}
    private final TaskRepository tasks;
    private final TodoListRepository lists;
    private final AccessGuard guard;
    private final Clock clock;
    public TaskService(TaskRepository tasks, TodoListRepository lists, AccessGuard guard, Clock clock) {
        this.tasks = tasks; this.lists = lists; this.guard = guard; this.clock = clock;
    }
    public long add(long listId, String title, String priority, String due) {
        guard.list(listId);
        Task t = new Task(tasks.nextId(), listId, title(title), priority(priority), due(due), Status.TODO);
        tasks.save(t);
        return t.id();
    }
    public List<Task> tasksOf(long listId) { guard.list(listId); return tasks.findByList(listId); }
    public Task get(long id) { return guard.task(id); }
    /** null = بدون تغییر؛ due خالی = حذف مهلت. همه پیش از ذخیره اعتبارسنجی می‌شوند. */
    
    public void edit(long id, String title, String priority, String due) {
        Task old = guard.task(id);
        if (old.status() == Status.DONE) throw new AppException("کار انجام‌شده قابل ویرایش نیست");
        tasks.save(new Task(id, old.listId(),
            title == null ? old.title() : title(title),
            priority == null ? old.priority() : priority(priority),
            due == null ? old.dueDate() : due(due), old.status()));
        
    public void changeStatus(long id, Status status) {
        if (status == null) {
            throw new AppException("وضعیت کار نامعتبر است");
        }
    
        Task t = guard.task(id);
    
        if (t.status() == status) {
            throw new AppException("کار از قبل همین وضعیت را دارد");
        }
    
        tasks.save(t.withStatus(status));
    }
    
    public void delete(long id) { guard.task(id); tasks.delete(id); }
    public List<Overdue> overdue() {
        LocalDate today = LocalDate.now(clock);
        return lists.findByOwner(guard.userId()).stream()
            .flatMap(l -> tasks.findByList(l.id()).stream()
                .filter(t -> t.status() == Status.TODO && t.dueDate() != null && t.dueDate().isBefore(today))
                .map(t -> new Overdue(t, l.name())))
            .sorted(Comparator.comparing((Overdue o) -> o.task().dueDate()).thenComparingLong(o -> o.task().id()))
            .toList();
    }
    private String title(String raw) {
        String s = raw == null ? "" : raw.strip();
        int n = s.codePointCount(0, s.length());
        if (n < 1 || n > 80) throw new AppException("عنوان باید ۱ تا ۸۰ نویسه باشد");
        return s;
    }
    private Priority priority(String s) {
        return switch (s == null ? "" : s.strip()) {
            case "1" -> Priority.LOW;
            case "2" -> Priority.MEDIUM;
            case "3" -> Priority.HIGH;
            default -> throw new AppException("اولویت نامعتبر است");
        };
    }
    private LocalDate due(String s) {
        if (s == null || s.isBlank()) return null;
        try {
            LocalDate d = LocalDate.parse(s.strip());
            if (d.isBefore(LocalDate.now(clock))) throw new AppException("مهلت نباید در گذشته باشد");
            return d;
        } catch (DateTimeParseException e) { throw new AppException("تاریخ نامعتبر است (YYYY-MM-DD)"); }
    }
}
