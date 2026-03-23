import { useState } from 'react';
import { Card, Input, Button, Alert, Descriptions, Space, Spin, message } from 'antd';
import { RobotOutlined, ThunderboltOutlined, CheckCircleOutlined } from '@ant-design/icons';
import { agentAPI } from '../../services/agent';

export default function RuleAssistant() {
  const [instruction, setInstruction] = useState('');
  const [deviceId, setDeviceId] = useState('');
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
        deviceId: deviceId || 'DEFAULT_DEVICE',
        naturalLanguageRequirement: instruction,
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

  return (
    <div className="p-6 max-w-6xl mx-auto">
      <Card 
        title={
          <span className="text-xl">
            <RobotOutlined className="mr-2" />
            AI 规则配置助手
          </span>
        }
        className="shadow-lg"
      >
        {/* 输入区 */}
        <div className="space-y-4">
          <div>
            <label className="block text-sm font-medium mb-2">设备ID (可选)</label>
            <Input
              placeholder="留空使用默认设备"
              value={deviceId}
              onChange={(e) => setDeviceId(e.target.value)}
              className="max-w-md"
            />
          </div>

          <div>
            <label className="block text-sm font-medium mb-2">需求描述</label>
            <Input.TextArea
              rows={4}
              placeholder="请用自然语言描述您的需求，例如：&#10;• 我希望只在驴子在栏杆上方活动且持续10秒以上时才触发告警&#10;• 设置最小面积为8000，10秒内至少5次触发"
              value={instruction}
              onChange={(e) => setInstruction(e.target.value)}
              className="font-mono"
            />
          </div>

          <Button 
            type="primary" 
            icon={<ThunderboltOutlined />}
            onClick={handleSubmit} 
            loading={loading}
            size="large"
          >
            生成规则配置
          </Button>
        </div>

        {/* 结果展示区 */}
        {loading && (
          <div className="text-center py-12">
            <Spin size="large" tip="AI 正在分析您的需求..." />
          </div>
        )}

        {!loading && response && (
          <div className="mt-8 space-y-6">
            {/* AI 解释 */}
            <Alert 
              message="AI 解释" 
              description={
                <div className="whitespace-pre-wrap">{response.explanation}</div>
              }
              type="info" 
              showIcon 
              icon={<RobotOutlined />}
            />

            {/* 建议的规则参数 */}
            <Card 
              title="📋 建议的规则参数" 
              size="small"
              className="border-blue-200"
            >
              <Descriptions column={2} bordered>
                <Descriptions.Item label="上半区比例">
                  {response.suggestedRule?.upperRatio || 'N/A'}
                </Descriptions.Item>
                <Descriptions.Item label="最小面积">
                  {response.suggestedRule?.minArea || 'N/A'} 像素²
                </Descriptions.Item>
                <Descriptions.Item label="最小宽高比">
                  {response.suggestedRule?.minAspectRatio || 'N/A'}
                </Descriptions.Item>
                <Descriptions.Item label="最大宽高比">
                  {response.suggestedRule?.maxAspectRatio || 'N/A'}
                </Descriptions.Item>
                <Descriptions.Item label="10秒最小帧数">
                  {response.suggestedRule?.minCount10s || 'N/A'} 帧
                </Descriptions.Item>
                <Descriptions.Item label="60秒最小帧数">
                  {response.suggestedRule?.minCount60s || 'N/A'} 帧
                </Descriptions.Item>
                <Descriptions.Item label="最大位置方差">
                  {response.suggestedRule?.maxPositionVar || 'N/A'}
                </Descriptions.Item>
                <Descriptions.Item label="去重时间">
                  {response.suggestedRule?.dedupTimeSec || 'N/A'} 秒
                </Descriptions.Item>
              </Descriptions>
            </Card>

            {/* 参数建议 */}
            {response.parameterSuggestions?.length > 0 && (
              <Card 
                title="💡 参数优化建议" 
                size="small"
                className="border-yellow-200"
              >
                <div className="space-y-2">
                  {response.parameterSuggestions.map((s, i) => (
                    <Alert 
                      key={i}
                      message={`${s.parameterName}: ${s.suggestedValue}`}
                      description={s.reason}
                      type="warning"
                      showIcon
                    />
                  ))}
                </div>
              </Card>
            )}

            {/* 冲突警告 */}
            {response.conflictWarnings?.length > 0 && (
              <Card 
                title="⚠️ 冲突检测" 
                size="small"
                className="border-red-200"
              >
                <div className="space-y-2">
                  {response.conflictWarnings.map((w, i) => (
                    <Alert 
                      key={i}
                      message={`${w.warningType}: ${w.description}`}
                      description={w.suggestion}
                      type="error"
                      showIcon
                    />
                  ))}
                </div>
              </Card>
            )}

            {/* 操作按钮 */}
            <div className="flex justify-end">
              <Space>
                <Button onClick={() => setResponse(null)}>
                  重新生成
                </Button>
                <Button 
                  type="primary" 
                  icon={<CheckCircleOutlined />}
                  disabled={!response.recommendApply}
                >
                  {response.recommendApply ? '应用此配置' : '存在冲突,不建议应用'}
                </Button>
              </Space>
            </div>
          </div>
        )}
      </Card>
    </div>
  );
}
