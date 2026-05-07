// State Management
let students = [];
let deptChart = null;
let overviewChart = null;
let currentUser = null;
let mediaAssets = [];
let selectedMediaIds = new Set();
const API_BASE = 'http://localhost:5000/api';

// DOM Elements
const loginScreen = document.getElementById('loginScreen');
const appInterface = document.getElementById('appInterface');
const loginForm = document.getElementById('loginForm');
const overviewView = document.getElementById('overviewView');
const adminView = document.getElementById('adminView');
const studentView = document.getElementById('studentView');
const settingsView = document.getElementById('settingsView');
const mediaView = document.getElementById('mediaView');
const profileDetails = document.getElementById('profileDetails');
const adminNav = document.getElementById('adminNav');
const studentNav = document.getElementById('studentNav');

const darkModeToggle = document.getElementById('darkModeToggle');
const idCardModal = document.getElementById('idCardModal');
const idCardElement = document.getElementById('idCardElement');
const searchBarContainer = document.getElementById('searchBarContainer');
const userAvatar = document.getElementById('userAvatar');

const profilePreview = document.getElementById('profilePreview');
const profilePlaceholder = document.getElementById('profilePlaceholder');
let currentImageBase64 = null;

const studentList = document.getElementById('studentList');
const studentForm = document.getElementById('studentForm');
const studentModal = document.getElementById('studentModal');
const modalTitle = document.getElementById('modalTitle');
const searchInput = document.getElementById('searchInput');
const studentCountText = document.getElementById('studentCount');
const toast = document.getElementById('toast');
const emptyState = document.getElementById('emptyState');

// Media DOM Elements
const mediaGrid = document.getElementById('mediaGrid');
const dropzone = document.getElementById('dropzone');
const mediaUploadInput = document.getElementById('mediaUploadInput');
const uploadProgressContainer = document.getElementById('uploadProgressContainer');
const uploadProgressBar = document.getElementById('uploadProgressBar');
const uploadStatusText = document.getElementById('uploadStatus');
const btnDeleteSelected = document.getElementById('btnDeleteSelected');
const selectedCountText = document.getElementById('selectedCount');

const mediaPickerModal = document.getElementById('mediaPickerModal');
const pickerMediaGrid = document.getElementById('pickerMediaGrid');
const btnSelectMedia = document.getElementById('btnSelectMedia');
let pickerCallback = null;
let selectedPickerAsset = null;

