// ============================================
//  CLASSE CONNEXION BASE DE DONNEES
//  Concepts : JDBC, connexion MySQL
// ============================================

import java.sql.Connection;
import java.sql.DriverManager;

public class ConnexionDB {

    // Informations de connexion
    private static final String URL      = "jdbc:mysql://localhost:3306/supermarche_java";
    private static final String USER     = "root";
    private static final String PASSWORD = "";   // Mettre votre mot de passe MySQL ici

    // Objet connexion
    private static Connection connexion = null;

    // ---- Obtenir la connexion ----
    public static Connection getConnexion() {
        try {
            if (connexion == null || connexion.isClosed()) {
                connexion = DriverManager.getConnection(URL, USER, PASSWORD);
                System.out.println("  Base de donnees connectee !");
            }
        } catch (Exception e) {
            System.out.println("  Erreur connexion BD : " + e.getMessage());
        }
        return connexion;
    }

    // ---- Fermer la connexion ----
    public static void fermer() {
        try {
            if (connexion != null && !connexion.isClosed()) {
                connexion.close();
                System.out.println("  Connexion BD fermee.");
            }
        } catch (Exception e) {
            System.out.println("  Erreur fermeture BD : " + e.getMessage());
        }
    }
}
