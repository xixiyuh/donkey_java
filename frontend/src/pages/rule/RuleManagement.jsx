import { useState, useEffect } from 'react';
import { Card, Table, Button, Space, Modal, Form, Input, InputNumber, message } from 'antd';
import { RobotOutlined, EditOutlined, PlusOutlined } from '@ant-design/icons';
import { agentAPI } from '../../services/agent';
import request from '../../services/request';

export default function RuleManagement() {
  const [rules, setRules] = useState([]);
  const [loading, setLoading] = useState(false);
  const [aiAssistModalVisible, setAiAssistModalVisible] = useState(false);
  const [editModalVisible, setEditModalVisible] = useState(false);
  const [selectedRule, setSelectedRule] = useState(null);
  const [form] = Form.useForm();

  useEffect(() => {
    fetchRules();
  }, []);

  const fetchRules = async () => {
    setLoading(true);
    try {
      const data = await request.get('/api/rules');
      setRules(data);
    } catch (error) {
      message.error('获取规则列表失败');
    } finally {
      setLoading(false);
    }
  };

  const showAiAssist = (rule = null) => {
    setSelectedRule(rule);
    setAiAssistModalVisible(true);
  };

  const showEditModal = (rule) => {
    setSelectedRule(rule);
    form.setFieldsValue(rule);
    setEditModalVisible(true);
  };

  const columns = [
    {
      title: '设备ID',
      dataIndex: 'deviceId',
      key: 'deviceId',
    },
    {
      title: '上半区比例',
      dataIndex: 'upperRatio',
      key: 'upperRatio',
      width: 120,
    },
    {
      title: '最小面积',
      dataIndex: 'minArea',
      key: 'minArea',
      width: 120,
    },
    {
      title: '10秒最小帧数',
      dataIndex: 'minCount10s',
      key: 'minCount10s',
      width: 130,
    },
    {
      title: '60秒最小帧数',
      dataIndex: 'minCount60s',
      key: 'minCount60s',
      width: 130,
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
            icon={<EditOutlined />}
            onClick={() => showEditModal(record)}
          >
            编辑
          </Button>
          <Button 
            size="small"
            type="primary"
            icon={<RobotOutlined />}
            onClick={() => showAiAssist(record)}
          >
            AI 优化
          </Button>
        </Space>
      ),
    },
  ];

  return (
    <div className="p-6">
      <div className="mb-4 flex justify-between items-center">
        <h2 className="text-2xl font-bold">规则管理</h2>
        <Space>
          <Button 
            type="primary" 
            icon={<RobotOutlined />}
            onClick={() => showAiAssist(null)}
          >
            AI 辅助配置
          </Button>
          <Button 
            icon={<PlusOutlined />}
            onClick={() => showEditModal(null)}
          >
            新建规则
          </Button>
        </Space>
      </div>

      <Table
        columns={columns}
        dataSource={rules}
        rowKey="id"
        loading={loading}
        pagination={{
          pageSize: 10,
        }}
        scroll={{ x: 1000 }}
      />

      {/* AI 辅助配置 Modal */}
      <Modal
        title={
          <span className="text-lg">
            <RobotOutlined className="mr-2 text-blue-500" />
            AI 规则配置助手
          </span>
        }
        open={aiAssistModalVisible}
        onCancel={() => setAiAssistModalVisible(false)}
        footer={null}
        width={1000}
        destroyOnClose
      >
        <AiRuleAssist currentRule={selectedRule} onSuccess={() => {
          setAiAssistModalVisible(false);
          fetchRules();
        }} />
      </Modal>

      {/* 编辑规则 Modal */}
      <Modal
        title="编辑规则"
        open={editModalVisible}
        onCancel={() => setEditModalVisible(false)}
        onOk={() => form.submit()}
      >
        <Form form={form} layout="vertical">
          <Form.Item label="设备ID" name="deviceId" rules={[{ required: true }]}>
            <Input />
          </Form.Item>
          <Form.Item label="上半区比例" name="upperRatio" rules={[{ required: true }]}>
            <InputNumber min={0} max={1} step={0.1} style={{ width: '100%' }} />
          </Form.Item>
          <Form.Item label="最小面积" name="minArea" rules={[{ required: true }]}>
            <InputNumber min={0} style={{ width: '100%' }} />
          </Form.Item>
          <Form.Item label="10秒最小帧数" name="minCount10s" rules={[{ required: true }]}>
            <InputNumber min={0} style={{ width: '100%' }} />
          </Form.Item>
          <Form.Item label="60秒最小帧数" name="minCount60s" rules={[{ required: true }]}>
            <InputNumber min={0} style={{ width: '100%' }} />
          </Form.Item>
        </Form>
      </Modal>
    </div>
  );
}

// AI 辅助配置子组件
function AiRuleAssist({ currentRule, onSuccess }) {
  const [instruction, setInstruction] = useState('');
  const [response, setResponse] = useState(null);
  const [loading, setLoading] = useState(false);

  const handleSubmit = async () => {
    if (!instruction.trim()) {
      message.warning('请输入需求描述');
      return;
    }

    setLoading(true);
    try {
      const data = await agentAPI.assistRule({
        deviceId: currentRule?.deviceId || 'NEW_DEVICE',
        naturalLanguageRequirement: instruction,
        currentRule: currentRule,
        needConflictCheck: true
      });
      setResponse(data);
      message.success('规则配置生成成功!');
    } catch (error) {
      message.error('生成失败: ' + error.message);
    } finally {
      setLoading(false);
    }
  };

  const handleApply = async () => {
    try {
      await request.post('/api/rules', response.suggestedRule);
      message.success('规则应用成功!');
      onSuccess();
    } catch (error) {
      message.error('应用失败: ' + error.message);
    }
  };

  return (
    <div className="space-y-4">
      <Input.TextArea
        rows={3}
        placeholder="请描述您的需求，例如：提高检测灵敏度，减少10秒内的帧数要求"
        value={instruction}
        onChange={(e) => setInstruction(e.target.value)}
      />
      <Button 
        type="primary" 
        onClick={handleSubmit} 
        loading={loading}
      >
        生成配置
      </Button>

      {response && (
        <Card size="small" className="mt-4">
          <div className="space-y-3">
            <div className="bg-blue-50 p-3 rounded">
              <p className="text-sm text-gray-700">{response.explanation}</p>
            </div>
            {response.recommendApply && (
              <Button type="primary" onClick={handleApply}>
                应用此配置
              </Button>
            )}
          </div>
        </Card>
      )}
    </div>
  );
}
