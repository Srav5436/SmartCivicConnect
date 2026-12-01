// ===== complaint.js : helpers shared by citizen, admin and staff pages =====

function escapeHtml(text) {
    if (text == null) {
        return "";
    }
    var div = document.createElement("div");
    div.textContent = text;
    return div.innerHTML;
}

function formatDate(value) {
    if (value == null) {
        return "";
    }
    return String(value).substring(0, 16);
}

function statusBadge(status) {
    return '<span class="badge status-' + status + '">' + status.replace("_", " ") + '</span>';
}

function priorityBadge(priority) {
    return '<span class="badge priority-' + priority + '">' + priority + '</span>';
}

function getQueryParam(name) {
    var params = new URLSearchParams(window.location.search);
    return params.get(name);
}

// If backend says "not logged in", go to login page
function redirectIfUnauthorized(result, loginPage) {
    if (result.unauthorized) {
        window.location.href = loginPage;
        return true;
    }
    return false;
}

// Image check: only jpg/jpeg/png, max 2 MB. Returns "" when OK.
function validateImage(file) {
    if (file == null) {
        return "";
    }
    var name = file.name.toLowerCase();
    var okType = name.endsWith(".jpg") || name.endsWith(".jpeg") || name.endsWith(".png");
    if (!okType) {
        return "Only JPG, JPEG or PNG images are allowed";
    }
    if (file.size > 2 * 1024 * 1024) {
        return "Image size must be less than 2 MB";
    }
    return "";
}

// ---------- Fill the Area dropdown ----------
function loadLocations(selectId) {
    getData("/locations").then(function (result) {
        if (!result.success) {
            return;
        }
        var select = document.getElementById(selectId);
        for (var i = 0; i < result.locations.length; i++) {
            var loc = result.locations[i];
            var option = document.createElement("option");
            option.value = loc.locationId;
            option.text = loc.areaName + ", " + loc.city;
            select.appendChild(option);
        }
    });
}

// ---------- Submit complaint (citizen) ----------
function submitComplaint(event) {
    event.preventDefault();

    var category = document.getElementById("category").value;
    var description = document.getElementById("description").value.trim();
    var locationId = document.getElementById("locationId").value;
    var landmark = document.getElementById("landmark").value.trim();
    var priority = document.getElementById("priority").value;
    var imageInput = document.getElementById("image");
    var file = imageInput.files[0];

    setError("categoryError", "");
    setError("descriptionError", "");
    setError("locationError", "");
    setError("imageError", "");

    var valid = true;
    if (category == "") {
        setError("categoryError", "Select a category");
        valid = false;
    }
    if (description.length < 15) {
        setError("descriptionError", "Describe the problem in at least 15 characters");
        valid = false;
    }
    if (locationId == "") {
        setError("locationError", "Select an area");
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
    formData.append("category", category);
    formData.append("description", description);
    formData.append("locationId", locationId);
    formData.append("landmark", landmark);
    formData.append("priority", priority);
    if (file != null) {
        formData.append("image", file);
    }

    var button = document.getElementById("submitBtn");
    setLoading(button, true, "Submit Complaint");

    postForm("/complaint", formData).then(function (result) {
        setLoading(button, false, "Submit Complaint");
        if (redirectIfUnauthorized(result, "login.html")) {
            return;
        }
        if (result.success) {
            document.getElementById("resultBox").innerHTML =
                '<div class="success-box">Complaint submitted successfully!<br>' +
                'Your Complaint ID<div class="code">' + escapeHtml(result.complaintCode) + '</div>' +
                '<a href="track-complaint.html?code=' + escapeHtml(result.complaintCode) + '">Track this complaint →</a></div>';
            document.getElementById("complaintForm").reset();
            showToast("Complaint submitted", "success");
        } else {
            showToast(result.message, "error");
        }
    }).catch(function () {
        setLoading(button, false, "Submit Complaint");
        showToast("Cannot connect to server. Is Tomcat running?", "error");
    });
}

// ---------- Draw complaint details ----------
function renderComplaint(c) {
    var html = '<div class="detail-grid">' +
        item("Complaint ID", escapeHtml(c.complaintCode)) +
        item("Category", escapeHtml(c.category)) +
        item("Status", statusBadge(c.status)) +
        item("Priority", priorityBadge(c.priority)) +
        item("Area", escapeHtml(c.areaName)) +
        item("Landmark", escapeHtml(c.landmark)) +
        item("Department", c.departmentName ? escapeHtml(c.departmentName) : "Not assigned yet") +
        item("Submitted On", formatDate(c.submittedAt)) +
        item("Citizen", escapeHtml(c.citizenName)) +
        '</div><div class="item-label k" style="font-size:0.8rem;color:#6b7280;">DESCRIPTION</div>' +
        '<div class="desc-box">' + escapeHtml(c.description) + '</div>';
    return html;
}

function item(label, value) {
    return '<div class="detail-item"><div class="k">' + label + '</div><div class="v">' + value + '</div></div>';
}

function renderHistory(list) {
    if (list.length == 0) {
        return "<p>No history yet.</p>";
    }
    var html = '<div class="timeline">';
    for (var i = 0; i < list.length; i++) {
        var h = list[i];
        html += '<div class="timeline-item">' + statusBadge(h.status) +
            '<div>' + escapeHtml(h.remarks) + '</div>' +
            '<div class="when">By ' + escapeHtml(h.updatedByName) + ' (' + escapeHtml(h.role) + ') — ' + formatDate(h.updatedAt) + '</div></div>';
    }
    html += '</div>';
    return html;
}

function renderImages(list) {
    if (list.length == 0) {
        return "<p>No images uploaded.</p>";
    }
    var html = '<div class="gallery">';
    for (var i = 0; i < list.length; i++) {
        var img = list[i];
        var label = (img.imageType == "WORK_UPDATE") ? "Work update" : "Complaint photo";
        html += '<figure><a target="_blank" href="' + API_BASE + '/viewImage?file=' + encodeURIComponent(img.imagePath) + '">' +
            '<img src="' + API_BASE + '/viewImage?file=' + encodeURIComponent(img.imagePath) + '" alt="' + label + '"></a>' +
            '<figcaption>' + label + '</figcaption></figure>';
    }
    html += '</div>';
    return html;
}

// ---------- Load one complaint into #complaintBox, #historyBox, #imageBox ----------
// loginPage : where to go if session is missing
// callback  : optional function(result) to run after data is loaded
function showComplaintDetails(code, loginPage, callback) {
    getData("/trackComplaint?code=" + encodeURIComponent(code)).then(function (result) {
        if (redirectIfUnauthorized(result, loginPage)) {
            return;
        }
        if (!result.success) {
            showToast(result.message, "error");
            document.getElementById("detailsArea").style.display = "none";
            return;
        }
        document.getElementById("detailsArea").style.display = "block";
        document.getElementById("complaintBox").innerHTML = renderComplaint(result.complaint);
        document.getElementById("historyBox").innerHTML = renderHistory(result.history);
        document.getElementById("imageBox").innerHTML = renderImages(result.images);
        if (callback) {
            callback(result);
        }
    }).catch(function () {
        showToast("Cannot connect to server. Is Tomcat running?", "error");
    });
}
