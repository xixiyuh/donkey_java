import { useState, useEffect } from 'react';
import { Table, Button, Space, Modal, Tag, message } from 'antd';
import { QuestionCircleOutlined, EyeOutlined } from '@ant-design/icons';
import AlertExplain from '../ai-assistant/AlertExplain';
import request from '../../services/request';

export default function EventList() {
  const [events, setEvents] = useState([]);
  const [loading, setLoading] = useState(false);
  const [explainModalVisible, setExplainModalVisible] = useState(false);
  const [selectedEvent, setSelectedEvent] = useState(null);

  useEffect(() => {
    fetchEvents();
  }, []);

  const fetchEvents = async () => {
    setLoading(true);
    try {
      const data = await request.get('/api/events/effective');
      setEvents(data);
    } catch (error) {
      message.error('获取事件列表失败');
    } finally {
      setLoading(false);
    }
  };

  const showExplainModal = (record) => {
    setSelectedEvent(record);
    setExplainModalVisible(true);
  };

  const columns = [
    {
      title: 'ID',
      dataIndex: 'id',
      key: 'id',
      width: 80,
    },
    {
      title: '设备ID',
      dataIndex: 'deviceId',
      key: 'deviceId',
      width: 150,
    },
    {
      title: '事件时间',
      dataIndex: 'eventTime',
      key: 'eventTime',
      width: 180,
    },
    {
      title: '触发原因',
      dataIndex: 'reason',
      key: 'reason',
      ellipsis: true,
      render: (text) => (
        <span className="text-gray-600 text-sm">{text}</span>
      ),
    },
    {
      title: '状态',
      key: 'status',
      width: 100,
      render: () => (
        <Tag color="red">已触发</Tag>
      ),
    },
    {
      title: '操作',
      key: 'action',
      width: 200,
      fixed: 'right',
      render: (_, record) => (
        <Space>
          <Button 
            size="small" 
            icon={<EyeOutlined />}
          >
            查看详情
          </Button>
          <Button 
            size="small" 
            type="primary"
            icon={<QuestionCircleOutlined />}
            onClick={() => showExplainModal(record)}
          >
            AI 解释
          </Button>
        </Space>
      ),
    },
  ];

  return (
    <div className="p-6">
      <div className="mb-4 flex justify-between items-center">
        <h2 className="text-2xl font-bold">有效事件列表</h2>
        <Button onClick={fetchEvents}>刷新</Button>
      </div>

      <Table
        columns={columns}
        dataSource={events}
        rowKey="id"
        loading={loading}
        pagination={{
          pageSize: 10,
          showSizeChanger: true,
          showTotal: (total) => `共 ${total} 条记录`,
        }}
        scroll={{ x: 1200 }}
      />

      {/* AI 解释 Modal */}
      <Modal
        title={
          <span className="text-lg">
            <QuestionCircleOutlined className="mr-2 text-blue-500" />
            AI 告警解释
          </span>
        }
        open={explainModalVisible}
        onCancel={() => setExplainModalVisible(false)}
        footer={null}
        width={900}
        destroyOnClose
      >
        {selectedEvent && (
          <AlertExplain effectiveEvent={selectedEvent} />
        )}
      </Modal>
    </div>
  );
}
