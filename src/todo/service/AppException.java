package todo.service;
public class AppException extends RuntimeException {
    public AppException(String m) { super(m); }
    static AppException notFound() { return new AppException("مورد یافت نشد"); }
}
