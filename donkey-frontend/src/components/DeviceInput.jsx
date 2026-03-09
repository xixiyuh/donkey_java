import React from 'react'

export default function DeviceInput({ deviceId, onChange, onConfirm }) {
    return (
        <div className="device-input">
            <label>
                设备 ID：
                <input
                    type="text"
                    value={deviceId}
                    onChange={(e) => onChange(e.target.value)}
                    placeholder="例如 rk3588-demo"
                />
            </label>
            <button
                onClick={onConfirm}
                disabled={!deviceId}
            >
                载入设备
            </button>
        </div>
    )
}
