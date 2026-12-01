// ===== citizen.js : citizen dashboard, tracking and feedback =====

function loadCitizenDashboard() {
    getData("/citizenDashboard").then(function (result) {
        if (redirectIfUnauthorized(result, "login.html")) {
            return;
        }
        if (!result.success) {
            showToast(result.message, "error");
            return;
        }
        document.getElementById("welcome").innerText = "Welcome, " + result.name;
        document.getElementById("totalCount").innerText = result.total;
        document.getElementById("pendingCount").innerText = result.pending;
        document.getElementById("progressCount").innerText = result.inProgress;
        document.getElementById("resolvedCount").innerText = result.resolved;

        var rows = "";
        for (var i = 0; i < result.complaints.length; i++) {
            var c = result.complaints[i];
            rows += "<tr>" +
                "<td>" + escapeHtml(c.complaintCode) + "</td>" +
                "<td>" + escapeHtml(c.category) + "</td>" +
                "<td>" + priorityBadge(c.priority) + "</td>" +
                "<td>" + statusBadge(c.status) + "</td>" +
                "<td>" + (c.departmentName ? escapeHtml(c.departmentName) : "-") + "</td>" +
                "<td>" + formatDate(c.submittedAt) + "</td>" +
                '<td><a href="track-complaint.html?code=' + escapeHtml(c.complaintCode) + '">View</a></td>' +
                "</tr>";
        }
        if (rows == "") {
            rows = '<tr><td colspan="7" class="empty-row">You have not submitted any complaints yet.</td></tr>';
        }
        document.getElementById("complaintRows").innerHTML = rows;
    }).catch(function () {
        showToast("Cannot connect to server. Is Tomcat running?", "error");
    });
}

// ---------- Track page ----------
function trackFromForm(event) {
    event.preventDefault();
    var code = document.getElementById("complaintCode").value.trim().toUpperCase();
    if (code == "") {
        setError("codeError", "Enter your complaint ID");
        return;
    }
    setError("codeError", "");
    showComplaintDetails(code, "login.html", function (result) {
        var box = document.getElementById("feedbackLink");
        if (result.complaint.status == "RESOLVED") {
            box.innerHTML = '<a class="btn btn-primary" href="feedback.html?code=' + escapeHtml(code) + '">Give Feedback</a>';
        } else {
            box.innerHTML = "";
        }
    });
}

function loadTrackPage() {
    var code = getQueryParam("code");
    if (code != null) {
        document.getElementById("complaintCode").value = code;
        showComplaintDetails(code, "login.html", function (result) {
            if (result.complaint.status == "RESOLVED") {
                document.getElementById("feedbackLink").innerHTML =
                    '<a class="btn btn-primary" href="feedback.html?code=' + escapeHtml(code) + '">Give Feedback</a>';
            }
        });
    }
}

// ---------- Feedback page ----------
function loadFeedbackPage() {
    getData("/citizenDashboard").then(function (result) {
        if (redirectIfUnauthorized(result, "login.html")) {
            return;
        }
        var select = document.getElementById("complaintCode");
        var wanted = getQueryParam("code");
        var count = 0;
        for (var i = 0; i < result.complaints.length; i++) {
            var c = result.complaints[i];
            if (c.status == "RESOLVED" && !c.feedbackGiven) {
                var option = document.createElement("option");
                option.value = c.complaintCode;
                option.text = c.complaintCode + " - " + c.category;
                if (wanted == c.complaintCode) {
                    option.selected = true;
                }
                select.appendChild(option);
                count++;
            }
        }
        if (count == 0) {
            document.getElementById("noComplaintMsg").style.display = "block";
        }
    });
}

function submitFeedback(event) {
    event.preventDefault();
    var code = document.getElementById("complaintCode").value;
    var rating = document.getElementById("rating").value;
    var comments = document.getElementById("comments").value.trim();

    setError("codeError", "");
    setError("ratingError", "");
    var valid = true;
    if (code == "") {
        setError("codeError", "Select a resolved complaint");
        valid = false;
    }
    if (rating == "") {
        setError("ratingError", "Select a rating");
        valid = false;
    }
    if (!valid) {
        return;
    }

    var button = document.getElementById("feedbackBtn");
    setLoading(button, true, "Submit Feedback");
    postData("/feedback", { complaintCode: code, rating: rating, comments: comments })
        .then(function (result) {
            setLoading(button, false, "Submit Feedback");
            if (redirectIfUnauthorized(result, "login.html")) {
                return;
            }
            if (result.success) {
                showToast("Thank you for your feedback!", "success");
                setTimeout(function () {
                    window.location.href = "dashboard.html";
                }, 1500);
            } else {
                showToast(result.message, "error");
            }
        }).catch(function () {
            setLoading(button, false, "Submit Feedback");
            showToast("Cannot connect to server. Is Tomcat running?", "error");
        });
}
