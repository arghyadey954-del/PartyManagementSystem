/* ==========================================================================
   SHARED DATA STORE & UTILITIES (Connected to Core Java HTTP Server)
   ========================================================================== */
const STORAGE_KEY = "campusparty_state_v1";

// Backend API Base URL (works seamlessly when served by Java HttpServer or Live Server)
const API_BASE = (window.location.origin && window.location.origin.includes("localhost:8080"))
    ? "/api"
    : "http://localhost:8080/api";

const DEFAULT_STATE = {
    currentStudent: {
        name: "Aarav Sen",
        rollNo: "CSE-2023-042",
        department: "CSE",
        semester: "5th Sem",
        phone: "9830123456",
        email: "aarav.sen@college.edu"
    },
    parties: [
        {
            id: 1,
            title: "Annual Freshers Welcome Party 2026",
            venue: "Vivekananda Main Auditorium",
            date: "2026-12-05",
            fee: 300,
            menu: "Welcome Drink, Gala Dinner Buffet (Veg/Non-Veg/Jain) & Dessert",
            banner: "linear-gradient(135deg, #1e1b4b, #4f46e5)",
            icon: "bi-balloon-heart-fill"
        },
        {
            id: 2,
            title: "TechFest DJ & Cultural Gala Night",
            venue: "Open Air Amphitheatre",
            date: "2026-12-15",
            fee: 350,
            menu: "Street Food Chaat Counter + Special Biryani Dinner Box",
            banner: "linear-gradient(135deg, #b45309, #f59e0b)",
            icon: "bi-music-note-beamed"
        },
        {
            id: 3,
            title: "Senior Farewell Banquet 2026",
            venue: "College Banquet & Seminar Hall",
            date: "2026-12-22",
            fee: 400,
            menu: "3-Course Royal Dinner + Mocktail & Pastry Coupon",
            banner: "linear-gradient(135deg, #0f766e, #14b8a6)",
            icon: "bi-stars"
        }
    ],
    registrations: [
        {
            timestamp: "2026-11-15 10:15 AM",
            studentId: "STU-101",
            fullName: "Aarav Sen",
            rollNo: "CSE-2023-042",
            department: "CSE",
            semester: "5th Sem",
            phone: "9830123456",
            email: "aarav.sen@college.edu",
            source: "Google Form",
            partyId: 1,
            partyTitle: "Annual Freshers Welcome Party 2026",
            venue: "Vivekananda Main Auditorium",
            date: "2026-12-05",
            menu: "Welcome Drink, Gala Dinner Buffet (Veg/Non-Veg/Jain) & Dessert",
            mealType: "Veg Meal",
            fee: 300,
            paymentStatus: "Paid",
            txnId: "TXN-908412",
            couponCode: "PARTY-FD-2026-841",
            foodStatus: "Unused"
        },
        {
            timestamp: "2026-11-15 11:02 AM",
            studentId: "STU-102",
            fullName: "Aarav Sen",
            rollNo: "CSE-2023-042",
            department: "CSE",
            semester: "5th Sem",
            phone: "9830123456",
            email: "aarav.sen@college.edu",
            source: "Web Portal",
            partyId: 2,
            partyTitle: "TechFest DJ & Cultural Gala Night",
            venue: "Open Air Amphitheatre",
            date: "2026-12-15",
            menu: "Street Food Chaat Counter + Special Biryani Dinner Box",
            mealType: "Non-Veg Meal",
            fee: 350,
            paymentStatus: "Pending",
            txnId: "-",
            couponCode: null,
            foodStatus: "Locked"
        },
        {
            timestamp: "2026-11-15 11:40 AM",
            studentId: "STU-103",
            fullName: "Sneha Roy",
            rollNo: "ECE-2023-018",
            department: "ECE",
            semester: "5th Sem",
            phone: "9831987654",
            email: "sneha.roy@college.edu",
            source: "Google Form",
            partyId: 1,
            partyTitle: "Annual Freshers Welcome Party 2026",
            venue: "Vivekananda Main Auditorium",
            date: "2026-12-05",
            menu: "Welcome Drink, Gala Dinner Buffet (Veg/Non-Veg/Jain) & Dessert",
            mealType: "Jain Meal",
            fee: 300,
            paymentStatus: "Paid",
            txnId: "TXN-908599",
            couponCode: "PARTY-FD-2026-519",
            foodStatus: "Redeemed"
        }
    ]
};

