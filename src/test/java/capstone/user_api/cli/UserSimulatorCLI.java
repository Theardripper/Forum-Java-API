package capstone.user_api.cli;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.concurrent.atomic.AtomicInteger;

public class UserSimulatorCLI {
    private static final String BASE_URL = "http://localhost:8080/auth";
    private static final HttpClient client = HttpClient.newHttpClient();
    private static final AtomicInteger successCount = new AtomicInteger(0);
    private static final AtomicInteger failCount = new AtomicInteger(0);

    public static void main(String[] args) {
        int n = 5;

        System.out.println(">>> Stating simulate " + n + " users...");

        for (int i = 1; i <= n; i++) {
            executeFlowFull(i);
        }

        showResults(successCount.get(), failCount.get());
    }

    private static void executeFlowFull(int index) {
        String username = "User" + index;
        String login = "user" + index + "@test.com";
        String password = "password123";

        try {
            // (POST /auth/register)
            String registerJson = String.format(
                    "{\"username\":\"%s\", \"login\":\"%s\", \"password\":\"%s\"}",
                    username, login, password
            );

            HttpRequest registerRequest = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "/register"))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(registerJson))
                    .build();

            HttpResponse<String> registerResponse = client.send(registerRequest, HttpResponse.BodyHandlers.ofString());

            if (registerResponse.statusCode() == 201) {
                System.out.println("[OK] Users " + index + " registred with sucess in legacy database.");

                String loginJson = String.format("{\"login\":\"%s\", \"password\":\"%s\"}", login, password);

                HttpRequest loginRequest = HttpRequest.newBuilder()
                        .uri(URI.create(BASE_URL + "/login"))
                        .header("Content-Type", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString(loginJson))
                        .build();

                HttpResponse<String> loginResponse = client.send(loginRequest, HttpResponse.BodyHandlers.ofString());

                if (loginResponse.statusCode() == 200) {
                    System.out.println("[OK] Login realized. Token received.");
                    successCount.incrementAndGet();
                } else {
                    System.err.println("[FAIL] Fail in login after register.");
                    failCount.incrementAndGet();
                }
            } else {
                System.err.println("[FAIL] Error in register: " + registerResponse.body());
                failCount.incrementAndGet();
            }

        } catch (Exception e) {
            System.err.println("[ERROR] critic fail in register: " + e.getMessage());
            failCount.incrementAndGet();
        }
    }

    private static void showResults(int success, int fails) {
        System.out.println("\n==============================");
        System.out.println("  SIMULATOR RESUME ");
        System.out.println("==============================");
        System.out.println("Sucess: " + success);
        System.out.println("Fails:   " + fails);
        System.out.println("==============================\n");
    }
}