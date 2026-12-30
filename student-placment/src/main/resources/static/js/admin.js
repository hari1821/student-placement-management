document.addEventListener("DOMContentLoaded", function () {

    // ADMIN LOGIN
    const loginForm = document.getElementById("adminLoginForm");

    if (loginForm) {
        loginForm.addEventListener("submit", adminLogin);
    }

    // ADMIN LOGOUT
    const logoutButton = document.getElementById("adminLogout");

    if (logoutButton) {
        logoutButton.addEventListener("click", adminLogout);
    }

    // DASHBOARD
    if (document.getElementById("totalStudents")) {
        loadAdminDashboard();
    }

    // APPLICATIONS
    if (document.getElementById("adminApplicationsTable")) {
        loadAdminApplications();
    }

    // COMPANIES
    if (document.getElementById("adminCompaniesTable")) {
        loadAdminCompanies();
    }

    // PLACEMENT DRIVES
    if (document.getElementById("adminDrivesTable")) {
        loadAdminDrives();
    }

    // STUDENTS
    if (document.getElementById("adminStudentsTable")) {
        loadAdminStudents();

        const studentSearch = document.getElementById("studentSearch");

        if (studentSearch) {
            studentSearch.addEventListener("input", searchAdminStudents);
        }
    }

    // COMPANY FORM
    const companyForm = document.getElementById("companyForm");

    if (companyForm) {
        companyForm.addEventListener("submit", addCompany);
    }

    // COMPANY SEARCH
    const companySearch = document.getElementById("companySearch");

    if (companySearch) {
        companySearch.addEventListener("input", searchAdminCompanies);
    }

    // DRIVE FORM
    const driveForm = document.getElementById("driveForm");

    if (driveForm) {
        driveForm.addEventListener("submit", addDrive);
        loadCompanyOptions();
    }

    // DRIVE SEARCH
    const driveSearch = document.getElementById("driveSearch");

    if (driveSearch) {
        driveSearch.addEventListener("input", filterAdminDrives);
    }

    // DRIVE STATUS FILTER
    const driveStatusFilter = document.getElementById("driveStatusFilter");

    if (driveStatusFilter) {
        driveStatusFilter.addEventListener("change", filterAdminDrives);
    }

    // PACKAGE FILTER
    const packageFilter = document.getElementById("minimumPackageFilter");

    if (packageFilter) {
        packageFilter.addEventListener("input", filterAdminDrives);
    }

});


// ==========================================
// GLOBAL ARRAYS
// ==========================================

let allCompanies = [];
let allAdminDrives = [];
let allApplications = [];
let allAdminStudents = [];


// ==========================================
// ADMIN LOGIN
// ==========================================

async function adminLogin(event) {

    event.preventDefault();

    const button = document.getElementById("loginButton");
    const message = document.getElementById("message");

    button.disabled = true;
    button.textContent = "Logging in...";

    const loginData = {
        email: document.getElementById("email").value.trim(),
        password: document.getElementById("password").value
    };

    try {

        const response = await fetch("/api/admin/login", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            credentials: "same-origin",
            body: JSON.stringify(loginData)
        });

        const result = await response.json().catch(() => ({}));

        if (!response.ok) {
            throw new Error(
                result.message || result.error || "Invalid admin credentials."
            );
        }

        window.location.href = "admin-dashboard.html";

    } catch (error) {

        if (message) {
            message.textContent = error.message;
            message.style.color = "red";
        }

    } finally {

        button.disabled = false;
        button.textContent = "Login";

    }

}


// ==========================================
// ADMIN LOGOUT
// ==========================================

async function adminLogout(event) {

    event.preventDefault();

    try {

        const response = await fetch("/api/admin/logout", {
            method: "POST",
            credentials: "same-origin"
        });

        if (response.ok) {
            window.location.href = "admin-login.html";
        } else {
            alert("Logout failed.");
        }

    } catch (error) {

        alert("Unable to connect to server.");

    }

}


// ==========================================
// DASHBOARD
// ==========================================

async function loadAdminDashboard() {

    try {

        const response = await fetch("/api/admin/dashboard/stats", {
            credentials: "same-origin"
        });

        if (response.status === 401 || response.status === 403) {
            window.location.href = "admin-login.html";
            return;
        }

        if (!response.ok) {
            throw new Error("Unable to load dashboard.");
        }

        const stats = await response.json();

        setText("totalStudents", stats.totalStudents);
        setText("totalCompanies", stats.totalCompanies);
        setText("totalDrives", stats.totalDrives);
        setText("openDrives", stats.openDrives);
        setText("totalApplications", stats.totalApplications);
        setText("shortlistedApplications", stats.shortlistedApplications);
        setText("selectedApplications", stats.selectedApplications);
        setText("rejectedApplications", stats.rejectedApplications);

        displayPlacementChart(stats);

    } catch (error) {

        console.error(error);
        alert(error.message);

    }

}


