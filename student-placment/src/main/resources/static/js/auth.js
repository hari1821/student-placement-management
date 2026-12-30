// STUDENT REGISTRATION

const registerForm = document.getElementById("studentRegisterForm");

if (registerForm) {

    registerForm.addEventListener("submit", async function (event) {

        event.preventDefault();

        const message = document.getElementById("message");

        const student = {

            fullName: document.getElementById("fullName").value.trim(),

            rollNumber: document.getElementById("rollNumber").value.trim(),

            email: document.getElementById("email").value.trim(),

            phone: document.getElementById("phone").value.trim(),

            department: document.getElementById("department").value,

            graduationYear: Number(
                document.getElementById("graduationYear").value
            ),

            password: document.getElementById("password").value

        };

        message.textContent = "Registering your account...";

        message.style.color = "#3157d5";

        try {

            const response = await fetch("/api/students/register", {

                method: "POST",

                headers: {
                    "Content-Type": "application/json"
                },

                body: JSON.stringify(student)

            });

            const result = await response.json().catch(() => ({}));

            if (response.ok) {

                message.textContent =
                    "Registration successful! Redirecting to login...";

                message.style.color = "green";

                registerForm.reset();

                setTimeout(() => {

                    window.location.href = "login.html";

                }, 1500);

            } else {

                message.textContent =
                    result.message || "Registration failed. Please check your details.";

                message.style.color = "red";

            }

        } catch (error) {

            message.textContent =
                "Unable to connect to server. Please try again.";

            message.style.color = "red";

            console.error(error);

        }

    });

}


// STUDENT LOGIN

const loginForm = document.getElementById("studentLoginForm");

if (loginForm) {

    loginForm.addEventListener("submit", async function (event) {

        event.preventDefault();

        const message = document.getElementById("message");

        const loginData = {

            email: document.getElementById("email").value.trim(),

            password: document.getElementById("password").value

        };

        message.textContent = "Logging in...";

        message.style.color = "#3157d5";

        try {

            const response = await fetch("/api/students/login", {

                method: "POST",

                headers: {
                    "Content-Type": "application/json"
                },

                credentials: "same-origin",

                body: JSON.stringify(loginData)

            });

            const result = await response.json().catch(() => ({}));

            if (response.ok) {

                message.textContent = "Login successful!";

                message.style.color = "green";

                setTimeout(() => {

                    window.location.href = "dashboard.html";

                }, 800);

            } else {

                message.textContent =
                    result.message || "Invalid email or password.";

                message.style.color = "red";

            }

        } catch (error) {

            message.textContent =
                "Unable to connect to server.";

            message.style.color = "red";

            console.error(error);

        }

    });

}