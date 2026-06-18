import React, { useState, useEffect } from 'react';
import { getAssignments, createAssignment, getPendingSubmissions, approveSubmission } from '../services/api';

export default function TeacherDashboard({ user }) {
  const [tab, setTab] = useState('pending');
  const [submissions, setSubmissions] = useState([]);
  const [assignments, setAssignments] = useState([]);
  const [selected, setSelected] = useState(null);
  const [loading, setLoading] = useState(false);
  const [msg, setMsg] = useState(null);

  // Formulário nova atividade
  const [form, setForm] = useState({ titulo: '', enunciado: '', criteriosCorrecao: '', notaMaxima: 10 });

  // Formulário aprovação
  const [approval, setApproval] = useState({ notaFinal: '', feedbackFinal: '' });

  const auth = [user.email, user.password];

  useEffect(() => { fetchData(); }, [tab]);

  const fetchData = async () => {
    setLoading(true);
    try {
      if (tab === 'pending') {
        const res = await getPendingSubmissions(...auth);
        setSubmissions(res.data);
      } else if (tab === 'assignments') {
        const res = await getAssignments(...auth);
        setAssignments(res.data);
      }
    } catch (e) {
      setMsg({ type: 'error', text: 'Erro ao carregar dados. Verifique se o backend está rodando.' });
    }
    setLoading(false);
  };

  const handleSelectSubmission = (sub) => {
    setSelected(sub);
    setApproval({
      notaFinal: sub.notaSugerida ?? '',
      feedbackFinal: sub.feedbackSugerido ?? ''
    });
    setMsg(null);
  };

  const handleApprove = async () => {
    if (!approval.notaFinal || !approval.feedbackFinal.trim()) {
      setMsg({ type: 'error', text: 'Preencha a nota e o feedback final.' });
      return;
    }
    try {
      await approveSubmission(selected.id, {
        notaFinal: parseFloat(approval.notaFinal),
        feedbackFinal: approval.feedbackFinal
      }, ...auth);
      setMsg({ type: 'success', text: 'Submissão aprovada e liberada para o aluno!' });
      setSelected(null);
      fetchData();
    } catch (e) {
      setMsg({ type: 'error', text: 'Erro ao aprovar.' });
    }
  };

  const handleCreateAssignment = async (e) => {
    e.preventDefault();
    try {
      await createAssignment({ ...form, notaMaxima: parseFloat(form.notaMaxima), professorId: user.id }, ...auth);
      setMsg({ type: 'success', text: 'Atividade criada com sucesso!' });
      setForm({ titulo: '', enunciado: '', criteriosCorrecao: '', notaMaxima: 10 });
      setTab('assignments');
    } catch (e) {
      setMsg({ type: 'error', text: 'Erro ao criar atividade.' });
    }
  };

  return (
    <div>
      <div className="tabs">
        <div className={`tab ${tab === 'pending' ? 'active' : ''}`} onClick={() => setTab('pending')}>
          Revisão de Submissões
        </div>
        <div className={`tab ${tab === 'assignments' ? 'active' : ''}`} onClick={() => setTab('assignments')}>
          Atividades
        </div>
        <div className={`tab ${tab === 'new' ? 'active' : ''}`} onClick={() => setTab('new')}>
          + Nova Atividade
        </div>
      </div>

      {msg && (
        <div className={`alert alert-${msg.type === 'error' ? 'error' : 'success'}`}>
          {msg.text}
        </div>
      )}

      {/* ---- REVISÃO (split-screen) ---- */}
      {tab === 'pending' && (
        <div className="split">
          <div>
            <div className="card">
              <div className="card-title">Aguardando revisão ({submissions.length})</div>
              {loading && <div className="loading">Carregando...</div>}
              {!loading && submissions.length === 0 && (
                <div className="empty">Nenhuma submissão pendente 🎉</div>
              )}
              {submissions.map(s => (
                <div
                  key={s.id}
                  onClick={() => handleSelectSubmission(s)}
                  style={{
                    padding: '10px 12px',
                    border: '1px solid',
                    borderColor: selected?.id === s.id ? '#185FA5' : '#e5e5e5',
                    borderRadius: 6,
                    marginBottom: 8,
                    cursor: 'pointer',
                    background: selected?.id === s.id ? '#E6F1FB' : '#fff',
                  }}
                >
                  <div style={{ fontWeight: 600, fontSize: 13 }}>{s.assignment?.titulo}</div>
                  <div style={{ fontSize: 12, color: '#666', marginTop: 2 }}>
                    Aluno: {s.aluno?.nome} · Nota sugerida: <strong>{s.notaSugerida ?? '—'}</strong>
                  </div>
                </div>
              ))}
            </div>
          </div>

          <div>
            {selected ? (
              <div className="card">
                <div className="card-title">Revisar: {selected.assignment?.titulo}</div>

                <div className="form-group">
                  <label>Resposta do aluno</label>
                  <div className="feedback-box">{selected.resposta}</div>
                </div>

                <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 12, marginBottom: 14 }}>
                  <div>
                    <div className="nota-box">
                      <div className="nota-value">{selected.notaSugerida ?? '—'}</div>
                      <div className="nota-label">nota sugerida pela IA</div>
                    </div>
                  </div>
                  <div>
                    <div style={{ fontSize: 11, fontWeight: 600, color: '#666', textTransform: 'uppercase', letterSpacing: '.4px', marginBottom: 6 }}>Critérios</div>
                    <div className="feedback-box">{selected.assignment?.criteriosCorrecao}</div>
                  </div>
                </div>

                <div className="form-group">
                  <label>Feedback sugerido pela IA</label>
                  <div className="feedback-box">{selected.feedbackSugerido ?? '—'}</div>
                </div>

                <hr style={{ border: 'none', borderTop: '1px solid #e5e5e5', margin: '16px 0' }} />
                <div style={{ fontSize: 13, fontWeight: 600, marginBottom: 12 }}>Sua avaliação final</div>

                <div className="form-group">
                  <label>Nota final (máx: {selected.assignment?.notaMaxima})</label>
                  <input
                    type="number"
                    min="0"
                    max={selected.assignment?.notaMaxima}
                    step="0.1"
                    value={approval.notaFinal}
                    onChange={e => setApproval(a => ({ ...a, notaFinal: e.target.value }))}
                  />
                </div>
                <div className="form-group">
                  <label>Feedback final</label>
                  <textarea
                    rows={4}
                    value={approval.feedbackFinal}
                    onChange={e => setApproval(a => ({ ...a, feedbackFinal: e.target.value }))}
                    placeholder="Edite ou confirme o feedback da IA..."
                  />
                </div>

                <button className="btn btn-success" onClick={handleApprove}>
                  ✓ Aprovar e liberar para o aluno
                </button>
              </div>
            ) : (
              <div className="card" style={{ textAlign: 'center', padding: 40, color: '#aaa' }}>
                Selecione uma submissão para revisar
              </div>
            )}
          </div>
        </div>
      )}

      {/* ---- LISTA DE ATIVIDADES ---- */}
      {tab === 'assignments' && (
        <div className="card">
          <div className="card-title">Atividades criadas</div>
          {loading && <div className="loading">Carregando...</div>}
          {!loading && assignments.length === 0 && (
            <div className="empty">Nenhuma atividade ainda. Crie a primeira!</div>
          )}
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Título</th>
                  <th>Nota máx.</th>
                  <th>Critérios</th>
                </tr>
              </thead>
              <tbody>
                {assignments.map(a => (
                  <tr key={a.id}>
                    <td><strong>{a.titulo}</strong><br /><span style={{ color: '#666', fontSize: 12 }}>{a.enunciado?.slice(0, 80)}...</span></td>
                    <td>{a.notaMaxima}</td>
                    <td style={{ maxWidth: 200, overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap' }}>{a.criteriosCorrecao}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {/* ---- NOVA ATIVIDADE ---- */}
      {tab === 'new' && (
        <div className="card" style={{ maxWidth: 600 }}>
          <div className="card-title">Criar nova atividade</div>
          <form onSubmit={handleCreateAssignment}>
            <div className="form-group">
              <label>Título</label>
              <input
                value={form.titulo}
                onChange={e => setForm(f => ({ ...f, titulo: e.target.value }))}
                placeholder="Ex: Redação sobre meio ambiente"
                required
              />
            </div>
            <div className="form-group">
              <label>Enunciado</label>
              <textarea
                rows={4}
                value={form.enunciado}
                onChange={e => setForm(f => ({ ...f, enunciado: e.target.value }))}
                placeholder="Descreva a atividade para o aluno..."
                required
              />
            </div>
            <div className="form-group">
              <label>Critérios de correção (usados pela IA)</label>
              <textarea
                rows={4}
                value={form.criteriosCorrecao}
                onChange={e => setForm(f => ({ ...f, criteriosCorrecao: e.target.value }))}
                placeholder="Ex: Avaliar coesão textual (3pts), argumentação (4pts), conclusão (3pts)..."
                required
              />
            </div>
            <div className="form-group">
              <label>Nota máxima</label>
              <input
                type="number"
                min="1"
                max="100"
                value={form.notaMaxima}
                onChange={e => setForm(f => ({ ...f, notaMaxima: e.target.value }))}
                required
              />
            </div>
            <button className="btn btn-primary" type="submit">Criar atividade</button>
          </form>
        </div>
      )}
    </div>
  );
}
