// ===== staff.js : staff dashboard and work updates =====

function loadStaffDashboard() {
    getData("/staffDashboard").then(function (result) {
        if (redirectIfUnauthorized(result, "login.html")) {
            return;
        }
        if (!result.success) {
            showToast(result.message, "error");
            return;
        }
        document.getElementById("staffName").innerText = result.name;
        document.getElementById("deptName").innerText = result.departmentName;
        document.getElementById("totalCount").innerText = result.total;
        document.getElementById("assignedCount").innerText = result.assigned;
        document.getElementById("progressCount").innerText = result.inProgress;
        document.getElementById("resolvedCount").innerText = result.resolved;

        var rows = "";
        for (var i = 0; i < result.complaints.length; i++) {
            var c = result.complaints[i];
            rows += "<tr>" +
                "<td>" + escapeHtml(c.complaintCode) + "</td>" +
                "<td>" + escapeHtml(c.category) + "</td>" +
                "<td>" + escapeHtml(c.areaName) + "</td>" +
                "<td>" + escapeHtml(c.landmark) + "</td>" +
                "<td>" + priorityBadge(c.priority) + "</td>" +
                "<td>" + statusBadge(c.status) + "</td>" +
                '<td><a href="complaint-details.html?code=' + escapeHtml(c.complaintCode) + '">Details</a> | ' +
                '<a href="work-update.html?code=' + escapeHtml(c.complaintCode) + '">Update</a></td>' +
                "</tr>";
        }
        if (rows == "") {
            rows = '<tr><td colspan="7" class="empty-row">No complaints assigned to your department.</td></tr>';
        }
        document.getElementById("complaintRows").innerHTML = rows;
    }).catch(function () {
        showToast("Cannot connect to server. Is Tomcat running?", "error");
    });
}

// ---------- Details page ----------
function loadStaffDetails() {
    var code = getQueryParam("code");
    if (code == null) {
        showToast("No complaint selected", "error");
        return;
    }
    showComplaintDetails(code, "login.html", function () {
        document.getElementById("updateLink").href = "work-update.html?code=" + encodeURIComponent(code);
    });
}

// ---------- Work update page ----------
var workCode = "";

function loadWorkUpdatePage() {
    workCode = getQueryParam("code");
    if (workCode == null) {
        showToast("No complaint selected", "error");
        return;
    }
    document.getElementById("codeLabel").innerText = workCode;
    showComplaintDetails(workCode, "login.html", null);
}

function submitWorkUpdate(event) {
    event.preventDefault();
    var status = document.getElementById("status").value;
    var remarks = document.getElementById("remarks").value.trim();
    var file = document.getElementById("image").files[0];

    setError("statusError", "");
    setError("remarksError", "");
    setError("imageError", "");

    var valid = true;
    if (status == "") {
        setError("statusError", "Select a status");
        valid = false;
    }
    if (remarks.length < 5) {
        setError("remarksError", "Write the work done (at least 5 characters)");
        valid = false;
    }
    var imageMessage = validateImage(file);
    if (imageMessage != "") {
        setError("imageError", imageMessage);
        valid = false;
    }
    if (!valid) {
        return;
    }

    var formData = new FormData();
    formData.append("complaintCode", workCode);
    formData.append("status", status);
    formData.append("remarks", remarks);
    if (file != null) {
        formData.append("image", file);
    }

    var button = document.getElementById("updateBtn");
    setLoading(button, true, "Save Update");

    postForm("/staffWorkUpdate", formData).then(function (result) {
        setLoading(button, false, "Save Update");
        if (redirectIfUnauthorized(result, "login.html")) {
            return;
        }
        if (result.success) {
            showToast("Work update saved", "success");
            document.getElementById("workForm").reset();
            showComplaintDetails(workCode, "login.html", null);
        } else {
            showToast(result.message, "error");
        }
    }).catch(function () {
        setLoading(button, false, "Save Update");
        showToast("Cannot connect to server. Is Tomcat running?", "error");
    });
}
