// ===== admin.js : all admin pages =====

// ---------- Dashboard ----------
function loadAdminDashboard() {
    getData("/adminDashboard").then(function (result) {
        if (redirectIfUnauthorized(result, "login.html")) {
            return;
        }
        if (!result.success) {
            showToast(result.message, "error");
            return;
        }
        document.getElementById("totalCount").innerText = result.total;
        document.getElementById("pendingCount").innerText = result.pending;
        document.getElementById("assignedCount").innerText = result.assigned;
        document.getElementById("progressCount").innerText = result.inProgress;
        document.getElementById("resolvedCount").innerText = result.resolved;
        document.getElementById("citizenCount").innerText = result.citizens;
        document.getElementById("staffCount").innerText = result.staff;
        document.getElementById("deptCount").innerText = result.departments;
    }).catch(function () {
        showToast("Cannot connect to server. Is Tomcat running?", "error");
    });
}

// ---------- All complaints ----------
function loadAdminComplaints() {
    var status = document.getElementById("statusFilter").value;
    getData("/adminComplaints?status=" + status).then(function (result) {
        if (redirectIfUnauthorized(result, "login.html")) {
            return;
        }
        var rows = "";
        for (var i = 0; i < result.complaints.length; i++) {
            var c = result.complaints[i];
            rows += "<tr>" +
                "<td>" + escapeHtml(c.complaintCode) + "</td>" +
                "<td>" + escapeHtml(c.category) + "</td>" +
                "<td>" + escapeHtml(c.citizenName) + "</td>" +
                "<td>" + escapeHtml(c.areaName) + "</td>" +
                "<td>" + priorityBadge(c.priority) + "</td>" +
                "<td>" + statusBadge(c.status) + "</td>" +
                "<td>" + (c.departmentName ? escapeHtml(c.departmentName) : "-") + "</td>" +
                "<td>" + formatDate(c.submittedAt) + "</td>" +
                '<td><a href="complaint-details.html?code=' + escapeHtml(c.complaintCode) + '">Open</a></td>' +
                "</tr>";
        }
        if (rows == "") {
            rows = '<tr><td colspan="9" class="empty-row">No complaints found.</td></tr>';
        }
        document.getElementById("complaintRows").innerHTML = rows;
    }).catch(function () {
        showToast("Cannot connect to server. Is Tomcat running?", "error");
    });
}

// ---------- Complaint details + assign + status ----------
var currentCode = "";

function loadAdminDetailsPage() {
    currentCode = getQueryParam("code");
    if (currentCode == null) {
        showToast("No complaint selected", "error");
        return;
    }
    showComplaintDetails(currentCode, "login.html", null);

    getData("/departments").then(function (result) {
        if (!result.success) {
            return;
        }
        var select = document.getElementById("departmentId");
        for (var i = 0; i < result.departments.length; i++) {
            var d = result.departments[i];
            var option = document.createElement("option");
            option.value = d.departmentId;
            option.text = d.departmentName;
            select.appendChild(option);
        }
    });
}

function assignDepartment(event) {
    event.preventDefault();
    var departmentId = document.getElementById("departmentId").value;
    var remarks = document.getElementById("assignRemarks").value.trim();

    if (departmentId == "") {
        setError("departmentError", "Select a department");
        return;
    }
    setError("departmentError", "");

    postData("/assignDepartment", { complaintCode: currentCode, departmentId: departmentId, remarks: remarks })
        .then(function (result) {
            if (redirectIfUnauthorized(result, "login.html")) {
                return;
            }
            if (result.success) {
                showToast("Complaint assigned", "success");
                document.getElementById("assignRemarks").value = "";
                showComplaintDetails(currentCode, "login.html", null);
            } else {
                showToast(result.message, "error");
            }
        });
}

function updateStatus(event) {
    event.preventDefault();
    var status = document.getElementById("newStatus").value;
    var remarks = document.getElementById("statusRemarks").value.trim();

    if (status == "") {
        setError("statusError", "Select a status");
        return;
    }
    if (remarks.length < 3) {
        setError("statusError", "Enter remarks (at least 3 characters)");
        return;
    }
    setError("statusError", "");

    postData("/updateComplaintStatus", { complaintCode: currentCode, status: status, remarks: remarks })
        .then(function (result) {
            if (redirectIfUnauthorized(result, "login.html")) {
                return;
            }
            if (result.success) {
                showToast("Status updated", "success");
                document.getElementById("statusRemarks").value = "";
                showComplaintDetails(currentCode, "login.html", null);
            } else {
                showToast(result.message, "error");
            }
        });
}