function setText(id, value) {

    const element = document.getElementById(id);

    if (element) {
        element.textContent = value ?? 0;
    }

}


// ==========================================
// DASHBOARD CHART
// ==========================================

function displayPlacementChart(stats) {

    const chart = document.getElementById("placementChart");

    if (!chart) return;

    const values = [

        { name: "Total Students", value: stats.totalStudents || 0 },
        { name: "Companies", value: stats.totalCompanies || 0 },
        { name: "Placement Drives", value: stats.totalDrives || 0 },
        { name: "Applications", value: stats.totalApplications || 0 },
        { name: "Selected", value: stats.selectedApplications || 0 },
        { name: "Shortlisted", value: stats.shortlistedApplications || 0 }

    ];

    const maximum = Math.max(
        ...values.map(item => item.value),
        1
    );

    chart.innerHTML = "";

    values.forEach(item => {

        const container = document.createElement("div");
        container.className = "chart-bar-container";

        const label = document.createElement("div");
        label.className = "chart-bar-label";
        label.textContent = `${item.name}: ${item.value}`;

        const bar = document.createElement("div");
        bar.className = "chart-bar";

        bar.style.width =
            `${(item.value / maximum) * 100}%`;

        container.appendChild(label);
        container.appendChild(bar);

        chart.appendChild(container);

    });

}


// ==========================================
// COMPANY MANAGEMENT
// ==========================================

async function loadAdminCompanies() {

    try {

        const response = await fetch("/api/companies", {
            credentials: "same-origin"
        });

        if (response.status === 401 || response.status === 403) {
            window.location.href = "admin-login.html";
            return;
        }

        if (!response.ok) {
            throw new Error("Unable to load companies.");
        }

        allCompanies = await response.json();

        displayCompanies(allCompanies);

    } catch (error) {

        console.error(error);
        alert(error.message);

    }

}


function displayCompanies(companies) {

    const table = document.getElementById("adminCompaniesTable");

    if (!table) return;

    table.innerHTML = "";

    if (!companies || companies.length === 0) {

        table.innerHTML =
            `<tr><td colspan="7">No companies found.</td></tr>`;

        return;

    }

    companies.forEach(company => {

        const row = document.createElement("tr");

        [
            company.id,
            company.companyName,
            company.industry,
            company.location,
            company.hrEmail,
            company.contactNumber

        ].forEach(value => {

            const cell = document.createElement("td");
            cell.textContent = value ?? "-";
            row.appendChild(cell);

        });

        const actionCell = document.createElement("td");

        const editButton = document.createElement("button");

        editButton.textContent = "Edit";
        editButton.className = "action-button edit-button";

        editButton.addEventListener("click", () => {
            editCompany(company.id);
        });

        const deleteButton = document.createElement("button");

        deleteButton.textContent = "Delete";
        deleteButton.className = "action-button delete-button";

        deleteButton.addEventListener("click", () => {
            deleteCompany(company.id);
        });

        actionCell.appendChild(editButton);
        actionCell.appendChild(deleteButton);

        row.appendChild(actionCell);

        table.appendChild(row);

    });

}


// ADD COMPANY

async function addCompany(event) {

    event.preventDefault();

    const company = {

        companyName: document.getElementById("companyName").value.trim(),
        industry: document.getElementById("industry").value.trim(),
        location: document.getElementById("location").value.trim(),
        website: document.getElementById("website").value.trim(),
        description: document.getElementById("description").value.trim(),
        hrEmail: document.getElementById("hrEmail").value.trim(),
        contactNumber: document.getElementById("contactNumber").value.trim()

    };

    try {

        const response = await fetch("/api/companies", {

            method: "POST",

            headers: {
                "Content-Type": "application/json"
            },

            credentials: "same-origin",

            body: JSON.stringify(company)

        });

        const result = await response.json().catch(() => ({}));

        if (!response.ok) {
            throw new Error(
                result.message || result.error || "Company creation failed."
            );
        }

        alert("Company added successfully!");

        document.getElementById("companyForm").reset();

        await loadAdminCompanies();

        await loadCompanyOptions();

    } catch (error) {

        alert(error.message);

    }

}


