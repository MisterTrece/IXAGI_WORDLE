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

/** JDBC sarbide-geruza. Datu-basearen taulak wordle_egokitua.sql fitxategiak sortzen ditu. */
public final class DBKS {

    private static final String DEFAULT_DB_URL = System.getenv().getOrDefault(
            "WORDLE_DB_URL",
            "jdbc:mysql://localhost:3306/wordle"
    );
    private static final String DEFAULT_USER = System.getenv().getOrDefault("WORDLE_DB_USER", "root");
    // Segurtasunagatik, pasahitza ingurune-aldagai batean jarri; hutsik utz daiteke lokala bada.
    private static final String DEFAULT_PASSWORD = System.getenv().getOrDefault("WORDLE_DB_PASSWORD", "");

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
    }
    
    // Konexioaren aprobak egiteko
    public static void main(String[] args) {
        try {
            Connection kon = DriverManager.getConnection(DEFAULT_DB_URL, DEFAULT_USER, DEFAULT_PASSWORD);

            System.out.println("MySQL konexioa ondo egin da!");

            kon.close();

        } catch (SQLException e) {
            System.out.println("Errorea MySQL-ekin konektatzean:");
            e.printStackTrace();
        }
    }
    
    public static synchronized DBKS getInstance() {
        if (instance == null) {
            instance = new DBKS(DEFAULT_DB_URL, DEFAULT_USER, DEFAULT_PASSWORD);
        }
        return instance;
    }

    /** Testetarako edo beste zerbitzari baterako konexioa konfiguratzeko. */
    public static synchronized void configure(String dbUrl, String user, String password) {
        if (instance != null) {
            instance.konexioaItxi();
        }
        instance = new DBKS(dbUrl, user, password);
    }

    private synchronized void konektatu() {
        try {
            if (conn == null || conn.isClosed() || !conn.isValid(2)) {
                conn = DriverManager.getConnection(dbUrl, user, password);
            }
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Ezin izan da Wordle datu-basera konektatu. Egiaztatu MySQL martxan dagoela, " +
                    "wordle datu-basea sortuta dagoela eta erabiltzaile/pasahitza zuzenak direla. " + e.getMessage(), e);
        }
    }

    public int execSQL(String sql, Object... params) {
        konektatu();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            parametroakJarri(ps, params);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Errorea SQL komandoa exekutatzean: " + e.getMessage(), e);
        }
    }

    public int execInsertAndGetId(String sql, Object... params) {
        konektatu();
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            parametroakJarri(ps, params);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : -1;
            }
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
        Integer value = selectOne(sql,
                rs -> rs.getObject(1) == null ? null : rs.getInt(1), params);
        return value != null ? value : defaultValue;
    }

    public String queryString(String sql, Object... params) {
        return selectOne(sql, rs -> rs.getString(1), params);
    }

    private void parametroakJarri(PreparedStatement ps, Object... params) throws SQLException {
        for (int i = 0; i < params.length; i++) {
            Object p = params[i];
            if (p instanceof java.sql.Date sqlDate) {
                // DataEguna bezalako SQL DATE zutabeetarako.
                ps.setDate(i + 1, sqlDate);
            } else if (p instanceof Date d) {
                // SQLko Data BIGINT zutabeekin bateragarria: epoch milisegundoak.
                ps.setLong(i + 1, d.getTime());
            } else if (p instanceof Boolean b) {
                ps.setBoolean(i + 1, b);
            } else {
                ps.setObject(i + 1, p);
            }
        }
    }

    public synchronized void konexioaItxi() {
        try {
            if (conn != null && !conn.isClosed()) {
                conn.close();
            }
        } catch (SQLException e) {
            System.err.println("Errorea konexioa ixtean: " + e.getMessage());
        }
    }
}
