import React, { useState } from 'react'
import { explainAlert } from '../api.js'

export default function EventTable({
                                       type, // 'effective' | 'raw'
                                       pageData,
                                       loading,
                                       onPageChange,
                                       onDeleteEffective,
                                       currentRule = null,
                                       loadRecentSimilarEvents = null,
                                   }) {
    const [expandedExplainId, setExpandedExplainId] = useState(null)
    const [explainLoadingId, setExplainLoadingId] = useState(null)
    const [explainResults, setExplainResults] = useState({})
    const [explainError, setExplainError] = useState('')

    if (!pageData && !loading) {
        return <div className="card">请先选择设备并加载事件</div>
    }

    const handleExplain = async (item) => {
        if (expandedExplainId === item.id && explainResults[item.id]) {
            setExpandedExplainId(null)
            return
        }

        try {
            setExplainError('')
            setExplainLoadingId(item.id)
            setExpandedExplainId(item.id)

            let recentSimilarEvents = []
            if (typeof loadRecentSimilarEvents === 'function') {
                try {
                    const data = await loadRecentSimilarEvents(item)
                    recentSimilarEvents = Array.isArray(data) ? data : []
                } catch (err) {
                    recentSimilarEvents = []
                }
            }

            const result = await explainAlert({
                effectiveEvent: item,
                appliedRule: currentRule,
                recentSimilarEvents,
                needActionAdvice: true,
            })

            setExplainResults((prev) => ({
                ...prev,
                [item.id]: result,
            }))
        } catch (e) {
            setExplainError(e.message || 'AI 告警解释失败')
        } finally {
            setExplainLoadingId(null)
        }
    }

    const renderExplainPanel = (itemId) => {
        const explain = explainResults[itemId]
        if (!explain) return null

        return (
            <div
                style={{
                    background: '#fafafa',
                    border: '1px solid #e5e7eb',
                    borderRadius: 8,
                    padding: 12,
                    marginTop: 8,
                }}
            >
                {explain.triggerReasonExplanation && (
                    <div style={{ marginBottom: 12 }}>
                        <strong>触发原因解释：</strong>
                        <div style={{ marginTop: 6, whiteSpace: 'pre-wrap' }}>
                            {explain.triggerReasonExplanation}
                        </div>
                    </div>
                )}

                {explain.severityLevel && (
                    <div style={{ marginBottom: 12 }}>
                        <strong>严重程度：</strong> {explain.severityLevel}
                    </div>
                )}

                {Array.isArray(explain.keyFactors) && explain.keyFactors.length > 0 && (
                    <div style={{ marginBottom: 12 }}>
                        <strong>关键因素：</strong>
                        <ul style={{ marginTop: 8 }}>
                            {explain.keyFactors.map((factor, idx) => (
                                <li key={idx}>
                                    <strong>{factor.factorName}</strong>
                                    {factor.actualValue ? `，当前值：${factor.actualValue}` : ''}
                                    {factor.thresholdValue ? `，参考/阈值：${factor.thresholdValue}` : ''}
                                    {factor.impact ? `，影响：${factor.impact}` : ''}
                                </li>
                            ))}
                        </ul>
                    </div>
                )}

                {Array.isArray(explain.actionAdvices) && explain.actionAdvices.length > 0 && (
                    <div style={{ marginBottom: 12 }}>
                        <strong>处置建议：</strong>
                        <ol style={{ marginTop: 8 }}>
                            {explain.actionAdvices.map((advice, idx) => (
                                <li key={idx}>
                                    <strong>{advice.action}</strong>
                                    {advice.reason ? `：${advice.reason}` : ''}
                                </li>
                            ))}
                        </ol>
                    </div>
                )}

                {explain.ruleOptimizationSuggestion && (
                    <div>
                        <strong>规则优化建议：</strong>
                        <div style={{ marginTop: 6 }}>
                            {explain.ruleOptimizationSuggestion}
                        </div>
                    </div>
                )}
            </div>
        )
    }

    return (
        <div className="card">
            <div className="card-header">
                <h3>{type === 'effective' ? '有效事件' : '原始事件'}</h3>
                {pageData && (
                    <span className="meta">
                        共 {pageData.totalElements} 条 · 第 {pageData.number + 1} / {pageData.totalPages || 1} 页
                    </span>
                )}
            </div>

            {loading && <div>加载中...</div>}
            {explainError && <div className="error">{explainError}</div>}

            {!loading && pageData && pageData.content.length === 0 && (
                <div>暂无数据</div>
            )}

            {!loading && pageData && pageData.content.length > 0 && (
                <>
                    <table className="events-table">
                        <thead>
                        <tr>
                            <th>ID</th>
                            <th>时间</th>
                            {type === 'effective' && <th>原因</th>}
                            <th>截图</th>
                            {type === 'effective' && <th>操作</th>}
                        </tr>
                        </thead>
                        <tbody>
                        {pageData.content.map((item) => (
                            <React.Fragment key={item.id}>
                                <tr>
                                    <td>{item.id}</td>
                                    <td>{item.ts}</td>
                                    {type === 'effective' && <td>{item.reason}</td>}
                                    <td>
                                        {item.screenshotUrl ? (
                                            <img
                                                src={item.screenshotUrl}
                                                alt="screenshot"
                                                className="thumb"
                                            />
                                        ) : (
                                            <span className="tag">无</span>
                                        )}
                                    </td>

                                    {type === 'effective' && (
                                        <td>
                                            <div style={{ display: 'flex', gap: 8, flexWrap: 'wrap' }}>
                                                <button
                                                    className="secondary"
                                                    onClick={() => handleExplain(item)}
                                                    disabled={explainLoadingId === item.id}
                                                >
                                                    {explainLoadingId === item.id
                                                        ? '解释中...'
                                                        : expandedExplainId === item.id && explainResults[item.id]
                                                            ? '收起解释'
                                                            : 'AI解释'}
                                                </button>

                                                <button
                                                    className="danger"
                                                    onClick={() => onDeleteEffective && onDeleteEffective(item.id)}
                                                >
                                                    删除
                                                </button>
                                            </div>
                                        </td>
                                    )}
                                </tr>

                                {type === 'effective' && expandedExplainId === item.id && (
                                    <tr>
                                        <td colSpan={5}>
                                            {explainLoadingId === item.id && !explainResults[item.id] ? (
                                                <div style={{ padding: 12 }}>正在生成告警解释...</div>
                                            ) : (
                                                renderExplainPanel(item.id)
                                            )}
                                        </td>
                                    </tr>
                                )}
                            </React.Fragment>
                        ))}
                        </tbody>
                    </table>

                    <div className="pagination">
                        <button
                            disabled={pageData.first}
                            onClick={() => onPageChange(pageData.number - 1)}
                        >
                            上一页
                        </button>
                        <button
                            disabled={pageData.last}
                            onClick={() => onPageChange(pageData.number + 1)}
                        >
                            下一页
                        </button>
                    </div>
                </>
            )}
        </div>
    )
}