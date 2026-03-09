import React from 'react'

export default function EventTable({
                                       type, // 'effective' | 'raw'
                                       pageData,
                                       loading,
                                       onPageChange,
                                       onDeleteEffective,
                                   }) {
    if (!pageData && !loading) {
        return <div className="card">请先选择设备并加载事件</div>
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
                            <tr key={item.id}>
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
                                        <button
                                            className="danger"
                                            onClick={() => onDeleteEffective && onDeleteEffective(item.id)}
                                        >
                                            删除
                                        </button>
                                    </td>
                                )}
                            </tr>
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
