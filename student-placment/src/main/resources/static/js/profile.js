document.addEventListener("DOMContentLoaded", function () {

    loadProfile();

    document.getElementById("profileForm")
        .addEventListener("submit", updateProfile);

    document.getElementById("logoutButton")
        .addEventListener("click", logoutStudent);

});


async function loadProfile() {

    try {

        const response = await fetch("/api/students/me", {
            credentials: "same-origin"
        });

        if (response.status === 401 || response.status === 403) {
            window.location.href = "login.html";
            return;
        }

        if (!response.ok) {
            throw new Error("Unable to load profile");
        }

        const student = await response.json();

        document.getElementById("fullName").value =
            student.fullName || "";

        document.getElementById("rollNumber").value =
            student.rollNumber || "";

        document.getElementById("email").value =
            student.email || "";

        document.getElementById("phone").value =
            student.phone || "";

        document.getElementById("department").value =
            student.department || "";

        document.getElementById("graduationYear").value =
            student.graduationYear ?? "";

        document.getElementById("cgpa").value =
            student.cgpa ?? "";

        document.getElementById("backlogs").value =
            student.backlogs ?? "";

        document.getElementById("skills").value =
            student.skills || "";

        document.getElementById("linkedinUrl").value =
            student.linkedinUrl || "";

        document.getElementById("githubUrl").value =
            student.githubUrl || "";

        document.getElementById("resumeUrl").value =
            student.resumeUrl || "";

    } catch (error) {

        console.error(error);

        showMessage("Unable to load profile.", "red");

    }

}


async function updateProfile(event) {

    event.preventDefault();

    const profile = {

        phone: document.getElementById("phone").value.trim(),

        department: document.getElementById("department").value.trim(),

        graduationYear: Number(
            document.getElementById("graduationYear").value
        ),

        cgpa: Number(
            document.getElementById("cgpa").value
        ),

        backlogs: Number(
            document.getElementById("backlogs").value
        ),

        skills: document.getElementById("skills").value.trim(),

        linkedinUrl: document.getElementById("linkedinUrl").value.trim(),

        githubUrl: document.getElementById("githubUrl").value.trim(),

        resumeUrl: document.getElementById("resumeUrl").value.trim()

    };

    try {

        const response = await fetch("/api/students/me", {

            method: "PUT",

            headers: {
                "Content-Type": "application/json"
            },

            credentials: "same-origin",

            body: JSON.stringify(profile)

        });

        const result = await response.json().catch(() => ({}));

        if (!response.ok) {

            const errorMessage =
                result.message || result.error || "Profile update failed.";

            throw new Error(errorMessage);

        }

        showMessage("Profile updated successfully!", "green");

    } catch (error) {

        console.error(error);

        showMessage(error.message, "red");

    }

}


function showMessage(message, color) {

    const messageElement =
        document.getElementById("profileMessage");

    messageElement.textContent = message;
    messageElement.style.color = color;
    messageElement.style.marginTop = "20px";

}


async function logoutStudent(event) {

    event.preventDefault();

    const response = await fetch("/api/students/logout", {
        method: "POST",
        credentials: "same-origin"
    });

    if (response.ok) {
        window.location.href = "login.html";
    } else {
        alert("Logout failed.");
    }

}