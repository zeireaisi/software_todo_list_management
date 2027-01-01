package todo.service;
public class Session {
    private Long userId;
    public boolean loggedIn() { return userId != null; }
    void start(long id) { userId = id; }
    void end() { userId = null; }
    long requireUserId() {
        if (userId == null) throw new AppException("ابتدا وارد حساب شوید");
        return userId;
    }
}
