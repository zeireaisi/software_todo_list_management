package todo;
import java.time.Clock;
import todo.cli.Cli;
import todo.repository.*;
import todo.service.*;
public class Main {
    public static void main(String[] args) {
        System.setOut(new java.io.PrintStream(System.out, true, java.nio.charset.StandardCharsets.UTF_8));
        var users = new InMemoryUserRepository();
        var lists = new InMemoryTodoListRepository();
        var tasks = new InMemoryTaskRepository();
        var session = new Session();
        var guard = new AccessGuard(session, lists, tasks);
        new Cli(new AuthService(users, new Pbkdf2Hasher(), session),
                new ListService(lists, tasks, guard),
                new TaskService(tasks, lists, guard, Clock.systemDefaultZone())).run();
    }
}
