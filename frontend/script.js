const API_BASE = "http://localhost:8090/api/music-courses";

let coursesCache = [];

async function apiRequest(url, method = "GET", body) {
    const options = {
        method,
        headers: {
            "Content-Type": "application/json"
        }
    };

    if (body !== undefined) {
        options.body = JSON.stringify(body);
    }

    const response = await fetch(url, options);

    const text = await response.text();
    let data = text;

    try {
        data = text ? JSON.parse(text) : null;
    } catch {}

    if (!response.ok) {
        const validationMsg = Array.isArray(data?.errors)
            ? data.errors.map(err => err.defaultMessage || err.message).join(", ")
            : null;
        throw new Error(validationMsg || data?.message || data?.error || `Error ${response.status}`);
    }

    return data;
}

function showToast(message, isError = false) {
    const toast = document.getElementById("toast");

    toast.textContent = message;
    toast.className = `toast show${isError ? " error" : ""}`;

    setTimeout(() => {
        toast.className = "toast";
    }, 3000);
}

function money(value) {
    return new Intl.NumberFormat("en-IN", {
        style: "currency",
        currency: "INR"
    }).format(Number(value || 0));
}

function normalizeCourses(data) {
    if (Array.isArray(data)) return data;
    if (data && Array.isArray(data.content)) return data.content;
    if (data && Array.isArray(data.data)) return data.data;
    return data ? [data] : [];
}

function escapeHtml(value) {
    return String(value ?? "").replace(/[&<>"']/g, char => ({
        "&": "&amp;",
        "<": "&lt;",
        ">": "&gt;",
        '"': "&quot;",
        "'": "&#039;"
    }[char]));
}

function coursePayload(values) {
    return {
        courseName: values.courseName.trim(),
        instrumentName: values.instrumentName.trim(),
        instructorName: values.instructorName.trim(),
        skillLevel: values.skillLevel,
        durationMonths: Number(values.durationMonths),
        courseFee: Number(values.courseFee),
        courseMode: values.courseMode
    };
}

function formObject(form) {
    return Object.fromEntries(new FormData(form).entries());
}

// GET ALL MUSIC COURSES

async function loadCourses() {
    try {
        const data = await apiRequest(API_BASE);
        coursesCache = normalizeCourses(data);
        renderCourses();
    } catch (error) {
        showToast(error.message, true);
    }
}

// DISPLAY MUSIC COURSES

function renderCourses() {
    const tbody = document.getElementById("coursesTable");

    document.getElementById("totalCourses").textContent = coursesCache.length;

    const totalFee = coursesCache.reduce(
        (sum, course) => sum + Number(course.courseFee || 0), 0
    );
    document.getElementById("totalFees").textContent = money(totalFee);

    const uniqueInstruments = new Set(
        coursesCache
            .map(course => String(course.instrumentName || "").trim().toLowerCase())
            .filter(Boolean)
    );
    document.getElementById("distinctInstruments").textContent = uniqueInstruments.size;

    document.getElementById("tableCount").textContent =
        `${coursesCache.length} course${coursesCache.length === 1 ? "" : "s"} found`;

    if (coursesCache.length === 0) {
        tbody.innerHTML = `
            <tr>
                <td colspan="8"><div class="empty-state compact"><span>♫</span><p>No music courses found in the database.</p></div></td>
            </tr>
        `;
        return;
    }

    tbody.innerHTML = coursesCache.map(course => {
        const level = String(course.skillLevel || "");
        const initials = String(course.instrumentName || "M")
            .split(/\s+/)
            .slice(0, 2)
            .map(part => part[0] || "")
            .join("")
            .toUpperCase();

        return `
            <tr>
                <td>
                    <div class="holder-cell">
                        <span class="mini-avatar">${escapeHtml(initials)}</span>
                        <span>${escapeHtml(course.courseName)}</span>
                    </div>
                </td>
                <td>${escapeHtml(course.instrumentName)}</td>
                <td>${escapeHtml(course.instructorName)}</td>
                <td>
                    <span class="status ${escapeHtml(level.toLowerCase())}">
                        ${escapeHtml(level)}
                    </span>
                </td>
                <td>${escapeHtml(course.durationMonths)} mo</td>
                <td>${money(course.courseFee)}</td>
                <td>${escapeHtml(course.courseMode)}</td>
                <td>${escapeHtml(course.courseId)}</td>
            </tr>
        `;
    }).join("");
}

// CREATE MUSIC COURSE - POST /api/music-courses

document.getElementById("courseForm").addEventListener("submit", async function(event) {
    event.preventDefault();

    try {
        const values = formObject(this);

        await apiRequest(
            API_BASE,
            "POST",
            coursePayload(values)
        );

        showToast("Music course created successfully!");
        this.reset();
        loadCourses();
    } catch (error) {
        showToast(error.message, true);
    }
});