function loadAppState() {
    const saved = localStorage.getItem(STORAGE_KEY);
    if (!saved) {
        localStorage.setItem(STORAGE_KEY, JSON.stringify(DEFAULT_STATE));
        return JSON.parse(JSON.stringify(DEFAULT_STATE));
    }
    return JSON.parse(saved);
}

function saveAppState(state) {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(state));
}

let appState = loadAppState();

/* ==========================================================================
   CORE JAVA BACKEND API COMMUNICATION HELPERS
   ========================================================================== */

/**
 * Fetches all available party events from the Java backend (GET /api/parties).
 */
async function fetchPartiesFromBackend() {
    try {
        const response = await fetch(`${API_BASE}/parties`);
        if (!response.ok) throw new Error("Server responded with status " + response.status);
        const parties = await response.json();
        if (Array.isArray(parties)) {
            appState.parties = parties;
            saveAppState(appState);
            return parties;
        }
    } catch (err) {
        console.warn("Could not fetch parties from Java backend, using local state:", err.message);
    }
    return appState.parties;
}

/**
 * Publishes a new party event via the Java backend (POST /api/parties).
 */
async function addPartyToBackend(partyData) {
    const params = new URLSearchParams();
    params.append("title", partyData.title || "");
    params.append("venue", partyData.venue || "");
    params.append("date", partyData.date || "");
    params.append("menu", partyData.menu || "");
    params.append("fee", partyData.fee || "300");

    const response = await fetch(`${API_BASE}/parties`, {
        method: "POST",
        headers: { "Content-Type": "application/x-www-form-urlencoded" },
        body: params.toString()
    });
    return await response.json();
}

/**
 * Fetches all student registrations from the Java backend (GET /api/registrations).
 */
async function fetchRegistrationsFromBackend(query = "") {
    try {
        const url = query
            ? `${API_BASE}/registrations?query=${encodeURIComponent(query)}`
            : `${API_BASE}/registrations`;
        const response = await fetch(url);
        if (!response.ok) throw new Error("Server responded with status " + response.status);
        const registrations = await response.json();
        if (Array.isArray(registrations)) {
            appState.registrations = registrations;
            saveAppState(appState);
            return registrations;
        }
    } catch (err) {
        console.warn("Could not fetch registrations from Java backend, using local state:", err.message);
    }
    return appState.registrations;
}

/**
 * Submits student party registration to the Java backend (POST /api/registrations).
 */
async function registerStudentInBackend(regData) {
    const params = new URLSearchParams();
    params.append("fullName", regData.fullName || "");
    params.append("rollNo", regData.rollNo || "");
    params.append("department", regData.department || "");
    params.append("semester", regData.semester || "5th Sem");
    params.append("phone", regData.phone || "");
    params.append("email", regData.email || "");
    params.append("partyId", regData.partyId || "1");
    params.append("mealPreference", regData.mealPreference || "Veg Meal");
    params.append("source", regData.source || "Web Portal");

    const response = await fetch(`${API_BASE}/registrations`, {
        method: "POST",
        headers: { "Content-Type": "application/x-www-form-urlencoded" },
        body: params.toString()
    });
    return await response.json();
}

/**
 * Admin manually approves registration & issues food coupon (POST /api/coupons/issue).
 */
async function issueCouponInBackend(studentId) {
    const params = new URLSearchParams();
    params.append("studentId", studentId);

    const response = await fetch(`${API_BASE}/coupons/issue`, {
        method: "POST",
        headers: { "Content-Type": "application/x-www-form-urlencoded" },
        body: params.toString()
    });
    return await response.json();
}

