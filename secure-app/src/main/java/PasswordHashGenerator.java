
import org.mindrot.jbcrypt.BCrypt;

public class PasswordHashGenerator {

    public static void main(String[] args) {

        String password = "Admin@123";

        String hashedPassword = BCrypt.hashpw(
            password,
            BCrypt.gensalt(12)
        );

        System.out.println("Password Hash:");
        System.out.println(hashedPassword);
    }
}
