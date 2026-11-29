/* ==========================================================================
   ADMIN DASHBOARD LOGIC (admin_dashboard.html - Connected to Java Backend)
   ========================================================================== */
document.addEventListener("DOMContentLoaded", async () => {
    appState = loadAppState();

    // Fetch live data from Java backend
    await fetchPartiesFromBackend();
    await fetchRegistrationsFromBackend();

    renderAdminDashboard();
    showToast("Admin Portal active — Connected to Core Java Backend.", "warning");
});

function switchAdminTab(tabId, navEl) {
    document.querySelectorAll(".admin-tab-pane").forEach(el => el.classList.add("d-none"));
    document.getElementById(tabId).classList.remove("d-none");

    document.querySelectorAll("#adminSidebar .nav-link").forEach(link => link.classList.remove("active"));
    if (navEl) navEl.classList.add("active");

    const titles = {
        adminExcelTab: "Student Registrations & Excel (.xlsx) Sheet",
        adminCounterTab: "Food Counter Coupon Scanner & Tracker",
        adminEventsTab: "Manage Party Events & Invitation Fees"
    };
    document.getElementById("adminHeaderTitle").textContent = titles[tabId] || "Admin Dashboard";

    document.getElementById("adminSidebar").classList.remove("show");
    document.querySelector("#adminDashboardView .sidebar-backdrop").classList.remove("show");
}

function renderAdminDashboard() {
    updateAdminKPIs();
    renderAdminExcelTable();
    renderIssuedCouponsQuickList();
    renderAdminPartiesGrid();
}

function updateAdminKPIs() {
    const total = appState.registrations.length;
    const paidRegs = appState.registrations.filter(r => r.paymentStatus === "Paid");
    const fees = paidRegs.reduce((sum, r) => sum + (parseInt(r.fee) || 0), 0);
    const redeemed = paidRegs.filter(r => r.foodStatus === "Redeemed").length;

    document.getElementById("kpiTotalStudents").textContent = total;
    document.getElementById("kpiPaidStudents").textContent = paidRegs.length;
    document.getElementById("kpiFeesCollected").textContent = `₹${fees.toLocaleString()}`;
    document.getElementById("kpiCouponsRatio").textContent = `${paidRegs.length} / ${redeemed}`;
}

function renderAdminExcelTable() {
    const q = document.getElementById("adminSheetSearch").value.toLowerCase();
    const payFilter = document.getElementById("adminPayFilter").value;

    const filtered = appState.registrations.filter(r => {
        const matchText =
            (r.fullName && r.fullName.toLowerCase().includes(q)) ||
            (r.rollNo && r.rollNo.toLowerCase().includes(q)) ||
            (r.department && r.department.toLowerCase().includes(q)) ||
            (r.couponCode && r.couponCode.toLowerCase().includes(q));
        const matchPay = payFilter === "all" || r.paymentStatus === payFilter;
        return matchText && matchPay;
    });

    const tbody = document.getElementById("adminExcelTableBody");
    tbody.innerHTML = filtered.map(r => {
        const isPaid = r.paymentStatus === "Paid";
        const foodBadge = r.foodStatus === "Redeemed"
            ? "bg-secondary text-white"
            : (r.foodStatus === "Unused" ? "badge-soft-success" : "badge-soft-danger");

        return `
            <tr>
                <td class="text-muted">${r.timestamp || "-"}</td>
                <td class="fw-bold">${r.studentId}</td>
                <td class="fw-semibold">${r.fullName}</td>
                <td>${r.rollNo}</td>
                <td>${r.department} (${r.semester})</td>
                <td>${r.phone}<br><small class="text-muted">${r.email}</small></td>
                <td><span class="badge ${r.source === 'Google Form' ? 'badge-soft-info' : 'bg-light text-dark border'}">${r.source}</span></td>
                <td>${r.partyTitle}</td>
                <td>${r.mealType}</td>
                <td><span class="badge ${isPaid ? 'badge-soft-success' : 'badge-soft-warning'} rounded-pill">${r.paymentStatus} (₹${r.fee})</span></td>
                <td><code>${r.txnId}</code></td>
                <td class="fw-bold ${isPaid ? 'text-primary' : 'text-muted'}">${r.couponCode || 'Locked'}</td>
                <td><span class="badge ${foodBadge} rounded-pill">${r.foodStatus}</span></td>
                <td>
                    ${!isPaid
                        ? `<button onclick="adminVerifyStudentPayment('${r.studentId}')" class="btn btn-success btn-sm rounded-3">Verify & Issue Coupon</button>`
                        : `<span class="text-success small fw-semibold"><i class="bi bi-check-all"></i> Verified</span>`
                    }
                </td>
            </tr>
        `;
    }).join("");
}

/**
 * Admin manually verifies registration & triggers coupon creation in Java backend.
 */
async function adminVerifyStudentPayment(studentId) {
    try {
        const result = await issueCouponInBackend(studentId);
        if (result.success) {
            await fetchRegistrationsFromBackend();
            renderAdminDashboard();
            showToast(result.message || `Coupon issued for Student ID: ${studentId}`, "success");
        } else {
            showToast(result.message || "Failed to issue coupon", "danger");
        }
    } catch (err) {
        showToast("Error communicating with Java backend: " + err.message, "danger");
    }
}