// ---------- Departments ----------
function loadDepartments() {
    getData("/departments").then(function (result) {
        if (redirectIfUnauthorized(result, "login.html")) {
            return;
        }
        var rows = "";
        for (var i = 0; i < result.departments.length; i++) {
            var d = result.departments[i];
            rows += "<tr><td>" + d.departmentId + "</td><td>" + escapeHtml(d.departmentName) +
                "</td><td>" + escapeHtml(d.description) + "</td></tr>";
        }
        if (rows == "") {
            rows = '<tr><td colspan="3" class="empty-row">No departments.</td></tr>';
        }
        document.getElementById("deptRows").innerHTML = rows;
    });
}

function addDepartment(event) {
    event.preventDefault();
    var name = document.getElementById("departmentName").value.trim();
    var description = document.getElementById("description").value.trim();
    if (name.length < 3) {
        setError("deptError", "Department name must have at least 3 characters");
        return;
    }
    setError("deptError", "");

    postData("/departments", { departmentName: name, description: description }).then(function (result) {
        if (result.success) {
            showToast("Department added", "success");
            document.getElementById("deptForm").reset();
            loadDepartments();
        } else {
            showToast(result.message, "error");
        }
    });
}

// ---------- Staff ----------
function loadStaffPage() {
    getData("/adminStaff").then(function (result) {
        if (redirectIfUnauthorized(result, "login.html")) {
            return;
        }
        var rows = "";
        for (var i = 0; i < result.staff.length; i++) {
            var s = result.staff[i];
            rows += "<tr><td>" + escapeHtml(s.fullName) + "</td><td>" + escapeHtml(s.email) +
                "</td><td>" + escapeHtml(s.departmentName) + "</td><td>" + escapeHtml(s.designation) +
                "</td><td>" + escapeHtml(s.phone) + "</td></tr>";
        }
        if (rows == "") {
            rows = '<tr><td colspan="5" class="empty-row">No staff members.</td></tr>';
        }
        document.getElementById("staffRows").innerHTML = rows;
    });

    getData("/departments").then(function (result) {
        if (!result.success) {
            return;
        }
        var select = document.getElementById("departmentId");
        for (var i = 0; i < result.departments.length; i++) {
            var option = document.createElement("option");
            option.value = result.departments[i].departmentId;
            option.text = result.departments[i].departmentName;
            select.appendChild(option);
        }
    });
}

function addStaff(event) {
    event.preventDefault();
    var fullName = document.getElementById("fullName").value.trim();
    var email = document.getElementById("email").value.trim();
    var phone = document.getElementById("phone").value.trim();
    var designation = document.getElementById("designation").value.trim();
    var departmentId = document.getElementById("departmentId").value;
    var password = document.getElementById("password").value;

    if (fullName.length < 3 || !isValidEmail(email) || !isValidPhone(phone) ||
        departmentId == "" || !isStrongPassword(password)) {
        setError("staffError", "Check all fields: valid email, 10 digit phone, department and strong password");
        return;
    }
    setError("staffError", "");

    postData("/adminStaff", {
        fullName: fullName, email: email, phone: phone,
        designation: designation, departmentId: departmentId, password: password
    }).then(function (result) {
        if (result.success) {
            showToast("Staff added", "success");
            document.getElementById("staffForm").reset();
            loadStaffPage();
        } else {
            showToast(result.message, "error");
        }
    });
}

// ---------- Citizens ----------
function loadCitizens() {
    getData("/adminCitizens").then(function (result) {
        if (redirectIfUnauthorized(result, "login.html")) {
            return;
        }
        var rows = "";
        for (var i = 0; i < result.citizens.length; i++) {
            var c = result.citizens[i];
            rows += "<tr><td>" + c.citizenId + "</td><td>" + escapeHtml(c.fullName) +
                "</td><td>" + escapeHtml(c.email) + "</td><td>" + escapeHtml(c.phone) +
                "</td><td>" + escapeHtml(c.address) + "</td></tr>";
        }
        if (rows == "") {
            rows = '<tr><td colspan="5" class="empty-row">No citizens registered.</td></tr>';
        }
        document.getElementById("citizenRows").innerHTML = rows;
    });
}

// ---------- Feedback ----------
function loadFeedbackList() {
    getData("/feedback").then(function (result) {
        if (redirectIfUnauthorized(result, "login.html")) {
            return;
        }
        var rows = "";
        for (var i = 0; i < result.feedback.length; i++) {
            var f = result.feedback[i];
            var stars = "";
            for (var s = 0; s < f.rating; s++) {
                stars += "★";
            }
            rows += "<tr><td>" + escapeHtml(f.complaintCode) + "</td><td>" + escapeHtml(f.citizenName) +
                "</td><td>" + stars + "</td><td>" + escapeHtml(f.comments) +
                "</td><td>" + formatDate(f.submittedAt) + "</td></tr>";
        }
        if (rows == "") {
            rows = '<tr><td colspan="5" class="empty-row">No feedback received yet.</td></tr>';
        }
        document.getElementById("feedbackRows").innerHTML = rows;
    });
}
