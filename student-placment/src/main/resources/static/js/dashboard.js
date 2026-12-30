document.addEventListener("DOMContentLoaded", function () {

    loadStudentProfile();
    loadPlacementDrives();
    loadMyApplications();

    const logoutButton = document.getElementById("logoutButton");

    logoutButton.addEventListener("click", async function (event) {

        event.preventDefault();

        try {

            const response = await fetch("/api/students/logout", {
                method: "POST",
                credentials: "same-origin"
            });

            if (response.ok) {
                window.location.href = "login.html";
            } else {
                alert("Unable to logout. Please try again.");
            }

        } catch (error) {

            alert("Server connection failed.");

        }

    });

});


async function loadStudentProfile() {

    try {

        const response = await fetch("/api/students/me", {
            credentials: "same-origin"
        });

        if (response.status === 401 || response.status === 403) {
            window.location.href = "login.html";
            return;
        }

        if (!response.ok) {
            throw new Error("Unable to load student profile");
        }

        const student = await response.json();

        document.getElementById("studentName").textContent =
            student.fullName || "Student";

        document.getElementById("welcomeName").textContent =
            student.fullName || "Student";

        document.getElementById("name").textContent =
            student.fullName || "-";

        document.getElementById("rollNumber").textContent =
            student.rollNumber || "-";

        document.getElementById("email").textContent =
            student.email || "-";

        document.getElementById("department").textContent =
            student.department || "-";

        document.getElementById("cgpa").textContent =
            student.cgpa ?? "Not updated";

        document.getElementById("backlogs").textContent =
            student.backlogs ?? "Not updated";

    } catch (error) {

        console.error(error);

        document.getElementById("name").textContent =
            "Unable to load profile";

    }

}


async function loadPlacementDrives() {

    try {

        const response = await fetch("/api/drives/open", {
            credentials: "same-origin"
        });

        if (!response.ok) {
            throw new Error("Unable to load placement drives");
        }

        const drives = await response.json();

        document.getElementById("totalDrives").textContent =
            Array.isArray(drives) ? drives.length : 0;

    } catch (error) {

        console.error(error);

        document.getElementById("totalDrives").textContent = "-";

    }

}


async function loadMyApplications() {

    try {

        const response = await fetch("/api/applications/my", {
            credentials: "same-origin"
        });

        if (response.status === 401 || response.status === 403) {
            window.location.href = "login.html";
            return;
        }

        if (!response.ok) {
            throw new Error("Unable to load applications");
        }

        const applications = await response.json();

        if (!Array.isArray(applications)) {
            throw new Error("Invalid applications response");
        }

        document.getElementById("totalApplications").textContent =
            applications.length;

        document.getElementById("shortlistedApplications").textContent =
            applications.filter(app => app.status === "SHORTLISTED").length;

        document.getElementById("selectedApplications").textContent =
            applications.filter(app => app.status === "SELECTED").length;

        displayRecentApplications(applications);

    } catch (error) {

        console.error(error);

        document.getElementById("totalApplications").textContent = "-";

        document.getElementById("shortlistedApplications").textContent = "-";

        document.getElementById("selectedApplications").textContent = "-";

        document.getElementById("recentApplications").innerHTML =
            `<tr><td colspan="4">Unable to load applications.</td></tr>`;

    }

}


function displayRecentApplications(applications) {

    const tableBody = document.getElementById("recentApplications");

    tableBody.innerHTML = "";

    if (applications.length === 0) {

        tableBody.innerHTML =
            `<tr><td colspan="4">You haven't applied to any drives yet.</td></tr>`;

        return;

    }

    applications.slice(0, 5).forEach(application => {

        const row = document.createElement("tr");

        const companyCell = document.createElement("td");
        companyCell.textContent = application.companyName || "-";

        const roleCell = document.createElement("td");
        roleCell.textContent = application.jobTitle || "-";

        const packageCell = document.createElement("td");
        packageCell.textContent =
            application.packageLpa != null
                ? application.packageLpa + " LPA"
                : "-";

        const statusCell = document.createElement("td");

        const statusBadge = document.createElement("span");

        const status = application.status || "APPLIED";

        statusBadge.className = "status " + status;
        statusBadge.textContent = status;

        statusCell.appendChild(statusBadge);

        row.appendChild(companyCell);
        row.appendChild(roleCell);
        row.appendChild(packageCell);
        row.appendChild(statusCell);

        tableBody.appendChild(row);

    });

}