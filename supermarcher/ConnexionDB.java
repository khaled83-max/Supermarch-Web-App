import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConnexionDB {

    public static Connection getConnection() {
        Connection conn = null;
        try {
            String host = CredentialManager.getDbHost();
            String port = CredentialManager.getDbPort();
            String dbName = CredentialManager.getDbName();
            String url = "jdbc:mysql://" + host + ":" + port + "/" + dbName + "?useUnicode=true&characterEncoding=UTF-8&useSSL=false&serverTimezone=UTC";
            String user = CredentialManager.getDbUser();
            String password = CredentialManager.getDbPassword();

            Class.forName("com.mysql.cj.jdbc.Driver");
            conn = DriverManager.getConnection(url, user, password);
        } catch (ClassNotFoundException e) {
            System.err.println("Driver JDBC MySQL introuvable : " + e.getMessage());
        } catch (SQLException e) {
            System.err.println("Erreur de connexion a la base de donnees : " + e.getMessage());
        }
        return conn;
    }
}
