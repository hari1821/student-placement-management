let allDrives = [];

document.addEventListener("DOMContentLoaded", function () {

    loadDrives();

    document.getElementById("searchInput")
        .addEventListener("input", searchDrives);

    document.getElementById("logoutButton")
        .addEventListener("click", logoutStudent);

});


async function loadDrives() {

    try {

        const response = await fetch("/api/drives/open", {
            credentials: "same-origin"
        });

        if (!response.ok) {
            throw new Error("Unable to load drives");
        }

        allDrives = await response.json();

        displayDrives(allDrives);

    } catch (error) {

        console.error(error);

        document.getElementById("drivesContainer").textContent =
            "Unable to load placement drives.";

    }

}


function displayDrives(drives) {

    const container =
        document.getElementById("drivesContainer");

    container.innerHTML = "";

    if (drives.length === 0) {

        container.textContent =
            "No open placement drives are available.";

        return;

    }

    drives.forEach(drive => {

        const card = document.createElement("div");

        card.className = "drive-card";

        const title = document.createElement("h3");
        title.textContent = drive.jobTitle || "Job Opportunity";

        const company = document.createElement("p");
        company.textContent =
            "Company: " + (drive.companyName || "-");

        const packageInfo = document.createElement("p");
        packageInfo.textContent =
            "Package: " +
            (drive.packageLpa != null ? drive.packageLpa + " LPA" : "-");

        const cgpa = document.createElement("p");
        cgpa.textContent =
            "Minimum CGPA: " + (drive.minimumCgpa ?? "-");

        const department = document.createElement("p");
        department.textContent =
            "Department: " + (drive.allowedDepartment || "-");

        const deadline = document.createElement("p");
        deadline.textContent =
            "Deadline: " + (drive.applicationDeadline || "-");

        const description = document.createElement("p");
        description.textContent =
            drive.description || "No description available.";

        const eligibilityButton = document.createElement("button");

        eligibilityButton.className = "primary-button";
        eligibilityButton.textContent = "Check Eligibility";

        eligibilityButton.addEventListener("click", function () {
            checkEligibility(drive.id);
        });

        const applyButton = document.createElement("button");

        applyButton.className = "primary-button";
        applyButton.textContent = "Apply Now";

        applyButton.style.marginLeft = "10px";

        applyButton.addEventListener("click", function () {
            applyForDrive(drive.id, applyButton);
        });

        card.appendChild(title);
        card.appendChild(company);
        card.appendChild(packageInfo);
        card.appendChild(cgpa);
        card.appendChild(department);
        card.appendChild(deadline);
        card.appendChild(description);
        card.appendChild(eligibilityButton);
        card.appendChild(applyButton);

        container.appendChild(card);

    });

}


function searchDrives() {

    const keyword =
        document.getElementById("searchInput").value.toLowerCase();

    const filteredDrives = allDrives.filter(drive => {

        const title = (drive.jobTitle || "").toLowerCase();

        const company = (drive.companyName || "").toLowerCase();

        return title.includes(keyword) || company.includes(keyword);

    });

    displayDrives(filteredDrives);

}


async function checkEligibility(driveId) {

    try {

        const response = await fetch(
            `/api/drives/${driveId}/eligibility`,
            {
                credentials: "same-origin"
            }
        );

        if (response.status === 401 || response.status === 403) {
            window.location.href = "login.html";
            return;
        }

        const result = await response.json();

        if (!response.ok) {
            throw new Error(result.message || "Eligibility check failed.");
        }

        alert(
            result.message ||
            (result.eligible ? "You are eligible!" : "You are not eligible.")
        );

    } catch (error) {

        alert(error.message);

    }

}


async function applyForDrive(driveId, button) {

    const confirmed = confirm(
        "Are you sure you want to apply for this placement drive?"
    );

    if (!confirmed) {
        return;
    }

    button.disabled = true;

    try {

        const response = await fetch(
            `/api/applications/apply/${driveId}`,
            {
                method: "POST",
                credentials: "same-origin"
            }
        );

        const result = await response.json().catch(() => ({}));

        if (response.status === 401 || response.status === 403) {
            window.location.href = "login.html";
            return;
        }

        if (!response.ok) {

            throw new Error(
                result.message || result.error || "Application failed."
            );

        }

        alert("Application submitted successfully!");

        window.location.href = "applications.html";

    } catch (error) {

        alert(error.message);

        button.disabled = false;

    }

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