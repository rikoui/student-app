// ========== 全局状态 ==========
let currentStudentId = null;
let currentStudentScore = 0;
let detailHasMore = true;
let detailStudentId = null;
let scoreTabStudents = []; // 加减分页面的学生列表
let scoreReasons = []; // 加减分原因列表
let trendChart = null; // 趋势图实例
let pickerRolling = false; // 点名器滚动状态
let pickerStudents = []; // 点名器学生列表

const API = '/api';

// ========== 初始化 ==========
document.addEventListener('DOMContentLoaded', () => {
    loadClassNames();
    loadRanking();
    bindSearchEvents();
    loadScoreReasons();
    checkLoginStatus();
});

// ========== Tab 切换 ==========
function switchTab(tabId, el) {
    document.querySelectorAll('.tab-content').forEach(t => t.classList.remove('active'));
    document.querySelectorAll('.tab-item').forEach(t => t.classList.remove('active'));
    document.getElementById(tabId).classList.add('active');
    el.classList.add('active');
    if (tabId === 'tabRanking') loadRanking();
    if (tabId === 'tabScore') loadScoreTabStudents();
    if (tabId === 'tabManage') { loadManageList(); loadScoreReasons(); }
}

// ========== 班级下拉框 ==========
async function loadClassNames() {
    try {
        const res = await fetch(`${API}/student/classes`);
        const result = await res.json();
        if (result.code === 200 && result.data) {
            // 排名页班级下拉框
            const rankingSelect = document.getElementById('rankingClassSelect');
            rankingSelect.innerHTML = '<option value="">全部班级</option>';
            // 加减分页班级下拉框
            const scoreSelect = document.getElementById('scoreClassSelect');
            scoreSelect.innerHTML = '<option value="">全部班级</option>';
            // 管理页添加学生班级下拉框
            const addClassSelect = document.getElementById('addClass');
            addClassSelect.innerHTML = '<option value="">请选择班级</option>';
            // 管理页班级下拉框
            const manageSelect = document.getElementById('manageClassSelect');
            manageSelect.innerHTML = '<option value="">全部班级</option>';
            // 点名器班级下拉框
            const pickerClassSelect = document.getElementById('pickerClassSelect');
            pickerClassSelect.innerHTML = '<option value="">全部班级</option>';
            result.data.forEach(cls => {
                const rOption = document.createElement('option');
                rOption.value = cls; rOption.textContent = cls;
                rankingSelect.appendChild(rOption);

                const sOption = document.createElement('option');
                sOption.value = cls; sOption.textContent = cls;
                scoreSelect.appendChild(sOption);

                const mOption = document.createElement('option');
                mOption.value = cls; mOption.textContent = cls;
                manageSelect.appendChild(mOption);

                const aOption = document.createElement('option');
                aOption.value = cls; aOption.textContent = cls;
                addClassSelect.appendChild(aOption);

                const pOption = document.createElement('option');
                pOption.value = cls; pOption.textContent = cls;
                pickerClassSelect.appendChild(pOption);
            });
        }
    } catch (e) {
        console.error('加载班级列表失败', e);
    }
}

// ========== 加减分学生列表 ==========
async function loadScoreTabStudents() {
    const className = document.getElementById('scoreClassSelect').value;
    const url = className
        ? `${API}/student/ranking?className=${encodeURIComponent(className)}`
        : `${API}/student/ranking`;
    try {
        const res = await fetch(url);
        const result = await res.json();
        if (result.code === 200 && result.data) {
            scoreTabStudents = result.data.map(s => ({
                id: s.id, name: s.name, avatar: s.avatar, className: s.className, totalScore: s.totalScore
            }));
            renderScoreTabStudents(scoreTabStudents);
        }
    } catch (e) {
        console.error('加载学生列表失败', e);
    }
}

function renderScoreTabStudents(list) {
    const container = document.getElementById('scoreStudentList');
    if (!list || list.length === 0) {
        container.innerHTML = '<div class="empty-state"><div class="icon">&#128203;</div><p>暂无学生数据</p></div>';
        return;
    }
    container.innerHTML = list.map(s => {
        const avatarHtml = s.avatar
            ? `<img src="${s.avatar}" class="score-avatar" onerror="this.className='score-avatar-default';this.src='';this.textContent='${s.name.charAt(0)}'">`
            : `<span class="score-avatar-default">${s.name.charAt(0)}</span>`;
        return `<div class="score-student-card" onclick="openScoreModal(${s.id}, '${escapeHtml(s.name)}', ${s.totalScore})">
            <div class="score-avatar-wrap">${avatarHtml}</div>
            <div class="score-student-name">${escapeHtml(s.name)}</div>
            <div class="score-student-class">${escapeHtml(s.className || '未分班')}</div>
            <div class="score-student-score">${s.totalScore}分</div>
        </div>`;
    }).join('');
}

// ========== 排名列表 ==========
async function loadRanking() {
    const className = document.getElementById('rankingClassSelect').value;
    const url = className
        ? `${API}/student/ranking?className=${encodeURIComponent(className)}`
        : `${API}/student/ranking`;
    try {
        const res = await fetch(url);
        const result = await res.json();
        if (result.code === 200 && result.data) {
            renderRanking(result.data);
        }
    } catch (e) {
        console.error('加载排名失败', e);
    }
}

