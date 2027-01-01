document.addEventListener("DOMContentLoaded", loadRecommendations);

async function loadRecommendations() {

    const container = document.getElementById("recommendationList");
    const message = document.getElementById("recommendationMessage");

    try {

        const response = await fetch(
            "/api/students/me/recommended-drives",
            { credentials: "same-origin" }
        );

        if (response.status === 401) {
            window.location.href = "login.html";
            return;
        }

        if (!response.ok) {
            throw new Error("Unable to load recommendations");
        }

        const drives = await response.json();

        container.innerHTML = "";

        if (drives.length === 0) {

            message.textContent =
                "No eligible placement drives are available right now.";

            return;
        }

        message.textContent =
            drives.length + " recommended placement drives found.";

        drives.forEach(drive => {

            const card = document.createElement("div");

            card.className = "recommendation-card";

            const title = document.createElement("h2");
            title.textContent = drive.jobTitle;

            const company = document.createElement("p");
            company.textContent = "Company: " + drive.companyName;

            const packageInfo = document.createElement("p");
            packageInfo.textContent = "Package: " + drive.packageLpa + " LPA";

            const cgpa = document.createElement("p");
            cgpa.textContent = "Minimum CGPA: " + drive.minimumCgpa;

            const department = document.createElement("p");
            department.textContent =
                "Department: " + drive.allowedDepartment;

            const deadline = document.createElement("p");
            deadline.textContent =
                "Deadline: " + drive.applicationDeadline;

            const button = document.createElement("button");
            button.textContent = "Apply Now";

            button.addEventListener("click", () => {
                applyForDrive(drive.id, button);
            });

            card.append(
                title,
                company,
                packageInfo,
                cgpa,
                department,
                deadline,
                button
            );

            container.appendChild(card);

        });

    } catch (error) {

        message.textContent = error.message;

    }

}

async function applyForDrive(driveId, button) {

    button.disabled = true;
    button.textContent = "Applying...";

    try {

        const response = await fetch(
            `/api/applications/apply/${driveId}`,
            {
                method: "POST",
                credentials: "same-origin"
            }
        );

        const result = await response.json();

        if (!response.ok) {
            throw new Error(result.message || "Application failed");
        }

        button.textContent = "Applied Successfully";

    } catch (error) {

        alert(error.message);

        button.disabled = false;
        button.textContent = "Apply Now";

    }

}