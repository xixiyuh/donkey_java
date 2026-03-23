import { useState, useEffect } from 'react';
import { Card, Timeline, Descriptions, Tag, List, Badge, Spin, Empty } from 'antd';
import { ExclamationCircleOutlined, CheckCircleOutlined, WarningOutlined } from '@ant-design/icons';
import { agentAPI } from '../../services/agent';

export default function AlertExplain({ eventId, effectiveEvent }) {
  const [explanation, setExplanation] = useState(null);
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    if (effectiveEvent) {
      fetchExplanation();
    }
  }, [effectiveEvent]);

  const fetchExplanation = async () => {
    setLoading(true);
    try {
      const data = await agentAPI.explainAlert({
        effectiveEvent: effectiveEvent,
        needActionAdvice: true
      });
      setExplanation(data);
    } catch (error) {
      console.error('获取解释失败:', error);
    } finally {
      setLoading(false);
    }
  };

  if (loading) {
    return (
      <div className="text-center py-12">
        <Spin size="large" tip="AI 正在分析告警原因..." />
      </div>
    );
  }

  if (!explanation) {
    return (
      <Empty description="暂无告警解释数据" />
    );
  }

  const getSeverityColor = (level) => {
    switch (level) {
      case '高': return 'red';
      case '中': return 'orange';
      case '低': return 'green';
      default: return 'blue';
    }
  };

  const getPriorityColor = (priority) => {
    if (priority <= 1) return 'red';
    if (priority <= 2) return 'orange';
    return 'blue';
  };

  return (
    <div className="space-y-4">
      <Card 
        title={
          <span>
            <ExclamationCircleOutlined className="mr-2" />
            告警原因分析
          </span>
        }
        size="small"
      >
        <div className="whitespace-pre-wrap text-gray-700">
          {explanation.triggerReasonExplanation}
        </div>
      </Card>

      <Card 
        title="🎯 关键触发因素"
        size="small"
      >
        <List
          dataSource={explanation.keyFactors || []}
          renderItem={(item) => (
            <List.Item>
              <Descriptions size="small" column={1} className="w-full">
                <Descriptions.Item label="因素名称">
                  <span className="font-semibold">{item.factorName}</span>
                </Descriptions.Item>
                <Descriptions.Item label="实际值">
                  <Tag color="blue">{item.actualValue}</Tag>
                </Descriptions.Item>
                <Descriptions.Item label="阈值">
                  <Tag color="orange">{item.thresholdValue}</Tag>
                </Descriptions.Item>
                <Descriptions.Item label="影响程度">
                  <Badge 
                    status={item.impact?.includes('关键') ? 'error' : 'warning'} 
                    text={item.impact} 
                  />
                </Descriptions.Item>
              </Descriptions>
            </List.Item>
          )}
        />
      </Card>

      <Card 
        title={
          <span>
            📊 严重程度：
            <Tag 
              color={getSeverityColor(explanation.severityLevel)}
              className="ml-2"
            >
              {explanation.severityLevel}
            </Tag>
          </span>
        }
        size="small"
      >
        {explanation.actionAdvices && explanation.actionAdvices.length > 0 ? (
          <Timeline
            items={explanation.actionAdvices.map((advice) => ({
              color: getPriorityColor(advice.priority),
              children: (
                <div>
                  <div className="font-semibold text-base">
                    优先级 {advice.priority}: {advice.action}
                  </div>
                  <div className="text-gray-600 text-sm mt-1">
                    {advice.reason}
                  </div>
                </div>
              )
            }))}
          />
        ) : (
          <Empty description="暂无处置建议" image={Empty.PRESENTED_IMAGE_SIMPLE} />
        )}
      </Card>

      <Card 
        title={
          <span>
            <WarningOutlined className="mr-2" />
            规则优化建议
          </span>
        }
        size="small"
      >
        <div className="bg-blue-50 border-l-4 border-blue-400 p-4">
          <p className="text-gray-700">
            {explanation.ruleOptimizationSuggestion}
          </p>
        </div>
      </Card>
    </div>
  );
}
