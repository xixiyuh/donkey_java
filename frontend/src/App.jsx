import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import MainLayout from './layout/MainLayout';
import EventList from './pages/event/EventList';
import RuleManagement from './pages/rule/RuleManagement';
import RuleAssistant from './pages/ai-assistant/RuleAssistant';

function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/" element={<MainLayout />}>
          <Route index element={<Navigate to="/events" replace />} />
          <Route path="events" element={<EventList />} />
          <Route path="rules" element={<RuleManagement />} />
          <Route path="ai-assistant/rule" element={<RuleAssistant />} />
          <Route path="dashboard" element={<div className="p-6">仪表盘开发中...</div>} />
          <Route path="ai-assistant/history" element={<div className="p-6">历史记录开发中...</div>} />
        </Route>
      </Routes>
    </BrowserRouter>
  );
}

export default App;