function getLevelBadge(score) {
    if (score >= 500) return { icon: '👑', name: '王者' };
    if (score >= 200) return { icon: '⭐', name: '之星' };
    if (score >= 100) return { icon: '🤩', name: '达人' };
    if (score >= 50) return { icon: '😎', name: '优秀' };
    if (score >= 0) return { icon: '😊', name: '普通' };
    return { icon: '😅', name: '学渣' };
}

function renderRanking(list) {
    const container = document.getElementById('rankingList');
    if (!list || list.length === 0) {
        container.innerHTML = '<div class="empty-state"><div class="icon">&#128203;</div><p>暂无学生数据</p></div>';
        return;
    }
    container.innerHTML = list.map((s, i) => {
        const rank = i + 1;
        let badgeClass = 'rank-normal';
        if (rank === 1) badgeClass = 'rank-1';
        else if (rank === 2) badgeClass = 'rank-2';
        else if (rank === 3) badgeClass = 'rank-3';
        const avatarHtml = s.avatar
            ? `<img src="${s.avatar}" class="rank-avatar" onerror="this.className='rank-avatar-default';this.src='';this.textContent='${s.name.charAt(0)}'">`
            : `<span class="rank-avatar-default ${badgeClass}">${s.name.charAt(0)}</span>`;
        const level = getLevelBadge(s.totalScore);
        return `<div class="rank-card" onclick="showDetail(${s.id})">
            <div class="rank-avatar-wrap">${avatarHtml}</div>
            <div class="rank-info">
                <div class="rank-name">${escapeHtml(s.name)} <span class="rank-level-badge" title="${level.name}">${level.icon}</span> <small class="rank-num">${rank}</small></div>
                <div class="rank-class">${escapeHtml(s.className || '未分班')}</div>
            </div>
            <div class="rank-score">${s.totalScore}分</div>
        </div>`;
    }).join('');
}

// ========== 搜索学生（加减分） ==========
let searchTimer = null;

function bindSearchEvents() {
    const input = document.getElementById('searchInput');
    const dropdown = document.getElementById('searchResults');

    input.addEventListener('input', () => {
        clearTimeout(searchTimer);
        const val = input.value.trim();
        if (!val) {
            dropdown.style.display = 'none';
            renderScoreTabStudents(scoreTabStudents);
            return;
        }
        // 本地过滤
        const filtered = scoreTabStudents.filter(s => s.name.includes(val));
        renderScoreTabStudents(filtered);
        dropdown.style.display = 'none';
    });

    input.addEventListener('blur', () => {
        setTimeout(() => { dropdown.style.display = 'none'; }, 200);
    });
}

async function searchStudents(name) {
    try {
        const res = await fetch(`${API}/student/search?name=${encodeURIComponent(name)}`);
        const result = await res.json();
        if (result.code === 200 && result.data) {
            renderSearchResults(result.data);
        }
    } catch (e) {
        console.error('搜索失败', e);
    }
}

function renderSearchResults(list) {
    const dropdown = document.getElementById('searchResults');
    if (!list || list.length === 0) {
        dropdown.innerHTML = '<div class="search-item"><span class="search-item-name">未找到学生</span></div>';
        dropdown.style.display = 'block';
        return;
    }
    dropdown.innerHTML = list.map(s =>
        `<div class="search-item" onclick="openScoreModal(${s.id}, '${escapeHtml(s.name)}', ${s.totalScore})">
            <span class="search-item-name">${escapeHtml(s.name)} <small style="color:#999">(${escapeHtml(s.className || '未分班')})</small></span>
            <span class="search-item-score">${s.totalScore}分</span>
        </div>`
    ).join('');
    dropdown.style.display = 'block';
}

// ========== 加减分弹窗 ==========
function openScoreModal(studentId, name, score) {
    currentStudentId = studentId;
    currentStudentScore = score;
    document.getElementById('modalStudentName').textContent = name;
    document.getElementById('modalCurrentScore').textContent = score;
    const scoreInput = document.getElementById('customScore');
    scoreInput.value = '';
    scoreInput.readOnly = false;
    scoreInput.style.background = '';
    const reasonInput = document.getElementById('scoreReason');
    reasonInput.value = '';
    reasonInput.readOnly = false;
    reasonInput.style.background = '';
    document.getElementById('scoreModal').classList.add('show');
}

// (快捷分数按钮已移除，直接使用自定义分值输入框)

function setReason(reason) {
    document.getElementById('scoreReason').value = reason;
}

async function submitScore() {
    const customVal = document.getElementById('customScore').value;
    const scoreChange = customVal ? parseInt(customVal) : 0;
    if (!scoreChange || scoreChange === 0) {
        showToast('请输入分值');
        return;
    }
    const reason = document.getElementById('scoreReason').value;
    try {
        const res = await fetch(`${API}/score/change`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({
                studentId: currentStudentId,
                scoreChange: scoreChange,
                reason: reason,
                operator: ''
            })
        });
        const result = await res.json();
        if (result.code === 200) {
            showToast(scoreChange > 0 ? `+${scoreChange} 分成功` : `${scoreChange} 分成功`);
            document.getElementById('scoreModal').classList.remove('show');
            loadRanking();
            loadScoreTabStudents();
        } else {
            showToast(result.message || '操作失败');
        }
    } catch (e) {
        showToast('网络错误');
        console.error(e);
    }
}

