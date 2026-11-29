import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

/** Core Java HTTP server for the College Party Management System. */
public final class Main {
    public static final int PORT = 8080;
    private static final int MAX_BODY_BYTES = 64 * 1024;
    private static final DateTimeFormatter TIMESTAMP = DateTimeFormatter.ofPattern("yyyy-MM-dd hh:mm a");
    private static PartyManager partyManager;
    private static RegistrationManager registrationManager;
    private static CouponManager couponManager;
    private static final Object STATE_LOCK = new Object();
    private static Path webRoot = Path.of(".").toAbsolutePath().normalize();

    private Main() { }

    public static void main(String[] args) throws IOException {
        int port = args.length > 0 ? parsePort(args[0]) : PORT;
        if (args.length > 1) webRoot = Path.of(args[1]).toAbsolutePath().normalize();
        if (args.length > 2) System.setProperty("party.db", args[2]);
        HttpServer server = createServer(port, webRoot);
        server.start();
        System.out.println("CampusParty server running at http://localhost:" + server.getAddress().getPort() + "/");
        System.out.println("Web root: " + webRoot);
        Runtime.getRuntime().addShutdownHook(new Thread(() -> server.stop(0)));
    }

    static HttpServer createServer(int port, Path root) throws IOException {
        initializeState();
        webRoot = root.toAbsolutePath().normalize();
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/api/parties", Main::handleParties);
        server.createContext("/api/registrations", Main::handleRegistrations);
        server.createContext("/api/coupons/issue", Main::handleCouponIssue);
        server.createContext("/api/coupons/redeem", Main::handleCouponRedeem);
        server.createContext("/", Main::handleStaticFiles);
        server.setExecutor(java.util.concurrent.Executors.newFixedThreadPool(
                Math.max(4, Runtime.getRuntime().availableProcessors()), task -> {
                    Thread thread = new Thread(task, "campusparty-http");
                    thread.setDaemon(true);
                    return thread;
                }));
        return server;
    }

    private static synchronized void initializeState() {
        if (partyManager != null) return;
        Database.initialize();
        partyManager = new PartyManager();
        registrationManager = new RegistrationManager();
        couponManager = new CouponManager();
    }

    private static int parsePort(String value) {
        try {
            int port = Integer.parseInt(value);
            if (port < 0 || port > 65535) throw new NumberFormatException();
            return port;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Port must be an integer from 0 to 65535", e);
        }
    }

    private static void handleParties(HttpExchange ex) throws IOException {
        if (preflight(ex)) return;
        try {
            if (isMethod(ex, "GET")) {
                sendJson(ex, 200, partyManager.partiesToJson());
            } else if (isMethod(ex, "POST")) {
                Map<String, String> form = parseForm(readBody(ex));
                String title = required(form, "title", 120);
                String venue = required(form, "venue", 160);
                String date = required(form, "date", 10);
                try { LocalDate.parse(date); } catch (DateTimeParseException e) { throw new BadRequest("date must use YYYY-MM-DD"); }
                String menu = required(form, "menu", 500);
                int fee = integer(form, "fee", 0, 1_000_000);
                synchronized (STATE_LOCK) {
                    Party party = new Party(partyManager.getNextPartyId(), title, venue, date, fee, menu);
                    partyManager.addParty(party);
                    sendJson(ex, 201, "{\"success\":true,\"message\":\"Party published successfully\",\"party\":" + party.toJson() + "}");
                }
            } else methodNotAllowed(ex, "GET, POST, OPTIONS");
        } catch (BadRequest e) { sendError(ex, 400, e.getMessage()); }
        catch (Exception e) { sendError(ex, 500, "The request could not be completed"); }
    }

