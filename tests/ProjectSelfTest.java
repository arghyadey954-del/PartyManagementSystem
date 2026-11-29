import com.sun.net.httpserver.HttpServer;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.Files;

/** End-to-end and persistence checks for the Java backend. */
public final class ProjectSelfTest {
    private static final HttpClient CLIENT = HttpClient.newHttpClient();
    private static String base;

    public static void main(String[] args) throws Exception {
        Path projectRoot = args.length == 0 ? Path.of(".").toAbsolutePath() : Path.of(args[0]).toAbsolutePath();
        Path databaseDirectory = Files.createTempDirectory("party-management-test-");
        System.setProperty("party.db", databaseDirectory.resolve("self-test.db").toString());
        HttpServer server = Main.createServer(0, projectRoot);
        server.start();
        base = "http://127.0.0.1:" + server.getAddress().getPort();
        String issuedCode;
        try {
            check("GET", "/api/parties", null, 200, "Annual Freshers");
            check("POST", "/api/parties", "title=Test+Event&venue=Test+Hall&date=2027-01-15&fee=250&menu=Veg", 201, "Test Event");
            check("POST", "/api/registrations", "fullName=&rollNo=x", 400, "fullName is required");
            String registration = "fullName=Riya+Test&rollNo=QA-2026-001&department=CSE&semester=5th+Sem"
                    + "&phone=9876543210&email=riya%40college.edu&partyId=1&mealPreference=Veg+Meal&source=Web+Portal";
            check("POST", "/api/registrations", registration, 201, "STU-104");
            check("POST", "/api/registrations", registration, 400, "already registered");
            check("GET", "/api/registrations?query=QA-2026-001", null, 200, "Riya Test");
            check("POST", "/api/coupons/issue", "studentId=STU-104", 200, "couponCode");
            check("POST", "/api/coupons/issue", "studentId=STU-104", 409, "already been issued");
            String issued = check("POST", "/api/coupons/issue", "studentId=STU-102", 200, "couponCode").body();
            issuedCode = extract(issued, "couponCode");
            check("POST", "/api/coupons/redeem", "couponCode=" + enc(issuedCode), 200, "Coupon redeemed");
            check("POST", "/api/coupons/redeem", "couponCode=" + enc(issuedCode), 409, "alreadyRedeemed");
            check("DELETE", "/api/parties", null, 405, "not allowed");
            check("OPTIONS", "/api/parties", null, 204, "");
            check("GET", "/", null, 200, "CampusParty");
            System.out.println("All Java backend self-tests passed.");
        } finally { server.stop(0); }
        RegistrationManager reloadedRegistrations = new RegistrationManager();
        CouponManager reloadedCoupons = new CouponManager();
        if (reloadedRegistrations.getRegistrationById("STU-104") == null
                || !"Paid".equals(reloadedRegistrations.getRegistrationById("STU-104").getPaymentStatus()))
            throw new AssertionError("Registration and payment status were not persisted");
        if (reloadedCoupons.getCouponByCode(issuedCode) == null || !reloadedCoupons.getCouponByCode(issuedCode).isRedeemed())
            throw new AssertionError("Coupon redemption was not persisted");
        if (!"Redeemed".equals(reloadedRegistrations.getRegistrationById("STU-102").getFoodStatus()))
            throw new AssertionError("Registration food status was not persisted");
        if (new PartyManager().getPartyById(4) == null || !"Test Event".equals(new PartyManager().getPartyById(4).getTitle()))
            throw new AssertionError("Party event was not persisted");
        System.clearProperty("party.db");
        System.out.println("Persistent database checks passed.");
    }

    private static HttpResponse<String> check(String method, String path, String body, int status, String expected) throws Exception {
        HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(base + path));
        if (body != null) builder.header("Content-Type", "application/x-www-form-urlencoded").method(method, HttpRequest.BodyPublishers.ofString(body));
        else if (method.equals("OPTIONS") || method.equals("DELETE")) builder.method(method, HttpRequest.BodyPublishers.noBody());
        else builder.GET();
        HttpResponse<String> response = CLIENT.send(builder.build(), HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != status || !response.body().contains(expected))
            throw new AssertionError(method + " " + path + " expected " + status + " containing [" + expected + "], got " + response.statusCode() + " " + response.body());
        return response;
    }

    private static String enc(String text) { return URLEncoder.encode(text, StandardCharsets.UTF_8); }
    private static String extract(String json, String key) {
        String marker = "\"" + key + "\":\"";
        int start = json.indexOf(marker);
        if (start < 0) throw new AssertionError("Missing " + key + " in " + json);
        start += marker.length();
        int end = json.indexOf('"', start);
        return json.substring(start, end);
    }
}