// Initial Load
document.addEventListener('DOMContentLoaded', () => {
    loadSettings();
    
    // Login Listener
    loginForm.addEventListener('submit', handleLogin);

    // Logout Listeners
    document.getElementById('btnLogout').addEventListener('click', handleLogout);
    document.getElementById('btnStudentLogout').addEventListener('click', handleLogout);

    // Navigation Listeners
    document.getElementById('btnNavOverview').addEventListener('click', (e) => { e.preventDefault(); showView('Overview'); });
    document.getElementById('btnNavDashboard').addEventListener('click', (e) => { e.preventDefault(); showView('Admin'); });
    document.getElementById('btnNavMedia').addEventListener('click', (e) => { e.preventDefault(); showView('Media'); });
    document.getElementById('btnNavSettings').addEventListener('click', (e) => { e.preventDefault(); showView('Settings'); });
    document.getElementById('btnNavProfile').addEventListener('click', (e) => { e.preventDefault(); showView('Student'); });
    document.getElementById('btnNavStudentSettings').addEventListener('click', (e) => { e.preventDefault(); showView('Settings'); });

    // Dark Mode Toggle
    darkModeToggle.addEventListener('change', (e) => setDarkMode(e.target.checked));

    // Export Listeners
    document.getElementById('btnExportCSV').addEventListener('click', () => window.open(`${API_BASE}/export/csv`));
    document.getElementById('btnExportPDF').addEventListener('click', () => window.open(`${API_BASE}/export/pdf`));

    // ID Card Listener
    document.getElementById('btnViewMyIdCard').addEventListener('click', () => openIdCard(currentUser));
    document.getElementById('closeIdCard').addEventListener('click', () => idCardModal.style.display = 'none');
    document.getElementById('btnPrintId').addEventListener('click', () => window.print());

    // CRUD Listeners
    document.getElementById('btnOpenAddModal').addEventListener('click', () => openModal());
    document.getElementById('btnOpenAddModalNav').addEventListener('click', (e) => { e.preventDefault(); openModal(); });
    document.querySelectorAll('.close').forEach(c => c.addEventListener('click', closeModal));
    document.getElementById('btnCancel').addEventListener('click', closeModal);
    studentForm.addEventListener('submit', handleFormSubmit);
    searchInput.addEventListener('input', handleSearch);
    
    window.addEventListener('click', (e) => { if (e.target === studentModal) closeModal(); });

    // Profile Image Logic (via Media Picker)
    profilePreview.parentElement.addEventListener('click', () => {
        openMediaPicker((asset) => {
            currentImageBase64 = asset.webp_url || asset.url;
            profilePreview.src = `http://localhost:5000${currentImageBase64}`;
            profilePreview.style.display = 'block';
            profilePlaceholder.style.display = 'none';
        });
    });

    // Media Library Logic
    dropzone.addEventListener('click', () => mediaUploadInput.click());
    mediaUploadInput.addEventListener('change', (e) => uploadFiles(e.target.files));
    dropzone.addEventListener('dragover', (e) => { e.preventDefault(); dropzone.classList.add('dragover'); });
    dropzone.addEventListener('dragleave', () => dropzone.classList.remove('dragover'));
    dropzone.addEventListener('drop', (e) => {
        e.preventDefault();
        dropzone.classList.remove('dragover');
        uploadFiles(e.dataTransfer.files);
    });

    document.getElementById('btnDeleteSelected').addEventListener('click', handleBulkDelete);
    document.getElementById('mediaSearchInput').addEventListener('input', (e) => renderMediaGrid(e.target.value));
    
    document.querySelectorAll('.filter-btn').forEach(btn => {
        btn.addEventListener('click', () => {
            document.querySelectorAll('.filter-btn').forEach(b => b.classList.remove('active'));
            btn.classList.add('active');
            renderMediaGrid(document.getElementById('mediaSearchInput').value, btn.dataset.type);
        });
    });

    // Picker Listeners
    document.getElementById('closeMediaPicker').addEventListener('click', () => mediaPickerModal.style.display = 'none');
    document.getElementById('btnCancelPicker').addEventListener('click', () => mediaPickerModal.style.display = 'none');
    document.getElementById('btnSelectMedia').addEventListener('click', () => {
        if (selectedPickerAsset && pickerCallback) {
            pickerCallback(selectedPickerAsset);
            mediaPickerModal.style.display = 'none';
        }
    });
});

// Data Loading
async function loadStudents() {
    try {
        const response = await fetch(`${API_BASE}/students`);
        students = await response.json();
    } catch (e) {
        showToast('Error loading students');
    }
}

function loadSettings() {
    const isDark = localStorage.getItem('dark_mode') === 'true';
    setDarkMode(isDark);
}

// Login Logic
async function handleLogin(e) {
    e.preventDefault();
    const identifier = document.getElementById('loginIdentifier').value.trim();
    const role = document.getElementById('loginRole').value;

    await loadStudents();

    if (role === 'Admin') {
        currentUser = { name: 'Administrator', role: 'Admin' };
        showView('Overview');
    } else {
        const student = students.find(s => s.rollNo === identifier || s.email === identifier);
        if (student) {
            currentUser = { ...student, role: 'Student' };
            showView('Student');
        } else {
            alert('Student record not found!');
        }
    }
}

function handleLogout() {
    currentUser = null;
    loginScreen.style.display = 'flex';
    appInterface.style.display = 'none';
}

function setDarkMode(enabled) {
    if (enabled) document.body.classList.add('dark-mode');
    else document.body.classList.remove('dark-mode');
    localStorage.setItem('dark_mode', enabled);
    darkModeToggle.checked = enabled;
}

