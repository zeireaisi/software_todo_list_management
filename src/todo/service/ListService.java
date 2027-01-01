package todo.service;
import java.util.List;
import todo.model.*;
import todo.repository.*;
public class ListService {
    public record Summary(long id, String name, long remaining) {}
    private final TodoListRepository lists;
    private final TaskRepository tasks;
    private final AccessGuard guard;
    public ListService(TodoListRepository lists, TaskRepository tasks, AccessGuard guard) {
        this.lists = lists; this.tasks = tasks; this.guard = guard;
    }
    public long create(String rawName) {
        long me = guard.userId();
        String name = rawName == null ? "" : rawName.strip();
        int n = name.codePointCount(0, name.length());
        if (n < 1 || n > 40) throw new AppException("نام فهرست باید ۱ تا ۴۰ نویسه باشد");
        if (lists.findByOwner(me).stream().anyMatch(l -> l.name().equals(name))) throw new AppException("این نام تکراری است");
        long id = lists.nextId();
        lists.save(new TodoList(id, me, name));
        return id;
    }
    public List<Summary> overview() {
        return lists.findByOwner(guard.userId()).stream().map(l -> new Summary(l.id(), l.name(),
            tasks.findByList(l.id()).stream().filter(t -> t.status() == Status.TODO).count())).toList();
    }
    public void delete(long id) {
        guard.list(id);
        if (!tasks.findByList(id).isEmpty()) throw new AppException("فهرست خالی نیست و حذف نمی‌شود");
        lists.delete(id);
    }
}
