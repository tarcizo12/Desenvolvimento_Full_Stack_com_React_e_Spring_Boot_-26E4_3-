import { useState } from 'react'
import type { FormEvent } from 'react'
import { Navigate, useLocation, useNavigate } from 'react-router-dom'
import { loggedIn } from '../../store/authSlice'
import { useAppDispatch, useAppSelector } from '../../store/hooks'
import { login } from './authService'
import { ApiError } from '../../utils/api'

const LoginPage = () => {
  const [nome, setNome] = useState('')
  const [senha, setSenha] = useState('')
  const [erro, setErro] = useState('')
  const [enviando, setEnviando] = useState(false)
  const dispatch = useAppDispatch()
  const authenticated = useAppSelector((state) => state.auth.accessToken.length > 0)
  const location = useLocation()
  const navigate = useNavigate()
  const origem = (location.state as { from?: { pathname?: string } } | null)
    ?.from?.pathname ?? '/produtos'

  if (authenticated) return <Navigate to={origem} replace />

  const handleSubmit = async (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault()
    setErro('')
    setEnviando(true)
    try {
      const session = await login(nome.trim(), senha)
      dispatch(loggedIn(session))
      navigate(origem, { replace: true })
    } catch (error) {
      setErro(error instanceof ApiError
        ? error.message
        : 'Não foi possível realizar o login.')
    } finally {
      setEnviando(false)
    }
  }

  return (
    <main className="login-shell">
      <section className="login-card">
        <p className="eyebrow">Gerenciador de estoque</p>
        <h1>Acesso ao sistema</h1>
        <p>Informe suas credenciais para acessar o gerenciador de estoque.</p>
        <form onSubmit={handleSubmit}>
          <label>
            Usuário
            <input
              autoComplete="username"
              maxLength={80}
              required
              value={nome}
              onChange={(event) => setNome(event.target.value)}
            />
          </label>
          <label>
            Senha
            <input
              type="password"
              autoComplete="current-password"
              required
              value={senha}
              onChange={(event) => setSenha(event.target.value)}
            />
          </label>
          {erro && <p className="feedback feedback-error">{erro}</p>}
          <button type="submit" disabled={enviando}>
            {enviando ? 'Entrando...' : 'Entrar'}
          </button>
        </form>
        <p className="demo-notice">
          Usuários iniciais: <strong>admin / admin123</strong> ou <strong>user / user123</strong>.
          O perfil ADMIN pode alterar dados; o perfil USER pode consultar.
        </p>
      </section>
    </main>
  )
}

export default LoginPage
