const registrationForm = document.getElementById("registrationForm");

if (registrationForm) {

    registrationForm.addEventListener("submit", async function(event) {

        event.preventDefault();

        const password = document.getElementById("password").value;
        const confirmPassword = document.getElementById("confirmPassword").value;

        const message = document.getElementById("message");

        if (password !== confirmPassword) {
            message.style.color = "red";
            message.innerText = "Passwords do not match!";
            return;
        }

        const student = {

            fullName: document.getElementById("name").value,
            rollNumber: document.getElementById("rollNumber").value,
            email: document.getElementById("email").value,
            phone: document.getElementById("phone").value,
            department: document.getElementById("department").value,
            graduationYear: Number(document.getElementById("year").value),
            password: password

        };

        try {

            const response = await fetch("/api/students/register", {

                method: "POST",

                headers: {
                    "Content-Type": "application/json"
                },

                body: JSON.stringify(student)

            });

            const result = await response.json();

            if (response.ok) {

                message.style.color = "green";

                message.innerText = "Registration successful!";

                registrationForm.reset();

            } else {

                message.style.color = "red";

                message.innerText = result.message || "Registration failed!";

            }

        } catch (error) {

            message.style.color = "red";

            message.innerText = "Unable to connect to server!";

            console.error(error);

        }

    });

}

function showMessage() {

    window.location.href = "register.html";

}
// STUDENT LOGIN

const loginForm = document.getElementById("loginForm");

if (loginForm) {

    loginForm.addEventListener("submit", async function(event) {

        event.preventDefault();

        const email = document.getElementById("loginEmail").value;

        const password = document.getElementById("loginPassword").value;

        const message = document.getElementById("loginMessage");

        try {

            const response = await fetch("/api/students/login", {

                method: "POST",

                headers: {
                    "Content-Type": "application/json"
                },

                credentials: "same-origin",

                body: JSON.stringify({
                    email: email,
                    password: password
                })

            });

            const result = await response.json();

            if (response.ok) {

                window.location.href = "dashboard.html";

            } else {

                message.style.color = "red";

                message.innerText = result.message;

            }

        } catch (error) {

            message.style.color = "red";

            message.innerText = "Server connection failed!";

        }

    });

}


// STUDENT DASHBOARD

const studentName = document.getElementById("studentName");

if (studentName) {

    async function loadStudentDashboard() {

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

            document.getElementById("studentName").innerText =
                student.fullName;

            document.getElementById("name").innerText =
                student.fullName;

            document.getElementById("rollNumber").innerText =
                student.rollNumber;

            document.getElementById("email").innerText =
                student.email;

            document.getElementById("department").innerText =
                student.department;

        } catch (error) {

            console.error(error);

            alert("Unable to load student details.");

        }

    }

    loadStudentDashboard();

}


// STUDENT LOGOUT

const logoutButton = document.getElementById("logoutButton");

if (logoutButton) {

    logoutButton.addEventListener("click", async function(event) {

        event.preventDefault();

        await fetch("/api/students/logout", {
            method: "POST",
            credentials: "same-origin"
        });

        window.location.href = "login.html";

    });

}
// STUDENT PROFILE MANAGEMENT

const profileForm = document.getElementById("profileForm");

