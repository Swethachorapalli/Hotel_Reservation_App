import java.util.regex.Pattern;
public class Test {
    public static void main(String[] args) {
        String[] emails = {"test@test.com", "test@test", "test.com", "a@b.com", " ", "invalid", "a@bXcom"};
        for(String e : emails) {
            System.out.println(e + " : " + Pattern.matches("^(.+)@(.+).com$", e));
        }
    }
}
