import java.util.Scanner;

public class LoginUI {

    private final Scanner scanner;
    private final LoginService loginService;
    private final ConsoleStyler styler;

    public LoginUI() {
        this.scanner = new Scanner(System.in);
        this.loginService = new LoginService();
        this.styler = new ConsoleStyler();
    }

    public SessionManager.Session showLoginScreen() {
        if (CredentialManager.hasSavedCredentials()) {
            LoginService.LoginResult autoResult = loginService.tryAutoLogin();
            if (autoResult.isSuccess()) {
                styler.printSuccess(autoResult.getMessage());
                return autoResult.getSession();
            }
            styler.printWarning("Connexion automatique échouée. " + autoResult.getMessage());
            styler.printInfo("Veuillez vous connecter manuellement.");
            CredentialManager.clearCredentials();
        }

        while (true) {
            showHeader();
            showRoleSelection();
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    SessionManager.Session adminSession = handleLogin("admin");
                    if (adminSession != null) return adminSession;
                    break;
                case "2":
                    SessionManager.Session clientSession = handleLogin("client");
                    if (clientSession != null) return clientSession;
                    break;
                case "3":
                    showRegistrationForm();
                    break;
                case "0":
                    styler.printInfo("Merci et à bientôt !");
                    return null;
                default:
                    styler.printError("Choix invalide. Veuillez entrer 0, 1, 2 ou 3.");
            }
        }
    }

    private void showHeader() {
        styler.clearScreen();
        styler.printDivider("═", 60);
        styler.printCentered("SUPERMARCHÉ  -  SYSTÈME DE GESTION", 60);
        styler.printDivider("═", 60);
        System.out.println();
    }

    private void showRoleSelection() {
        System.out.println("  ┌──────────────────────────────────────────┐");
        System.out.println("  │         MENU DE CONNEXION               │");
        System.out.println("  ├──────────────────────────────────────────┤");
        System.out.println("  │  1.  Connexion Administrateur           │");
        System.out.println("  │  2.  Connexion Client                   │");
        System.out.println("  │  3.  Créer un compte client             │");
        System.out.println("  │  0.  Quitter                            │");
        System.out.println("  └──────────────────────────────────────────┘");
        System.out.print("  ➤  Votre choix : ");
    }

    private SessionManager.Session handleLogin(String expectedRole) {
        styler.printSection(expectedRole.equals("admin") ? "CONNEXION ADMINISTRATEUR" : "CONNEXION CLIENT");

        System.out.print("  Nom d'utilisateur : ");
        String username = scanner.nextLine().trim();

        System.out.print("  Mot de passe      : ");
        String password = scanner.nextLine().trim();

        System.out.println();
        styler.printInfo("Vérification des identifiants...");

        boolean rememberMe = askRememberMe();

        LoginService.LoginResult result = loginService.authenticate(username, password, rememberMe);

        if (result.isSuccess()) {
            SessionManager.Session session = result.getSession();
            if (session.getRole().equals(expectedRole)) {
                styler.printSuccess(result.getMessage());
                System.out.println();
                styler.printInfo("Session : " + session.getToken().substring(0, 8)
                    + "... | Rôle : " + session.getRole());
                System.out.println();
                return session;
            } else {
                styler.printError("Accès refusé : vous n'avez pas le rôle '"
                    + expectedRole + "' requis.");
                loginService.logout(session.getToken());
                return null;
            }
        } else {
            styler.printError(result.getMessage());
            System.out.println();
            return null;
        }
    }

    private boolean askRememberMe() {
        System.out.print("  Se souvenir de moi ? (o/N) : ");
        String response = scanner.nextLine().trim().toLowerCase();
        return response.equals("o") || response.equals("oui")
            || response.equals("y") || response.equals("yes");
    }

    private void showRegistrationForm() {
        styler.printSection("CRÉATION DE COMPTE CLIENT");

        String username;
        while (true) {
            System.out.print("  Nom d'utilisateur : ");
            username = scanner.nextLine().trim();
            InputValidator.ValidationResult result = InputValidator.validateUsername(username);
            if (result.isValid()) break;
            styler.printError(result.getErrorMessage());
        }

        String password;
        while (true) {
            System.out.print("  Mot de passe      : ");
            password = scanner.nextLine().trim();
            InputValidator.ValidationResult result = InputValidator.validatePassword(password);
            if (result.isValid()) {
                System.out.print("  Confirmer mot de passe : ");
                String confirm = scanner.nextLine().trim();
                if (password.equals(confirm)) {
                    break;
                }
                styler.printError("Les mots de passe ne correspondent pas.");
            } else {
                styler.printError(result.getErrorMessage());
            }
        }

        String salt = PasswordUtils.generateSalt();
        String hash = PasswordUtils.hashPassword(password, salt);
        boolean created = UtilisateurDAO.creerClient(username, salt, hash);

        if (created) {
            styler.printSuccess("Compte créé avec succès ! Vous pouvez maintenant vous connecter.");
        } else {
            styler.printError("Erreur lors de la création du compte. "
                + "Le nom d'utilisateur existe peut-être déjà.");
        }

        System.out.println();
        styler.printInfo("Appuyez sur Entrée pour continuer...");
        scanner.nextLine();
    }

    public void showLogoutMessage(String username) {
        styler.printInfo("Au revoir " + username + " ! Déconnexion réussie.");
    }

    static class ConsoleStyler {

        private static final String RESET  = "\u001B[0m";
        private static final String GREEN  = "\u001B[32m";
        private static final String RED    = "\u001B[31m";
        private static final String YELLOW = "\u001B[33m";
        private static final String CYAN   = "\u001B[36m";
        private static final String BOLD   = "\u001B[1m";

        void printSuccess(String message) {
            System.out.println("  " + GREEN + "✓ " + RESET + message);
        }

        void printError(String message) {
            System.out.println("  " + RED + "✗ " + RESET + message);
        }

        void printWarning(String message) {
            System.out.println("  " + YELLOW + "⚠ " + RESET + message);
        }

        void printInfo(String message) {
            System.out.println("  " + CYAN + "ℹ " + RESET + message);
        }

        void printDivider(String ch, int length) {
            StringBuilder sb = new StringBuilder("  ");
            for (int i = 0; i < length; i++) sb.append(ch);
            System.out.println(CYAN + sb.toString() + RESET);
        }

        void printCentered(String text, int width) {
            int cleanLen = text.replaceAll("\u001B\\[[;\\d]*m", "").length();
            int padding = Math.max(0, width - cleanLen);
            System.out.println("  " + " ".repeat(padding / 2) + BOLD + text + RESET);
        }

        void printSection(String title) {
            System.out.println();
            System.out.println("  " + BOLD + "┌─ " + title + " ─────────────────────────────────────" + RESET);
            System.out.println();
        }

        void clearScreen() {
            System.out.print("\033[H\033[2J");
            System.out.flush();
        }
    }
}
