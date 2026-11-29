import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

/** SQLite persistence for parties, registrations, and food coupons. */
public final class Database {
    private static String jdbcUrl;

    private Database() { }

    /** Initializes the database file and schema. Safe to call more than once. */
    public static synchronized void initialize() {
        String configured = System.getProperty("party.db");
        initialize(configured == null || configured.trim().isEmpty()
                ? Path.of("data", "party-management.db") : Path.of(configured));
    }

    /** Initializes a specific database file, useful for isolated tests. */
    public static synchronized void initialize(Path file) {
        try {
            Path absolute = file.toAbsolutePath().normalize();
            Path parent = absolute.getParent();
            if (parent != null) Files.createDirectories(parent);
            jdbcUrl = "jdbc:sqlite:" + absolute;
            try (Connection connection = connect(); Statement statement = connection.createStatement()) {
                statement.execute("PRAGMA journal_mode=WAL");
                statement.execute("PRAGMA foreign_keys=ON");
                statement.execute("PRAGMA busy_timeout=5000");
                statement.execute("CREATE TABLE IF NOT EXISTS parties (id INTEGER PRIMARY KEY, title TEXT NOT NULL, venue TEXT NOT NULL, event_date TEXT NOT NULL, fee INTEGER NOT NULL CHECK(fee >= 0), menu TEXT NOT NULL, banner TEXT NOT NULL, icon TEXT NOT NULL)");
                statement.execute("CREATE TABLE IF NOT EXISTS registrations (student_id TEXT PRIMARY KEY, timestamp TEXT NOT NULL, full_name TEXT NOT NULL, roll_no TEXT NOT NULL, department TEXT NOT NULL, semester TEXT NOT NULL, phone TEXT NOT NULL, email TEXT NOT NULL, source TEXT NOT NULL, party_id INTEGER NOT NULL, party_title TEXT NOT NULL, venue TEXT NOT NULL, event_date TEXT NOT NULL, menu TEXT NOT NULL, meal_type TEXT NOT NULL, fee INTEGER NOT NULL CHECK(fee >= 0), payment_status TEXT NOT NULL, txn_id TEXT NOT NULL, coupon_code TEXT, food_status TEXT NOT NULL, UNIQUE(roll_no COLLATE NOCASE, party_id))");
                statement.execute("CREATE TABLE IF NOT EXISTS coupons (coupon_code TEXT PRIMARY KEY COLLATE NOCASE, student_id TEXT NOT NULL, student_name TEXT NOT NULL, roll_no TEXT NOT NULL, party_title TEXT NOT NULL, meal_type TEXT NOT NULL, status TEXT NOT NULL, issue_date TEXT NOT NULL)");
                statement.execute("CREATE INDEX IF NOT EXISTS idx_registrations_roll ON registrations(roll_no)");
                statement.execute("CREATE INDEX IF NOT EXISTS idx_registrations_party ON registrations(party_id)");
            }
        } catch (IOException | SQLException e) {
            throw new PersistenceException("Could not initialize the SQLite database", e);
        }
    }

    public static synchronized void useDefaultDatabase() { jdbcUrl = null; initialize(); }

    private static Connection connect() throws SQLException {
        if (jdbcUrl == null) throw new SQLException("Database has not been initialized");
        Connection connection = DriverManager.getConnection(jdbcUrl);
        try (Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys=ON");
            statement.execute("PRAGMA busy_timeout=5000");
        }
        return connection;
    }

    public static ArrayList<Party> loadParties() {
        ArrayList<Party> rows = new ArrayList<>();
        try (Connection c = connect(); Statement s = c.createStatement(); ResultSet r = s.executeQuery("SELECT * FROM parties ORDER BY id")) {
            while (r.next()) rows.add(new Party(r.getInt("id"), r.getString("title"), r.getString("venue"), r.getString("event_date"), r.getInt("fee"), r.getString("menu"), r.getString("banner"), r.getString("icon")));
            return rows;
        } catch (SQLException e) { throw failure("load parties", e); }
    }

    public static void saveParty(Party p) {
        String sql = "INSERT INTO parties(id,title,venue,event_date,fee,menu,banner,icon) VALUES(?,?,?,?,?,?,?,?) ON CONFLICT(id) DO UPDATE SET title=excluded.title,venue=excluded.venue,event_date=excluded.event_date,fee=excluded.fee,menu=excluded.menu,banner=excluded.banner,icon=excluded.icon";
        try (Connection c = connect(); PreparedStatement s = c.prepareStatement(sql)) {
            s.setInt(1,p.getId()); s.setString(2,p.getTitle()); s.setString(3,p.getVenue()); s.setString(4,p.getDate()); s.setInt(5,p.getFee()); s.setString(6,p.getMenu()); s.setString(7,p.getBanner()); s.setString(8,p.getIcon()); s.executeUpdate();
        } catch (SQLException e) { throw failure("save party", e); }
    }

    public static ArrayList<Registration> loadRegistrations() {
        ArrayList<Registration> rows = new ArrayList<>();
        try (Connection c = connect(); Statement s = c.createStatement(); ResultSet r = s.executeQuery("SELECT * FROM registrations ORDER BY timestamp DESC, rowid DESC")) {
            while (r.next()) rows.add(readRegistration(r));
            return rows;
        } catch (SQLException e) { throw failure("load registrations", e); }
    }

