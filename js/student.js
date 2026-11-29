/* ==========================================================================
   STUDENT DASHBOARD LOGIC (student_dashboard.html - Connected to Java Backend)
   ========================================================================== */
document.addEventListener("DOMContentLoaded", async () => {
    appState = loadAppState();
    syncStudentFormsAndHeader();

    // Fetch live data from Java backend
    await fetchPartiesFromBackend();
    await fetchRegistrationsFromBackend();

    renderStudentDashboard();
    showToast("Connected to Java Backend — Register & Pay to unlock Food Coupon!", "primary");
});

function switchStudentTab(tabId, navEl) {
    document.querySelectorAll(".student-tab-pane").forEach(el => el.classList.add("d-none"));
    document.getElementById(tabId).classList.remove("d-none");

    document.querySelectorAll("#studentSidebar .nav-link").forEach(link => link.classList.remove("active"));
    if (navEl) navEl.classList.add("active");

    const titles = {
        studentPartiesTab: "College Parties & Events",
        studentRegFormTab: "Party Registration Form (Syncs to Admin Excel)",
        studentCouponsTab: "My Payments & Printable Food Coupons",
        studentProfileTab: "My Student Credentials & Profile"
    };
    document.getElementById("studentHeaderTitle").textContent = titles[tabId] || "Student Portal";

    document.getElementById("studentSidebar").classList.remove("show");
    document.querySelector("#studentDashboardView .sidebar-backdrop").classList.remove("show");
}

function syncStudentFormsAndHeader() {
    const s = appState.currentStudent;
    document.querySelectorAll(".studentDisplayName").forEach(el => el.textContent = s.name);
    document.querySelectorAll(".studentDisplayRoll").forEach(el => el.textContent = s.rollNo);

    document.getElementById("formStuName").value = s.name;
    document.getElementById("formStuRoll").value = s.rollNo;
    document.getElementById("formStuDept").value = s.department;
    document.getElementById("formStuSem").value = s.semester;
    document.getElementById("formStuPhone").value = s.phone;
    document.getElementById("formStuEmail").value = s.email;

    document.getElementById("profStuName").value = s.name;
    document.getElementById("profStuRoll").value = s.rollNo;
    document.getElementById("profStuDept").value = s.department;
    document.getElementById("profStuSem").value = s.semester;
    document.getElementById("profStuPhone").value = s.phone;
    document.getElementById("profStuEmail").value = s.email;
}

function renderStudentDashboard() {
    renderStudentParties();
    populatePartySelectDropdown();
    renderStudentCouponsTable();
}

function renderStudentParties() {
    const grid = document.getElementById("studentPartiesGrid");
    grid.innerHTML = appState.parties.map(p => `
        <div class="col-md-6 col-xl-4">
            <div class="party-card h-100 d-flex flex-column">
                <div class="party-banner" style="background: ${p.banner};">
                    <i class="bi ${p.icon}"></i>
                </div>
                <div class="p-4 flex-grow-1 d-flex flex-column">
                    <div class="d-flex justify-content-between align-items-start gap-2 mb-2">
                        <h6 class="fw-bold mb-0">${p.title}</h6>
                        <span class="badge bg-primary rounded-pill px-3 py-2">₹${p.fee}</span>
                    </div>
                    <p class="text-muted small mb-1"><i class="bi bi-geo-alt-fill text-danger me-1"></i>${p.venue}</p>
                    <p class="text-muted small mb-3"><i class="bi bi-calendar-event-fill text-primary me-1"></i>Date: <strong>${p.date}</strong></p>
                    <div class="p-2 bg-warning bg-opacity-10 border border-warning border-opacity-25 rounded-3 small mb-3 flex-grow-1">
                        <strong class="text-dark"><i class="bi bi-cup-hot-fill text-warning me-1"></i>Food Coupon Includes:</strong><br>
                        <span class="text-muted">${p.menu}</span>
                    </div>
                    <button onclick="openPrefilledPartyForm(${p.id})" class="btn btn-primary w-100 rounded-3 fw-semibold mt-auto">
                        Register & Get Food Coupon <i class="bi bi-arrow-right ms-1"></i>
                    </button>
                </div>
            </div>
        </div>
    `).join("");
}

