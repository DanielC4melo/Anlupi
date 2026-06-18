import React, { useState } from 'react';
import Login from './pages/Login';
import TeacherDashboard from './pages/TeacherDashboard';
import StudentDashboard from './pages/StudentDashboard';
import './App.css';

function App() {
  const [user, setUser] = useState(null);

  const handleLogin = (userData) => setUser(userData);
  const handleLogout = () => setUser(null);

  if (!user) return <Login onLogin={handleLogin} />;

  return (
    <div className="app">
      <header className="app-header">
        <div className="header-brand">Sistema de Avaliação IA</div>
        <div className="header-user">
          <span>{user.nome}</span>
          <span className={`role-badge ${user.role}`}>
            {user.role === 'TEACHER' ? 'Professor' : 'Aluno'}
          </span>
          <button className="btn-logout" onClick={handleLogout}>Sair</button>
        </div>
      </header>
      <main className="app-main">
        {user.role === 'TEACHER'
          ? <TeacherDashboard user={user} />
          : <StudentDashboard user={user} />
        }
      </main>
    </div>
  );
}

export default App;