// SEARCH COMPANIES

function searchAdminCompanies() {

    const keyword = document
        .getElementById("companySearch")
        .value.toLowerCase();

    const filtered = allCompanies.filter(company => {

        return (
            (company.companyName || "").toLowerCase().includes(keyword) ||
            (company.industry || "").toLowerCase().includes(keyword) ||
            (company.location || "").toLowerCase().includes(keyword)
        );

    });

    displayCompanies(filtered);

}


// EDIT COMPANY

async function editCompany(id) {

    const company = allCompanies.find(item => item.id === id);

    if (!company) {
        alert("Company not found.");
        return;
    }

    const companyName = prompt("Company Name:", company.companyName);
    if (companyName === null) return;

    const industry = prompt("Industry:", company.industry || "");
    if (industry === null) return;

    const location = prompt("Location:", company.location || "");
    if (location === null) return;

    const website = prompt("Website:", company.website || "");
    if (website === null) return;

    const description = prompt("Description:", company.description || "");
    if (description === null) return;

    const hrEmail = prompt("HR Email:", company.hrEmail || "");
    if (hrEmail === null) return;

    const contactNumber = prompt(
        "Contact Number:",
        company.contactNumber || ""
    );

    if (contactNumber === null) return;

    if (!companyName.trim()) {
        alert("Company name is required.");
        return;
    }

    const updatedCompany = {

        companyName: companyName.trim(),
        industry: industry.trim(),
        location: location.trim(),
        website: website.trim(),
        description: description.trim(),
        hrEmail: hrEmail.trim(),
        contactNumber: contactNumber.trim()

    };

    try {

        const response = await fetch(`/api/companies/${id}`, {

            method: "PUT",

            headers: {
                "Content-Type": "application/json"
            },

            credentials: "same-origin",

            body: JSON.stringify(updatedCompany)

        });

        const result = await response.json().catch(() => ({}));

        if (!response.ok) {
            throw new Error(
                result.message || result.error || "Company update failed."
            );
        }

        alert("Company updated successfully!");

        await loadAdminCompanies();

        await loadCompanyOptions();

    } catch (error) {

        alert(error.message);

    }

}


// DELETE COMPANY

async function deleteCompany(id) {

    if (!confirm("Are you sure you want to delete this company?")) {
        return;
    }

    try {

        const response = await fetch(`/api/companies/${id}`, {
            method: "DELETE",
            credentials: "same-origin"
        });

        if (!response.ok) {
            throw new Error(
                "Unable to delete company. It may have existing placement drives."
            );
        }

        alert("Company deleted successfully.");

        await loadAdminCompanies();

        await loadCompanyOptions();

    } catch (error) {

        alert(error.message);

    }

}


// ==========================================
// PLACEMENT DRIVE MANAGEMENT
// ==========================================

// COMPANY OPTIONS

async function loadCompanyOptions() {

    try {

        const response = await fetch("/api/companies", {
            credentials: "same-origin"
        });

        if (!response.ok) {
            throw new Error("Unable to load companies.");
        }

        const companies = await response.json();

        const select = document.getElementById("companyId");

        if (!select) return;

        const selectedValue = select.value;

        select.innerHTML = `<option value="">Select Company</option>`;

        companies.forEach(company => {

            const option = document.createElement("option");

            option.value = company.id;
            option.textContent = company.companyName;

            select.appendChild(option);

        });

        select.value = selectedValue;

    } catch (error) {

        console.error(error);

    }

}


// ADD DRIVE

async function addDrive(event) {

    event.preventDefault();

    const drive = {

        jobTitle: document.getElementById("jobTitle").value.trim(),

        description: document.getElementById("driveDescription").value.trim(),

        packageLpa: Number(document.getElementById("packageLpa").value),

        minimumCgpa: Number(document.getElementById("minimumCgpa").value),

        allowedDepartment: document.getElementById("allowedDepartment").value.trim(),

        maxBacklogs: Number(document.getElementById("maxBacklogs").value),

        applicationDeadline: document.getElementById("applicationDeadline").value,

        status: document.getElementById("driveStatus").value,

        companyId: Number(document.getElementById("companyId").value)

    };

    try {

        const response = await fetch("/api/drives", {

            method: "POST",

            headers: {
                "Content-Type": "application/json"
            },

            credentials: "same-origin",

            body: JSON.stringify(drive)

        });

        const result = await response.json().catch(() => ({}));

        if (!response.ok) {
            throw new Error(
                result.message || result.error || "Drive creation failed."
            );
        }

        alert("Placement drive created successfully!");

        document.getElementById("driveForm").reset();

        await loadAdminDrives();

    } catch (error) {

        alert(error.message);

    }

}