/* Real Client-Side Excel (.xlsx) Export using SheetJS */
function exportToExcelXLSX() {
    const rows = appState.registrations.map(r => ({
        "Timestamp": r.timestamp,
        "Student ID": r.studentId,
        "Full Name": r.fullName,
        "University Roll No": r.rollNo,
        "Department": r.department,
        "Semester": r.semester,
        "Phone": r.phone,
        "Email": r.email,
        "Registration Source": r.source,
        "Party Event": r.partyTitle,
        "Meal Preference": r.mealType,
        "Invitation Fee (INR)": r.fee,
        "Payment Status": r.paymentStatus,
        "Transaction ID": r.txnId,
        "Food Coupon Code": r.couponCode || "NOT_ISSUED",
        "Food Counter Status": r.foodStatus
    }));

    const worksheet = XLSX.utils.json_to_sheet(rows);
    const workbook = XLSX.utils.book_new();
    XLSX.utils.book_append_sheet(workbook, worksheet, "Party_Registrations");
    XLSX.writeFile(workbook, "College_Party_Registrations_2026.xlsx");
    showToast("Downloaded College_Party_Registrations_2026.xlsx!", "success");
}

/* Food Counter Coupon Verification */
function handleVerifyCouponCounter(e) {
    e.preventDefault();
    const code = document.getElementById("counterCouponInput").value.trim().toUpperCase();
    validateAndRedeemCoupon(code);
}

/**
 * Verifies and redeems coupon via Java backend (POST /api/coupons/redeem).
 */
async function validateAndRedeemCoupon(code) {
    const resultBox = document.getElementById("counterResultBox");
    resultBox.classList.remove("d-none", "border-success", "bg-success", "border-warning", "bg-warning", "border-danger", "bg-danger", "bg-opacity-10");

    try {
        const result = await redeemCouponInBackend(code);

        if (result.success) {
            // Valid coupon redeemed
            document.getElementById("counterCouponInput").value = "";
            resultBox.classList.add("border-success", "bg-success", "bg-opacity-10");
            resultBox.innerHTML = `<strong class="text-success"><i class="bi bi-check-circle-fill me-1"></i>${result.message}</strong>`;
            await fetchRegistrationsFromBackend();
            renderAdminDashboard();
            showToast(`Coupon ${code} verified & marked Redeemed!`, "success");

        } else if (result.alreadyRedeemed) {
            // Already redeemed warning
            resultBox.classList.add("border-warning", "bg-warning", "bg-opacity-10");
            resultBox.innerHTML = `<strong class="text-dark"><i class="bi bi-exclamation-triangle-fill text-warning me-1"></i>${result.message}</strong>`;
            showToast("Warning: Coupon already redeemed!", "warning");

        } else {
            // Invalid coupon code
            resultBox.classList.add("border-danger", "bg-danger", "bg-opacity-10");
            resultBox.innerHTML = `<strong class="text-danger"><i class="bi bi-x-octagon-fill me-1"></i>${result.message}</strong>`;
            showToast(result.message || "Invalid coupon code!", "danger");
        }
    } catch (err) {
        resultBox.classList.add("border-danger", "bg-danger", "bg-opacity-10");
        resultBox.innerHTML = `<strong class="text-danger">Backend Error: ${err.message}</strong>`;
        showToast("Error connecting to Java backend: " + err.message, "danger");
    }
}

function renderIssuedCouponsQuickList() {
    const list = document.getElementById("issuedCouponsQuickList");
    const paidRegs = appState.registrations.filter(r => r.paymentStatus === "Paid" && r.couponCode);
    list.innerHTML = paidRegs.map(r => `
        <div class="list-group-item d-flex justify-content-between align-items-center px-0">
            <div>
                <code class="fw-bold text-primary">${r.couponCode}</code>
                <div class="small text-muted">${r.fullName} (${r.rollNo}) • ${r.mealType}</div>
            </div>
            <button onclick="validateAndRedeemCoupon('${r.couponCode}')" class="btn btn-sm ${r.foodStatus === 'Redeemed' ? 'btn-secondary' : 'btn-outline-success'} rounded-3">
                ${r.foodStatus === 'Redeemed' ? 'Redeemed' : 'Scan at Counter'}
            </button>
        </div>
    `).join("");
}

function renderAdminPartiesGrid() {
    document.getElementById("adminPartiesGrid").innerHTML = appState.parties.map(p => `
        <div class="col-md-4">
            <div class="card border-0 shadow-sm rounded-4 p-4 h-100">
                <div class="d-flex justify-content-between align-items-center mb-2">
                    <span class="badge badge-soft-info rounded-pill">${p.date}</span>
                    <h5 class="fw-bold text-primary mb-0">₹${p.fee}</h5>
                </div>
                <h6 class="fw-bold mt-2">${p.title}</h6>
                <p class="text-muted small mb-2"><i class="bi bi-geo-alt me-1"></i>${p.venue}</p>
                <p class="small text-muted mb-0"><strong>Menu:</strong> ${p.menu}</p>
            </div>
        </div>
    `).join("");
}

/**
 * Handles adding a new party event to the Java backend (POST /api/parties).
 */
async function handleAddPartyEvent(e) {
    e.preventDefault();
    const title = document.getElementById("newPartyTitle").value.trim();
    const venue = document.getElementById("newPartyVenue").value.trim();
    const date = document.getElementById("newPartyDate").value;
    const menu = document.getElementById("newPartyMenu").value.trim();
    const fee = parseInt(document.getElementById("newPartyFee").value);

    try {
        const result = await addPartyToBackend({ title, venue, date, menu, fee });
        if (result.success) {
            e.target.reset();
            bootstrap.Modal.getInstance(document.getElementById("addPartyEventModal")).hide();
            await fetchPartiesFromBackend();
            renderAdminPartiesGrid();
            showToast(result.message || "New college party event published!", "success");
        } else {
            showToast(result.message || "Failed to publish party event", "danger");
        }
    } catch (err) {
        showToast("Error connecting to Java backend: " + err.message, "danger");
    }
}