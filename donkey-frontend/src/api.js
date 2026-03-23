// src/api.js
const BASE = '/api/v1'

// 通用请求封装
async function request(path, options = {}) {
    const { headers, ...rest } = options

    const res = await fetch(`${BASE}${path}`, {
        headers: {
            'Content-Type': 'application/json',
            ...(headers || {}),
        },
        ...rest,
    })

    if (!res.ok) {
        const text = await res.text()
        throw new Error(`HTTP ${res.status}: ${text}`)
    }
    if (res.status === 204) return null
    return res.json()
}

// ==================== Events ====================
export function fetchRawEvents(deviceId, page = 0, size = 20) {
    const params = new URLSearchParams({ deviceId, page, size })
    return request(`/events/raw?${params.toString()}`)
}

export function fetchEffectiveEvents(deviceId, page = 0, size = 20) {
    const params = new URLSearchParams({ deviceId, page, size })
    return request(`/events/effective?${params.toString()}`)
}

export function deleteEffectiveEvent(id) {
    return request(`/events/effective/${id}`, {
        method: 'DELETE',
    })
}

// ==================== Rules ====================
export function fetchRule(deviceId) {
    return request(`/rules/${deviceId}`)
}

export function updateRule(deviceId, rule) {
    return request(`/rules/${deviceId}`, {
        method: 'PUT',
        body: JSON.stringify(rule),
    })
}

export function createRule(rule) {
    return request('/rules', {
        method: 'POST',
        body: JSON.stringify(rule),
    })
}

// ==================== Devices ====================
export function fetchDevices(page = 0, size = 20, keyword = '') {
    const params = new URLSearchParams({ page, size })
    if (keyword) params.append('keyword', keyword)
    return request(`/devices?${params.toString()}`)
}

export function createDevice(device) {
    return request('/devices', {
        method: 'POST',
        body: JSON.stringify(device),
    })
}

export function updateDevice(id, device) {
    return request(`/devices/${id}`, {
        method: 'PUT',
        body: JSON.stringify(device),
    })
}

export function deleteDevice(id) {
    return request(`/devices/${id}`, {
        method: 'DELETE',
    })
}

// ==================== Farm Sites ====================
export function fetchFarmSites(page = 0, size = 20, keyword = '') {
    const params = new URLSearchParams({ page, size })
    if (keyword) params.append('keyword', keyword)
    return request(`/sites?${params.toString()}`)
}

export function createFarmSite(site) {
    return request('/sites', {
        method: 'POST',
        body: JSON.stringify(site),
    })
}

export function updateFarmSite(id, site) {
    return request(`/sites/${id}`, {
        method: 'PUT',
        body: JSON.stringify(site),
    })
}

export function deleteFarmSite(id) {
    return request(`/sites/${id}`, {
        method: 'DELETE',
    })
}

// ==================== Assets ====================
export function uploadFile(file) {
    const formData = new FormData()
    formData.append('file', file)

    return fetch(`${BASE}/assets/upload`, {
        method: 'POST',
        body: formData,
    }).then(res => {
        if (!res.ok) {
            return res.text().then(text => {
                throw new Error(text)
            })
        }
        return res.text()
    })
}

// ==================== Reports ====================
export function downloadWeeklyReport() {
    window.location.href = `${BASE}/reports/weekly`
}

// ==================== Ingest ====================
export function sendIngestEvent(eventData) {
    return request('/ingest/mating-events', {
        method: 'POST',
        body: JSON.stringify(eventData),
    })
}

export function assistRuleDraft(payload) {
    return request('/agent/rule-assist', {
        method: 'POST',
        body: JSON.stringify(payload),
    })
}

export function explainAlert(payload) {
    return request('/agent/alert-explain', {
        method: 'POST',
        body: JSON.stringify(payload),
    })
}