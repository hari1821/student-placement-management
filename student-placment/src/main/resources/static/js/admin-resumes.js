let resumeStudents = [];

document.addEventListener("DOMContentLoaded", () => {

    loadResumeStudents();

    document.getElementById("resumeSearch")
        .addEventListener("input", searchResumeStudents);

});

async function loadResumeStudents() {

    try {

        const response = await fetch("/api/students", {
            credentials: "same-origin"
        });

        if (!response.ok) {
            throw new Error("Unable to load students");
        }

        resumeStudents = await response.json();

        displayResumeStudents(resumeStudents);

    } catch (error) {

        document.getElementById("resumeAdminMessage").textContent =
            error.message;

    }

}

function displayResumeStudents(students) {

    const table = document.getElementById("resumeStudentsTable");

    table.innerHTML = "";

    students.forEach(student => {

        const row = document.createElement("tr");

        const values = [
            student.id,
            student.fullName,
            student.rollNumber,
            student.email
        ];

        values.forEach(value => {

            const cell = document.createElement("td");

            cell.textContent = value ?? "";

            row.appendChild(cell);

        });

        const actionCell = document.createElement("td");

        const button = document.createElement("button");

        button.textContent = student.resumeUrl
            ? "Download Resume"
            : "Not Uploaded";

        button.disabled = !student.resumeUrl;

        button.addEventListener("click", () => {
            downloadStudentResume(student.id);
        });

        actionCell.appendChild(button);

        row.appendChild(actionCell);

        table.appendChild(row);

    });

}

function searchResumeStudents() {

    const search = document.getElementById("resumeSearch")
        .value.toLowerCase();

    const filtered = resumeStudents.filter(student =>

        (student.fullName || "").toLowerCase().includes(search) ||

        (student.rollNumber || "").toLowerCase().includes(search) ||

        (student.email || "").toLowerCase().includes(search)

    );

    displayResumeStudents(filtered);

}

async function downloadStudentResume(studentId) {

    const message = document.getElementById("resumeAdminMessage");

    try {

        const response = await fetch(
            `/api/students/${studentId}/resume`,
            {
                credentials: "same-origin"
            }
        );

        if (!response.ok) {

            throw new Error("Unable to download this resume");

        }

        const blob = await response.blob();

        const url = URL.createObjectURL(blob);

        const link = document.createElement("a");

        link.href = url;
        link.download = `student-${studentId}-resume.pdf`;

        document.body.appendChild(link);

        link.click();

        link.remove();

        URL.revokeObjectURL(url);

        message.textContent = "Resume downloaded successfully.";

    } catch (error) {

        message.textContent = error.message;

    }

}