    private static void handleRegistrations(HttpExchange ex) throws IOException {
        if (preflight(ex)) return;
        try {
            if (isMethod(ex, "GET")) {
                String query = ex.getRequestURI().getRawQuery();
                String search = "";
                if (query != null) for (String pair : query.split("&")) {
                    String[] parts = pair.split("=", 2);
                    if (URLDecoder.decode(parts[0], StandardCharsets.UTF_8).equals("query"))
                        search = parts.length > 1 ? URLDecoder.decode(parts[1], StandardCharsets.UTF_8) : "";
                }
                synchronized (STATE_LOCK) { sendJson(ex, 200, registrationManager.registrationsToJson(registrationManager.searchRegistrations(search))); }
            } else if (isMethod(ex, "POST")) {
                Map<String, String> form = parseForm(readBody(ex));
                String name = required(form, "fullName", 100);
                String roll = required(form, "rollNo", 40);
                String department = required(form, "department", 80);
                String semester = required(form, "semester", 40);
                String phone = required(form, "phone", 25);
                long phoneDigits = phone.chars().filter(Character::isDigit).count();
                if (!phone.matches("[+0-9 ()-]{7,25}") || phoneDigits < 7) throw new BadRequest("phone must contain at least 7 digits and only phone punctuation");
                String email = required(form, "email", 254);
                if (!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) throw new BadRequest("email address is invalid");
                int partyId = integer(form, "partyId", 1, Integer.MAX_VALUE);
                String meal = required(form, "mealPreference", 40);
                if (!java.util.Set.of("Veg Meal", "Non-Veg Meal", "Jain Meal").contains(meal)) throw new BadRequest("mealPreference is not supported");
                synchronized (STATE_LOCK) {
                    Party party = partyManager.getPartyById(partyId);
                    if (party == null) throw new BadRequest("partyId does not identify an available party");
                    if (registrationManager.hasRegistrationForParty(roll, partyId)) throw new BadRequest("this roll number is already registered for that party");
                    Registration reg = new Registration(LocalDateTime.now().format(TIMESTAMP), registrationManager.generateNextStudentId(),
                            name, roll, department, semester, phone, email, valueOr(form.get("source"), "Web Portal", 80),
                            party.getId(), party.getTitle(), party.getVenue(), party.getDate(), party.getMenu(), meal, party.getFee(),
                            "Pending", "-", null, "Locked");
                    registrationManager.addRegistration(reg);
                    sendJson(ex, 201, "{\"success\":true,\"message\":\"Student registered successfully; awaiting admin verification\",\"registration\":" + reg.toJson() + "}");
                }
            } else methodNotAllowed(ex, "GET, POST, OPTIONS");
        } catch (BadRequest e) { sendError(ex, 400, e.getMessage()); }
        catch (Exception e) { sendError(ex, 500, "The request could not be completed"); }
    }

    private static void handleCouponIssue(HttpExchange ex) throws IOException {
        if (preflight(ex)) return;
        if (!isMethod(ex, "POST")) { methodNotAllowed(ex, "POST, OPTIONS"); return; }
        try {
            Map<String, String> form = parseForm(readBody(ex));
            String studentId = required(form, "studentId", 40);
            synchronized (STATE_LOCK) {
                Registration reg = registrationManager.getRegistrationById(studentId);
                if (reg == null) { sendError(ex, 404, "Student registration not found"); return; }
                if ("Paid".equalsIgnoreCase(reg.getPaymentStatus()) || reg.getCouponCode() != null) {
                    sendError(ex, 409, "A coupon has already been issued for this registration"); return;
                }
                Coupon coupon = couponManager.issueCoupon(reg);
                if (coupon == null) { sendError(ex, 409, "Coupon could not be issued"); return; }
                sendJson(ex, 200, "{\"success\":true,\"message\":\"Payment verified and coupon issued\",\"couponCode\":" + jsonString(coupon.getCouponCode()) + ",\"coupon\":" + coupon.toJson() + ",\"registration\":" + reg.toJson() + "}");
            }
        } catch (BadRequest e) { sendError(ex, 400, e.getMessage()); }
        catch (Exception e) { sendError(ex, 500, "The request could not be completed"); }
    }

