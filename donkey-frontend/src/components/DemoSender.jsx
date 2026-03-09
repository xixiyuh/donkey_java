import React, { useState } from 'react'
import { API_BASE } from '../api.js'

export default function DemoSender({ deviceId, onSent }) {
    const [file, setFile] = useState(null)
    const [sending, setSending] = useState(false)

    const handleFileChange = (e) => {
        const f = e.target.files && e.target.files[0]
        setFile(f || null)
    }

    const handleSend = async () => {
        if (!deviceId) {
            alert('请先在上方输入设备 ID 并点击“载入设备”')
            return
        }

        // 未选择文件时，提醒一下
        if (!file) {
            const ok = window.confirm(
                '当前未选择截图，将只发送事件数据（screenshotUrl 为空）。是否继续？'
            )
            if (!ok) return
        }

        setSending(true)
        try {
            let screenshotUrl = ''

            // 1）如有文件，先上传
            if (file) {
                const formData = new FormData()
                formData.append('file', file)

                const uploadRes = await fetch(`${API_BASE}/assets/upload`, {
                    method: 'POST',
                    body: formData,
                })

                // 这里是关键：后端返回的是字符串 URL，不是 JSON
                const uploadText = await uploadRes.text()

                if (!uploadRes.ok) {
                    console.error('上传失败，状态码：', uploadRes.status, '响应内容：', uploadText)
                    alert('截图上传失败：HTTP ' + uploadRes.status + ' ' + uploadText)
                    setSending(false)
                    return
                }

                screenshotUrl = uploadText.trim()
            }

            // 2）组装 Demo 事件
            const payload = {
                deviceId,
                videoId: 'cam1',
                frameIndex: Date.now(),
                ts: new Date().toISOString(),
                yoloConf: 0.86,
                contrastiveProb: 0.78,
                bbox: { x1: 420, y1: 380, x2: 650, y2: 560 },
                center: { x: 535, y: 470 },
                imgSize: { w: 1920, h: 1080 },
                model: { yolo: '0710', contrastive: 'ep21', version: 'v1' },
                screenshotUrl: screenshotUrl || '',
            }

            const res = await fetch(`${API_BASE}/ingest/mating-events`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(payload),
            })

            let data = null
            try {
                data = await res.json()
            } catch (e) {
                // 如果后端暂时不是 JSON，就忽略解析错误
                console.warn('解析 ingest 响应 JSON 失败：', e)
            }

            if (!res.ok) {
                console.error('ingest 失败，状态码：', res.status, '响应：', data)
                alert(
                    '发送失败：HTTP ' +
                    res.status +
                    (data ? ': ' + JSON.stringify(data) : '')
                )
                setSending(false)
                return
            }

            alert('发送成功：' + (data ? JSON.stringify(data) : ''))

            // 成功后通知父组件刷新列表
            if (onSent) {
                onSent()
            }
        } catch (e) {
            console.error('发送 Demo 事件时发生异常：', e)
            alert('发送异常：' + e.message)
        } finally {
            setSending(false)
        }
    }

    return (
        <div className="demo-sender">
            <h3>Demo 事件发送</h3>
            <div className="demo-row">
                <label>当前设备：</label>
                <span>{deviceId || '(未载入设备)'}</span>
            </div>
            <div className="demo-row">
                <label>截图文件：</label>
                <input type="file" accept="image/*" onChange={handleFileChange} />
            </div>
            <button onClick={handleSend} disabled={sending || !deviceId}>
                {sending ? '发送中...' : '发送 Demo 事件'}
            </button>
        </div>
    )
}
