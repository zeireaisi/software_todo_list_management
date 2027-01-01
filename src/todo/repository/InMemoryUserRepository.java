package todo.repository;
import java.util.*;
import todo.model.User;
public class InMemoryUserRepository implements UserRepository {
    private final Map<Long, User> data = new TreeMap<>();
    private long seq;
    public long nextId() { return ++seq; }
    public void save(User u) { data.put(u.id(), u); }
    public Optional<User> findByUsername(String n) {
        return data.values().stream().filter(u -> u.username().equals(n)).findFirst();
    }
}
