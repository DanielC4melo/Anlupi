import React, { useState, useEffect } from 'react';
import { getAssignments, submitAnswer, getReleasedSubmissions } from '../services/api';

export default function StudentDashboard({ user }) {
  const [tab, setTab] = useState('assignments');
  const [assignments, setAssignments] = useState([]);
  const [results, setResults] = useState([]);
  const [loading, setLoading] = useState(false);
  const [msg, setMsg] = useState(null);
  const [submitting, setSubmitting] = useState(false);

  // Atividade selecionada para responder
  const [selected, setSelected] = useState(null);
  const [resposta, setResposta] = useState('');

  const auth = [user.email, user.password];

  useEffect(() => { fetchData(); }, [tab]);

  const fetchData = async () => {
    setLoading(true);
    setMsg(null);
    try {
      if (tab === 'assignments') {
        const res = await getAssignments(...auth);
        setAssignments(res.data);
      } else if (tab === 'results') {
        const res = await getReleasedSubmissions(user.id, ...auth);
        setResults(res.data);
      }
    } catch (e) {
      setMsg({ type: 'error', text: 'Erro ao carregar dados. Verifique se o backend está rodando.' });
    }
    setLoading(false);
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!resposta.trim()) {
      setMsg({ type: 'error', text: 'Escreva sua resposta antes de enviar.' });
      return;
    }
    setSubmitting(true);
    setMsg({ type: 'info', text: 'Enviando resposta e aguardando avaliação da IA... (pode levar alguns segundos)' });
    try {
      await submitAnswer({ assignmentId: selected.id, alunoId: user.id, resposta }, ...auth);
      setMsg({ type: 'success', text: 'Resposta enviada! Aguarde a revisão do professor.' });
      setSelected(null);
      setResposta('');
    } catch (e) {
      setMsg({ type: 'error', text: 'Erro ao enviar resposta.' });
    }
    setSubmitting(false);
  };

  return (
    <div>
      <div className="tabs">
        <div className={`tab ${tab === 'assignments' ? 'active' : ''}`} onClick={() => { setTab('assignments'); setSelected(null); }}>
          Atividades disponíveis
        </div>
        <div className={`tab ${tab === 'results' ? 'active' : ''}`} onClick={() => setTab('results')}>
          Minhas notas
        </div>
      </div>

      {msg && (
        <div className={`alert alert-${msg.type === 'error' ? 'error' : msg.type === 'info' ? 'info' : 'success'}`}>
          {msg.text}
        </div>
      )}

      {/* ---- ATIVIDADES ---- */}
      {tab === 'assignments' && !selected && (
        <div>
          {loading && <div className="loading">Carregando...</div>}
          {!loading && assignments.length === 0 && (
            <div className="empty">Nenhuma atividade disponível ainda.</div>
          )}
          <div style={{ display: 'grid', gap: 12 }}>
            {assignments.map(a => (
              <div className="card" key={a.id} style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start' }}>
                <div>
                  <div style={{ fontWeight: 600, fontSize: 15, marginBottom: 6 }}>{a.titulo}</div>
                  <div style={{ fontSize: 13, color: '#555', lineHeight: 1.5, marginBottom: 8 }}>{a.enunciado}</div>
                  <span className="badge badge-submitted">Nota máxima: {a.notaMaxima} pts</span>
                </div>
                <button className="btn btn-primary" style={{ marginLeft: 16, flexShrink: 0 }} onClick={() => { setSelected(a); setMsg(null); }}>
                  Responder
                </button>
              </div>
            ))}
          </div>
        </div>
      )}

      {/* ---- FORMULÁRIO DE RESPOSTA ---- */}
      {tab === 'assignments' && selected && (
        <div className="card" style={{ maxWidth: 700 }}>
          <button className="btn" style={{ marginBottom: 16 }} onClick={() => { setSelected(null); setMsg(null); }}>
            ← Voltar
          </button>
          <div className="card-title">{selected.titulo}</div>
          <div style={{ fontSize: 13, color: '#555', lineHeight: 1.6, marginBottom: 16, padding: '12px', background: '#f9f9f9', borderRadius: 6 }}>
            {selected.enunciado}
          </div>
          <form onSubmit={handleSubmit}>
            <div className="form-group">
              <label>Sua resposta</label>
              <textarea
                rows={8}
                value={resposta}
                onChange={e => setResposta(e.target.value)}
                placeholder="Escreva sua resposta aqui..."
                required
              />
            </div>
            <div style={{ display: 'flex', alignItems: 'center', gap: 12 }}>
              <button className="btn btn-primary" type="submit" disabled={submitting}>
                {submitting ? 'Enviando...' : 'Enviar resposta'}
              </button>
              <span style={{ fontSize: 12, color: '#999' }}>
                A IA irá gerar uma sugestão de nota automaticamente
              </span>
            </div>
          </form>
        </div>
      )}

      {/* ---- RESULTADOS ---- */}
      {tab === 'results' && (
        <div>
          {loading && <div className="loading">Carregando...</div>}
          {!loading && results.length === 0 && (
            <div className="empty">Nenhuma nota liberada ainda.</div>
          )}
          {results.map(r => (
            <div className="card" key={r.id}>
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', marginBottom: 14 }}>
                <div>
                  <div style={{ fontWeight: 600, fontSize: 15 }}>{r.assignment?.titulo}</div>
                  <div style={{ fontSize: 12, color: '#999', marginTop: 2 }}>
                    Entregue em: {r.dataEntrega ? new Date(r.dataEntrega).toLocaleString('pt-BR') : '—'}
                  </div>
                </div>
                <span className="badge badge-released">Liberado</span>
              </div>

              <div style={{ display: 'grid', gridTemplateColumns: '120px 1fr', gap: 16, alignItems: 'start' }}>
                <div className="nota-box" style={{ textAlign: 'center' }}>
                  <div className="nota-value">{r.notaFinal}</div>
                  <div className="nota-label">de {r.assignment?.notaMaxima} pts</div>
                </div>
                <div>
                  <div style={{ fontSize: 11, fontWeight: 600, color: '#666', textTransform: 'uppercase', letterSpacing: '.4px', marginBottom: 6 }}>Feedback do professor</div>
                  <div className="feedback-box">{r.feedbackFinal}</div>
                </div>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
