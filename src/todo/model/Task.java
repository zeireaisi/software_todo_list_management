package todo.model;
import java.time.LocalDate;
/** dueDate == null یعنی بدون مهلت */
public record Task(long id, long listId, String title, Priority priority, LocalDate dueDate, Status status) {
    public Task withStatus(Status s) { return new Task(id, listId, title, priority, dueDate, s); }
}