function showView(view) {
    loginScreen.style.display = 'none';
    appInterface.style.display = 'flex';
    document.querySelectorAll('nav a').forEach(a => a.classList.remove('active'));

    const views = [overviewView, adminView, studentView, settingsView, mediaView];
    views.forEach(v => v.style.display = 'none');

    if (view === 'Overview') {
        overviewView.style.display = 'block';
        searchBarContainer.style.visibility = 'hidden';
        document.getElementById('btnNavOverview').classList.add('active');
        renderOverview();
    } else if (view === 'Admin') {
        adminView.style.display = 'block';
        searchBarContainer.style.visibility = 'visible';
        document.getElementById('btnNavDashboard').classList.add('active');
        loadStudents().then(() => renderStudents());
    } else if (view === 'Media') {
        mediaView.style.display = 'block';
        searchBarContainer.style.visibility = 'hidden';
        document.getElementById('btnNavMedia').classList.add('active');
        loadMedia();
    } else if (view === 'Student') {
        studentView.style.display = 'block';
        searchBarContainer.style.visibility = 'hidden';
        document.getElementById('btnNavProfile').classList.add('active');
        renderProfile();
    } else if (view === 'Settings') {
        settingsView.style.display = 'block';
        searchBarContainer.style.visibility = 'hidden';
        document.getElementById('btnNavSettings').classList.add('active');
    }
    
    if (currentUser) {
        userAvatar.innerText = currentUser.name.charAt(0);
    }
}

// Overview Rendering
async function renderOverview() {
    try {
        const [summary, activity, allStudents] = await Promise.all([
            fetch(`${API_BASE}/analytics/summary`).then(r => r.json()),
            fetch(`${API_BASE}/analytics/recent-activity`).then(r => r.json()),
            fetch(`${API_BASE}/students`).then(r => r.json())
        ]);

        document.getElementById('statTotalStudents').innerText = summary.totalStudents;
        document.getElementById('statActiveStudents').innerText = summary.active;
        document.getElementById('statInactiveStudents').innerText = summary.inactive;
        document.getElementById('statTotalDepts').innerText = summary.totalDepartments;

        renderActivityFeed(activity);
        renderCharts(allStudents);
    } catch (e) {
        showToast('Error loading dashboard data');
    }
}

function renderActivityFeed(activities) {
    const list = document.getElementById('activityList');
    list.innerHTML = '';
    activities.forEach(a => {
        const time = new Date(a.updated_at).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
        const div = document.createElement('div');
        div.className = 'activity-item';
        div.innerHTML = `
            <div class="activity-avatar">${a.name.charAt(0)}</div>
            <div class="activity-details">
                <h4>${a.name}</h4>
                <p>${a.rollNo} • ${a.department}</p>
            </div>
            <div class="activity-time">${time}</div>
        `;
        list.appendChild(div);
    });
}