// LOAD DRIVES

async function loadAdminDrives() {

    try {

        const response = await fetch("/api/drives", {
            credentials: "same-origin"
        });

        if (response.status === 401 || response.status === 403) {
            window.location.href = "admin-login.html";
            return;
        }

        if (!response.ok) {
            throw new Error("Unable to load drives.");
        }

        allAdminDrives = await response.json();

        displayAdminDrives(allAdminDrives);

    } catch (error) {

        console.error(error);
        alert(error.message);

    }

}


// DISPLAY DRIVES

function displayAdminDrives(drives) {

    const table = document.getElementById("adminDrivesTable");

    if (!table) return;

    table.innerHTML = "";

    if (!drives || drives.length === 0) {

        table.innerHTML =
            `<tr><td colspan="8">No placement drives found.</td></tr>`;

        return;

    }

    drives.forEach(drive => {

        const row = document.createElement("tr");

        [
            drive.id,
            drive.jobTitle,
            drive.companyName,
            drive.packageLpa + " LPA",
            drive.minimumCgpa,
            drive.applicationDeadline,
            drive.status

        ].forEach(value => {

            const cell = document.createElement("td");
            cell.textContent = value ?? "-";
            row.appendChild(cell);

        });

        const actionCell = document.createElement("td");

        const editButton = document.createElement("button");

        editButton.textContent = "Edit";
        editButton.className = "action-button edit-button";

        editButton.addEventListener("click", () => {
            editDrive(drive.id);
        });

        const deleteButton = document.createElement("button");

        deleteButton.textContent = "Delete";
        deleteButton.className = "action-button delete-button";

        deleteButton.addEventListener("click", () => {
            deleteDrive(drive.id);
        });

        actionCell.appendChild(editButton);
        actionCell.appendChild(deleteButton);

        row.appendChild(actionCell);

        table.appendChild(row);

    });

}


// SEARCH AND FILTER DRIVES

function filterAdminDrives() {

    const searchElement = document.getElementById("driveSearch");

    const statusElement = document.getElementById("driveStatusFilter");

    const packageElement = document.getElementById("minimumPackageFilter");

    const keyword = searchElement
        ? searchElement.value.toLowerCase()
        : "";

    const status = statusElement
        ? statusElement.value
        : "ALL";

    const minimumPackage = packageElement
        ? Number(packageElement.value)
        : 0;

    const filtered = allAdminDrives.filter(drive => {

        const matchesSearch =
            (drive.jobTitle || "").toLowerCase().includes(keyword) ||
            (drive.companyName || "").toLowerCase().includes(keyword);

        const matchesStatus =
            status === "ALL" || drive.status === status;

        const matchesPackage =
            !minimumPackage || drive.packageLpa >= minimumPackage;

        return matchesSearch && matchesStatus && matchesPackage;

    });

    displayAdminDrives(filtered);

}


// EDIT DRIVE