function closeModal(e) {
    if (e.target === document.getElementById('scoreModal')) {
        document.getElementById('scoreModal').classList.remove('show');
    }
}

// ========== 学生详情 ==========
async function showDetail(studentId) {
    detailStudentId = studentId;
    detailPageNum = 1;
    detailHasMore = true;
    try {
        const res = await fetch(`${API}/student/${studentId}`);
        const result = await res.json();
        if (result.code === 200 && result.data) {
            const s = result.data;
            document.getElementById('detailName').textContent = s.name;
            document.getElementById('detailClass').textContent = s.className || '未分班';
            document.getElementById('detailScore').textContent = s.totalScore;
            document.getElementById('detailHistory').innerHTML = '';
            document.getElementById('detailModal').classList.add('show');
            loadHistory();
            loadTrend(studentId);
            loadAchievement(studentId);
            loadAchievement(studentId);
        }
    } catch (e) {
        showToast('加载失败');
        console.error(e);
    }
}

async function loadHistory() {
    if (!detailHasMore) return;
    try {
        const res = await fetch(`${API}/score/history?studentId=${detailStudentId}&pageNum=${detailPageNum}&pageSize=20`);
        const result = await res.json();
        if (result.code === 200 && result.data) {
            const records = result.data.records || [];
            const container = document.getElementById('detailHistory');
            if (records.length === 0 && detailPageNum === 1) {
                container.innerHTML = '<div class="empty-state"><p>暂无积分记录</p></div>';
                detailHasMore = false;
                return;
            }
            records.forEach(r => {
                const cls = r.scoreChange > 0 ? 'positive' : 'negative';
                const text = r.scoreChange > 0 ? `+${r.scoreChange}` : r.scoreChange;
                const time = r.createTime ? formatTime(r.createTime) : '';
                container.innerHTML += `<div class="history-item">
                    <div class="history-score ${cls}">${text}</div>
                    <div class="history-info">
                        <div class="history-reason">${escapeHtml(r.reason || '')}</div>
                        <div class="history-meta">${time}${r.operator ? ' · ' + escapeHtml(r.operator) : ''}</div>
                    </div>
                </div>`;
            });
            detailHasMore = records.length >= 20;
            document.getElementById('loadMoreBtn').style.display = detailHasMore ? 'block' : 'none';
        }
    } catch (e) {
        console.error('加载历史记录失败', e);
    }
}

function loadMoreHistory() {
    detailPageNum++;
    loadHistory();
}

function closeDetailModal(e) {
    if (e.target === document.getElementById('detailModal')) {
        document.getElementById('detailModal').classList.remove('show');
    }
}

function closeDetail() {
    document.getElementById('detailModal').classList.remove('show');
}

// ========== 上传头像 ==========
function uploadAvatar() {
    document.getElementById('avatarFileInput').click();
}

async function doUploadAvatar() {
    const fileInput = document.getElementById('avatarFileInput');
    const file = fileInput.files[0];
    if (!file) return;
    const formData = new FormData();
    formData.append('file', file);
    formData.append('studentId', detailStudentId);
    try {
        const res = await fetch(`${API}/upload/avatar`, {
            method: 'POST',
            body: formData
        });
        const result = await res.json();
        if (result.code === 200) {
            const avatarUrl = result.data;
            await fetch(`${API}/student/avatar`, {
                method: 'PUT',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ studentId: detailStudentId, avatar: avatarUrl })
            });
            showToast('头像上传成功');
            showDetail(detailStudentId);
            loadRanking();
            loadScoreTabStudents();
        } else {
            showToast(result.message || '上传失败');
        }
    } catch (e) {
        showToast('网络错误');
        console.error(e);
    }
    fileInput.value = '';
}

// ========== 管理：添加学生 ==========
async function addSingleStudent() {
    const name = document.getElementById('addName').value.trim();
    const className = document.getElementById('addClass').value;
    if (!name) {
        showToast('请输入学生姓名');
        return;
    }
    if (!className) {
        showToast('请选择班级');
        return;
    }
    try {
        const res = await fetch(`${API}/student/add`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ name, className })
        });
        const result = await res.json();
        if (result.code === 200) {
            showToast('添加成功');
            document.getElementById('addName').value = '';
            loadClassNames();
            loadManageList();
        } else {
            showToast(result.message || '添加失败');
        }
    } catch (e) {
        showToast('网络错误');
        console.error(e);
    }
}

