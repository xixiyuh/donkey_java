import React, { useState, useEffect } from 'react'
import DeviceInput from './components/DeviceInput.jsx'
import EventTable from './components/EventTable.jsx'
import RulePanel from './components/RulePanel.jsx'
import DeviceManager from './components/DeviceManager.jsx'
import FarmSiteManager from './components/FarmSiteManager.jsx'
import ReportDashboard from './components/ReportDashboard.jsx'
import { fetchRawEvents, fetchEffectiveEvents, deleteEffectiveEvent } from './api.js'

function App() {
    // 页面导航状态
    const [currentPage, setCurrentPage] = useState('events')

    // 事件监控状态
    const [deviceId, setDeviceId] = useState('rk3588-demo')
    const [activeDevice, setActiveDevice] = useState('')
    const [eventTab, setEventTab] = useState('effective')
    const [rawPage, setRawPage] = useState(null)
    const [effPage, setEffPage] = useState(null)
    const [rawLoading, setRawLoading] = useState(false)
    const [effLoading, setEffLoading] = useState(false)
    const [error, setError] = useState('')

    const loadDevice = () => {
        if (!deviceId) {
            setError('请输入设备 ID')
            return
        }
        setError('')
        setActiveDevice(deviceId)
        setRawPage(null)
        setEffPage(null)
        if (eventTab === 'effective') {
            loadEffective(deviceId, 0)
        } else {
            loadRaw(deviceId, 0)
        }
    }

    const loadRaw = (dev, pageNum = 0) => {
        setRawLoading(true)
        setError('')
        fetchRawEvents(dev, pageNum, 20)
            .then(setRawPage)
            .catch((e) => {
                console.error(e)
                setError('加载原始事件失败：' + e.message)
            })
            .finally(() => setRawLoading(false))
    }

    const loadEffective = (dev, pageNum = 0) => {
        setEffLoading(true)
        setError('')
        fetchEffectiveEvents(dev, pageNum, 20)
            .then(setEffPage)
            .catch((e) => {
                console.error(e)
                setError('加载有效事件失败：' + e.message)
            })
            .finally(() => setEffLoading(false))
    }

    const handleDeleteEffective = async (id) => {
        if (!window.confirm(`确认删除有效事件 #${id} 吗？`)) return
        try {
            setError('')
            await deleteEffectiveEvent(id)
            if (activeDevice) {
                loadEffective(activeDevice, effPage ? effPage.number : 0)
            }
        } catch (e) {
            setError(`删除失败：${e.message}`)
        }
    }

    useEffect(() => {
        if (!activeDevice) return
        if (eventTab === 'effective') {
            loadEffective(activeDevice, 0)
        } else {
            loadRaw(activeDevice, 0)
        }
    }, [eventTab])

    return (
        <div className="app">
            <header className="app-header">
                <h1>🫏 Donkey Behavior Platform</h1>
                <span className="subtitle">
                    驴行为检测平台 · 事件管理 / 规则配置 / 设备管理 / 场地管理
                </span>
            </header>

            {/* 主导航菜单 */}
            <nav className="main-nav">
                <button
                    className={currentPage === 'events' ? 'nav-active' : ''}
                    onClick={() => setCurrentPage('events')}
                >
                    📊 事件监控
                </button>
                <button
                    className={currentPage === 'devices' ? 'nav-active' : ''}
                    onClick={() => setCurrentPage('devices')}
                >
                    📱 设备管理
                </button>
                <button
                    className={currentPage === 'sites' ? 'nav-active' : ''}
                    onClick={() => setCurrentPage('sites')}
                >
                    🌾 场地管理
                </button>
                <button
                    className={currentPage === 'reports' ? 'nav-active' : ''}
                    onClick={() => setCurrentPage('reports')}
                >
                    📈 报表与上报
                </button>
            </nav>

            {/* 全局错误提示 */}
            {error && (
                <div className="error" style={{ marginBottom: '16px', marginTop: '16px' }}>
                    <span>{error}</span>
                    <button
                        onClick={() => setError('')}
                        style={{
                            marginLeft: 'auto',
                            padding: '4px 8px',
                            fontSize: '12px',
                            background: 'transparent',
                            color: 'inherit',
                            boxShadow: 'none',
                            fontWeight: 'bold'
                        }}
                    >
                        ✕
                    </button>
                </div>
            )}

            {/* 事件监控页面 */}
            {currentPage === 'events' && (
                <>
                    <section className="app-controls">
                        <DeviceInput
                            deviceId={deviceId}
                            onChange={setDeviceId}
                            onConfirm={loadDevice}
                        />
                        <div className="tabs">
                            <button
                                className={eventTab === 'effective' ? 'active' : ''}
                                onClick={() => setEventTab('effective')}
                            >
                                📊 有效事件
                            </button>
                            <button
                                className={eventTab === 'raw' ? 'active' : ''}
                                onClick={() => setEventTab('raw')}
                            >
                                📝 原始事件
                            </button>
                        </div>
                    </section>

                    <main className="app-main">
                        <div className="main-left">
                            {eventTab === 'effective' ? (
                                <EventTable
                                    type="effective"
                                    pageData={effPage}
                                    loading={effLoading}
                                    onPageChange={(p) => loadEffective(activeDevice, p)}
                                    onDeleteEffective={handleDeleteEffective}
                                />
                            ) : (
                                <EventTable
                                    type="raw"
                                    pageData={rawPage}
                                    loading={rawLoading}
                                    onPageChange={(p) => loadRaw(activeDevice, p)}
                                />
                            )}
                        </div>

                        <div className="main-right">
                            <RulePanel deviceId={activeDevice} />
                        </div>
                    </main>
                </>
            )}

            {/* 设备管理页面 */}
            {currentPage === 'devices' && (
                <main className="app-main" style={{ gridTemplateColumns: '1fr', marginTop: '24px' }}>
                    <DeviceManager />
                </main>
            )}

            {/* 场地管理页面 */}
            {currentPage === 'sites' && (
                <main className="app-main" style={{ gridTemplateColumns: '1fr', marginTop: '24px' }}>
                    <FarmSiteManager />
                </main>
            )}

            {/* 报表与上报页面 */}
            {currentPage === 'reports' && (
                <main className="app-main" style={{ gridTemplateColumns: '1fr 1fr', marginTop: '24px' }}>
                    <ReportDashboard />
                </main>
            )}
        </div>
    )
}

export default App