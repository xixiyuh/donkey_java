import React, { useState } from 'react'
import { downloadWeeklyReport, sendIngestEvent, uploadFile } from '../api.js'

export default function ReportDashboard() {
    const [downloading, setDownloading] = useState(false)
    const [ingesting, setIngesting] = useState(false)
    const [selectedFile, setSelectedFile] = useState(null)
    const [message, setMessage] = useState('')
    const [error, setError] = useState('')
    const [form, setForm] = useState({
        deviceId: 'rk3588-demo',
        videoId: 'cam1',
        yoloConf: 0.86,
        contrastiveProb: 0.78,
        bboxX1: 420,
        bboxY1: 380,
        bboxX2: 650,
        bboxY2: 560,
        imgW: 1920,
        imgH: 1080,
        yoloModel: '0710',
        contrastiveModel: 'ep21',
        version: 'v1',
    })

    const handleDownloadReport = async () => {
        try {
            setDownloading(true)
            setError('')
            setMessage('')
            downloadWeeklyReport()
            setMessage('✅ 报表开始下载')
            setTimeout(() => setMessage(''), 3000)
        } catch (e) {
            setError('下载失败：' + e.message)
        } finally {
            setDownloading(false)
        }
    }

    const handleSendEvent = async () => {
        if (!form.deviceId) {
            setError('请输入设备 ID')
            return
        }

        try {
            setIngesting(true)
            setError('')
            setMessage('')

            let screenshotUrl = ''

            if (selectedFile) {
                screenshotUrl = await uploadFile(selectedFile)
            }

            const payload = {
                deviceId: form.deviceId,
                videoId: form.videoId,
                frameIndex: Math.floor(Math.random() * 1000000),
                ts: new Date().toISOString(),
                yoloConf: parseFloat(form.yoloConf),
                contrastiveProb: parseFloat(form.contrastiveProb),
                bbox: {
                    x1: parseInt(form.bboxX1, 10),
                    y1: parseInt(form.bboxY1, 10),
                    x2: parseInt(form.bboxX2, 10),
                    y2: parseInt(form.bboxY2, 10),
                },
                center: {
                    x: (parseInt(form.bboxX1, 10) + parseInt(form.bboxX2, 10)) / 2,
                    y: (parseInt(form.bboxY1, 10) + parseInt(form.bboxY2, 10)) / 2,
                },
                imgSize: {
                    w: parseInt(form.imgW, 10),
                    h: parseInt(form.imgH, 10),
                },
                model: {
                    yolo: form.yoloModel,
                    contrastive: form.contrastiveModel,
                    version: form.version,
                },
                screenshotUrl,
            }

            const result = await sendIngestEvent(payload)
            setMessage(`✅ 事件已发送 (${result.reason})`)
            setSelectedFile(null)
        } catch (e) {
            setError('发送失败：' + e.message)
        } finally {
            setIngesting(false)
        }
    }

    return (
        <>
            <div className="card">
                <div className="card-header">
                    <h3>📊 周报导出</h3>
                </div>

                {error && <div className="error">{error}</div>}
                {message && <div className="success">{message}</div>}

                <p style={{ color: '#6b7280', marginBottom: '16px' }}>
                    导出本周的配种统计数据为 Excel 文件
                </p>

                <button
                    className="primary"
                    onClick={handleDownloadReport}
                    disabled={downloading}
                    style={{ width: '100%' }}
                >
                    {downloading ? '下载中...' : '📥 下载周报'}
                </button>
            </div>

            <div className="card">
                <div className="card-header">
                    <h3>📤 事件上报</h3>
                </div>

                {error && <div className="error">{error}</div>}
                {message && <div className="success">{message}</div>}

                <div className="rule-form">
                    <div className="rule-grid">
                        <label>
                            设备 ID *
                            <input
                                type="text"
                                value={form.deviceId}
                                onChange={(e) => setForm({ ...form, deviceId: e.target.value })}
                            />
                        </label>

                        <label>
                            视频 ID
                            <input
                                type="text"
                                value={form.videoId}
                                onChange={(e) => setForm({ ...form, videoId: e.target.value })}
                            />
                        </label>

                        <label>
                            YOLO 置信度
                            <input
                                type="number"
                                step="0.01"
                                min="0"
                                max="1"
                                value={form.yoloConf}
                                onChange={(e) => setForm({ ...form, yoloConf: e.target.value })}
                            />
                        </label>

                        <label>
                            对比学习概率
                            <input
                                type="number"
                                step="0.01"
                                min="0"
                                max="1"
                                value={form.contrastiveProb}
                                onChange={(e) => setForm({ ...form, contrastiveProb: e.target.value })}
                            />
                        </label>

                        <label>
                            BBox X1
                            <input
                                type="number"
                                value={form.bboxX1}
                                onChange={(e) => setForm({ ...form, bboxX1: e.target.value })}
                            />
                        </label>

                        <label>
                            BBox Y1
                            <input
                                type="number"
                                value={form.bboxY1}
                                onChange={(e) => setForm({ ...form, bboxY1: e.target.value })}
                            />
                        </label>

                        <label>
                            BBox X2
                            <input
                                type="number"
                                value={form.bboxX2}
                                onChange={(e) => setForm({ ...form, bboxX2: e.target.value })}
                            />
                        </label>

                        <label>
                            BBox Y2
                            <input
                                type="number"
                                value={form.bboxY2}
                                onChange={(e) => setForm({ ...form, bboxY2: e.target.value })}
                            />
                        </label>

                        <label>
                            图像宽度 (像素)
                            <input
                                type="number"
                                value={form.imgW}
                                onChange={(e) => setForm({ ...form, imgW: e.target.value })}
                            />
                        </label>

                        <label>
                            图像高度 (像素)
                            <input
                                type="number"
                                value={form.imgH}
                                onChange={(e) => setForm({ ...form, imgH: e.target.value })}
                            />
                        </label>

                        <label>
                            YOLO 模型版本
                            <input
                                type="text"
                                value={form.yoloModel}
                                onChange={(e) => setForm({ ...form, yoloModel: e.target.value })}
                            />
                        </label>

                        <label>
                            对比学习模型版本
                            <input
                                type="text"
                                value={form.contrastiveModel}
                                onChange={(e) => setForm({ ...form, contrastiveModel: e.target.value })}
                            />
                        </label>
                    </div>

                    <div style={{ marginBottom: '16px' }}>
                        <label style={{ display: 'block', marginBottom: '8px', fontWeight: '600' }}>
                            上传截图 (可选)
                        </label>
                        <input
                            type="file"
                            accept="image/*"
                            onChange={(e) => setSelectedFile(e.target.files?.[0] || null)}
                            style={{
                                padding: '10px 12px',
                                border: '2px dashed #e5e7eb',
                                borderRadius: '6px',
                                width: '100%',
                                cursor: 'pointer',
                            }}
                        />
                        {selectedFile && (
                            <p style={{ marginTop: '8px', color: '#16a34a', fontSize: '13px' }}>
                                ✅ 已选择: {selectedFile.name}
                            </p>
                        )}
                    </div>

                    <button
                        className="primary"
                        onClick={handleSendEvent}
                        disabled={ingesting}
                        style={{ width: '100%' }}
                    >
                        {ingesting ? '发送中...' : '🚀 发送事件'}
                    </button>
                </div>
            </div>
        </>
    )
}