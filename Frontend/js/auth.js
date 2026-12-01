// ===== auth.js : register + login validation and fetch calls =====

// ---------- Validation helpers ----------
function isValidEmail(email) {
    var pattern = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    return pattern.test(email);
}

function isValidPhone(phone) {
    var pattern = /^[6-9][0-9]{9}$/;
    return pattern.test(phone);
}

// Password: min 8 chars, one capital, one small, one digit, one special
function isStrongPassword(password) {
    var pattern = /^(?=.*[a-z])(?=.*[A-Z])(?=.*[0-9])(?=.*[^A-Za-z0-9]).{8,}$/;
    return pattern.test(password);
}

function setError(id, message) {
    document.getElementById(id).innerText = message;
}

// ---------- Citizen Registration ----------
function registerCitizen(event) {
    event.preventDefault();

    var fullName = document.getElementById("fullName").value.trim();
    var email = document.getElementById("email").value.trim();
    var phone = document.getElementById("phone").value.trim();
    var address = document.getElementById("address").value.trim();
    var password = document.getElementById("password").value;
    var confirmPassword = document.getElementById("confirmPassword").value;

    var valid = true;
    setError("fullNameError", "");
    setError("emailError", "");
    setError("phoneError", "");
    setError("passwordError", "");
    setError("confirmError", "");

    if (fullName.length < 3) {
        setError("fullNameError", "Name must have at least 3 characters");
        valid = false;
    }
    if (!isValidEmail(email)) {
        setError("emailError", "Enter a valid email");
        valid = false;
    }
    if (!isValidPhone(phone)) {
        setError("phoneError", "Enter a valid 10 digit mobile number");
        valid = false;
    }
    if (!isStrongPassword(password)) {
        setError("passwordError", "Min 8 chars with capital, small, number and special character");
        valid = false;
    }
    if (password != confirmPassword) {
        setError("confirmError", "Passwords do not match");
        valid = false;
    }
    if (!valid) {
        return;
    }

    var button = document.getElementById("registerBtn");
    setLoading(button, true, "Register");

    postData("/register", {
        fullName: fullName,
        email: email,
        phone: phone,
        address: address,
        password: password
    }).then(function (result) {
        setLoading(button, false, "Register");
        if (result.success) {
            showToast("Registered successfully! Please login.", "success");
            setTimeout(function () {
                window.location.href = "login.html";
            }, 1500);
        } else {
            showToast(result.message, "error");
        }
    }).catch(function () {
        setLoading(button, false, "Register");
        showToast("Cannot connect to server. Is Tomcat running?", "error");
    });
}

// ---------- Login (citizen / admin / staff) ----------
// role = "CITIZEN", "ADMIN" or "STAFF"
function loginUser(event, role) {
    event.preventDefault();

    var email = document.getElementById("email").value.trim();
    var password = document.getElementById("password").value;

    setError("emailError", "");
    setError("passwordError", "");

    var valid = true;
    if (!isValidEmail(email)) {
        setError("emailError", "Enter a valid email");
        valid = false;
    }
    if (password.length == 0) {
        setError("passwordError", "Password is required");
        valid = false;
    }
    if (!valid) {
        return;
    }

    // staff has its own servlet, citizen and admin share LoginServlet
    var url = "/login";
    var nextPage = "dashboard.html";
    if (role == "STAFF") {
        url = "/staffLogin";
    }

    var button = document.getElementById("loginBtn");
    setLoading(button, true, "Login");

    postData(url, { email: email, password: password, role: role })
        .then(function (result) {
            setLoading(button, false, "Login");
            if (result.success) {
                showToast("Login successful", "success");
                setTimeout(function () {
                    window.location.href = nextPage;
                }, 800);
            } else {
                showToast(result.message, "error");
            }
        }).catch(function () {
            setLoading(button, false, "Login");
            showToast("Cannot connect to server. Is Tomcat running?", "error");
        });
}