async function editDrive(id) {

    const drive = allAdminDrives.find(item => item.id === id);

    if (!drive) {
        alert("Placement drive not found.");
        return;
    }

    const jobTitle = prompt("Job Title:", drive.jobTitle);
    if (jobTitle === null) return;

    const description = prompt("Description:", drive.description || "");
    if (description === null) return;

    const packageLpa = prompt("Package in LPA:", drive.packageLpa);
    if (packageLpa === null) return;

    const minimumCgpa = prompt("Minimum CGPA:", drive.minimumCgpa);
    if (minimumCgpa === null) return;

    const allowedDepartment = prompt(
        "Allowed Department:",
        drive.allowedDepartment
    );

    if (allowedDepartment === null) return;

    const maxBacklogs = prompt("Maximum Backlogs:", drive.maxBacklogs);
    if (maxBacklogs === null) return;

    const applicationDeadline = prompt(
        "Application Deadline (YYYY-MM-DD):",
        drive.applicationDeadline
    );

    if (applicationDeadline === null) return;

    const status = prompt(
        "Status (OPEN or CLOSED):",
        drive.status
    );

    if (status === null) return;

    const numericPackage = Number(packageLpa);
    const numericCgpa = Number(minimumCgpa);
    const numericBacklogs = Number(maxBacklogs);

    if (
        !jobTitle.trim() ||
        !description.trim() ||
        !allowedDepartment.trim() ||
        !Number.isFinite(numericPackage) ||
        numericPackage <= 0 ||
        !Number.isFinite(numericCgpa) ||
        numericCgpa < 0 ||
        numericCgpa > 10 ||
        !Number.isInteger(numericBacklogs) ||
        numericBacklogs < 0 ||
        !applicationDeadline ||
        !["OPEN", "CLOSED"].includes(status.toUpperCase())
    ) {

        alert("Please enter valid placement drive details.");
        return;

    }

    const updatedDrive = {

        jobTitle: jobTitle.trim(),

        description: description.trim(),

        packageLpa: numericPackage,

        minimumCgpa: numericCgpa,

        allowedDepartment: allowedDepartment.trim(),

        maxBacklogs: numericBacklogs,

        applicationDeadline: applicationDeadline,

        status: status.toUpperCase(),

        companyId: drive.companyId

    };

    try {

        const response = await fetch(`/api/drives/${id}`, {

            method: "PUT",

            headers: {
                "Content-Type": "application/json"
            },

            credentials: "same-origin",

            body: JSON.stringify(updatedDrive)

        });

        const result = await response.json().catch(() => ({}));

        if (!response.ok) {
            throw new Error(
                result.message || result.error || "Drive update failed."
            );
        }

        alert("Placement drive updated successfully!");

        await loadAdminDrives();

    } catch (error) {

        alert(error.message);

    }

}


// DELETE DRIVE

async function deleteDrive(id) {

    if (!confirm("Delete this placement drive?")) {
        return;
    }

    try {

        const response = await fetch(`/api/drives/${id}`, {
            method: "DELETE",
            credentials: "same-origin"
        });

        if (!response.ok) {
            throw new Error(
                "Unable to delete drive. Check whether applications already exist."
            );
        }

        alert("Placement drive deleted.");

        await loadAdminDrives();

    } catch (error) {

        alert(error.message);

    }

}


// ==========================================
// APPLICATION MANAGEMENT
// ==========================================

// LOAD APPLICATIONS

async function loadAdminApplications() {

    try {

        const response = await fetch("/api/applications", {
            credentials: "same-origin"
        });

        if (response.status === 401 || response.status === 403) {
            window.location.href = "admin-login.html";
            return;
        }

        if (!response.ok) {
            throw new Error("Unable to load applications.");
        }

        allApplications = await response.json();

        displayAdminApplications(allApplications);

    } catch (error) {

        console.error(error);
        alert(error.message);

    }

}


// DISPLAY APPLICATIONS

function displayAdminApplications(applications) {

    const table = document.getElementById("adminApplicationsTable");

    if (!table) return;

    table.innerHTML = "";

    if (!applications || applications.length === 0) {

        table.innerHTML =
            `<tr><td colspan="7">No applications found.</td></tr>`;

        return;

    }

    applications.forEach(application => {

        const row = document.createElement("tr");

        [
            application.id,
            application.studentName,
            application.rollNumber,
            application.companyName,
            application.jobTitle,
            application.status

        ].forEach(value => {

            const cell = document.createElement("td");
            cell.textContent = value ?? "-";
            row.appendChild(cell);

        });

        const actionCell = document.createElement("td");

        const statusSelect = document.createElement("select");

        ["APPLIED", "SHORTLISTED", "REJECTED", "SELECTED"]
            .forEach(status => {

                const option = document.createElement("option");

                option.value = status;
                option.textContent = status;

                option.selected = status === application.status;

                statusSelect.appendChild(option);

            });

        const updateButton = document.createElement("button");

        updateButton.textContent = "Update";
        updateButton.className = "action-button";

        updateButton.addEventListener("click", () => {

            updateApplicationStatus(
                application.id,
                statusSelect.value
            );

        });

        actionCell.appendChild(statusSelect);
        actionCell.appendChild(updateButton);

        row.appendChild(actionCell);

        table.appendChild(row);

    });

}


// FILTER APPLICATIONS

function filterApplicationsByStatus(status) {

    const filtered = status === "ALL"
        ? allApplications
        : allApplications.filter(application =>
            application.status === status
        );

    displayAdminApplications(filtered);

}


// UPDATE APPLICATION STATUS

