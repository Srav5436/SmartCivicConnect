// ===== main.js : shared code used by every page =====

// Backend base URL (Tomcat running from Eclipse)
var API_BASE = "https://smart-civic-connect-backend-a9re.onrender.com";

// ---------- Toast message (success / error / info) ----------
function showToast(message, type) {
    var box = document.getElementById("toastBox");
    if (box == null) {
        box = document.createElement("div");
        box.id = "toastBox";
        document.body.appendChild(box);
    }
    var toast = document.createElement("div");
    toast.className = "toast " + type;
    toast.innerText = message;
    box.appendChild(toast);

    setTimeout(function () {
        toast.remove();
    }, 3500);
}

// ---------- Send POST (form data) to a servlet ----------
// data is a normal JavaScript object like { email: "a@b.com", password: "123" }
function postData(url, data) {
    var body = new URLSearchParams();
    for (var key in data) {
        body.append(key, data[key]);
    }

    return fetch(API_BASE + url, {
        method: "POST",
        credentials: "include",
        headers: { "Content-Type": "application/x-www-form-urlencoded" },
        body: body
    }).then(function (response) {
        return response.json();
    });
}

// ---------- Send POST with files (FormData) ----------
function postForm(url, formData) {
    return fetch(API_BASE + url, {
        method: "POST",
        credentials: "include",
        body: formData
    }).then(function (response) {
        return response.json();
    });
}

// ---------- Send GET to a servlet ----------
function getData(url) {
    return fetch(API_BASE + url, {
        method: "GET",
        credentials: "include"
    }).then(function (response) {
        return response.json();
    });
}

// ---------- Logout ----------
function logoutUser(loginPage) {
    getData("/logout").then(function () {
        window.location.href = loginPage;
    });
}

// ---------- Navbar (same on every page) ----------
// prefix = "" for root pages, "../" for pages inside folders
// type   = "public", "citizen", "admin", "staff"
function loadNavbar(type, prefix) {
    var links = "";

    if (type == "public") {
        links =
            '<li><a href="' + prefix + 'index.html">Home</a></li>' +
            '<li><a href="' + prefix + 'about.html">About</a></li>' +
            '<li><a href="' + prefix + 'citizen/track-complaint.html">Track Complaint</a></li>' +
            '<li><a href="' + prefix + 'citizen/login.html">Citizen Login</a></li>' +
            '<li><a href="' + prefix + 'staff/login.html">Staff</a></li>' +
            '<li><a href="' + prefix + 'admin/login.html">Admin</a></li>';
    } else if (type == "citizen") {
        links =
            '<li><a href="' + prefix + 'citizen/dashboard.html">Dashboard</a></li>' +
            '<li><a href="' + prefix + 'citizen/submit-complaint.html">Submit Complaint</a></li>' +
            '<li><a href="' + prefix + 'citizen/track-complaint.html">Track Complaint</a></li>' +
            '<li><a href="' + prefix + 'citizen/feedback.html">Feedback</a></li>' +
            '<li><a href="#" onclick="logoutUser(\'' + prefix + 'citizen/login.html\')">Logout</a></li>';
    } else if (type == "admin") {
        links =
            '<li><a href="' + prefix + 'admin/dashboard.html">Dashboard</a></li>' +
            '<li><a href="' + prefix + 'admin/complaints.html">Complaints</a></li>' +
            '<li><a href="' + prefix + 'admin/departments.html">Departments</a></li>' +
            '<li><a href="' + prefix + 'admin/staff.html">Staff</a></li>' +
            '<li><a href="#" onclick="logoutUser(\'' + prefix + 'admin/login.html\')">Logout</a></li>';
    } else if (type == "staff") {
        links =
            '<li><a href="' + prefix + 'staff/dashboard.html">Dashboard</a></li>' +
            '<li><a href="#" onclick="logoutUser(\'' + prefix + 'staff/login.html\')">Logout</a></li>';
    }

    var html =
        '<nav class="navbar"><div class="container">' +
        '<a class="brand" href="' + prefix + 'index.html">Smart<span>Civic</span>Connect</a>' +
        '<button class="nav-toggle" onclick="toggleMenu()">&#9776;</button>' +
        '<ul class="nav-links" id="navLinks">' + links + '</ul>' +
        '</div></nav>';

    document.getElementById("navbar").innerHTML = html;
}

function toggleMenu() {
    document.getElementById("navLinks").classList.toggle("open");
}

// ---------- Small helper: show loading text on a button ----------
function setLoading(button, isLoading, normalText) {
    if (isLoading) {
        button.disabled = true;
        button.innerHTML = '<span class="spinner"></span>Please wait...';
    } else {
        button.disabled = false;
        button.innerText = normalText;
    }
}
