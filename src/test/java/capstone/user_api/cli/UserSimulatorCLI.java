package capstone.user_api.cli;

public class UserSimulatorCLI {
    public static void main(String[] args) {
        /** Guys It's class is CLI test of our projects, should run in CLI
        **/
        // Validation
        if (args.length == 0) {
            System.out.println("Use: java UserSimulatorCLI <n>");
            return;
        }
        int n = Integer.parseInt(args[0]);

        // Inicialization cont SQA
        int sucess = 0;
        int fails = 0;

        // The stress loop
        for (int i = 1; i <= n; i++) {
            try {
                executeFlowFull(i);
                sucess++;
            } catch (Exception e) {
                System.err.println("Erro no usuário " + i + ": " + e.getMessage());
                fails++;
            }
        }
        // show final results
        showResults(sucess, fails);
    }

    private static void executeFlowFull(int index) {
        System.out.println(">>> Starting flow to users's tests " + index);
    }

    private static void showResults(int success, int failures) {
        System.out.println("\n=== RESUME'S SIMULATOR ===");
        System.out.println("Sucess: " + success);
        System.out.println("Fails: " + failures);
        System.out.println("===========================");
    }
}
