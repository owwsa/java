import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;
import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpClient;



public class BreachChecker {

    static String sha1Hex (String text) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-1");
        byte [] hash = md.digest(text.getBytes(StandardCharsets.UTF_8));

        StringBuilder sb = new StringBuilder();
        for (byte b : hash) {
            sb.append(String.format("%02X", b));
        }
        return sb.toString();
    }

    //returns how many times the password appears in breaches (0=safe)
    static int countBreaches(String password) throws Exception {
        String hash = sha1Hex(password);//40 hex chars
        String prefix=hash.substring(0, 5);// first 5
        String suffix=hash.substring(5); // the remaining

        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request=HttpRequest.newBuilder()
                .uri(URI.create("https://api.pwnedpasswords.com/range/" + prefix))
                .build();
        HttpResponse<String> response=
                client.send(request,HttpResponse.BodyHandlers.ofString());

        for(String line: response.body().split("\n")) {
            String[] parts = line.split(":");
            if (parts[0].trim().equalsIgnoreCase(suffix)) {
                return Integer.parseInt(parts[1].trim());
            }
        }

        return 0;

    }




}// public class
