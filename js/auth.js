/* ==========================================================================
   AUTHENTICATION & ROLE ROUTING (index.html)
   ========================================================================== */
function updateLoginPlaceholder() {
    const role = document.getElementById("loginRole").value;
    document.getElementById("loginIdentifier").value = role === "student"
        ? `${appState.currentStudent.name} (${appState.currentStudent.rollNo})`
        : "Admin (Party Coordinator)";
}

function handleLoginSubmit(e) {
    e.preventDefault();
    quickLogin(document.getElementById("loginRole").value);
}

function handleRegisterSubmit(e) {
    e.preventDefault();
    appState.currentStudent = {
        name: document.getElementById("regName").value.trim(),
        rollNo: document.getElementById("regRollNo").value.trim(),
        department: document.getElementById("regDept").value.trim(),
        semester: document.getElementById("regSem").value,
        phone: document.getElementById("regPhone").value.trim(),
        email: document.getElementById("regEmail").value.trim()
    };
    saveAppState(appState);
    quickLogin("student");
}

function quickLogin(role) {
    if (role === "admin") {
        window.location.href = "admin_dashboard.html";
    } else {
        window.location.href = "student_dashboard.html";
    }
}