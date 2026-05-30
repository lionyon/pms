import { NavLink, Outlet } from 'react-router-dom';

const navItems = [
  { to: '/', label: '仪表盘', icon: '📊' },
  { to: '/projects', label: '项目管理', icon: '📋' },
  { to: '/suppliers', label: '供应商管理', icon: '🏭' },
];

export default function Layout() {
  return (
    <div className="flex h-screen bg-gray-50">
      <aside className="w-60 bg-slate-800 text-white flex flex-col shrink-0">
        <div className="px-5 py-6 border-b border-slate-700">
          <h1 className="text-lg font-bold tracking-wide">🚗 汽车配件项目管理系统</h1>
          <p className="text-xs text-slate-400 mt-1">APQP 全流程管理</p>
        </div>
        <nav className="flex-1 py-4">
          {navItems.map((item) => (
            <NavLink
              key={item.to}
              to={item.to}
              end={item.to === '/'}
              className={({ isActive }) =>
                `flex items-center gap-3 px-5 py-3 mx-2 rounded-lg text-sm transition-colors ${
                  isActive ? 'bg-blue-600 text-white' : 'text-slate-300 hover:bg-slate-700 hover:text-white'
                }`
              }
            >
              <span className="text-lg">{item.icon}</span>
              {item.label}
            </NavLink>
          ))}
        </nav>
        <div className="px-5 py-4 border-t border-slate-700 text-xs text-slate-500">
          v1.0.0 · APQP管理系统
        </div>
      </aside>
      <main className="flex-1 overflow-auto">
        <div className="p-6">
          <Outlet />
        </div>
      </main>
    </div>
  );
}