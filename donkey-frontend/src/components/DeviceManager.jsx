import React, { useState, useEffect } from 'react'
import { fetchDevices, createDevice, updateDevice, deleteDevice } from '../api.js'

export default function DeviceManager() {
    const [devices, setDevices] = useState(null)
    const [loading, setLoading] = useState(false)
    const [page, setPage] = useState(0)
    const [keyword, setKeyword] = useState('')
    const [editing, setEditing] = useState(false)
    const [editingId, setEditingId] = useState(null)
    const [form, setForm] = useState({
        name: '',
        location: '',
        description: '',
    })
    const [error, setError] = useState('')
    const [message, setMessage] = useState('')

    useEffect(() => {
        loadDevices()
    }, [page, keyword])

    const loadDevices = async () => {
        setLoading(true)
        setError('')
        try {
            const data = await fetchDevices(page, 20, keyword)
            setDevices(data)
        } catch (e) {
            setError('加载设备列表失败：' + e.message)
        } finally {
            setLoading(false)
        }
    }

    const handleCreate = async () => {
        if (!form.name) {
            setError('请输入设备名称')
            return
        }
        try {
            setLoading(true)
            setError('')
            setMessage('')
            await createDevice({
                name: form.name,
                location: form.location,
                description: form.description,
            })
            setForm({ name: '', location: '', description: '' })
            setMessage('✅ 设备已创建')
            setPage(0)
            loadDevices()
        } catch (e) {
            setError('创建失败：' + e.message)
        } finally {
            setLoading(false)
        }
    }

    const handleEdit = (device) => {
        setEditingId(device.id)
        setForm({
            name: device.name,
            location: device.location,
            description: device.description,
        })
        setEditing(true)
    }

    const handleUpdate = async () => {
        try {
            setLoading(true)
            setError('')
            setMessage('')
            await updateDevice(editingId, {
                name: form.name,
                location: form.location,
                description: form.description,
            })
            setEditing(false)
            setEditingId(null)
            setForm({ name: '', location: '', description: '' })
            setMessage('✅ 设备已更新')
            loadDevices()
        } catch (e) {
            setError('更新失败：' + e.message)
        } finally {
            setLoading(false)
        }
    }

    const handleDelete = async (id) => {
        if (!window.confirm('确认删除此设备吗？')) return
        try {
            setError('')
            setMessage('')
            await deleteDevice(id)
            setMessage('✅ 设备已删除')
            loadDevices()
        } catch (e) {
            setError('删除失败：' + e.message)
        }
    }

    return (
        <div className="card">
            <div className="card-header">
                <h3>📱 设备管理</h3>
            </div>

            {error && <div className="error">{error}</div>}
            {message && <div className="success">{message}</div>}

            <div style={{ marginBottom: '16px' }}>
                <div style={{ marginBottom: '12px' }}>
                    <input
                        type="text"
                        placeholder="搜索设备..."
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
                        <h4 style={{ marginTop: 0 }}>新建设备</h4>
                        <div className="rule-grid" style={{ gridTemplateColumns: '1fr' }}>
                            <label>
                                设备名称
                                <input
                                    type="text"
                                    value={form.name}
                                    onChange={(e) => setForm({ ...form, name: e.target.value })}
                                    placeholder="例如：rk3588-demo"
                                />
                            </label>
                            <label>
                                位置
                                <input
                                    type="text"
                                    value={form.location}
                                    onChange={(e) => setForm({ ...form, location: e.target.value })}
                                    placeholder="例如：养殖场A号舍"
                                />
                            </label>
                            <label>
                                描述
                                <input
                                    type="text"
                                    value={form.description}
                                    onChange={(e) => setForm({ ...form, description: e.target.value })}
                                    placeholder="可选"
                                />
                            </label>
                        </div>
                        <button className="primary" onClick={handleCreate} style={{ marginTop: '8px' }}>
                            ➕ 创建设备
                        </button>
                    </div>
                ) : (
                    <div style={{ marginBottom: '16px' }}>
                        <h4 style={{ marginTop: 0 }}>编辑设备</h4>
                        <div className="rule-grid" style={{ gridTemplateColumns: '1fr' }}>
                            <label>
                                设备名称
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
                                描述
                                <input
                                    type="text"
                                    value={form.description}
                                    onChange={(e) => setForm({ ...form, description: e.target.value })}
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
                                    setForm({ name: '', location: '', description: '' })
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

            {!loading && devices && devices.content.length === 0 && (
                <div className="empty-state">
                    <div className="empty-state-icon">📭</div>
                    <div className="empty-state-text">暂无设备</div>
                </div>
            )}

            {!loading && devices && devices.content.length > 0 && (
                <>
                    <div style={{ overflowX: 'auto' }}>
                        <table className="events-table">
                            <thead>
                            <tr>
                                <th>ID</th>
                                <th>名称</th>
                                <th>位置</th>
                                <th>描述</th>
                                <th>操作</th>
                            </tr>
                            </thead>
                            <tbody>
                            {devices.content.map((device) => (
                                <tr key={device.id}>
                                    <td>{device.id}</td>
                                    <td>{device.name}</td>
                                    <td>{device.location || '-'}</td>
                                    <td>{device.description || '-'}</td>
                                    <td>
                                        <button
                                            className="secondary"
                                            onClick={() => handleEdit(device)}
                                            style={{ marginRight: '4px' }}
                                        >
                                            ✏️
                                        </button>
                                        <button
                                            className="danger"
                                            onClick={() => handleDelete(device.id)}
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
                            disabled={devices.first}
                            onClick={() => setPage(devices.number - 1)}
                            className={devices.first ? '' : 'primary'}
                        >
                            ← 上一页
                        </button>
                        <span style={{
                            display: 'flex',
                            alignItems: 'center',
                            color: '#6b7280',
                            fontSize: '14px'
                        }}>
                            第 {devices.number + 1} / {devices.totalPages} 页
                        </span>
                        <button
                            disabled={devices.last}
                            onClick={() => setPage(devices.number + 1)}
                            className={devices.last ? '' : 'primary'}
                        >
                            下一页 →
                        </button>
                    </div>
                </>
            )}
        </div>
    )
}