/**
 * Verifies and redeems food coupon at food counter (POST /api/coupons/redeem).
 */
async function redeemCouponInBackend(couponCode) {
    const params = new URLSearchParams();
    params.append("couponCode", couponCode);

    const response = await fetch(`${API_BASE}/coupons/redeem`, {
        method: "POST",
        headers: { "Content-Type": "application/x-www-form-urlencoded" },
        body: params.toString()
    });
    return await response.json();
}

/* Toast Notification System */
function showToast(message, type = "primary") {
    const container = document.getElementById("toastContainer");
    if (!container) return;

    const toastEl = document.createElement("div");
    const bgMap = {
        success: "bg-success text-white",
        danger: "bg-danger text-white",
        warning: "bg-warning text-dark",
        primary: "bg-primary text-white"
    };
    toastEl.className = `toast align-items-center ${bgMap[type] || bgMap.primary} border-0 shadow-lg rounded-3 mb-2`;
    toastEl.setAttribute("role", "alert");
    toastEl.innerHTML = `
        <div class="d-flex">
            <div class="toast-body fw-medium">${message}</div>
            <button type="button" class="btn-close ${type === 'warning' ? '' : 'btn-close-white'} me-2 m-auto" data-bs-dismiss="toast"></button>
        </div>
    `;
    container.appendChild(toastEl);
    const toast = new bootstrap.Toast(toastEl, { delay: 3400 });
    toast.show();
    toastEl.addEventListener("hidden.bs.toast", () => toastEl.remove());
}

/* Responsive Sidebar Toggle */
function toggleSidebar(sidebarId) {
    const sidebar = document.getElementById(sidebarId);
    if (!sidebar) return;
    sidebar.classList.toggle("show");
    if (sidebar.previousElementSibling) {
        sidebar.previousElementSibling.classList.toggle("show");
    }
}

/* Shared Google Form Submission Simulator (Submits directly to Java backend) */
async function simulateGoogleFormSync(initiatedFrom) {
    appState = loadAppState();
    const sampleNames = [
        { name: "Rohan Das", roll: "IT-2023-029", dept: "IT", phone: "9830554433", email: "rohan.it@college.edu", meal: "Non-Veg Meal" },
        { name: "Ananya Bose", roll: "ECE-2024-011", dept: "ECE", phone: "9830667788", email: "ananya.ece@college.edu", meal: "Veg Meal" },
        { name: "Karan Sharma", roll: "ME-2023-054", dept: "Mechanical", phone: "9830991122", email: "karan.me@college.edu", meal: "Jain Meal" }
    ];
    const pick = initiatedFrom === "student"
        ? {
            name: appState.currentStudent.name,
            roll: appState.currentStudent.rollNo,
            dept: appState.currentStudent.department,
            phone: appState.currentStudent.phone,
            email: appState.currentStudent.email,
            meal: "Veg Meal"
        }
        : sampleNames[Math.floor(Math.random() * sampleNames.length)];

    const party = appState.parties[0] || { id: 1 };

    try {
        // Register in Core Java backend with source: "Google Form"
        const result = await registerStudentInBackend({
            fullName: pick.name,
            rollNo: pick.roll,
            department: pick.dept,
            semester: "5th Sem",
            phone: pick.phone,
            email: pick.email,
            source: "Google Form",
            partyId: party.id,
            mealPreference: pick.meal
        });

        await fetchRegistrationsFromBackend();

        if (initiatedFrom === "student" && typeof renderStudentCouponsTable === "function") {
            renderStudentCouponsTable();
            switchStudentTab('studentCouponsTab', document.querySelectorAll('#studentSidebar .nav-link')[2]);
            showToast("Google Form entry saved to Java Backend! Awaiting Admin coupon approval.", "success");
        } else if (typeof renderAdminDashboard === "function") {
            renderAdminDashboard();
            showToast(`New Google Form entry (${pick.name}) saved in Java backend!`, "success");
        }
    } catch (err) {
        showToast("Error connecting to Java backend: " + err.message, "danger");
    }
}