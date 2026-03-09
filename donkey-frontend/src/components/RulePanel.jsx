import React, { useState, useEffect } from 'react'
import { fetchRule, updateRule, createRule } from '../api.js'

export default function RulePanel({ deviceId }) {
    const [rule, setRule] = useState(null)
    const [loading, setLoading] = useState(false)
    const [editing, setEditing] = useState(false)
    const [error, setError] = useState('')
    const [message, setMessage] = useState('')

    useEffect(() => {
        if (!deviceId) {
            setRule(null)
            return
        }
        setLoading(true)
        setError('')
        setMessage('')
        fetchRule(deviceId)
            .then((data) => {
                setRule(data)
            })
            .catch((err) => {
                // 如果设备还没有规则，可以手动创建
                setError('该设备暂未配置规则，可点击“创建默认规则”')
                setRule(null)
            })
            .finally(() => setLoading(false))
    }, [deviceId])

    const handleFieldChange = (field, value) => {
        setRule((prev) => ({
            ...prev,
            [field]: value,
        }))
    }

    const handleSave = async () => {
        try {
            setLoading(true)
            setError('')
            setMessage('')
            if (rule.id) {
                const updated = await updateRule(deviceId, rule)
                setRule(updated)
                setMessage('规则已保存')
            } else {
                const created = await createRule({ ...rule, deviceId })
                setRule(created)
                setMessage('规则已创建')
            }
            setEditing(false)
        } catch (e) {
            setError(e.message)
        } finally {
            setLoading(false)
        }
    }

    const handleCreateDefault = async () => {
        const defaultRule = {
            deviceId,
            upperRatio: 0.5,
            minArea: 5000,
            minAspectRatio: 0.8,
            maxAspectRatio: 3.0,
            minCount10s: 3,
            minCount60s: 8,
            maxPositionVar: 500.0,
            dedupTimeSec: 20,
            dedupDistancePx: 150.0,
        }
        try {
            setLoading(true)
            setError('')
            setMessage('')
            const created = await createRule(defaultRule)
            setRule(created)
            setMessage('已创建默认规则')
        } catch (e) {
            setError(e.message)
        } finally {
            setLoading(false)
        }
    }

    if (!deviceId) {
        return <div className="card">请先输入设备 ID</div>
    }

    return (
        <div className="card">
            <div className="card-header">
                <h3>规则配置</h3>
                <span className="meta">设备：{deviceId}</span>
            </div>
            {loading && <div>加载中...</div>}
            {error && <div className="error">{error}</div>}
            {message && <div className="success">{message}</div>}

            {!loading && !rule && (
                <button onClick={handleCreateDefault}>
                    创建默认规则
                </button>
            )}

            {!loading && rule && (
                <div className="rule-form">
                    <div className="rule-grid">
                        <label>
                            上半区比例 upperRatio
                            <input
                                type="number"
                                step="0.1"
                                value={rule.upperRatio}
                                onChange={(e) =>
                                    handleFieldChange('upperRatio', parseFloat(e.target.value))
                                }
                                disabled={!editing}
                            />
                        </label>

                        <label>
                            最小面积 minArea
                            <input
                                type="number"
                                value={rule.minArea}
                                onChange={(e) =>
                                    handleFieldChange('minArea', parseInt(e.target.value, 10))
                                }
                                disabled={!editing}
                            />
                        </label>

                        <label>
                            宽高比下限 minAspectRatio
                            <input
                                type="number"
                                step="0.1"
                                value={rule.minAspectRatio}
                                onChange={(e) =>
                                    handleFieldChange('minAspectRatio', parseFloat(e.target.value))
                                }
                                disabled={!editing}
                            />
                        </label>

                        <label>
                            宽高比上限 maxAspectRatio
                            <input
                                type="number"
                                step="0.1"
                                value={rule.maxAspectRatio}
                                onChange={(e) =>
                                    handleFieldChange('maxAspectRatio', parseFloat(e.target.value))
                                }
                                disabled={!editing}
                            />
                        </label>

                        <label>
                            10s 最小帧数 minCount10s
                            <input
                                type="number"
                                value={rule.minCount10s}
                                onChange={(e) =>
                                    handleFieldChange('minCount10s', parseInt(e.target.value, 10))
                                }
                                disabled={!editing}
                            />
                        </label>

                        <label>
                            60s 最小帧数 minCount60s
                            <input
                                type="number"
                                value={rule.minCount60s}
                                onChange={(e) =>
                                    handleFieldChange('minCount60s', parseInt(e.target.value, 10))
                                }
                                disabled={!editing}
                            />
                        </label>

                        <label>
                            最大位置方差 maxPositionVar
                            <input
                                type="number"
                                step="0.1"
                                value={rule.maxPositionVar}
                                onChange={(e) =>
                                    handleFieldChange('maxPositionVar', parseFloat(e.target.value))
                                }
                                disabled={!editing}
                            />
                        </label>

                        <label>
                            去重时间 dedupTimeSec
                            <input
                                type="number"
                                value={rule.dedupTimeSec}
                                onChange={(e) =>
                                    handleFieldChange('dedupTimeSec', parseInt(e.target.value, 10))
                                }
                                disabled={!editing}
                            />
                        </label>

                        <label>
                            去重距离 dedupDistancePx
                            <input
                                type="number"
                                step="1"
                                value={rule.dedupDistancePx}
                                onChange={(e) =>
                                    handleFieldChange('dedupDistancePx', parseFloat(e.target.value))
                                }
                                disabled={!editing}
                            />
                        </label>
                    </div>

                    <div className="actions">
                        {!editing && (
                            <button onClick={() => setEditing(true)}>
                                编辑
                            </button>
                        )}
                        {editing && (
                            <>
                                <button onClick={handleSave}>
                                    保存
                                </button>
                                <button
                                    className="secondary"
                                    onClick={() => setEditing(false)}
                                >
                                    取消
                                </button>
                            </>
                        )}
                    </div>
                </div>
            )}
        </div>
    )
}
