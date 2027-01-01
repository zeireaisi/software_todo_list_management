package todo.repository;
import java.util.*;
import todo.model.Task;
public class InMemoryTaskRepository implements TaskRepository {
    private final Map<Long, Task> data = new TreeMap<>();
    private long seq;
    public long nextId() { return ++seq; }
    public void save(Task t) { data.put(t.id(), t); }
    public Optional<Task> findById(long id) { return Optional.ofNullable(data.get(id)); }
    public List<Task> findByList(long l) { return data.values().stream().filter(t -> t.listId() == l).toList(); }
    public void delete(long id) { data.remove(id); }
}