if (profileForm) {

    async function loadProfile() {

        const response = await fetch("/api/students/me");

        if (response.status === 401) {
            window.location.href = "login.html";
            return;
        }

        if (!response.ok) {
            alert("Unable to load profile");
            return;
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
            student.graduationYear || "";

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
    }

    loadProfile();

    profileForm.addEventListener("submit", async function(event) {

        event.preventDefault();

        const profile = {

            phone: document.getElementById("phone").value,

            department: document.getElementById("department").value,

            graduationYear: Number(
                document.getElementById("graduationYear").value
            ),

            cgpa: Number(document.getElementById("cgpa").value),

            backlogs: Number(
                document.getElementById("backlogs").value
            ),

            skills: document.getElementById("skills").value,

            linkedinUrl: document.getElementById("linkedinUrl").value,

            githubUrl: document.getElementById("githubUrl").value,

            resumeUrl: document.getElementById("resumeUrl").value
        };

        const message = document.getElementById("profileMessage");

        try {

            const response = await fetch("/api/students/me", {

                method: "PUT",

                headers: {
                    "Content-Type": "application/json"
                },

                body: JSON.stringify(profile)

            });

            const result = await response.json();

            if (response.ok) {

                message.style.color = "green";

                message.innerText = "Profile updated successfully!";

            } else {

                message.style.color = "red";

                message.innerText =
                    result.message || "Profile update failed";

            }

        } catch (error) {

            message.style.color = "red";

            message.innerText = "Server connection failed";

        }

    });

}
// COMPANY MANAGEMENT

const companyForm = document.getElementById("companyForm");

if (companyForm) {

    loadCompanies();

    companyForm.addEventListener("submit", async function(event) {

        event.preventDefault();

        const company = {
            companyName: document.getElementById("companyName").value,
            industry: document.getElementById("industry").value,
            location: document.getElementById("location").value,
            website: document.getElementById("website").value,
            hrEmail: document.getElementById("hrEmail").value,
            contactNumber: document.getElementById("contactNumber").value,
            description: document.getElementById("description").value
        };

        try {

            const response = await fetch("/api/companies", {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify(company)
            });

            if (!response.ok) {
                throw new Error("Unable to add company");
            }

            document.getElementById("companyMessage").textContent =
                "Company added successfully!";

            companyForm.reset();

            loadCompanies();

        } catch (error) {

            document.getElementById("companyMessage").textContent =
                error.message;

        }

    });

}

async function loadCompanies() {

    try {

        const response = await fetch("/api/companies");

        if (!response.ok) {
            throw new Error("Unable to load companies");
        }

        const companies = await response.json();

        displayCompanies(companies);

    } catch (error) {

        console.error(error);

    }

}

function displayCompanies(companies) {

    const companyList = document.getElementById("companyList");

    if (!companyList) return;

    companyList.innerHTML = "";

    companies.forEach(company => {

        const div = document.createElement("div");

        const heading = document.createElement("h3");
        heading.textContent = company.companyName;

        const details = document.createElement("p");
        details.textContent =
            `${company.industry} | ${company.location}`;

        const deleteButton = document.createElement("button");
        deleteButton.textContent = "Delete";

        deleteButton.addEventListener("click", () => {
            deleteCompany(company.id);
        });

        div.appendChild(heading);
        div.appendChild(details);
        div.appendChild(deleteButton);

        companyList.appendChild(div);

    });

}

async function searchCompanies() {

    const name = document.getElementById("searchCompany").value;

    try {

        const response = await fetch(
            "/api/companies/search?name=" + encodeURIComponent(name)
        );

        if (!response.ok) {
            throw new Error("Search failed");
        }

        const companies = await response.json();

        displayCompanies(companies);

    } catch (error) {

        console.error(error);

    }

}

async function deleteCompany(id) {

    if (!confirm("Are you sure you want to delete this company?")) {
        return;
    }

    try {

        const response = await fetch("/api/companies/" + id, {
            method: "DELETE"
        });

        if (!response.ok) {
            throw new Error("Unable to delete company");
        }

        loadCompanies();

    } catch (error) {

        alert(error.message);

    }

}
// PLACEMENT DRIVE DISPLAY

async function loadDrives() {

    const driveList = document.getElementById("driveList");

    if (!driveList) return;

    try {

        const response = await fetch("/api/drives/open");

        if (!response.ok) {
            throw new Error("Unable to load placement drives");
        }

        const drives = await response.json();

        driveList.innerHTML = "";

        if (drives.length === 0) {
            driveList.textContent = "No open placement drives available.";
            return;
        }

        drives.forEach(drive => {

            const card = document.createElement("div");

            const title = document.createElement("h2");
            title.textContent = drive.jobTitle;

            const company = document.createElement("p");
            company.textContent = "Company: " + drive.companyName;

            const packageInfo = document.createElement("p");
            packageInfo.textContent = "Package: " + drive.packageLpa + " LPA";

            const cgpa = document.createElement("p");
            cgpa.textContent = "Minimum CGPA: " + drive.minimumCgpa;

            const department = document.createElement("p");
            department.textContent = "Department: " + drive.allowedDepartment;

            const button = document.createElement("button");
            button.textContent = "Check Eligibility";

            const result = document.createElement("p");

            button.addEventListener("click", async () => {

                try {

                    const eligibilityResponse = await fetch(
                        "/api/drives/" + drive.id + "/eligibility"
                    );

                    const data = await eligibilityResponse.json();

                    result.textContent = data.message;

                } catch (error) {

                    result.textContent = "Unable to check eligibility.";

                }

            });

            card.appendChild(title);
            card.appendChild(company);
            card.appendChild(packageInfo);
            card.appendChild(cgpa);
            card.appendChild(department);
            card.appendChild(button);
            card.appendChild(result);

            driveList.appendChild(card);

        });

    } catch (error) {

        driveList.textContent = error.message;

    }

}

if (document.getElementById("driveList")) {
    loadDrives();
}