function populatePartySelectDropdown() {
    const select = document.getElementById("formPartySelect");
    select.innerHTML = appState.parties
        .map(p => `<option value="${p.id}" data-fee="${p.fee}">${p.title} (₹${p.fee})</option>`)
        .join("");
    updateRegFeePreview();
}

function updateRegFeePreview() {
    const opt = document.getElementById("formPartySelect").selectedOptions[0];
    if (opt) {
        document.getElementById("regBtnFeeLabel").textContent = `₹${opt.dataset.fee}`;
    }
}

function openPrefilledPartyForm(partyId) {
    switchStudentTab('studentRegFormTab', document.querySelectorAll('#studentSidebar .nav-link')[1]);
    document.getElementById("formPartySelect").value = partyId;
    updateRegFeePreview();
}

/**
 * Handles Student Party Registration Submission to Java Backend (POST /api/registrations).
 */
async function handleStudentPartyRegSubmit(e) {
    e.preventDefault();
    const partyId = parseInt(document.getElementById("formPartySelect").value);
    const payNow = document.getElementById("formPayChoice").value === "pay_now";

    const regPayload = {
        fullName: document.getElementById("formStuName").value.trim(),
        rollNo: document.getElementById("formStuRoll").value.trim(),
        department: document.getElementById("formStuDept").value.trim(),
        semester: document.getElementById("formStuSem").value,
        phone: document.getElementById("formStuPhone").value.trim(),
        email: document.getElementById("formStuEmail").value.trim(),
        source: "Web Portal",
        partyId: partyId,
        mealPreference: document.getElementById("formMealPref").value
    };

    try {
        // Step 1: Submit Registration to Core Java Backend
        const result = await registerStudentInBackend(regPayload);

        if (!result.success) {
            showToast(result.message || "Registration failed!", "danger");
            return;
        }

        const registeredStudentId = result.registration ? result.registration.studentId : null;

        // Step 2: If student selected "Pay Now", simulate fee payment & issue coupon in Java backend
        if (payNow && registeredStudentId) {
            const issueResult = await issueCouponInBackend(registeredStudentId);
            await fetchRegistrationsFromBackend();
            renderStudentCouponsTable();
            switchStudentTab('studentCouponsTab', document.querySelectorAll('#studentSidebar .nav-link')[2]);
            showToast(`Registration saved & fee verified! Food Coupon ${issueResult.couponCode} unlocked.`, "success");
            openFoodCouponModal(registeredStudentId);
        } else {
            await fetchRegistrationsFromBackend();
            renderStudentCouponsTable();
            switchStudentTab('studentCouponsTab', document.querySelectorAll('#studentSidebar .nav-link')[2]);
            showToast("Registration saved in Java backend! Pay fee or await Admin verification to unlock coupon.", "warning");
        }
    } catch (err) {
        showToast("Error communicating with Java backend: " + err.message, "danger");
    }
}

