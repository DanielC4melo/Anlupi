# Sistema de Avaliação Assistida por IA (Human-in-the-Loop)

## Pré-requisitos

- Java 17 (verifique: `java -version`)
- Maven 3.8+ (verifique: `mvn -version`)
- Node.js 18+ (verifique: `node -v`)
- npm (verifique: `npm -v`)
- Chave de API do Google Gemini (gratuita em: https://aistudio.google.com/app/apikey)

---

## Passo 1 — Configurar a chave do Gemini

Abra o arquivo:
```
backend/src/main/resources/application.properties
```

Substitua `SUA_CHAVE_AQUI` pela sua chave real:
```
gemini.api.key=AIzaSy...sua_chave_aqui
```

**Ou** use variável de ambiente (mais seguro):
```bash
# No terminal do backend, antes de rodar:
export GEMINI_API_KEY=AIzaSy...sua_chave_aqui
```

---

## Passo 2 — Rodar o Backend

Abra um terminal na pasta `backend/`:

```bash
cd backend
mvn spring-boot:run
```

Aguarde aparecer:
```
Started HitlApplication in X.XXX seconds
```

O backend estará em: http://localhost:8080

**Contas criadas automaticamente:**
| Perfil     | E-mail                   | Senha  |
|------------|--------------------------|--------|
| Professor  | professor@escola.com     | 123456 |
| Aluno      | aluno@escola.com         | 123456 |

**Console do banco H2** (para inspecionar dados):
http://localhost:8080/h2-console
- JDBC URL: `jdbc:h2:mem:avaliacaodb`
- User: `sa` / Senha: *(vazio)*

---

## Passo 3 — Rodar o Frontend

Abra **outro terminal** na pasta `frontend/`:

```bash
cd frontend
npm install
npm start
```

O navegador abrirá automaticamente em: http://localhost:3000

---

## Como usar o sistema

### Fluxo completo:

1. **Login como Professor** → crie uma atividade na aba "+ Nova Atividade"
2. **Login como Aluno** → responda a atividade criada
3. A IA (Gemini) avalia automaticamente e sugere nota + feedback
4. **Volte como Professor** → aba "Revisão de Submissões" → edite se necessário → aprove
5. **Volte como Aluno** → aba "Minhas Notas" → veja a nota e feedback finais

---

## Estrutura do projeto

```
avaliacao-ia/
├── backend/                          # Spring Boot (Java 17)
│   ├── pom.xml
│   └── src/main/java/com/avaliacao/hitl/
│       ├── HitlApplication.java      # Ponto de entrada
│       ├── model/                    # Entidades JPA
│       │   ├── User.java
│       │   ├── Assignment.java
│       │   └── Submission.java
│       ├── repository/               # Spring Data JPA
│       ├── service/
│       │   ├── GeminiService.java    # Integração com IA
│       │   ├── AssignmentService.java
│       │   └── SubmissionService.java
│       ├── controller/               # Endpoints REST
│       │   ├── AssignmentController.java
│       │   └── SubmissionController.java
│       └── config/
│           ├── SecurityConfig.java   # Spring Security + CORS
│           └── DataInitializer.java  # Seed de dados de teste
│
└── frontend/                         # React 18
    └── src/
        ├── App.js                    # Roteamento + autenticação
        ├── App.css                   # Estilos globais
        ├── pages/
        │   ├── Login.js
        │   ├── TeacherDashboard.js   # Split-screen de revisão
        │   └── StudentDashboard.js   # Envio + visualização de notas
        └── services/
            └── api.js                # Chamadas HTTP para o backend
```

---

## API REST — Endpoints

| Método | Endpoint                        | Descrição                        | Perfil    |
|--------|---------------------------------|----------------------------------|-----------|
| POST   | /api/assignments                | Criar atividade                  | Professor |
| GET    | /api/assignments                | Listar atividades                | Todos     |
| POST   | /api/submissions                | Aluno envia resposta (IA avalia) | Aluno     |
| GET    | /api/submissions/pending        | Listar submissões pendentes      | Professor |
| PUT    | /api/submissions/{id}/approve   | Aprovar com nota e feedback      | Professor |
| GET    | /api/submissions/released       | Ver notas liberadas              | Aluno     |

---

## Problemas comuns

**Backend não inicia:**
- Verifique `java -version` → precisa ser Java 17+
- Verifique se a porta 8080 está livre: `lsof -i :8080`

**Erro 401 nas chamadas da API:**
- O frontend usa Basic Auth. Verifique se as credenciais no Login.js batem com o DataInitializer.java

**IA retorna erro:**
- Verifique se a `GEMINI_API_KEY` está correta no application.properties
- O sistema tem fallback: se a IA falhar, a submissão fica com nota 0 e mensagem de erro, permitindo que o professor avalie manualmente

**Frontend não conecta ao backend:**
- Confirme que o backend está rodando na porta 8080
- O `proxy` no package.json redireciona `/api/*` automaticamente
