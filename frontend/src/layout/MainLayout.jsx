import { Layout, Menu } from 'antd';
import { Outlet, useNavigate, useLocation } from 'react-router-dom';
import {
  DashboardOutlined,
  AlertOutlined,
  SettingOutlined,
  RobotOutlined,
} from '@ant-design/icons';

const { Header, Sider, Content } = Layout;

export default function MainLayout() {
  const navigate = useNavigate();
  const location = useLocation();

  const menuItems = [
    {
      key: 'dashboard',
      icon: <DashboardOutlined />,
      label: '仪表盘',
      onClick: () => navigate('/dashboard'),
    },
    {
      key: 'events',
      icon: <AlertOutlined />,
      label: '事件管理',
      onClick: () => navigate('/events'),
    },
    {
      key: 'rules',
      icon: <SettingOutlined />,
      label: '规则管理',
      onClick: () => navigate('/rules'),
    },
    {
      key: 'ai-assistant',
      icon: <RobotOutlined />,
      label: 'AI 助手',
      children: [
        {
          key: 'ai-rule-assistant',
          label: '规则配置助手',
          onClick: () => navigate('/ai-assistant/rule'),
        },
        {
          key: 'ai-history',
          label: '告警解释历史',
          onClick: () => navigate('/ai-assistant/history'),
        },
      ],
    },
  ];

  const getCurrentKey = () => {
    const path = location.pathname;
    if (path.includes('/ai-assistant/rule')) return 'ai-rule-assistant';
    if (path.includes('/ai-assistant')) return 'ai-assistant';
    if (path.includes('/events')) return 'events';
    if (path.includes('/rules')) return 'rules';
    return 'dashboard';
  };

  return (
    <Layout className="min-h-screen">
      <Header className="bg-blue-600 flex items-center">
        <div className="text-white text-xl font-bold">
          驴子交配监测系统
        </div>
      </Header>
      <Layout>
        <Sider width={220} theme="light">
          <Menu
            mode="inline"
            selectedKeys={[getCurrentKey()]}
            defaultOpenKeys={['ai-assistant']}
            items={menuItems}
            className="h-full border-r"
          />
        </Sider>
        <Content className="bg-gray-50">
          <Outlet />
        </Content>
      </Layout>
    </Layout>
  );
}
