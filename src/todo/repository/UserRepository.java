package todo.repository;
import java.util.Optional;
import todo.model.User;
public interface UserRepository {
    long nextId();
    /** درج یا جایگزینی بر اساس id. @throws DataAccessException */
    void save(User user);
    /** Optional خالی: کاربری نیست. @throws DataAccessException خطای دسترسی */
    Optional<User> findByUsername(String username);
}