async function batchAddStudents() {
    const names = document.getElementById('batchNames').value.trim();
    const className = document.getElementById('batchClass').value.trim();
    if (!names) {
        showToast('请输入学生姓名');
        return;
    }
    const nameList = names.split('\n').map(n => n.trim()).filter(n => n);
    if (nameList.length === 0) {
        showToast('请输入有效的学生姓名');
        return;
    }
    try {
        const res = await fetch(`${API}/student/batch-add`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ names: nameList, className })
        });
        const result = await res.json();
        if (result.code === 200) {
            showToast(`成功添加 ${result.data} 人`);
            document.getElementById('batchNames').value = '';
            loadClassNames();
            loadManageList();
        } else {
            showToast(result.message || '添加失败');
        }
    } catch (e) {
        showToast('网络错误');
        console.error(e);
    }
}

// ========== 管理：学生列表 ==========
async function loadManageList() {
    const keyword = document.getElementById('manageSearch').value.trim();
    const className = document.getElementById('manageClassSelect').value;
    try {
        const res = await fetch(`${API}/student/search?name=${encodeURIComponent(keyword)}`);
        const result = await res.json();
        if (result.code === 200 && result.data) {
            let list = result.data;
            if (className) {
                list = list.filter(s => s.className === className);
            }
            renderManageList(list);
        }
    } catch (e) {
        console.error('加载学生列表失败', e);
    }
}

function renderManageList(list) {
    const container = document.getElementById('manageList');
    if (!list || list.length === 0) {
        container.innerHTML = '<div class="empty-state"><p>暂无学生</p></div>';
        return;
    }
    container.innerHTML = list.map(s =>
        `<div class="manage-student-item">
            <div class="manage-student-info">
                <div class="manage-student-name">${escapeHtml(s.name)}</div>
                <div class="manage-student-class">${escapeHtml(s.className || '未分班')}</div>
            </div>
            <div class="manage-student-score">${s.totalScore}分</div>
            <button class="btn-delete" onclick="deleteStudent(${s.id}, '${escapeHtml(s.name)}')">删除</button>
        </div>`
    ).join('');
}

async function deleteStudent(id, name) {
    if (!await showConfirm(`确定删除学生"${name}"？`)) return;
    try {
        const res = await fetch(`${API}/student/${id}`, { method: 'DELETE' });
        const result = await res.json();
        if (result.code === 200) {
            showToast('删除成功');
            loadManageList();
            loadClassNames();
        } else {
            showToast(result.message || '删除失败');
        }
    } catch (e) {
        showToast('网络错误');
        console.error(e);
    }
}

// ========== 原因管理 ==========

async function loadScoreReasons() {
    try {
        const res = await fetch(`${API}/reason/list`);
        const result = await res.json();
        if (result.code === 200 && result.data) {
            scoreReasons = result.data;
            renderReasonList();
            renderReasonPresets();
        }
    } catch (e) {
        console.error('加载原因列表失败', e);
    }
}

function renderReasonList() {
    const container = document.getElementById('reasonList');
    if (!container) return;
    if (!scoreReasons || scoreReasons.length === 0) {
        container.innerHTML = '<div class="empty-state"><p>暂无原因，请添加</p></div>';
        return;
    }
    container.innerHTML = scoreReasons.map(r => {
        const typeLabel = r.reasonType === 1 ? '<span class="reason-type-positive">加分</span>' : '<span class="reason-type-negative">减分</span>';
        const scoreText = r.scoreValue > 0 ? `+${r.scoreValue}` : r.scoreValue;
        return `<div class="reason-item">
            <div class="reason-item-info">
                <span class="reason-item-text">${escapeHtml(r.reasonText)}</span>
                ${typeLabel}
                <span class="reason-item-score">${scoreText}分</span>
            </div>
            <div class="reason-item-actions">
                <button class="btn-edit-reason" onclick="editReason(${r.id})">编辑</button>
                <button class="btn-delete-reason" onclick="deleteReason(${r.id})">删除</button>
            </div>
        </div>`;
    }).join('');
}

function renderReasonPresets() {
    const container = document.getElementById('reasonPresets');
    if (!container) return;
    container.innerHTML = scoreReasons.map(r => {
        const cls = r.scoreValue > 0 ? 'btn-reason-positive' : 'btn-reason-negative';
        const scoreText = r.scoreValue > 0 ? `+${r.scoreValue}` : r.scoreValue;
        return `<button onclick="selectReason(${r.scoreValue}, '${escapeHtml(r.reasonText)}')" class="${cls}">${escapeHtml(r.reasonText)} (${scoreText})</button>`;
    }).join('');
}

function openAddReasonModal() {
    document.getElementById('reasonModalTitle').textContent = '添加原因';
    document.getElementById('reasonEditId').value = '';
    document.getElementById('reasonText').value = '';
    document.getElementById('reasonType').value = '1';
    document.getElementById('reasonScore').value = '';
    document.getElementById('reasonSort').value = '';
    document.getElementById('reasonModal').classList.add('show');
}

function editReason(id) {
    const r = scoreReasons.find(item => item.id === id);
    if (!r) return;
    document.getElementById('reasonModalTitle').textContent = '编辑原因';
    document.getElementById('reasonEditId').value = r.id;
    document.getElementById('reasonText').value = r.reasonText;
    document.getElementById('reasonType').value = r.reasonType;
    document.getElementById('reasonScore').value = r.scoreValue;
    document.getElementById('reasonSort').value = r.sortOrder || '';
    document.getElementById('reasonModal').classList.add('show');
}

