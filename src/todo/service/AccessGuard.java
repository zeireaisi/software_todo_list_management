package todo.service;
import todo.model.*;
import todo.repository.*;
/** محدودیت مشترک: هر کاربر فقط داده‌ی خودش */
public class AccessGuard {
    private final Session session;
    private final TodoListRepository lists;
    private final TaskRepository tasks;
    public AccessGuard(Session session, TodoListRepository lists, TaskRepository tasks) {
        this.session = session; this.lists = lists; this.tasks = tasks;
    }
    long userId() { return session.requireUserId(); }
    TodoList list(long id) {
        long me = userId();
        return lists.findById(id).filter(l -> l.ownerId() == me).orElseThrow(AppException::notFound);
    }
    Task task(long id) {
        userId();
        Task t = tasks.findById(id).orElseThrow(AppException::notFound);
        list(t.listId());
        return t;
    }
}
