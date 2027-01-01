package todo.repository;
import java.util.*;
import todo.model.TodoList;
public interface TodoListRepository {
    long nextId();
    /** درج یا جایگزینی. @throws DataAccessException */
    void save(TodoList list);
    /** Optional خالی: وجود ندارد. @throws DataAccessException */
    Optional<TodoList> findById(long id);
    /** به ترتیب id؛ فهرست خالی: موردی نیست. @throws DataAccessException */
    List<TodoList> findByOwner(long ownerId);
    /** حذف؛ نبودن id خطا نیست. @throws DataAccessException */
    void delete(long id);
}
