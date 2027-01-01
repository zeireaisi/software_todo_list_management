package todo.repository;
import java.util.*;
import todo.model.TodoList;
public class InMemoryTodoListRepository implements TodoListRepository {
    private final Map<Long, TodoList> data = new TreeMap<>();
    private long seq;
    public long nextId() { return ++seq; }
    public void save(TodoList l) { data.put(l.id(), l); }
    public Optional<TodoList> findById(long id) { return Optional.ofNullable(data.get(id)); }
    public List<TodoList> findByOwner(long o) { return data.values().stream().filter(l -> l.ownerId() == o).toList(); }
    public void delete(long id) { data.remove(id); }
}