function renderCharts(studentData) {
    const ctx = document.getElementById('overviewDeptChart').getContext('2d');
    const counts = {};
    studentData.forEach(s => {
        const dept = s.department || 'Unknown';
        counts[dept] = (counts[dept] || 0) + 1;
    });

    if (overviewChart) overviewChart.destroy();
    overviewChart = new Chart(ctx, {
        type: 'doughnut',
        data: {
            labels: Object.keys(counts),
            datasets: [{
                data: Object.values(counts),
                backgroundColor: ['#4361ee', '#4cc9f0', '#3f37c9', '#4895ef', '#7209b7', '#f72585'],
                borderWidth: 0
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: { legend: { position: 'right' } }
        }
    });
}

// Student Management Logic
function renderStudents(filterText = '') {
    const filtered = students.filter(s => 
        s.name.toLowerCase().includes(filterText.toLowerCase()) || 
        s.rollNo.toLowerCase().includes(filterText.toLowerCase())
    );

    studentList.innerHTML = '';
    if (filtered.length === 0) {
        studentList.appendChild(emptyState);
        emptyState.style.display = 'block';
    } else {
        emptyState.style.display = 'none';
        filtered.forEach(student => {
            const card = createStudentCard(student);
            studentList.appendChild(card);
        });
    }
    studentCountText.innerText = `Total Students: ${students.length}`;
}

function createStudentCard(student) {
    const div = document.createElement('div');
    div.className = 'student-card';
    const avatar = student.imageUri ? `<img src="http://localhost:5000${student.imageUri}" style="width:100%; height:100%; object-fit:cover; border-radius:12px;">` : '👤';
    
    div.innerHTML = `
        <div class="card-header">
            <div class="card-avatar">${avatar}</div>
            <div class="card-title">
                <h3>${student.name}</h3>
                <span class="roll-badge">${student.rollNo}</span>
                <span class="status-badge ${student.status === 'Active' ? 'status-active' : 'status-unused'}" style="margin-left: 10px">${student.status}</span>
            </div>
        </div>
        <div class="card-body">
            <div class="info-item"><i class="fas fa-building"></i> ${student.department}</div>
            <div class="info-item"><i class="fas fa-envelope"></i> ${student.email}</div>
        </div>
        <div class="card-actions">
            <button class="btn-icon btn-edit" onclick="editStudent(${student.id})"><i class="fas fa-edit"></i> Edit</button>
            <button class="btn-icon btn-delete" onclick="deleteStudent(${student.id})"><i class="fas fa-trash"></i> Delete</button>
        </div>
    `;
    return div;
}

// CRUD Actions
async function handleFormSubmit(e) {
    e.preventDefault();
    const id = document.getElementById('studentId').value;
    const studentData = {
        name: document.getElementById('name').value.trim(),
        rollNo: document.getElementById('rollNo').value.trim(),
        course: document.getElementById('course').value.trim(),
        department: document.getElementById('department').value.trim(),
        contact: document.getElementById('contact').value.trim(),
        email: document.getElementById('email').value.trim(),
        status: document.getElementById('status').value,
        imageUri: currentImageBase64
    };

    try {
        const method = id ? 'PUT' : 'POST';
        const url = id ? `${API_BASE}/students/${id}` : `${API_BASE}/students`;
        
        const response = await fetch(url, {
            method,
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(studentData)
        });

        if (response.ok) {
            showToast(id ? 'Record updated!' : 'Student added!');
            closeModal();
            loadStudents().then(() => {
                if (adminView.style.display === 'block') renderStudents();
                else renderOverview();
            });
        }
    } catch (e) {
        showToast('Error saving record');
    }
}

async function deleteStudent(id) {
    if (!confirm('Delete this record?')) return;
    try {
        const response = await fetch(`${API_BASE}/students/${id}`, { method: 'DELETE' });
        if (response.ok) {
            showToast('Record deleted');
            loadStudents().then(() => renderStudents());
        }
    } catch (e) {
        showToast('Error deleting record');
    }
}

function openModal(student = null) {
    studentForm.reset();
    currentImageBase64 = null;
    profilePreview.style.display = 'none';
    profilePlaceholder.style.display = 'block';

    if (student) {
        modalTitle.innerText = 'Edit Student';
        document.getElementById('studentId').value = student.id;
        document.getElementById('name').value = student.name;
        document.getElementById('rollNo').value = student.rollNo;
        document.getElementById('course').value = student.course;
        document.getElementById('department').value = student.department;
        document.getElementById('contact').value = student.contact;
        document.getElementById('email').value = student.email;
        document.getElementById('status').value = student.status || 'Active';
        if (student.imageUri) {
            currentImageBase64 = student.imageUri;
            profilePreview.src = `http://localhost:5000${student.imageUri}`;
            profilePreview.style.display = 'block';
            profilePlaceholder.style.display = 'none';
        }
    } else {
        modalTitle.innerText = 'Add Student';
        document.getElementById('studentId').value = '';
    }
    studentModal.style.display = 'block';
}

function editStudent(id) {
    const student = students.find(s => s.id === id);
    openModal(student);
}

function closeModal() { studentModal.style.display = 'none'; }
function handleSearch(e) { renderStudents(e.target.value); }

// Toast & Profile
function showToast(msg) {
    toast.innerText = msg;
    toast.classList.add('show');
    setTimeout(() => toast.classList.remove('show'), 3000);
}

function renderProfile() {
    const avatar = currentUser.imageUri ? `<img src="http://localhost:5000${currentUser.imageUri}" style="width:100%; height:100%; object-fit:cover; border-radius:24px;">` : '👤';
    profileDetails.innerHTML = `
        <div class="profile-header">
            <div class="profile-avatar">${avatar}</div>
            <h2>${currentUser.name}</h2>
            <span class="roll-badge">${currentUser.rollNo}</span>
        </div>
        <div class="profile-info-grid">
            <div class="profile-info-item"><label>Dept</label><span>${currentUser.department}</span></div>
            <div class="profile-info-item"><label>Email</label><span>${currentUser.email}</span></div>
            <div class="profile-info-item"><label>Status</label><span class="status-badge ${currentUser.status === 'Active' ? 'status-active' : 'status-unused'}">${currentUser.status}</span></div>
        </div>
    `;
}

// --- Media & Picker ---
async function loadMedia() {
    try {
        const response = await fetch(`${API_BASE}/media`);
        mediaAssets = await response.json();
        renderMediaGrid();
    } catch (e) { showToast('Error loading media'); }
}

function renderMediaGrid(search = '', type = 'all') {
    const filtered = mediaAssets.filter(a => a.filename.toLowerCase().includes(search.toLowerCase()) && (type === 'all' || a.type === type));
    mediaGrid.innerHTML = '';
    filtered.forEach(a => mediaGrid.appendChild(createMediaItem(a)));
    const count = selectedMediaIds.size;
    btnDeleteSelected.style.display = count > 0 ? 'flex' : 'none';
    selectedCountText.innerText = count;
}

function createMediaItem(asset) {
    const div = document.createElement('div');
    div.className = `media-item ${selectedMediaIds.has(asset.id) ? 'selected' : ''}`;
    const preview = asset.type === 'image' ? `<img src="http://localhost:5000${asset.thumb_url || asset.url}">` : `<i class="fas ${asset.type === 'video' ? 'fa-video' : 'fa-file-pdf'}"></i>`;
    div.innerHTML = `<div class="media-select-overlay"><i class="fas fa-check"></i></div><div class="media-preview">${preview}</div><div class="media-info"><h4>${asset.filename}</h4></div>`;
    div.onclick = () => {
        if (selectedMediaIds.has(asset.id)) selectedMediaIds.delete(asset.id);
        else selectedMediaIds.add(asset.id);
        renderMediaGrid();
    };
    return div;
}

async function handleBulkDelete() {
    if (!confirm('Delete selected?')) return;
    await fetch(`${API_BASE}/media/bulk`, { method: 'DELETE', headers: {'Content-Type': 'application/json'}, body: JSON.stringify({ids: Array.from(selectedMediaIds)}) });
    selectedMediaIds.clear(); loadMedia();
}

function uploadFiles(files) {
    uploadProgressContainer.style.display = 'block';
    let done = 0;
    Array.from(files).forEach(f => {
        const fd = new FormData(); fd.append('file', f);
        const xhr = new XMLHttpRequest();
        xhr.open('POST', `${API_BASE}/media/upload`, true);
        xhr.upload.onprogress = (e) => {
            const p = (e.loaded/e.total)*100;
            uploadProgressBar.style.width = `${p}%`;
            uploadStatusText.innerText = `Uploading... ${Math.round(p)}%`;
        };
        xhr.onload = () => { if (++done === files.length) { uploadProgressContainer.style.display='none'; loadMedia(); } };
        xhr.send(fd);
    });
}

function openMediaPicker(cb) {
    pickerCallback = cb; selectedPickerAsset = null; btnSelectMedia.disabled = true;
    mediaPickerModal.style.display = 'block';
    fetch(`${API_BASE}/media`).then(r => r.json()).then(assets => {
        pickerMediaGrid.innerHTML = '';
        assets.filter(a => a.type === 'image').forEach(a => {
            const div = document.createElement('div');
            div.className = 'media-item';
            div.innerHTML = `<div class="media-preview"><img src="http://localhost:5000${a.thumb_url || a.url}"></div><div class="media-info"><h4>${a.filename}</h4></div>`;
            div.onclick = () => {
                document.querySelectorAll('#pickerMediaGrid .media-item').forEach(i => i.classList.remove('selected'));
                div.classList.add('selected'); selectedPickerAsset = a; btnSelectMedia.disabled = false;
            };
            pickerMediaGrid.appendChild(div);
        });
    });
}