async function saveReason() {
    const text = document.getElementById('reasonText').value.trim();
    const reasonType = parseInt(document.getElementById('reasonType').value);
    const scoreValue = parseInt(document.getElementById('reasonScore').value) || 0;
    const sortOrder = parseInt(document.getElementById('reasonSort').value) || 0;
    const editId = document.getElementById('reasonEditId').value;

    if (!text) {
        showToast('请输入原因文本');
        return;
    }
    if (scoreValue === 0) {
        showToast('请设置分值');
        return;
    }

    // 减分类型自动转为负数
    const finalScore = reasonType === 2 && scoreValue > 0 ? -scoreValue : scoreValue;

    const body = { reasonText: text, reasonType, scoreValue: finalScore, sortOrder };
    const url = editId ? `${API}/reason/${editId}` : `${API}/reason/add`;
    const method = editId ? 'PUT' : 'POST';

    try {
        const res = await fetch(url, {
            method,
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(body)
        });
        const result = await res.json();
        if (result.code === 200) {
            showToast(editId ? '修改成功' : '添加成功');
            document.getElementById('reasonModal').classList.remove('show');
            loadScoreReasons();
        } else {
            showToast(result.message || '操作失败');
        }
    } catch (e) {
        showToast('网络错误');
        console.error(e);
    }
}

async function deleteReason(id) {
    if (!await showConfirm('确定删除此原因？')) return;
    try {
        const res = await fetch(`${API}/reason/${id}`, { method: 'DELETE' });
        const result = await res.json();
        if (result.code === 200) {
            showToast('删除成功');
            loadScoreReasons();
        } else {
            showToast(result.message || '删除失败');
        }
    } catch (e) {
        showToast('网络错误');
        console.error(e);
    }
}

function closeReasonModal(e) {
    if (e.target === document.getElementById('reasonModal')) {
        document.getElementById('reasonModal').classList.remove('show');
    }
}

// 加减分弹窗中选择原因
function selectReason(scoreValue, reasonText) {
    const scoreInput = document.getElementById('customScore');
    scoreInput.value = scoreValue;
    scoreInput.readOnly = true;
    scoreInput.style.background = '#f5f5f5';
    const reasonInput = document.getElementById('scoreReason');
    reasonInput.value = reasonText;
    reasonInput.readOnly = true;
    reasonInput.style.background = '#f5f5f5';
    document.querySelectorAll('.reason-presets button').forEach(btn => {
        btn.style.outline = 'none';
    });
    event.target.style.outline = '2px solid #333';
    event.target.style.outlineOffset = '2px';
}

// ========== 积分趋势图 ==========
async function loadTrend(studentId) {
    try {
        const res = await fetch(`${API}/score/trend?studentId=${studentId}&days=30`);
        const result = await res.json();
        if (result.code === 200 && result.data) {
            renderTrend(result.data);
        }
    } catch (e) {
        console.error('加载趋势图失败', e);
    }
}

