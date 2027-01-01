package todo.repository;
/** خطای دسترسی به داده؛ با «نتیجه‌ی خالی» فرق دارد. */
public class DataAccessException extends RuntimeException {
    public DataAccessException(String m, Throwable cause) { super(m, cause); }
}