// UPDATE MUSIC COURSE BY ID - PUT /api/music-courses/{id}

document.getElementById("updateForm").addEventListener("submit", async function(event) {
    event.preventDefault();

    try {
        const values = formObject(this);
        const id = values.courseId;

        await apiRequest(
            `${API_BASE}/${id}`,
            "PUT",
            coursePayload(values)
        );

        showToast("Music course updated successfully!");
        this.reset();
        loadCourses();
    } catch (error) {
        showToast(error.message, true);
    }
});

// SEARCH COURSES BY INSTRUMENT

document.getElementById("instrumentSearch").addEventListener("submit", async function(event) {
    event.preventDefault();

    try {
        const values = formObject(this);
        const data = await apiRequest(
            `${API_BASE}/instrument/${encodeURIComponent(values.instrumentName.trim())}`
        );

        const courses = normalizeCourses(data);
        renderLookupResults(courses, "No courses matched that instrument");
    } catch (error) {
        showToast(error.message, true);
    }
});

// SEARCH COURSES BY SKILL LEVEL

document.getElementById("levelSearch").addEventListener("submit", async function(event) {
    event.preventDefault();

    try {
        const values = formObject(this);
        const data = await apiRequest(
            `${API_BASE}/level/${encodeURIComponent(values.skillLevel)}`
        );

        const courses = normalizeCourses(data);
        renderLookupResults(courses, "No courses found for that skill level");
    } catch (error) {
        showToast(error.message, true);
    }
});

function renderLookupResults(courses, emptyMessage) {
    const container = document.getElementById("lookupResults");
    if (courses.length === 0) {
        container.innerHTML = `<div class="empty-state compact"><span>⌕</span><p>${escapeHtml(emptyMessage)}</p></div>`;
        return;
    }

    container.innerHTML = courses.map(course => `
        <div class="result-card">
            <strong>${escapeHtml(course.courseName)} (ID: ${escapeHtml(course.courseId)})</strong>
            <p>Instrument: ${escapeHtml(course.instrumentName)} · Level: ${escapeHtml(course.skillLevel)}</p>
            <p>Instructor: ${escapeHtml(course.instructorName)} · Mode: ${escapeHtml(course.courseMode)}</p>
            <p>Duration: ${escapeHtml(course.durationMonths)} months · Fee: ${money(course.courseFee)}</p>
        </div>
    `).join("");
}

// GET COURSE BY ID - GET /api/music-courses/{id}

document.getElementById("idSearch").addEventListener("submit", async function(event) {
    event.preventDefault();

    try {
        const values = formObject(this);
        const data = await apiRequest(`${API_BASE}/${values.id}`);

        document.getElementById("singleResult").innerHTML = `
            <div class="result-card">
                <strong>${escapeHtml(data.courseName)}</strong>
                <p>Course ID: ${escapeHtml(data.courseId)}</p>
                <p>Instrument: ${escapeHtml(data.instrumentName)} · Level: ${escapeHtml(data.skillLevel)}</p>
                <p>Instructor: ${escapeHtml(data.instructorName)}</p>
                <p>Duration: ${escapeHtml(data.durationMonths)} months · Mode: ${escapeHtml(data.courseMode)}</p>
                <p>Fee: ${money(data.courseFee)}</p>
            </div>
        `;
    } catch (error) {
        document.getElementById("singleResult").innerHTML = "";
        showToast(error.message, true);
    }
});

// DELETE COURSE BY ID - DELETE /api/music-courses/{id}

document.getElementById("deleteForm").addEventListener("submit", async function(event) {
    event.preventDefault();

    const values = formObject(this);
    const id = values.id;

    if (!confirm(`Delete music course ${id}?`)) {
        return;
    }

    try {
        await apiRequest(`${API_BASE}/${id}`, "DELETE");

        showToast("Music course deleted successfully!");
        this.reset();
        document.getElementById("singleResult").innerHTML = "";
        loadCourses();
    } catch (error) {
        showToast(error.message, true);
    }
});

// REFRESH COURSES

document.getElementById("refreshBtn").addEventListener("click", loadCourses);
document.getElementById("tableRefresh").addEventListener("click", loadCourses);

// TAB SWITCHING

document.querySelectorAll(".tab").forEach(tab => {
    tab.addEventListener("click", function() {
        document.querySelectorAll(".tab").forEach(item => item.classList.remove("active"));
        document.querySelectorAll(".tab-panel").forEach(panel => panel.classList.remove("active"));

        this.classList.add("active");
        document.querySelector(`[data-panel="${this.dataset.tab}"]`).classList.add("active");
    });
});

// INITIALIZE

loadCourses();