function renderTrend(data) {
    const canvas = document.getElementById('trendChart');
    if (!canvas) return;
    if (trendChart) {
        trendChart.destroy();
    }
    const dates = data.map(d => d.date.slice(5)); // MM-dd
    const cumulative = data.map(d => d.cumulative);
    trendChart = new Chart(canvas, {
        type: 'line',
        data: {
            labels: dates,
            datasets: [{
                label: '累计积分',
                data: cumulative,
                borderColor: '#667eea',
                backgroundColor: 'rgba(102,126,234,0.1)',
                fill: true,
                tension: 0.3,
                pointRadius: 3,
                pointHoverRadius: 6
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: {
                legend: { display: false },
                tooltip: {
                    callbacks: {
                        label: ctx => `累计 ${ctx.parsed.y} 分`
                    }
                }
            },
            scales: {
                y: {
                    beginAtZero: false,
                    grid: { color: '#f0f0f0' }
                },
                x: {
                    grid: { display: false },
                    ticks: { maxRotation: 45, minRotation: 0, maxTicksLimit: 10 }
                }
            }
        }
    });
}

// ========== 随机点名器 ==========
function openRandomPicker() {
    document.getElementById('pickerName').textContent = '?';
    document.getElementById('pickerName').className = 'picker-name';
    document.getElementById('pickerClass').textContent = '';
    document.getElementById('pickerAvatarDefault').textContent = '?';
    document.getElementById('pickerAvatarDefault').style.display = 'flex';
    document.getElementById('pickerAvatarImg').style.display = 'none';
    document.getElementById('pickerBtn').textContent = '开始点名';
    document.getElementById('pickerBtn').disabled = false;
    document.getElementById('randomPickerModal').classList.add('show');
    loadPickerStudents();
}

async function loadPickerStudents() {
    const className = document.getElementById('pickerClassSelect').value;
    const url = className
        ? `${API}/student/ranking?className=${encodeURIComponent(className)}`
        : `${API}/student/ranking`;
    try {
        const res = await fetch(url);
        const result = await res.json();
        if (result.code === 200 && result.data) {
            pickerStudents = result.data.map(s => ({
                id: s.id, name: s.name, avatar: s.avatar, className: s.className, totalScore: s.totalScore
            }));
        }
    } catch (e) {
        console.error('加载点名学生失败', e);
    }
}

function doRandomPick() {
    const btn = document.getElementById('pickerBtn');
    const nameEl = document.getElementById('pickerName');
    const classEl = document.getElementById('pickerClass');
    const avatarDefault = document.getElementById('pickerAvatarDefault');
    const avatarImg = document.getElementById('pickerAvatarImg');

    if (pickerStudents.length === 0) {
        showToast('没有可点名的学生');
        return;
    }

    if (pickerRolling) {
        pickerRolling = false;
        if (rollInterval) clearInterval(rollInterval);
        rollInterval = null;
        btn.textContent = '开始点名';
        btn.disabled = false;
        nameEl.className = 'picker-name picked';
        // 显示选中学生的头像
        showPickerAvatar(lastPickedStudent);
    } else {
        pickerRolling = true;
        btn.textContent = '停止';
        nameEl.className = 'picker-name rolling';
        avatarDefault.style.display = 'flex';
        avatarDefault.textContent = '...';
        avatarImg.style.display = 'none';
        startRolling();
    }
}

let lastPickedStudent = null;

function showPickerAvatar(student) {
    if (!student) return;
    const avatarDefault = document.getElementById('pickerAvatarDefault');
    const avatarImg = document.getElementById('pickerAvatarImg');
    if (student.avatar) {
        avatarImg.src = student.avatar;
        avatarImg.style.display = 'block';
        avatarImg.className = 'picker-avatar-img';
        avatarDefault.style.display = 'none';
    } else {
        avatarDefault.textContent = student.name ? student.name.charAt(0) : '?';
        avatarDefault.style.display = 'flex';
        avatarImg.style.display = 'none';
    }
}

let rollInterval = null;

function startRolling() {
    if (rollInterval) clearInterval(rollInterval);
    let speed = 50;
    rollInterval = setInterval(() => {
        const s = pickerStudents[Math.floor(Math.random() * pickerStudents.length)];
        document.getElementById('pickerName').textContent = s.name;
        document.getElementById('pickerClass').textContent = s.className || '未分班';
        lastPickedStudent = s;
    }, speed);
}

function closeRandomPicker(e) {
    if (e.target === document.getElementById('randomPickerModal')) {
        if (rollInterval) clearInterval(rollInterval);
        pickerRolling = false;
        document.getElementById('randomPickerModal').classList.remove('show');
    }
}

// ========== 确认弹窗 ==========
let confirmResolve = null;

function showConfirm(msg) {
    return new Promise(resolve => {
        confirmResolve = resolve;
        document.getElementById('confirmMessage').textContent = msg;
        document.getElementById('confirmModal').classList.add('show');
    });
}

function confirmAction(result) {
    document.getElementById('confirmModal').classList.remove('show');
    if (confirmResolve) {
        confirmResolve(result);
        confirmResolve = null;
    }
}

function closeConfirmModal(e) {
    if (e.target === document.getElementById('confirmModal')) {
        confirmAction(false);
    }
}

// ========== 工具函数 ==========
function showToast(msg) {
    let toast = document.querySelector('.toast');
    if (!toast) {
        toast = document.createElement('div');
        toast.className = 'toast';
        document.body.appendChild(toast);
    }
    toast.textContent = msg;
    toast.style.display = 'block';
    setTimeout(() => { toast.style.display = 'none'; }, 2000);
}

function escapeHtml(str) {
    if (!str) return '';
    const div = document.createElement('div');
    div.textContent = str;
    return div.innerHTML;
}

function formatTime(datetime) {
    if (!datetime) return '';
    const d = new Date(datetime);
    const pad = n => String(n).padStart(2, '0');
    return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}`;
}

// ========== 成就徽章 ==========
async function loadAchievement(studentId) {
    try {
        const res = await fetch(`${API}/student/${studentId}/achievement`);
        const result = await res.json();
        if (result.code === 200 && result.data) {
            renderAchievement(result.data);
        }
    } catch (e) {
        console.error('加载成就失败', e);
    }
}

function renderAchievement(data) {
    document.getElementById('detailLevelIcon').textContent = data.levelIcon;
    document.getElementById('detailLevelName').textContent = data.levelName;

    const progressText = document.getElementById('detailLevelProgress');
    const progressBar = document.getElementById('detailLevelProgressBar');
    if (data.nextLevelName && data.nextLevelScore) {
        progressText.textContent = `距${data.nextLevelName}还差 ${data.nextLevelScore - data.totalScore} 分`;
        progressBar.style.width = (data.levelProgress || 0) + '%';
    } else {
        progressText.textContent = '已达最高等级！';
        progressBar.style.width = '100%';
    }

    document.getElementById('detailAchievedCount').textContent = data.achievedCount;
    document.getElementById('detailTotalCount').textContent = data.totalCount;

    const grid = document.getElementById('detailBadgeGrid');
    grid.innerHTML = data.badges.map(badge => {
        const cls = badge.achieved ? 'achieved' : 'not-achieved';
        const clickAttr = badge.achieved
            ? ''
            : `onclick="showBadgeHint('${escapeHtml(badge.badgeName)}', '${escapeHtml(badge.badgeDesc)}', ${badge.currentValue}, ${badge.targetValue})"`;
        return `<div class="badge-item ${cls}" ${clickAttr}>
            <span class="badge-icon">${badge.badgeIcon}</span>
            <span class="badge-name">${badge.badgeName}</span>
        </div>`;
    }).join('');
}

function showBadgeHint(name, desc, current, target) {
    let tip = document.querySelector('.badge-tooltip');
    if (!tip) {
        tip = document.createElement('div');
        tip.className = 'badge-tooltip';
        document.body.appendChild(tip);
    }
    tip.innerHTML = `<strong>${name}</strong><br>${desc}<br>当前: ${current} / ${target}`;
    tip.style.display = 'block';
    setTimeout(() => { tip.style.display = 'none'; }, 2000);
}

// ========== Excel 导入学生数据 ==========
/**
 * 处理 Excel 文件上传导入
 */
async function doImportStudents() {
    const fileInput = document.getElementById('excelFileInput');
    const file = fileInput.files[0];
    if (!file) {
        showToast('请选择 Excel 文件');
        return;
    }
    const fileInfo = document.getElementById('uploadFileInfo');
    const uploadResult = document.getElementById('uploadResult');
    fileInfo.style.display = 'none';
    uploadResult.style.display = 'none';

    const formData = new FormData();
    formData.append('file', file);

    try {
        const res = await fetch(`${API}/upload/students/import`, {
            method: 'POST',
            body: formData
        });
        const result = await res.json();
        if (result.code === 200 && result.data) {
            const data = result.data;
            fileInfo.style.display = 'block';
            fileInfo.innerHTML = `文件: ${escapeHtml(data.attachmentFileName || file.name)}<br>大小: ${escapeHtml(data.attachmentFileSize || '?')} 字节`;

            uploadResult.style.display = 'block';
            let html = `<div class="import-summary">`;
            html += `<span class="import-success">成功: ${data.successCount} 人</span>`;
            if (data.failureCount > 0) {
                html += `<span class="import-failure">失败: ${data.failureCount} 人</span>`;
            }
            html += `<span class="import-duration">耗时: ${escapeHtml(data.duration || '?')}</span>`;
            html += `</div>`;

            if (data.errors && data.errors.length > 0) {
                html += '<div class="import-errors">';
                data.errors.forEach(err => {
                    html += `<div class="import-error-item">第${err.rowIndex}行: ${escapeHtml(err.errorMessage)} [${escapeHtml(err.rowData || '')}]</div>`;
                });
                html += '</div>';
            }
            uploadResult.innerHTML = html;
            showToast('导入完成');
            loadRanking();
            loadClassNames();
        } else {
            showToast(result.message || '导入失败');
        }
    } catch (e) {
        showToast('网络错误');
        console.error(e);
    }
    fileInput.value = '';
}


// ========== 成就徽章 ==========
async function loadAchievement(studentId) {
    try {
        const res = await fetch(`${API}/student/${studentId}/achievement`);
        const result = await res.json();
        if (result.code === 200 && result.data) {
            renderAchievement(result.data);
        }
    } catch (e) {
        console.error('加载成就失败', e);
    }
}

function renderAchievement(data) {
    document.getElementById('detailLevelIcon').textContent = data.levelIcon;
    document.getElementById('detailLevelName').textContent = data.levelName;
    const progressText = document.getElementById('detailLevelProgress');
    const progressBar = document.getElementById('detailLevelProgressBar');
    if (data.nextLevelName && data.nextLevelScore) {
        progressText.textContent = `距${data.nextLevelName}还差 ${data.nextLevelScore - data.totalScore} 分`;
        progressBar.style.width = (data.levelProgress || 0) + '%';
    } else {
        progressText.textContent = '已达最高等级！';
        progressBar.style.width = '100%';
    }
    document.getElementById('detailAchievedCount').textContent = data.achievedCount;
    document.getElementById('detailTotalCount').textContent = data.totalCount;
    const grid = document.getElementById('detailBadgeGrid');
    grid.innerHTML = data.badges.map(badge => {
        const cls = badge.achieved ? 'achieved' : 'not-achieved';
        const clickAttr = badge.achieved
            ? ''
            : `onclick="showBadgeHint('${escapeHtml(badge.badgeName)}', '${escapeHtml(badge.badgeDesc)}', ${badge.currentValue}, ${badge.targetValue})"`;
        return `<div class="badge-item ${cls}" ${clickAttr}>
            <span class="badge-icon">${badge.badgeIcon}</span>
            <span class="badge-name">${badge.badgeName}</span>
        </div>`;
    }).join('');
}

function showBadgeHint(name, desc, current, target) {
    let tip = document.querySelector('.badge-tooltip');
    if (!tip) {
        tip = document.createElement('div');
        tip.className = 'badge-tooltip';
        document.body.appendChild(tip);
    }
    tip.innerHTML = `<strong>${name}</strong><br>${desc}<br>当前: ${current} / ${target}`;
    tip.style.display = 'block';
    setTimeout(() => { tip.style.display = 'none'; }, 2000);
}

// ========== Excel 导入学生数据 ==========
/**
 * 处理 Excel 文件上传导入
 */
async function doImportStudents() {
    const fileInput = document.getElementById('excelFileInput');
    const file = fileInput.files[0];
    if (!file) {
        showToast('请选择 Excel 文件');
        return;
    }
    const fileInfo = document.getElementById('uploadFileInfo');
    const uploadResult = document.getElementById('uploadResult');
    fileInfo.style.display = 'none';
    uploadResult.style.display = 'none';

    const formData = new FormData();
    formData.append('file', file);

    try {
        const res = await fetch(`${API}/upload/students/import`, {
            method: 'POST',
            body: formData
        });
        const result = await res.json();
        if (result.code === 200 && result.data) {
            const data = result.data;
            fileInfo.style.display = 'block';
            fileInfo.innerHTML = `文件: ${escapeHtml(data.attachmentFileName || file.name)}<br>大小: ${escapeHtml(data.attachmentFileSize || '?')} 字节`;

            uploadResult.style.display = 'block';
            let html = `<div class="import-summary">`;
            html += `<span class="import-success">成功: ${data.successCount} 人</span>`;
            if (data.failureCount > 0) {
                html += `<span class="import-failure">失败: ${data.failureCount} 人</span>`;
            }
            html += `<span class="import-duration">耗时: ${escapeHtml(data.duration || '?')}</span>`;
            html += `</div>`;

            if (data.errors && data.errors.length > 0) {
                html += '<div class="import-errors">';
                data.errors.forEach(err => {
                    html += `<div class="import-error-item">第${err.rowIndex}行: ${escapeHtml(err.errorMessage)} [${escapeHtml(err.rowData || '')}]</div>`;
                });
                html += '</div>';
            }
            uploadResult.innerHTML = html;
            showToast('导入完成');
            loadRanking();
            loadClassNames();
        } else {
            showToast(result.message || '导入失败');
        }
    } catch (e) {
        showToast('网络错误');
        console.error(e);
    }
    fileInput.value = '';
}

// ========== Excel 导出学生数据 ==========
/**
 * 导出学生数据为 Excel 文件
 * 传入姓名时按逗号分隔精确匹配，不传则全量导出
 */
function doExportStudents() {
    const names = document.getElementById('exportNames').value.trim();
    try {
        let url = `${API}/student/export`;
        if (names) {
            url += `?names=${encodeURIComponent(names)}`;
        }
        const a = document.createElement('a');
        a.style.display = 'none';
        a.href = url;
        document.body.appendChild(a);
        a.click();
        document.body.removeChild(a);
        showToast('正在导出...');
    } catch (e) {
        showToast('导出失败');
        console.error(e);
    }
}

// ========== 登录相关 ==========
let isLoggedIn = false;
let currentUsername = null; // 缓存当前登录用户名，用于请求头 app-id

/**
 * 检查登录状态
 */
async function checkLoginStatus() {
    try {
        const res = await fetch(`${API}/auth/check`);
        const result = await res.json();
        if (result.code === 200) {
            isLoggedIn = true;
            updateLoginUI(true);
        } else {
            isLoggedIn = false;
            updateLoginUI(false);
        }
    } catch (e) {
        console.error('检查登录状态失败', e);
        isLoggedIn = false;
        updateLoginUI(false);
    }
}

/**
 * 更新登录界面
 */
function updateLoginUI(loggedIn) {
    document.getElementById('loginStatus').textContent = loggedIn ? '已登录' : '';
    document.getElementById('loginBtn').style.display = loggedIn ? 'none' : 'inline-block';
    document.getElementById('logoutBtn').style.display = loggedIn ? 'inline-block' : 'none';
}

/**
 * 显示登录弹窗
 */
function showLoginModal() {
    document.getElementById('loginUsername').value = '';
    document.getElementById('loginPassword').value = '';
    document.getElementById('loginModal').classList.add('show');
}

/**
 * 关闭登录弹窗
 */
function closeLoginModal(e) {
    if (e.target === document.getElementById('loginModal')) {
        document.getElementById('loginModal').classList.remove('show');
    }
}

/**
 * 执行登录
 */
async function doLogin() {
    const username = document.getElementById('loginUsername').value.trim();
    const password = document.getElementById('loginPassword').value.trim();
    if (!username || !password) {
        showToast('请输入用户名和密码');
        return;
    }
    try {
        const res = await fetch(`${API}/auth/login`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ username, password })
        });
        const result = await res.json();
        if (result.code === 200) {
            isLoggedIn = true;
            updateLoginUI(true);
            document.getElementById('loginModal').classList.remove('show');
            showToast('登录成功');
            // 刷新页面数据
            loadRanking();
            loadClassNames();
        } else {
            showToast(result.message || '登录失败');
        }
    } catch (e) {
        showToast('网络错误');
        console.error(e);
    }
}

/**
 * 执行登出
 */
async function doLogout() {
    try {
        await fetch(`${API}/auth/logout`, { method: 'POST' });
        isLoggedIn = false;
        updateLoginUI(false);
        showToast('已退出登录');
        // 重新加载页面
        location.reload();
    } catch (e) {
        showToast('登出失败');
        console.error(e);
    }
}
