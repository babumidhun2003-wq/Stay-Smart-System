document.getElementById("registerForm").addEventListener("submit", function(event) {

    let fullName = document.getElementById("fullName").value.trim();
    let email = document.getElementById("email").value.trim();
    let phone = document.getElementById("phone").value.trim();
    let username = document.getElementById("username").value.trim();
    let password = document.getElementById("password").value.trim();

    // Full Name
    if (fullName === "") {
        event.preventDefault();
        alert("Full Name cannot be empty!");
        return;
    }

    // Email
    if (email === "") {
        event.preventDefault();
        alert("Email cannot be empty!");
        return;
    }

    let emailPattern = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

    if (!emailPattern.test(email)) {
        event.preventDefault();
        alert("Please enter a valid email address!");
        return;
    }

    // Phone
    if (phone === "") {
        event.preventDefault();
        alert("Phone number cannot be empty!");
        return;
    }

    let phonePattern = /^[0-9]{10}$/;

    if (!phonePattern.test(phone)) {
        event.preventDefault();
        alert("Phone number must contain 10 digits!");
        return;
    }

    // Username
    if (username === "") {
        event.preventDefault();
        alert("Username cannot be empty!");
        return;
    }

    if (username.length < 3) {
        event.preventDefault();
        alert("Username must contain at least 3 characters!");
        return;
    }

    // Password
    if (password === "") {
        event.preventDefault();
        alert("Password cannot be empty!");
        return;
    }

    if (password.length < 4) {
        event.preventDefault();
        alert("Password must contain at least 4 characters!");
        return;
    }

    // All validation passed.
    // Do NOT use event.preventDefault() here.
    // Form will submit to RegisterServlet.
});