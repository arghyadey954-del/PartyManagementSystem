import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Random;

/**
 * CouponManager.java
 * 
 * Manages food coupons using Core Java's ArrayList.
 * Handles manual coupon issuance by the Admin, unique code generation,
 * validation, and food counter meal redemption.
 */
public class CouponManager {
    // List storing all generated coupons in memory
    private ArrayList<Coupon> couponList;
    private Random random;

    // Constructor initializes the ArrayList and seeds default sample coupons
    public CouponManager() {
        this.couponList = Database.loadCoupons();
        this.random = new Random();
        if (this.couponList.isEmpty()) {
            seedInitialCoupons();
            for (Coupon coupon : couponList) Database.saveCoupon(coupon);
        }
    }

    /**
     * Seeds initial food coupons matching the seed registrations.
     */
    private void seedInitialCoupons() {
        couponList.add(new Coupon(
            "PARTY-FD-2026-841",
            "STU-101",
            "Aarav Sen",
            "CSE-2023-042",
            "Annual Freshers Welcome Party 2026",
            "Veg Meal",
            "Unused",
            "2026-11-15 10:15 AM"
        ));

        couponList.add(new Coupon(
            "PARTY-FD-2026-519",
            "STU-103",
            "Sneha Roy",
            "ECE-2023-018",
            "Annual Freshers Welcome Party 2026",
            "Jain Meal",
            "Redeemed",
            "2026-11-15 11:40 AM"
        ));
    }

    /**
     * Manually issues a food coupon for an approved student registration.
     * Generates a unique coupon code and updates the registration status to Paid.
     */
    public synchronized Coupon issueCoupon(Registration reg) {
        if (reg == null) return null;
        if (reg.getCouponCode() != null && !reg.getCouponCode().trim().isEmpty()) return getCouponByCode(reg.getCouponCode());

        // Generate a unique coupon code (e.g. PARTY-FD-2026-842)
        String code;
        do {
            int num = 100 + random.nextInt(900);
            code = "PARTY-FD-2026-" + num;
        } while (getCouponByCode(code) != null);

        // Generate admin transaction reference
        String txnId = "TXN-ADM-" + (1000 + random.nextInt(9000));
        String currentDate = new SimpleDateFormat("yyyy-MM-dd hh:mm a").format(new Date());

        String oldPaymentStatus = reg.getPaymentStatus();
        String oldTxnId = reg.getTxnId();
        String oldCouponCode = reg.getCouponCode();
        String oldFoodStatus = reg.getFoodStatus();
        // Update the student registration record
        reg.setPaymentStatus("Paid");
        reg.setTxnId(txnId);
        reg.setCouponCode(code);
        reg.setFoodStatus("Unused");

        // Create and store the new Coupon object
        Coupon coupon = new Coupon(
            code,
            reg.getStudentId(),
            reg.getFullName(),
            reg.getRollNo(),
            reg.getPartyTitle(),
            reg.getMealType(),
            "Unused",
            currentDate
        );

        try {
            Database.saveIssuedCoupon(reg, coupon);
        } catch (RuntimeException e) {
            reg.setPaymentStatus(oldPaymentStatus);
            reg.setTxnId(oldTxnId);
            reg.setCouponCode(oldCouponCode);
            reg.setFoodStatus(oldFoodStatus);
            throw e;
        }
        couponList.add(coupon);
        return coupon;
    }

    /**
     * Finds a coupon by its code (case-insensitive).
     */
    public synchronized Coupon getCouponByCode(String code) {
        if (code == null) return null;
        String cleanCode = code.trim();
        for (Coupon c : couponList) {
            if (cleanCode.equalsIgnoreCase(c.getCouponCode())) {
                return c;
            }
        }
        return null;
    }

    /**
     * Verifies and redeems a food coupon at the venue counter.
     * Returns:
     * - "INVALID" if coupon does not exist
     * - "ALREADY_REDEEMED" if already used
     * - "SUCCESS" if successfully redeemed
     */
    public synchronized String redeemCoupon(String code, RegistrationManager regManager) {
        Coupon coupon = getCouponByCode(code);
        if (coupon == null) {
            return "INVALID";
        }

        if (coupon.isRedeemed()) {
            return "ALREADY_REDEEMED";
        }

        Registration reg = null;
        if (regManager != null) {
            reg = regManager.getRegistrationByCouponCode(coupon.getCouponCode());
            if (reg == null) reg = regManager.getRegistrationById(coupon.getStudentId());
        }
        String oldFoodStatus = reg == null ? null : reg.getFoodStatus();
        String oldCouponStatus = coupon.getStatus();
        // Mark coupon as Redeemed
        coupon.redeem();

        // Also update the linked student registration record
        if (reg != null) {
            reg.setFoodStatus("Redeemed");
        }
        try {
            Database.saveRedemption(reg, coupon);
        } catch (RuntimeException e) {
            coupon.setStatus(oldCouponStatus);
            if (reg != null) reg.setFoodStatus(oldFoodStatus);
            throw e;
        }

        return "SUCCESS";
    }

    /**
     * Returns all issued coupons.
     */
    public ArrayList<Coupon> getAllCoupons() {
        return couponList;
    }

    /**
     * Serializes all coupons into a JSON array string.
     */
    public String couponsToJson() {
        StringBuilder sb = new StringBuilder();
        sb.append("[");
        for (int i = 0; i < couponList.size(); i++) {
            sb.append(couponList.get(i).toJson());
            if (i < couponList.size() - 1) {
                sb.append(",");
            }
        }
        sb.append("]");
        return sb.toString();
    }
}