function renderStudentCouponsTable() {
    const tbody = document.getElementById("studentCouponsTableBody");
    const myRegs = appState.registrations.filter(r => 
        (r.rollNo && appState.currentStudent.rollNo && r.rollNo.toLowerCase() === appState.currentStudent.rollNo.toLowerCase()) || 
        (r.fullName && appState.currentStudent.name && r.fullName.toLowerCase() === appState.currentStudent.name.toLowerCase())
    );

    tbody.innerHTML = myRegs.map(r => {
        const isPaid = r.paymentStatus === "Paid";
        return `
            <tr>
                <td class="fw-bold text-primary">${r.studentId}</td>
                <td>
                    <div class="fw-semibold">${r.partyTitle}</div>
                    <small class="text-muted">Synced via ${r.source} • ${r.date}</small>
                </td>
                <td><span class="badge badge-soft-info rounded-pill">${r.mealType}</span></td>
                <td class="fw-bold">₹${r.fee}</td>
                <td>
                    ${isPaid
                        ? `<span class="badge badge-soft-success rounded-pill"><i class="bi bi-check-circle-fill me-1"></i>Paid & Coupon Unlocked</span>`
                        : `<span class="badge badge-soft-warning rounded-pill"><i class="bi bi-hourglass-split me-1"></i>Registered • Payment Pending</span>`
                    }
                </td>
                <td>
                    ${isPaid
                        ? `<button onclick="openFoodCouponModal('${r.studentId}')" class="btn btn-success btn-sm fw-semibold rounded-3">
                               <i class="bi bi-printer-fill me-1"></i> View & Print Coupon (${r.couponCode})
                           </button>`
                        : `<button onclick="openPaymentModal('${r.studentId}')" class="btn btn-warning btn-sm fw-semibold rounded-3">
                               <i class="bi bi-credit-card me-1"></i> Pay ₹${r.fee} Online
                           </button>`
                    }
                </td>
            </tr>
        `;
    }).join("");
}

function openPaymentModal(studentId) {
    const reg = appState.registrations.find(r => r.studentId === studentId);
    if (!reg) return;
    document.getElementById("payRegId").value = reg.studentId;
    document.getElementById("payRefLabel").textContent = `${reg.studentId} • ${reg.partyTitle}`;
    document.getElementById("payAmountLabel").textContent = `₹${reg.fee}`;
    new bootstrap.Modal(document.getElementById("paymentModal")).show();
}

/**
 * Confirms payment in the simulated modal and issues a coupon in Java backend.
 */
async function confirmSimulatedPayment(e) {
    e.preventDefault();
    const regId = document.getElementById("payRegId").value;
    try {
        const result = await issueCouponInBackend(regId);
        if (result.success) {
            await fetchRegistrationsFromBackend();
            renderStudentCouponsTable();
            bootstrap.Modal.getInstance(document.getElementById("paymentModal")).hide();
            showToast(`Payment successful! Food Coupon ${result.couponCode} generated.`, "success");
            openFoodCouponModal(regId);
        } else {
            showToast(result.message || "Payment verification failed", "danger");
        }
    } catch (err) {
        showToast("Error processing payment with Java backend: " + err.message, "danger");
    }
}

function openFoodCouponModal(studentId) {
    const reg = appState.registrations.find(r => r.studentId === studentId);
    if (!reg || reg.paymentStatus !== "Paid") return;

    document.getElementById("cpPartyName").textContent = reg.partyTitle;
    document.getElementById("cpMealType").textContent = reg.mealType;
    document.getElementById("cpStudentName").textContent = reg.fullName;
    document.getElementById("cpRollDept").textContent = `${reg.rollNo} (${reg.department})`;
    document.getElementById("cpDateVenue").textContent = `${reg.date} • ${reg.venue}`;
    document.getElementById("cpMenu").textContent = reg.menu;
    document.getElementById("cpUniqueCode").textContent = reg.couponCode;
    document.getElementById("cpTxnInfo").textContent = `Payment Verified • Txn #${reg.txnId}`;

    new bootstrap.Modal(document.getElementById("foodCouponModal")).show();
}

function handleStudentProfileSave(e) {
    e.preventDefault();
    appState = loadAppState();
    appState.currentStudent = {
        name: document.getElementById("profStuName").value.trim(),
        rollNo: document.getElementById("profStuRoll").value.trim(),
        department: document.getElementById("profStuDept").value.trim(),
        semester: document.getElementById("profStuSem").value.trim(),
        phone: document.getElementById("profStuPhone").value.trim(),
        email: document.getElementById("profStuEmail").value.trim()
    };
    saveAppState(appState);
    syncStudentFormsAndHeader();
    renderStudentCouponsTable();
    showToast("Student profile updated!", "success");
}