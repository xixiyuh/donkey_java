import React, { useState, useEffect } from 'react'
import { fetchRule, updateRule, createRule, assistRuleDraft } from '../api.js'

function buildDefaultRule(deviceId) {
    return {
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
}

function normalizeNumber(value, parser = parseFloat) {
    if (value === '' || value === null || value === undefined) {
        return ''
    }
    const num = parser(value)
    return Number.isNaN(num) ? '' : num
}

export default function RulePanel({ deviceId }) {
    const [rule, setRule] = useState(null)
    const [loading, setLoading] = useState(false)
    const [editing, setEditing] = useState(false)
    const [error, setError] = useState('')
    const [message, setMessage] = useState('')

    // Agent 相关状态
    const [showAiAssist, setShowAiAssist] = useState(false)
    const [aiInput, setAiInput] = useState('')
    const [aiLoading, setAiLoading] = useState(false)
    const [aiError, setAiError] = useState('')
    const [aiResponse, setAiResponse] = useState(null)

    useEffect(() => {
        if (!deviceId) {
            setRule(null)
            setEditing(false)
            setError('')
            setMessage('')
            setAiResponse(null)
            setAiInput('')
            return
        }

        setLoading(true)
        setError('')
        setMessage('')
        setAiResponse(null)

        fetchRule(deviceId)
            .then((data) => {
                setRule(data)
            })
            .catch(() => {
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
            setError(e.message || '保存失败')
        } finally {
            setLoading(false)
        }
    }

    const handleCreateDefault = async () => {
        try {
            setLoading(true)
            setError('')
            setMessage('')

            const created = await createRule(buildDefaultRule(deviceId))
            setRule(created)
            setMessage('已创建默认规则')
        } catch (e) {
            setError(e.message || '创建默认规则失败')
        } finally {
            setLoading(false)
        }
    }

    const handleOpenAssist = () => {
        setShowAiAssist((prev) => !prev)
        setAiError('')
    }

    const handleAssistRule = async () => {
        if (!deviceId) {
            setAiError('请先输入设备 ID')
            return
        }
        if (!aiInput.trim()) {
            setAiError('请输入自然语言需求')
            return
        }

        try {
            setAiLoading(true)
            setAiError('')
            setAiResponse(null)

            const currentRule = rule || buildDefaultRule(deviceId)

            const res = await assistRuleDraft({
                deviceId,
                naturalLanguageRequirement: aiInput.trim(),
                currentRule,
                needConflictCheck: true,
            })

            setAiResponse(res)
        } catch (e) {
            setAiError(e.message || '智能规则草案生成失败')
        } finally {
            setAiLoading(false)
        }
    }

    const handleApplyAiSuggestion = () => {
        if (!aiResponse || !aiResponse.suggestedRule) return

        const mergedRule = {
            ...(rule || buildDefaultRule(deviceId)),
            ...aiResponse.suggestedRule,
            deviceId,
        }

        setRule(mergedRule)
        setEditing(true)
        setMessage('已将智能建议回填到表单，请检查后保存')
        setAiError('')
    }

    const renderRuleForm = () => {
        if (!rule) return null

        return (
            <div className="rule-form">
                <div className="rule-grid">
                    <label>
                        上半区比例 upperRatio
                        <input
                            type="number"
                            step="0.1"
                            value={rule.upperRatio ?? ''}
                            onChange={(e) =>
                                handleFieldChange('upperRatio', normalizeNumber(e.target.value, parseFloat))
                            }
                            disabled={!editing}
                        />
                    </label>

                    <label>
                        最小面积 minArea
                        <input
                            type="number"
                            value={rule.minArea ?? ''}
                            onChange={(e) =>
                                handleFieldChange('minArea', normalizeNumber(e.target.value, (v) => parseInt(v, 10)))
                            }
                            disabled={!editing}
                        />
                    </label>

                    <label>
                        宽高比下限 minAspectRatio
                        <input
                            type="number"
                            step="0.1"
                            value={rule.minAspectRatio ?? ''}
                            onChange={(e) =>
                                handleFieldChange('minAspectRatio', normalizeNumber(e.target.value, parseFloat))
                            }
                            disabled={!editing}
                        />
                    </label>

                    <label>
                        宽高比上限 maxAspectRatio
                        <input
                            type="number"
                            step="0.1"
                            value={rule.maxAspectRatio ?? ''}
                            onChange={(e) =>
                                handleFieldChange('maxAspectRatio', normalizeNumber(e.target.value, parseFloat))
                            }
                            disabled={!editing}
                        />
                    </label>

                    <label>
                        10s 最小帧数 minCount10s
                        <input
                            type="number"
                            value={rule.minCount10s ?? ''}
                            onChange={(e) =>
                                handleFieldChange('minCount10s', normalizeNumber(e.target.value, (v) => parseInt(v, 10)))
                            }
                            disabled={!editing}
                        />
                    </label>

                    <label>
                        60s 最小帧数 minCount60s
                        <input
                            type="number"
                            value={rule.minCount60s ?? ''}
                            onChange={(e) =>
                                handleFieldChange('minCount60s', normalizeNumber(e.target.value, (v) => parseInt(v, 10)))
                            }
                            disabled={!editing}
                        />
                    </label>

                    <label>
                        最大位置方差 maxPositionVar
                        <input
                            type="number"
                            step="0.1"
                            value={rule.maxPositionVar ?? ''}
                            onChange={(e) =>
                                handleFieldChange('maxPositionVar', normalizeNumber(e.target.value, parseFloat))
                            }
                            disabled={!editing}
                        />
                    </label>

                    <label>
                        去重时间 dedupTimeSec
                        <input
                            type="number"
                            value={rule.dedupTimeSec ?? ''}
                            onChange={(e) =>
                                handleFieldChange('dedupTimeSec', normalizeNumber(e.target.value, (v) => parseInt(v, 10)))
                            }
                            disabled={!editing}
                        />
                    </label>

                    <label>
                        去重距离 dedupDistancePx
                        <input
                            type="number"
                            step="1"
                            value={rule.dedupDistancePx ?? ''}
                            onChange={(e) =>
                                handleFieldChange('dedupDistancePx', normalizeNumber(e.target.value, parseFloat))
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
                            <button onClick={handleSave} disabled={loading}>
                                保存
                            </button>
                            <button
                                className="secondary"
                                onClick={() => setEditing(false)}
                                disabled={loading}
                            >
                                取消
                            </button>
                        </>
                    )}

                    <button
                        type="button"
                        className="secondary"
                        onClick={handleOpenAssist}
                    >
                        {showAiAssist ? '收起智能规则助手' : '打开智能规则助手'}
                    </button>
                </div>
            </div>
        )
    }

    const renderAiAssistPanel = () => {
        if (!showAiAssist) return null

        return (
            <div className="card" style={{ marginTop: 16, background: '#fafafa' }}>
                <div className="card-header">
                    <h3>智能规则助手</h3>
                    <span className="meta">自然语言生成规则草案</span>
                </div>

                {aiError && <div className="error">{aiError}</div>}

                <div className="rule-form">
                    <label style={{ display: 'block', marginBottom: 12 }}>
                        请描述你的规则需求
                        <textarea
                            value={aiInput}
                            onChange={(e) => setAiInput(e.target.value)}
                            placeholder="例如：这个摄像头误报有点多，帮我调严格一点；把 10 秒最小帧数调到 5，最小面积调到 7000。"
                            rows={4}
                            style={{
                                width: '100%',
                                marginTop: 8,
                                padding: 10,
                                borderRadius: 8,
                                border: '1px solid #d0d7de',
                                resize: 'vertical',
                                boxSizing: 'border-box',
                            }}
                        />
                    </label>

                    <div className="actions">
                        <button onClick={handleAssistRule} disabled={aiLoading}>
                            {aiLoading ? '生成中...' : '生成规则草案'}
                        </button>
                        <button
                            className="secondary"
                            type="button"
                            onClick={() => {
                                setAiInput('')
                                setAiResponse(null)
                                setAiError('')
                            }}
                        >
                            清空
                        </button>
                    </div>

                    {aiResponse && (
                        <div style={{ marginTop: 16 }}>
                            <div className="success">
                                智能规则草案已生成
                            </div>

                            {aiResponse.explanation && (
                                <div style={{ marginTop: 12 }}>
                                    <strong>说明：</strong>
                                    <div style={{ whiteSpace: 'pre-wrap', marginTop: 6 }}>
                                        {aiResponse.explanation}
                                    </div>
                                </div>
                            )}

                            {aiResponse.suggestedRule && (
                                <div style={{ marginTop: 16 }}>
                                    <strong>建议规则参数：</strong>
                                    <div className="rule-grid" style={{ marginTop: 8 }}>
                                        <div><strong>upperRatio：</strong>{String(aiResponse.suggestedRule.upperRatio ?? '-')}</div>
                                        <div><strong>minArea：</strong>{String(aiResponse.suggestedRule.minArea ?? '-')}</div>
                                        <div><strong>minAspectRatio：</strong>{String(aiResponse.suggestedRule.minAspectRatio ?? '-')}</div>
                                        <div><strong>maxAspectRatio：</strong>{String(aiResponse.suggestedRule.maxAspectRatio ?? '-')}</div>
                                        <div><strong>minCount10s：</strong>{String(aiResponse.suggestedRule.minCount10s ?? '-')}</div>
                                        <div><strong>minCount60s：</strong>{String(aiResponse.suggestedRule.minCount60s ?? '-')}</div>
                                        <div><strong>maxPositionVar：</strong>{String(aiResponse.suggestedRule.maxPositionVar ?? '-')}</div>
                                        <div><strong>dedupTimeSec：</strong>{String(aiResponse.suggestedRule.dedupTimeSec ?? '-')}</div>
                                        <div><strong>dedupDistancePx：</strong>{String(aiResponse.suggestedRule.dedupDistancePx ?? '-')}</div>
                                    </div>
                                </div>
                            )}

                            {Array.isArray(aiResponse.parameterSuggestions) && aiResponse.parameterSuggestions.length > 0 && (
                                <div style={{ marginTop: 16 }}>
                                    <strong>参数建议：</strong>
                                    <ul style={{ marginTop: 8 }}>
                                        {aiResponse.parameterSuggestions.map((item, idx) => (
                                            <li key={idx}>
                                                <strong>{item.parameterName}</strong>
                                                {' → '}
                                                {String(item.suggestedValue)}
                                                {item.reason ? `（${item.reason}）` : ''}
                                            </li>
                                        ))}
                                    </ul>
                                </div>
                            )}

                            {Array.isArray(aiResponse.conflictWarnings) && aiResponse.conflictWarnings.length > 0 ? (
                                <div style={{ marginTop: 16 }}>
                                    <div className="error">
                                        检测到 {aiResponse.conflictWarnings.length} 个冲突/风险项
                                    </div>
                                    <ul style={{ marginTop: 8 }}>
                                        {aiResponse.conflictWarnings.map((item, idx) => (
                                            <li key={idx}>
                                                <strong>{item.warningType}</strong>：
                                                {item.description}
                                                {item.suggestion ? `；建议：${item.suggestion}` : ''}
                                            </li>
                                        ))}
                                    </ul>
                                </div>
                            ) : (
                                <div style={{ marginTop: 16 }} className="success">
                                    未发现明显冲突，可考虑应用
                                </div>
                            )}

                            <div style={{ marginTop: 12 }}>
                                <strong>推荐应用：</strong>
                                {aiResponse.recommendApply ? ' 是' : ' 否'}
                            </div>

                            <div className="actions" style={{ marginTop: 16 }}>
                                <button onClick={handleApplyAiSuggestion}>
                                    应用建议到当前表单
                                </button>
                            </div>
                        </div>
                    )}
                </div>
            </div>
        )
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
                <div className="actions">
                    <button onClick={handleCreateDefault}>
                        创建默认规则
                    </button>
                    <button className="secondary" onClick={handleOpenAssist}>
                        {showAiAssist ? '收起智能规则助手' : '打开智能规则助手'}
                    </button>
                </div>
            )}

            {!loading && rule && renderRuleForm()}

            {renderAiAssistPanel()}
        </div>
    )
}