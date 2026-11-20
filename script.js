document.getElementById("loginForm").addEventListener("submit", function(event) {

    event.preventDefault();

    const username = document.getElementById("username").value.trim();
    const password = document.getElementById("password").value.trim();

    if (username === "") {
        alert("Username cannot be empty!");
        return;
    }

    if (password === "") {
        alert("Password cannot be empty!");
        return;
    }

    if (username.length < 3) {
        alert("Username must contain at least 3 characters!");
        return;
    }

    if (password.length < 4) {
        alert("Password must contain at least 4 characters!");
        return;
    }

    alert("Login Successful!");

    window.location.href = "./customer_dashboard.html";
});