    private static void handleCouponRedeem(HttpExchange ex) throws IOException {
        if (preflight(ex)) return;
        if (!isMethod(ex, "POST")) { methodNotAllowed(ex, "POST, OPTIONS"); return; }
        try {
            Map<String, String> form = parseForm(readBody(ex));
            String code = required(form, "couponCode", 80);
            synchronized (STATE_LOCK) {
                Coupon coupon = couponManager.getCouponByCode(code);
                String result = couponManager.redeemCoupon(code, registrationManager);
                if ("SUCCESS".equals(result)) sendJson(ex, 200, "{\"success\":true,\"message\":\"Coupon redeemed\",\"mealType\":" + jsonString(coupon.getMealType()) + ",\"studentName\":" + jsonString(coupon.getStudentName()) + "}");
                else if ("ALREADY_REDEEMED".equals(result)) sendJson(ex, 409, "{\"success\":false,\"alreadyRedeemed\":true,\"message\":\"Coupon was already redeemed\"}");
                else sendError(ex, 404, "Coupon code is invalid");
            }
        } catch (BadRequest e) { sendError(ex, 400, e.getMessage()); }
        catch (Exception e) { sendError(ex, 500, "The request could not be completed"); }
    }

    private static void handleStaticFiles(HttpExchange ex) throws IOException {
        if (preflight(ex)) return;
        if (!isMethod(ex, "GET")) { methodNotAllowed(ex, "GET, OPTIONS"); return; }
        try {
            String decoded = URLDecoder.decode(ex.getRequestURI().getRawPath(), StandardCharsets.UTF_8);
            if (decoded.equals("/") || decoded.isEmpty()) decoded = "/index.html";
            Path target = webRoot.resolve(decoded.substring(1)).normalize();
            if (!target.startsWith(webRoot) || !Files.isRegularFile(target)) { sendText(ex, 404, "File not found"); return; }
            Path canonicalRoot = webRoot.toRealPath();
            target = target.toRealPath();
            if (!target.startsWith(canonicalRoot)) { sendText(ex, 404, "File not found"); return; }
            byte[] bytes = Files.readAllBytes(target);
            ex.getResponseHeaders().set("Content-Type", contentType(target));
            ex.getResponseHeaders().set("X-Content-Type-Options", "nosniff");
            ex.getResponseHeaders().set("Cache-Control", "no-cache");
            ex.sendResponseHeaders(200, bytes.length);
            ex.getResponseBody().write(bytes);
        } catch (IllegalArgumentException e) { sendText(ex, 400, "Invalid path"); }
        finally { ex.close(); }
    }

    private static String contentType(Path path) {
        String name = path.getFileName().toString().toLowerCase();
        if (name.endsWith(".html")) return "text/html; charset=UTF-8";
        if (name.endsWith(".css")) return "text/css; charset=UTF-8";
        if (name.endsWith(".js")) return "application/javascript; charset=UTF-8";
        if (name.endsWith(".json")) return "application/json; charset=UTF-8";
        if (name.endsWith(".png")) return "image/png";
        if (name.endsWith(".jpg") || name.endsWith(".jpeg")) return "image/jpeg";
        if (name.endsWith(".svg")) return "image/svg+xml";
        return "application/octet-stream";
    }

    private static String readBody(HttpExchange ex) throws IOException, BadRequest {
        byte[] bytes = ex.getRequestBody().readNBytes(MAX_BODY_BYTES + 1);
        if (bytes.length > MAX_BODY_BYTES) throw new BadRequest("request body is too large");
        String type = ex.getRequestHeaders().getFirst("Content-Type");
        if (type != null && !type.toLowerCase().startsWith("application/x-www-form-urlencoded"))
            throw new BadRequest("Content-Type must be application/x-www-form-urlencoded");
        return new String(bytes, StandardCharsets.UTF_8);
    }

