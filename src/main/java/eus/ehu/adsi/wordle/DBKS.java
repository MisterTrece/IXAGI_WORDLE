package eus.ehu.adsi.wordle;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class DBKS {

    // Para MySQL:
    private static final String DEFAULT_DB_URL =
            "jdbc:mysql://localhost:3306/wordle?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&createDatabaseIfNotExist=true";
    // Si usáis el driver de MariaDB, usa en su lugar:
    // private static final String DEFAULT_DB_URL =
    //         "jdbc:mariadb://localhost:3306/wordle?createDatabaseIfNotExist=true";

    private static final String DEFAULT_USER = "root";
    private static final String DEFAULT_PASSWORD = ""; // Pon aquí tu contraseña de MySQL/MariaDB

    private static DBKS instance;

    private final String dbUrl;
    private final String user;
    private final String password;
    private Connection conn;

    @FunctionalInterface
    public interface RowMapper<T> {
        T map(ResultSet rs) throws SQLException;
    }

    private DBKS(String dbUrl, String user, String password) {
        this.dbUrl = dbUrl;
        this.user = user;
        this.password = password;
        konektatu();
        sortuTaulak();
    }

    public static synchronized DBKS getInstance() {
        if (instance == null) {
            instance = new DBKS(DEFAULT_DB_URL, DEFAULT_USER, DEFAULT_PASSWORD);
        }
        return instance;
    }

    /**
     * Permite configurar otra BD (por ejemplo, una base de datos 'wordle_test' para JUnit 5).
     */
    public static synchronized void configure(String dbUrl, String user, String password) {
        if (instance != null) {
            instance.konexioaItxi();
        }
        instance = new DBKS(dbUrl, user, password);
    }

    private void konektatu() {
        try {
            if (conn == null || conn.isClosed() || !conn.isValid(2)) {
                conn = DriverManager.getConnection(dbUrl, user, password);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Errorea datu-basera konektatzean: " + e.getMessage(), e);
        }
    }

    private void sortuTaulak() {
        String[] sqls = {
                // 1. JokuModu (EgunekoHitza, Lasterketa, Praktika)
                """
            CREATE TABLE IF NOT EXISTS JokuModu (
                idModua               INT PRIMARY KEY,
                Denbora               DOUBLE NOT NULL,
                SaiakeraKopuruMaximoa INT NOT NULL
            ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
            """,
                // 2. Erabiltzaile (coincide 1:1 con Erabiltzaile.java)
                """
            CREATE TABLE IF NOT EXISTS Erabiltzaile (
                Emaila           VARCHAR(120) PRIMARY KEY,
                Izena            VARCHAR(60) NOT NULL UNIQUE,
                Abizena          VARCHAR(80) NOT NULL DEFAULT '',
                KontuarenSorrera BIGINT NOT NULL,
                Admin            TINYINT(1) NOT NULL DEFAULT 0,
                Aktibo           TINYINT(1) NOT NULL DEFAULT 1,
                Pasahitza        VARCHAR(255) NOT NULL,
                Galdera          VARCHAR(255) NOT NULL,
                Erantzuna        VARCHAR(255) NOT NULL
            ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
            """,
                // 3. Hitza
                """
            CREATE TABLE IF NOT EXISTS Hitza (
                Hitza       VARCHAR(50) PRIMARY KEY,
                HitzLuzera  INT NOT NULL,
                EgunekoData VARCHAR(20) UNIQUE
            ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
            """,
                // 4. JokatuInfo (PartidaKud, historial semanal EH y estadísticas)
                """
            CREATE TABLE IF NOT EXISTS JokatuInfo (
                idPartida              INT PRIMARY KEY AUTO_INCREMENT,
                idModu                 INT NOT NULL,
                Emaila                 VARCHAR(120) NOT NULL,
                Data                   BIGINT NOT NULL,
                DataEguna              VARCHAR(20) NOT NULL,
                Hitza                  VARCHAR(50),
                Irabazi                TINYINT(1) NOT NULL,
                EgindakoSaiakeraKopuru INT NOT NULL,
                AsmatutakoHitzKopuru   INT NOT NULL DEFAULT 0,
                DenboraSeg             INT NOT NULL DEFAULT 0,
                FOREIGN KEY (idModu) REFERENCES JokuModu(idModua),
                FOREIGN KEY (Emaila) REFERENCES Erabiltzaile(Emaila)
            ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
            """,
                // 5. ErronkaInfo (ErronkaKud, pruebas 4.1 - 4.4 y estadísticas de retos)
                """
            CREATE TABLE IF NOT EXISTS ErronkaInfo (
                id                INT PRIMARY KEY AUTO_INCREMENT,
                SortuEmaila       VARCHAR(120) NOT NULL,
                HartzaileEmaila   VARCHAR(120) NOT NULL,
                data              BIGINT NOT NULL,
                Hitza             VARCHAR(50) NOT NULL,
                Onartu            TINYINT(1) NOT NULL DEFAULT 0,
                SaiakeraKopurua   INT NOT NULL,
                Egoera            VARCHAR(20) NOT NULL DEFAULT 'ZAIN',
                Irabazi           TINYINT(1) NOT NULL DEFAULT 0,
                EgindakoSaiakerak INT NOT NULL DEFAULT 0,
                FOREIGN KEY (SortuEmaila) REFERENCES Erabiltzaile(Emaila),
                FOREIGN KEY (HartzaileEmaila) REFERENCES Erabiltzaile(Emaila)
            ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
            """,
                // Modos base (alineados con EgunekoHitza, Lasterketa y Praktika)
                "INSERT IGNORE INTO JokuModu (idModua, Denbora, SaiakeraKopuruMaximoa) VALUES (1, 0, 6);",
                "INSERT IGNORE INTO JokuModu (idModua, Denbora, SaiakeraKopuruMaximoa) VALUES (2, 300, 6);",
                "INSERT IGNORE INTO JokuModu (idModua, Denbora, SaiakeraKopuruMaximoa) VALUES (3, 0, 6);"
        };

        try (Statement st = conn.createStatement()) {
            for (String sql : sqls) {
                st.execute(sql);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Errorea taulak sortzean: " + e.getMessage(), e);
        }
    }

    public int execSQL(String sql, Object... params) {
        konektatu();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            parametroakJarri(ps, params);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Errorea execSQL exekutatzean: " + e.getMessage(), e);
        }
    }

    public int execInsertAndGetId(String sql, Object... params) {
        konektatu();
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            parametroakJarri(ps, params);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
            return -1;
        } catch (SQLException e) {
            throw new RuntimeException("Errorea INSERT exekutatzean: " + e.getMessage(), e);
        }
    }

    public <T> ArrayList<T> selectList(String sql, RowMapper<T> mapper, Object... params) {
        konektatu();
        ArrayList<T> emaitza = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            parametroakJarri(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    emaitza.add(mapper.map(rs));
                }
            }
            return emaitza;
        } catch (SQLException e) {
            throw new RuntimeException("Errorea SELECT exekutatzean: " + e.getMessage(), e);
        }
    }

    public <T> T selectOne(String sql, RowMapper<T> mapper, Object... params) {
        List<T> zerrenda = selectList(sql, mapper, params);
        return zerrenda.isEmpty() ? null : zerrenda.get(0);
    }

    public boolean exists(String sql, Object... params) {
        Integer found = selectOne(sql, rs -> 1, params);
        return found != null;
    }

    public int queryInt(String sql, int defaultValue, Object... params) {
        Integer val = selectOne(sql, rs -> rs.getObject(1) == null ? null : rs.getInt(1), params);
        return val != null ? val : defaultValue;
    }

    public String queryString(String sql, Object... params) {
        return selectOne(sql, rs -> rs.getString(1), params);
    }

    private void parametroakJarri(PreparedStatement ps, Object... params) throws SQLException {
        for (int i = 0; i < params.length; i++) {
            Object p = params[i];
            if (p instanceof Date d) {
                ps.setLong(i + 1, d.getTime());
            } else if (p instanceof Boolean b) {
                ps.setBoolean(i + 1, b);
            } else {
                ps.setObject(i + 1, p);
            }
        }
    }

    public void konexioaItxi() {
        try {
            if (conn != null && !conn.isClosed()) {
                conn.close();
            }
        } catch (SQLException e) {
            System.err.println("Errorea konexioa ixtean: " + e.getMessage());
        }
    }
}