async function updateApplicationStatus(id, status) {

    if (!confirm("Update this application's status to " + status + "?")) {
        return;
    }

    try {

        const response = await fetch(
            `/api/applications/${id}/status`,
            {
                method: "PUT",
                headers: {
                    "Content-Type": "application/json"
                },
                credentials: "same-origin",
                body: JSON.stringify({
                    status: status
                })
            }
        );

        const result = await response.json().catch(() => ({}));

        if (!response.ok) {
            throw new Error(
                result.message || result.error || "Status update failed."
            );
        }

        alert("Application status updated successfully!");

        await loadAdminApplications();

    } catch (error) {

        alert(error.message);

    }

}


// ==========================================
// STUDENT MANAGEMENT
// ==========================================

// LOAD STUDENTS

async function loadAdminStudents() {

    try {

        const response = await fetch("/api/students", {
            credentials: "same-origin"
        });

        if (response.status === 401 || response.status === 403) {
            window.location.href = "admin-login.html";
            return;
        }

        if (!response.ok) {
            throw new Error("Unable to load students.");
        }

        allAdminStudents = await response.json();

        displayAdminStudents(allAdminStudents);

    } catch (error) {

        console.error(error);

        const table = document.getElementById("adminStudentsTable");

        if (table) {
            table.innerHTML =
                `<tr><td colspan="6">Unable to load students.</td></tr>`;
        }

    }

}


// DISPLAY STUDENTS

function displayAdminStudents(students) {

    const table = document.getElementById("adminStudentsTable");

    if (!table) return;

    table.innerHTML = "";

    if (!students || students.length === 0) {

        table.innerHTML =
            `<tr><td colspan="6">No students registered.</td></tr>`;

        return;

    }

    students.forEach(student => {

        const row = document.createElement("tr");

        [
            student.id,
            student.fullName,
            student.rollNumber,
            student.email,
            student.department,
            student.graduationYear

        ].forEach(value => {

            const cell = document.createElement("td");
            cell.textContent = value ?? "-";
            row.appendChild(cell);

        });

        table.appendChild(row);

    });

}


// SEARCH STUDENTS

function searchAdminStudents() {

    const keyword = document
        .getElementById("studentSearch")
        .value.toLowerCase();

    const filtered = allAdminStudents.filter(student => {

        return (
            (student.fullName || "").toLowerCase().includes(keyword) ||
            (student.rollNumber || "").toLowerCase().includes(keyword) ||
            (student.email || "").toLowerCase().includes(keyword) ||
            (student.department || "").toLowerCase().includes(keyword)
        );

    });

    displayAdminStudents(filtered);

}


// ==========================================
// CSV EXPORT
// ==========================================

function downloadCSV(filename, headers, rows) {

    function escapeCSV(value) {

        let text = String(value ?? "");

        if (/^[\s]*[=+\-@]/.test(text)) {
            text = "'" + text;
        }

        return '"' + text.replace(/"/g, '""') + '"';

    }

    const csvContent = [

        headers.map(escapeCSV).join(","),

        ...rows.map(row =>
            row.map(escapeCSV).join(",")
        )

    ].join("\n");

    const blob = new Blob(
        ["\uFEFF" + csvContent],
        { type: "text/csv;charset=utf-8;" }
    );

    const url = URL.createObjectURL(blob);

    const link = document.createElement("a");

    link.href = url;
    link.download = filename;

    document.body.appendChild(link);

    link.click();

    link.remove();

    URL.revokeObjectURL(url);

}


// EXPORT STUDENTS

function exportStudentsCSV() {

    if (!allAdminStudents || allAdminStudents.length === 0) {
        alert("No student records available.");
        return;
    }

    const headers = [
        "ID",
        "Name",
        "Roll Number",
        "Email",
        "Department",
        "Graduation Year"
    ];

    const rows = allAdminStudents.map(student => [

        student.id,
        student.fullName,
        student.rollNumber,
        student.email,
        student.department,
        student.graduationYear

    ]);

    downloadCSV("student_records.csv", headers, rows);

}


// EXPORT APPLICATIONS

function exportApplicationsCSV() {

    if (!allApplications || allApplications.length === 0) {
        alert("No application records available.");
        return;
    }

    const headers = [
        "Application ID",
        "Student Name",
        "Roll Number",
        "Company",
        "Job Title",
        "Status"
    ];

    const rows = allApplications.map(application => [

        application.id,
        application.studentName,
        application.rollNumber,
        application.companyName,
        application.jobTitle,
        application.status

    ]);

    downloadCSV("application_records.csv", headers, rows);

}