let allApplications = [];

document.addEventListener("DOMContentLoaded", function () {

    loadApplications();

    document.getElementById("statusFilter")
        .addEventListener("change", filterApplications);

    document.getElementById("logoutButton")
        .addEventListener("click", logoutStudent);

});


async function loadApplications() {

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

        allApplications = await response.json();

        updateApplicationStatistics();

        displayApplications(allApplications);

    } catch (error) {

        console.error(error);

        document.getElementById("applicationsTable").innerHTML =
            `<tr><td colspan="5">Unable to load applications.</td></tr>`;

    }

}


function updateApplicationStatistics() {

    document.getElementById("totalApplications").textContent =
        allApplications.length;

    document.getElementById("appliedCount").textContent =
        countStatus("APPLIED");

    document.getElementById("shortlistedCount").textContent =
        countStatus("SHORTLISTED");

    document.getElementById("selectedCount").textContent =
        countStatus("SELECTED");

}


function countStatus(status) {

    return allApplications.filter(
        application => application.status === status
    ).length;

}


function filterApplications() {

    const selectedStatus =
        document.getElementById("statusFilter").value;

    if (selectedStatus === "ALL") {

        displayApplications(allApplications);

    } else {

        const filtered = allApplications.filter(
            application => application.status === selectedStatus
        );

        displayApplications(filtered);

    }

}


function displayApplications(applications) {

    const table = document.getElementById("applicationsTable");

    table.innerHTML = "";

    if (applications.length === 0) {

        table.innerHTML =
            `<tr><td colspan="5">No applications found.</td></tr>`;

        return;

    }

    applications.forEach(application => {

        const row = document.createElement("tr");

        const company = document.createElement("td");
        company.textContent = application.companyName || "-";

        const role = document.createElement("td");
        role.textContent = application.jobTitle || "-";

        const packageCell = document.createElement("td");
        packageCell.textContent =
            application.packageLpa != null
                ? application.packageLpa + " LPA"
                : "-";

        const date = document.createElement("td");

        date.textContent = application.applicationDate
            ? new Date(application.applicationDate).toLocaleDateString()
            : "-";

        const statusCell = document.createElement("td");

        const badge = document.createElement("span");

        const status = application.status || "APPLIED";

        badge.className = "status-badge " + status;
        badge.textContent = status;

        statusCell.appendChild(badge);

        row.appendChild(company);
        row.appendChild(role);
        row.appendChild(packageCell);
        row.appendChild(date);
        row.appendChild(statusCell);

        table.appendChild(row);

    });

}


async function logoutStudent(event) {

    event.preventDefault();

    try {

        const response = await fetch("/api/students/logout", {
            method: "POST",
            credentials: "same-origin"
        });

        if (response.ok) {
            window.location.href = "login.html";
        } else {
            alert("Logout failed.");
        }

    } catch (error) {

        alert("Server connection failed.");

    }

}