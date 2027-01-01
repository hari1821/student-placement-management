document.addEventListener("DOMContentLoaded", () => {

    loadStudentProfile();
    loadProfileCompletion();

    document.getElementById("profileForm")
        .addEventListener("submit", updateProfile);

    document.getElementById("uploadResumeButton")
        .addEventListener("click", uploadResume);

    document.getElementById("downloadResumeButton")
        .addEventListener("click", downloadResume);

});

async function loadStudentProfile() {

    try {

        const response = await fetch("/api/students/me", {
            credentials: "same-origin"
        });

        if (response.status === 401) {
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

    } catch (error) {

        document.getElementById("profileMessage").textContent =
            error.message;

    }

}

async function updateProfile(event) {

    event.preventDefault();

    const message = document.getElementById("profileMessage");

    const profile = {

        phone: document.getElementById("phone").value,
        department: document.getElementById("department").value,
        graduationYear: Number(
            document.getElementById("graduationYear").value
        ),
        cgpa: Number(document.getElementById("cgpa").value),
        backlogs: Number(document.getElementById("backlogs").value),
        skills: document.getElementById("skills").value,
        linkedinUrl: document.getElementById("linkedinUrl").value,
        githubUrl: document.getElementById("githubUrl").value

    };

    try {

        const response = await fetch("/api/students/me", {

            method: "PUT",

            credentials: "same-origin",

            headers: {
                "Content-Type": "application/json"
            },

            body: JSON.stringify(profile)

        });

        const result = await response.json();

        if (!response.ok) {

            throw new Error(
                result.message || "Profile update failed"
            );

        }

        message.textContent = "Profile updated successfully!";
        message.style.color = "green";

        loadProfileCompletion();

    } catch (error) {

        message.textContent = error.message;
        message.style.color = "red";

    }

}

async function uploadResume() {

    const fileInput = document.getElementById("resumeFile");
    const message = document.getElementById("resumeMessage");

    const file = fileInput.files[0];

    if (!file) {

        message.textContent = "Please select a PDF file.";
        message.style.color = "red";
        return;

    }

    if (file.type !== "application/pdf" ||
        !file.name.toLowerCase().endsWith(".pdf")) {

        message.textContent = "Only PDF files are allowed.";
        message.style.color = "red";
        return;

    }

    if (file.size > 5 * 1024 * 1024) {

        message.textContent = "Maximum file size is 5 MB.";
        message.style.color = "red";
        return;

    }

    const formData = new FormData();

    formData.append("file", file);

    try {

        const response = await fetch("/api/students/me/resume", {

            method: "POST",

            credentials: "same-origin",

            body: formData

        });

        const result = await response.json();

        if (!response.ok) {
            throw new Error(result.message || "Resume upload failed");
        }

        message.textContent = result.message;
        message.style.color = "green";

        fileInput.value = "";

        loadProfileCompletion();

    } catch (error) {

        message.textContent = error.message;
        message.style.color = "red";

    }

}

async function downloadResume() {

    const message = document.getElementById("resumeMessage");

    try {

        const response = await fetch("/api/students/me/resume", {
            credentials: "same-origin"
        });

        if (!response.ok) {

            const result = await response.json();

            throw new Error(
                result.message || "Resume download failed"
            );

        }

        const blob = await response.blob();

        const url = window.URL.createObjectURL(blob);

        const link = document.createElement("a");

        link.href = url;
        link.download = "my-resume.pdf";

        document.body.appendChild(link);

        link.click();

        link.remove();

        window.URL.revokeObjectURL(url);

        message.textContent = "Resume downloaded successfully.";
        message.style.color = "green";

    } catch (error) {

        message.textContent = error.message;
        message.style.color = "red";

    }

}

async function loadProfileCompletion() {

    try {

        const response = await fetch(
            "/api/students/me/profile-completion",
            {
                credentials: "same-origin"
            }
        );

        if (!response.ok) {
            throw new Error("Unable to calculate profile completion");
        }

        const result = await response.json();

        document.getElementById("completionText").textContent =
            result.completionPercentage + "% Completed";

        document.getElementById("completionBar").style.width =
            result.completionPercentage + "%";

        document.getElementById("missingFields").textContent =
            result.missingFields.length > 0
                ? "Missing: " + result.missingFields.join(", ")
                : "Congratulations! Your profile is complete.";

    } catch (error) {

        document.getElementById("completionText").textContent =
            error.message;

    }

}