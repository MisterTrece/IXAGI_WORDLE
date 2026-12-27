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

    private static final String DEFAULT_DB_URL = "jdbc:sqlite:wordle.db";
    private static DBKS instance;

    private String dbUrl;
    private Connection conn;

    @FunctionalInterface
    public interface RowMapper<T> {
        T map(ResultSet rs) throws SQLException;
    }

    private DBKS(String dbUrl) {
        this.dbUrl = dbUrl;
        konektatu();
        sortuTaulak();
    }

    public static synchronized DBKS getInstance() {
        if (instance == null) {
            instance = new DBKS(DEFAULT_DB_URL);
        }
        return instance;
    }

    /**
     * Útil para pruebas JUnit 5: DBKS.useTestDatabase("jdbc:sqlite::memory:");
     */
    public static synchronized void useTestDatabase(String testUrl) {
        if (instance != null) {
            instance.konexioaItxi();
        }
        instance = new DBKS(testUrl);
    }

    private void konektatu() {
        try {
            if (conn == null || conn.isClosed()) {
                conn = DriverManager.getConnection(dbUrl);
                try (Statement st = conn.createStatement()) {
                    st.execute("PRAGMA foreign_keys = ON;");
                }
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
                idModua               INTEGER PRIMARY KEY,
                Denbora               REAL NOT NULL,
                SaiakeraKopuruMaximoa INTEGER NOT NULL
            );
            """,
                // 2. Erabiltzaile (coincide 1:1 con Erabiltzaile.java)
                """
            CREATE TABLE IF NOT EXISTS Erabiltzaile (
                Emaila           TEXT PRIMARY KEY,
                Izena            TEXT NOT NULL UNIQUE,
                Abizena          TEXT NOT NULL DEFAULT '',
                KontuarenSorrera INTEGER NOT NULL,
                Admin            INTEGER NOT NULL DEFAULT 0,
                Aktibo           INTEGER NOT NULL DEFAULT 1,
                Pasahitza        TEXT NOT NULL,
                Galdera          TEXT NOT NULL,
                Erantzuna        TEXT NOT NULL
            );
            """,
                // 3. Hitza (esquema relacional + soporte opcional para palabra del día)
                """
            CREATE TABLE IF NOT EXISTS Hitza (
                Hitza       TEXT PRIMARY KEY,
                HitzLuzera  INTEGER NOT NULL,
                EgunekoData TEXT UNIQUE
            );
            """,
                // 4. JokatuInfo (PartidaKud, historial semanal EH y estadísticas)
                """
            CREATE TABLE IF NOT EXISTS JokatuInfo (
                idPartida              INTEGER PRIMARY KEY AUTOINCREMENT,
                idModu                 INTEGER NOT NULL,
                Emaila                 TEXT NOT NULL,
                Data                   INTEGER NOT NULL,
                DataEguna              TEXT NOT NULL,
                Hitza                  TEXT,
                Irabazi                INTEGER NOT NULL,
                EgindakoSaiakeraKopuru INTEGER NOT NULL,
                AsmatutakoHitzKopuru   INTEGER NOT NULL DEFAULT 0,
                DenboraSeg             INTEGER NOT NULL DEFAULT 0,
                FOREIGN KEY (idModu) REFERENCES JokuModu(idModua),
                FOREIGN KEY (Emaila) REFERENCES Erabiltzaile(Emaila)
            );
            """,
                // 5. ErronkaInfo (ErronkaKud, pruebas 4.1 - 4.4 y estadísticas de retos)
                """
            CREATE TABLE IF NOT EXISTS ErronkaInfo (
                id                INTEGER PRIMARY KEY AUTOINCREMENT,
                SortuEmaila       TEXT NOT NULL,
                HartzaileEmaila   TEXT NOT NULL,
                data              INTEGER NOT NULL,
                Hitza             TEXT NOT NULL,
                Onartu            INTEGER NOT NULL DEFAULT 0,
                SaiakeraKopurua   INTEGER NOT NULL,
                Egoera            TEXT NOT NULL DEFAULT 'ZAIN',
                Irabazi           INTEGER NOT NULL DEFAULT 0,
                EgindakoSaiakerak INTEGER NOT NULL DEFAULT 0,
                FOREIGN KEY (SortuEmaila) REFERENCES Erabiltzaile(Emaila),
                FOREIGN KEY (HartzaileEmaila) REFERENCES Erabiltzaile(Emaila)
            );
            """,
                // Modos base (alineados con EgunekoHitza, Lasterketa y Praktika)
                "INSERT OR IGNORE INTO JokuModu (idModua, Denbora, SaiakeraKopuruMaximoa) VALUES (1, 0, 6);",
                "INSERT OR IGNORE INTO JokuModu (idModua, Denbora, SaiakeraKopuruMaximoa) VALUES (2, 300, 6);",
                "INSERT OR IGNORE INTO JokuModu (idModua, Denbora, SaiakeraKopuruMaximoa) VALUES (3, 0, 6);"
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

    public <T> List<T> selectList(String sql, RowMapper<T> mapper, Object... params) {
        konektatu();
        List<T> emaitza = new ArrayList<>();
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
                ps.setInt(i + 1, b ? 1 : 0);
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