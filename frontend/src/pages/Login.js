import React, { useState } from 'react';

// Usuários pré-cadastrados pelo DataInitializer do backend
const USERS = [
  { email: 'professor@escola.com', password: '123456', nome: 'Prof. Maria Silva', role: 'TEACHER', id: 1 },
  { email: 'aluno@escola.com',     password: '123456', nome: 'João Aluno',        role: 'STUDENT', id: 2 },
];

export default function Login({ onLogin }) {
  const [email, setEmail]     = useState('');
  const [password, setPassword] = useState('');
  const [error, setError]     = useState('');

  const handleSubmit = (e) => {
    e.preventDefault();
    const user = USERS.find(u => u.email === email && u.password === password);
    if (user) {
      onLogin(user);
    } else {
      setError('E-mail ou senha incorretos.');
    }
  };

  return (
    <div style={{
      minHeight: '100vh', display: 'flex', alignItems: 'center',
      justifyContent: 'center', background: '#f5f5f5'
    }}>
      <div style={{ width: 360 }}>
        <div style={{ textAlign: 'center', marginBottom: 28 }}>
          <div style={{ fontSize: 22, fontWeight: 700, color: '#185FA5' }}>Sistema de Avaliação IA</div>
          <div style={{ fontSize: 13, color: '#999', marginTop: 4 }}>Human-in-the-Loop</div>
        </div>

        <div className="card">
          <div className="card-title">Entrar</div>

          {error && <div className="alert alert-error">{error}</div>}

          <form onSubmit={handleSubmit}>
            <div className="form-group">
              <label>E-mail</label>
              <input
                type="email"
                value={email}
                onChange={e => setEmail(e.target.value)}
                placeholder="seu@email.com"
                required
              />
            </div>
            <div className="form-group">
              <label>Senha</label>
              <input
                type="password"
                value={password}
                onChange={e => setPassword(e.target.value)}
                placeholder="••••••"
                required
              />
            </div>
            <button className="btn btn-primary" type="submit" style={{ width: '100%', justifyContent: 'center', marginTop: 4 }}>
              Entrar
            </button>
          </form>
        </div>

        <div style={{ background: '#fff', border: '1px solid #e5e5e5', borderRadius: 8, padding: 14, marginTop: 12 }}>
          <div style={{ fontSize: 11, color: '#999', fontWeight: 600, marginBottom: 8, textTransform: 'uppercase' }}>Contas de teste</div>
          {USERS.map(u => (
            <div
              key={u.email}
              onClick={() => { setEmail(u.email); setPassword(u.password); }}
              style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center',
                padding: '6px 0', cursor: 'pointer', borderBottom: '1px solid #f0f0f0' }}
            >
              <span style={{ fontSize: 12, color: '#333' }}>{u.email}</span>
              <span className={`badge ${u.role === 'TEACHER' ? 'badge-released' : 'badge-submitted'}`} style={{ fontSize: 10 }}>
                {u.role === 'TEACHER' ? 'Professor' : 'Aluno'}
              </span>
            </div>
          ))}
          <div style={{ fontSize: 11, color: '#bbb', marginTop: 8 }}>Clique para preencher automaticamente</div>
        </div>
      </div>
    </div>
  );
}