    private static Registration readRegistration(ResultSet r) throws SQLException {
        return new Registration(r.getString("timestamp"), r.getString("student_id"), r.getString("full_name"), r.getString("roll_no"),
                r.getString("department"), r.getString("semester"), r.getString("phone"), r.getString("email"), r.getString("source"),
                r.getInt("party_id"), r.getString("party_title"), r.getString("venue"), r.getString("event_date"), r.getString("menu"),
                r.getString("meal_type"), r.getInt("fee"), r.getString("payment_status"), r.getString("txn_id"), r.getString("coupon_code"), r.getString("food_status"));
    }

    public static void saveRegistration(Registration r) {
        try (Connection c = connect()) { saveRegistration(c, r); }
        catch (SQLException e) { throw failure("save registration", e); }
    }

    private static void saveRegistration(Connection c, Registration r) throws SQLException {
        String sql = "INSERT INTO registrations(student_id,timestamp,full_name,roll_no,department,semester,phone,email,source,party_id,party_title,venue,event_date,menu,meal_type,fee,payment_status,txn_id,coupon_code,food_status) VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?) ON CONFLICT(student_id) DO UPDATE SET timestamp=excluded.timestamp,full_name=excluded.full_name,roll_no=excluded.roll_no,department=excluded.department,semester=excluded.semester,phone=excluded.phone,email=excluded.email,source=excluded.source,party_id=excluded.party_id,party_title=excluded.party_title,venue=excluded.venue,event_date=excluded.event_date,menu=excluded.menu,meal_type=excluded.meal_type,fee=excluded.fee,payment_status=excluded.payment_status,txn_id=excluded.txn_id,coupon_code=excluded.coupon_code,food_status=excluded.food_status";
        try (PreparedStatement s = c.prepareStatement(sql)) {
            int i=1; s.setString(i++,r.getStudentId()); s.setString(i++,r.getTimestamp()); s.setString(i++,r.getFullName()); s.setString(i++,r.getRollNo()); s.setString(i++,r.getDepartment()); s.setString(i++,r.getSemester()); s.setString(i++,r.getPhone()); s.setString(i++,r.getEmail()); s.setString(i++,r.getSource()); s.setInt(i++,r.getPartyId()); s.setString(i++,r.getPartyTitle()); s.setString(i++,r.getVenue()); s.setString(i++,r.getDate()); s.setString(i++,r.getMenu()); s.setString(i++,r.getMealType()); s.setInt(i++,r.getFee()); s.setString(i++,r.getPaymentStatus()); s.setString(i++,r.getTxnId()); s.setString(i++,r.getCouponCode()); s.setString(i,r.getFoodStatus()); s.executeUpdate();
        }
    }

    public static ArrayList<Coupon> loadCoupons() {
        ArrayList<Coupon> rows = new ArrayList<>();
        try (Connection c = connect(); Statement s = c.createStatement(); ResultSet r = s.executeQuery("SELECT * FROM coupons ORDER BY rowid")) {
            while (r.next()) rows.add(new Coupon(r.getString("coupon_code"),r.getString("student_id"),r.getString("student_name"),r.getString("roll_no"),r.getString("party_title"),r.getString("meal_type"),r.getString("status"),r.getString("issue_date")));
            return rows;
        } catch (SQLException e) { throw failure("load coupons", e); }
    }

    public static void saveCoupon(Coupon coupon) {
        try (Connection c = connect()) { saveCoupon(c, coupon); }
        catch (SQLException e) { throw failure("save coupon", e); }
    }

    private static void saveCoupon(Connection c, Coupon x) throws SQLException {
        String sql = "INSERT INTO coupons(coupon_code,student_id,student_name,roll_no,party_title,meal_type,status,issue_date) VALUES(?,?,?,?,?,?,?,?) ON CONFLICT(coupon_code) DO UPDATE SET student_id=excluded.student_id,student_name=excluded.student_name,roll_no=excluded.roll_no,party_title=excluded.party_title,meal_type=excluded.meal_type,status=excluded.status,issue_date=excluded.issue_date";
        try (PreparedStatement s = c.prepareStatement(sql)) {
            s.setString(1,x.getCouponCode()); s.setString(2,x.getStudentId()); s.setString(3,x.getStudentName()); s.setString(4,x.getRollNo()); s.setString(5,x.getPartyTitle()); s.setString(6,x.getMealType()); s.setString(7,x.getStatus()); s.setString(8,x.getIssueDate()); s.executeUpdate();
        }
    }

    /** Saves the paid registration and its coupon as one database transaction. */
    public static void saveIssuedCoupon(Registration registration, Coupon coupon) {
        transaction("issue coupon", c -> { saveRegistration(c, registration); saveCoupon(c, coupon); });
    }

    /** Saves redeemed coupon and registration status atomically. */
    public static void saveRedemption(Registration registration, Coupon coupon) {
        transaction("redeem coupon", c -> { saveCoupon(c, coupon); if (registration != null) saveRegistration(c, registration); });
    }

    private static void transaction(String operation, SqlWork work) {
        try (Connection c = connect()) {
            c.setAutoCommit(false);
            try { work.run(c); c.commit(); }
            catch (SQLException e) { c.rollback(); throw e; }
        } catch (SQLException e) { throw failure(operation, e); }
    }

    private interface SqlWork { void run(Connection connection) throws SQLException; }
    private static PersistenceException failure(String operation, SQLException e) { return new PersistenceException("Could not " + operation + ": " + e.getMessage(), e); }

    public static final class PersistenceException extends RuntimeException {
        public PersistenceException(String message, Throwable cause) { super(message, cause); }
    }
}
