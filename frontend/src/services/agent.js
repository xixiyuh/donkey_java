import request from './request';

export const agentAPI = {
  /**
   * 规则配置辅助
   */
  assistRule: (data) => {
    return request.post('/api/agent/rule-assist', data);
  },

  /**
   * 告警解释
   */
  explainAlert: (data) => {
    return request.post('/api/agent/alert-explain', data);
  },
import request from './request';

/**
 * AI Agent 相关 API
 */
export const agentAPI = {
  /**
   * 规则配置辅助
   * @param {Object} data - 请求参数
   * @param {string} data.deviceId - 设备ID
   * @param {string} data.naturalLanguageRequirement - 自然语言需求描述
   * @param {Object} data.currentRule - 当前规则(可选)
   * @param {boolean} data.needConflictCheck - 是否需要冲突检测
   * @returns {Promise<Object>} 规则配置响应
   */
  assistRule: (data) => {
    return request.post('/api/agent/rule-assist', data);
  },

  /**
   * 告警解释
   * @param {Object} data - 请求参数
   * @param {Object} data.effectiveEvent - 有效事件对象
   * @param {Object} data.appliedRule - 应用的规则(可选)
   * @param {Array} data.recentSimilarEvents - 最近相似事件列表(可选)
   * @param {boolean} data.needActionAdvice - 是否需要处置建议
   * @returns {Promise<Object>} 告警解释响应
   */
  explainAlert: (data) => {
    return request.post('/api/agent/alert-explain', data);
  },

  /**
   * 自动优化规则(闭环优化)
   * @param {Object} data - 请求参数
   * @param {Object} data.effectiveEvent - 有效事件对象
   * @param {Object} data.appliedRule - 应用的规则
   * @returns {Promise<Object>} 优化后的规则配置
   */
  autoOptimize: (data) => {
    return request.post('/api/agent/auto-optimize', data);
  },
};

/**
 * 默认导出(也可以使用命名导出)
 */
export default agentAPI;
  /**
   * 自动优化规则
   */
  autoOptimize: (data) => {
    return request.post('/api/agent/auto-optimize', data);
  }
};
