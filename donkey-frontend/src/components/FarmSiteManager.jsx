
import React, { useState, useEffect } from 'react'
import { fetchFarmSites, createFarmSite, updateFarmSite, deleteFarmSite } from '../api.js'

export default function FarmSiteManager() {
    const [sites, setSites] = useState(null)
    const [loading, setLoading] = useState(false)
    const [page, setPage] = useState(0)
    const [keyword, setKeyword] = useState('')
    const [editing, setEditing] = useState(false)
    const [editingId, setEditingId] = useState(null)
    const [form, setForm] = useState({
        name: '',
        location: '',
        area: '',
        capacity: '',
    })
    const [error, setError] = useState('')
    const [message, setMessage] = useState('')

    useEffect(() => {
        loadSites()
    }, [page, keyword])

    const loadSites = async () => {
        setLoading(true)
        setError('')
        try {
            const data = await fetchFarmSites(page, 20, keyword)
            setSites(data)
        } catch (e) {
            setError('加载场地列表失败：' + e.message)
        } finally {
            setLoading(false)
        }
    }

    const handleCreate = async () => {
        if (!form.name) {
            setError('请输入场地名称')
            return
        }
        try {
            setLoading(true)
            setError('')
            setMessage('')
            await createFarmSite({
                name: form.name,
                location: form.location,
                area: form.area ? parseFloat(form.area) : null,
                capacity: form.capacity ? parseInt(form.capacity, 10) : null,
            })
            setForm({ name: '', location: '', area: '', capacity: '' })
            setMessage('✅ 场地已创建')
            setPage(0)
            loadSites()
        } catch (e) {
            setError('创建失败：' + e.message)
        } finally {
            setLoading(false)
        }
    }

    const handleEdit = (site) => {
        setEditingId(site.id)
        setForm({
            name: site.name,
            location: site.location,
            area: site.area ? site.area.toString() : '',
            capacity: site.capacity ? site.capacity.toString() : '',
        })
        setEditing(true)
    }

    const handleUpdate = async () => {
        try {
            setLoading(true)
            setError('')
            setMessage('')
            await updateFarmSite(editingId, {
                name: form.name,
                location: form.location,
                area: form.area ? parseFloat(form.area) : null,
                capacity: form.capacity ? parseInt(form.capacity, 10) : null,
            })
            setEditing(false)
            setEditingId(null)
            setForm({ name: '', location: '', area: '', capacity: '' })
            setMessage('✅ 场地已更新')
            loadSites()
        } catch (e) {
            setError('更新失败：' + e.message)
        } finally {
            setLoading(false)
        }
    }

    const handleDelete = async (id) => {
        if (!window.confirm('确认删除此场地吗？')) return
        try {
            setError('')
            setMessage('')
            await deleteFarmSite(id)
            setMessage('✅ 场地已删除')
            loadSites()
        } catch (e) {
            setError('删除失败：' + e.message)
        }
    }

    return (
        <div className="card">
            <div className="card-header">
                <h3>🌾 场地管理</h3>
            </div>

            {error && <div className="error">{error}</div>}
            {message && <div className="success">{message}</div>}

            <div style={{ marginBottom: '16px' }}>
                <div style={{ marginBottom: '12px' }}>
                    <input
                        type="text"
                        placeholder="搜索场地..."
                        value={keyword}
                        onChange={(e) => {
                            setKeyword(e.target.value)
                            setPage(0)
                        }}
                        style={{
                            padding: '10px 12px',
                            border: '2px solid #e5e7eb',
                            borderRadius: '6px',
                            width: '100%',
                            maxWidth: '300px',
                        }}
                    />
                </div>

                {!editing ? (
                    <div style={{ marginBottom: '16px' }}>
                        <h4 style={{ marginTop: 0 }}>新建场地</h4>
                        <div className="rule-grid" style={{ gridTemplateColumns: 'repeat(2, 1fr)' }}>
                            <label>
                                场地名称 *
                                <input
                                    type="text"
                                    value={form.name}
                                    onChange={(e) => setForm({ ...form, name: e.target.value })}
                                    placeholder="例如：A号舍"
                                />
                            </label>
                            <label>
                                位置
                                <input
                                    type="text"
                                    value={form.location}
                                    onChange={(e) => setForm({ ...form, location: e.target.value })}
                                    placeholder="例如：北区1楼"
                                />
                            </label>
                            <label>
                                面积 (㎡)
                                <input
                                    type="number"
                                    value={form.area}
                                    onChange={(e) => setForm({ ...form, area: e.target.value })}
                                    placeholder="例如：100"
                                />
                            </label>
                            <label>
                                容纳量 (头)
                                <input
                                    type="number"
                                    value={form.capacity}
                                    onChange={(e) => setForm({ ...form, capacity: e.target.value })}
                                    placeholder="例如：50"
                                />
                            </label>
                        </div>
                        <button className="primary" onClick={handleCreate} style={{ marginTop: '8px' }}>
                            ➕ 创建场地
                        </button>
                    </div>
                ) : (
                    <div style={{ marginBottom: '16px' }}>
                        <h4 style={{ marginTop: 0 }}>编辑场地</h4>
                        <div className="rule-grid" style={{ gridTemplateColumns: 'repeat(2, 1fr)' }}>
                            <label>
                                场地名称
                                <input
                                    type="text"
                                    value={form.name}
                                    onChange={(e) => setForm({ ...form, name: e.target.value })}
                                />
                            </label>
                            <label>
                                位置
                                <input
                                    type="text"
                                    value={form.location}
                                    onChange={(e) => setForm({ ...form, location: e.target.value })}
                                />
                            </label>
                            <label>
                                面积 (㎡)
                                <input
                                    type="number"
                                    value={form.area}
                                    onChange={(e) => setForm({ ...form, area: e.target.value })}
                                />
                            </label>
                            <label>
                                容纳量 (头)
                                <input
                                    type="number"
                                    value={form.capacity}
                                    onChange={(e) => setForm({ ...form, capacity: e.target.value })}
                                />
                            </label>
                        </div>
                        <div className="actions">
                            <button className="primary" onClick={handleUpdate}>
                                💾 保存
                            </button>
                            <button
                                className="secondary"
                                onClick={() => {
                                    setEditing(false)
                                    setEditingId(null)
                                    setForm({ name: '', location: '', area: '', capacity: '' })
                                }}
                            >
                                ✕ 取消
                            </button>
                        </div>
                    </div>
                )}
            </div>

            {loading && (
                <div style={{ textAlign: 'center', padding: '20px' }}>
                    <div className="loading-spinner"></div>
                </div>
            )}

            {!loading && sites && sites.content.length === 0 && (
                <div className="empty-state">
                    <div className="empty-state-icon">📭</div>
                    <div className="empty-state-text">暂无场地</div>
                </div>
            )}

            {!loading && sites && sites.content.length > 0 && (
                <>
                    <div style={{ overflowX: 'auto' }}>
                        <table className="events-table">
                            <thead>
                            <tr>
                                <th>ID</th>
                                <th>名称</th>
                                <th>位置</th>
                                <th>面积 (㎡)</th>
                                <th>容纳量 (头)</th>
                                <th>操作</th>
                            </tr>
                            </thead>
                            <tbody>
                            {sites.content.map((site) => (
                                <tr key={site.id}>
                                    <td>{site.id}</td>
                                    <td>{site.name}</td>
                                    <td>{site.location || '-'}</td>
                                    <td>{site.area || '-'}</td>
                                    <td>{site.capacity || '-'}</td>
                                    <td>
                                        <button
                                            className="secondary"
                                            onClick={() => handleEdit(site)}
                                            style={{ marginRight: '4px' }}
                                        >
                                            ✏️
                                        </button>
                                        <button
                                            className="danger"
                                            onClick={() => handleDelete(site.id)}
                                        >
                                            🗑️
                                        </button>
                                    </td>
                                </tr>
                            ))}
                            </tbody>
                        </table>
                    </div>

                    <div className="pagination">
                        <button
                            disabled={sites.first}
                            onClick={() => setPage(sites.number - 1)}
                            className={sites.first ? '' : 'primary'}
                        >
                            ← 上一页
                        </button>
                        <span style={{
                            display: 'flex',
                            alignItems: 'center',
                            color: '#6b7280',
                            fontSize: '14px'
                        }}>
                            第 {sites.number + 1} / {sites.totalPages} 页
                        </span>
                        <button
                            disabled={sites.last}
                            onClick={() => setPage(sites.number + 1)}
                            className={sites.last ? '' : 'primary'}
                        >
                            下一页 →
                        </button>
                    </div>
                </>
            )}
        </div>
    )
}