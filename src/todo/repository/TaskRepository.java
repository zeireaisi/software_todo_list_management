package todo.repository;
import java.util.*;
import todo.model.Task;
public interface TaskRepository {
    long nextId();
    /** درج یا جایگزینی. @throws DataAccessException */
    void save(Task task);
    /** Optional خالی: وجود ندارد. @throws DataAccessException */
    Optional<Task> findById(long id);
    /** به ترتیب id؛ فهرست خالی: کاری نیست. @throws DataAccessException */
    List<Task> findByList(long listId);
    /** حذف؛ نبودن id خطا نیست. @throws DataAccessException */
    void delete(long id);
}
