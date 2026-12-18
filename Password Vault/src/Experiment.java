
//this class was created for testing purposes so if
//accidentally  added fell free to  skip it please

import java.nio.file.Path;
import java.nio.charset.StandardCharsets;

public class Experiment {
    public static void main(String[] args) throws Exception {
        System.out.println(BreachChecker.sha1Hex("password"));

        System.out.println("password  -> " + BreachChecker.countBreaches("password"));
        System.out.println("random one -> " +
                BreachChecker.countBreaches("Xk9#mLp2$vQ7nR4w"));
    }
}