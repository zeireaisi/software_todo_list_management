package todo.service;
import todo.model.User;
import todo.repository.UserRepository;
public class AuthService {
    private final UserRepository users;
    private final PasswordHasher hasher;
    private final Session session;
    public AuthService(UserRepository users, PasswordHasher hasher, Session session) {
        this.users = users; this.hasher = hasher; this.session = session;
    }
    public void register(String username, String password) {
        requireGuest();
        String name = username == null ? "" : username.strip();
        if (name.isEmpty() || password == null || password.isEmpty()) throw new AppException("نام کاربری و رمز الزامی است");
        if (password.codePointCount(0, password.length()) < 8) throw new AppException("رمز باید دست‌کم ۸ نویسه باشد");
        if (users.findByUsername(name).isPresent()) throw new AppException("نام کاربری تکراری است");
        users.save(new User(users.nextId(), name, hasher.hash(password)));
    }
    public void login(String username, String password) {
        requireGuest();
        String name = username == null ? "" : username.strip();
        String secret = password == null ? "" : password;
        User u = users.findByUsername(name)
            .filter(x -> hasher.matches(secret, x.passwordHash()))
            .orElseThrow(() -> new AppException("نام کاربری یا رمز نادرست است"));
        session.start(u.id());
    }
    public void logout() { session.requireUserId(); session.end(); }
    private void requireGuest() { if (session.loggedIn()) throw new AppException("ابتدا خارج شوید"); }
}