    private static Map<String, String> parseForm(String body) throws BadRequest {
        Map<String, String> map = new HashMap<>();
        if (body == null || body.isEmpty()) return map;
        try {
            for (String pair : body.split("&")) {
                String[] parts = pair.split("=", 2);
                String key = URLDecoder.decode(parts[0], StandardCharsets.UTF_8);
                String value = parts.length == 2 ? URLDecoder.decode(parts[1], StandardCharsets.UTF_8) : "";
                if (!key.isEmpty()) map.put(key, value);
            }
        } catch (IllegalArgumentException e) { throw new BadRequest("form data contains invalid URL encoding"); }
        return map;
    }

    private static String required(Map<String, String> values, String key, int max) throws BadRequest {
        String value = values.get(key);
        if (value == null || value.trim().isEmpty()) throw new BadRequest(key + " is required");
        value = value.trim();
        if (value.length() > max) throw new BadRequest(key + " must be at most " + max + " characters");
        if (value.chars().anyMatch(c -> Character.isISOControl(c))) throw new BadRequest(key + " contains invalid control characters");
        return value;
    }

    private static String valueOr(String value, String fallback, int max) throws BadRequest {
        if (value == null || value.trim().isEmpty()) return fallback;
        value = value.trim();
        if (value.length() > max || value.chars().anyMatch(Character::isISOControl)) throw new BadRequest("source is invalid");
        return value;
    }

    private static int integer(Map<String, String> values, String key, int min, int max) throws BadRequest {
        try {
            String value = values.get(key);
            if (value == null || value.trim().isEmpty()) throw new NumberFormatException();
            int parsed = Integer.parseInt(value.trim());
            if (parsed < min || parsed > max) throw new NumberFormatException();
            return parsed;
        } catch (NumberFormatException e) { throw new BadRequest(key + " must be an integer from " + min + " to " + max); }
    }

    private static boolean preflight(HttpExchange ex) throws IOException {
        cors(ex);
        if (!isMethod(ex, "OPTIONS")) return false;
        ex.sendResponseHeaders(204, -1); ex.close(); return true;
    }
    private static boolean isMethod(HttpExchange ex, String method) { return method.equalsIgnoreCase(ex.getRequestMethod()); }
    private static void cors(HttpExchange ex) {
        ex.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        ex.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
        ex.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");
    }
    private static void methodNotAllowed(HttpExchange ex, String allow) throws IOException {
        ex.getResponseHeaders().set("Allow", allow); sendError(ex, 405, "HTTP method is not allowed for this endpoint");
    }
    private static void sendError(HttpExchange ex, int status, String message) throws IOException {
        sendJson(ex, status, "{\"success\":false,\"message\":" + jsonString(message) + "}");
    }
    private static String jsonString(String value) {
        StringBuilder out = new StringBuilder("\"");
        if (value != null) for (char c : value.toCharArray()) {
            switch (c) {
                case '"': out.append("\\\""); break;
                case '\\': out.append("\\\\"); break;
                case '\b': out.append("\\b"); break;
                case '\f': out.append("\\f"); break;
                case '\n': out.append("\\n"); break;
                case '\r': out.append("\\r"); break;
                case '\t': out.append("\\t"); break;
                default: if (c < 0x20) out.append(String.format("\\u%04x", (int)c)); else out.append(c);
            }
        }
        return out.append('"').toString();
    }
    private static void sendJson(HttpExchange ex, int status, String body) throws IOException {
        cors(ex); ex.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8"); sendBytes(ex, status, body.getBytes(StandardCharsets.UTF_8));
    }
    private static void sendText(HttpExchange ex, int status, String body) throws IOException {
        cors(ex); ex.getResponseHeaders().set("Content-Type", "text/plain; charset=UTF-8"); sendBytes(ex, status, body.getBytes(StandardCharsets.UTF_8));
    }
    private static void sendBytes(HttpExchange ex, int status, byte[] bytes) throws IOException {
        ex.sendResponseHeaders(status, bytes.length); ex.getResponseBody().write(bytes); ex.close();
    }
    private static final class BadRequest extends Exception { BadRequest(String message) { super(message); } }
}
