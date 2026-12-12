import { useState } from 'react'
import type { FormEvent } from 'react'
import type { AuthenticatedUser } from './types'

type LoginFormProps = {
  onLogin: (user: AuthenticatedUser) => void
}

function LoginForm({ onLogin }: LoginFormProps) {
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [submitting, setSubmitting] = useState(false)
  const [error, setError] = useState('')

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()

    if (submitting) {
      return
    }

    setSubmitting(true)
    setError('')

    try {
      const response = await fetch('/api/auth/login', {
        method: 'POST',
        credentials: 'same-origin',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify({ email, password }),
      })

      if (response.ok) {
        const user: AuthenticatedUser = await response.json()
        setPassword('')
        onLogin(user)
      } else if (response.status === 401) {
        setError('Invalid email or password.')
      } else if (response.status === 400) {
        setError('Please check your email and password.')
      } else {
        setError('Sign in is unavailable. Please try again later.')
      }
    } catch {
      setError('Unable to connect. Please try again.')
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <form
      aria-labelledby="login-title"
      className="mt-12 rounded-2xl border border-stone-200 bg-white p-6"
      onSubmit={handleSubmit}
    >
      <h2 id="login-title" className="text-2xl font-bold">
        Sign in
      </h2>

      <label htmlFor="login-email" className="mt-6 block font-medium">
        Email
      </label>
      <input
        id="login-email"
        type="email"
        autoComplete="username"
        required
        maxLength={254}
        value={email}
        onChange={(event) => setEmail(event.target.value)}
        disabled={submitting}
        className="mt-2 block w-full rounded-lg border border-stone-300 p-3"
      />

      <label htmlFor="login-password" className="mt-4 block font-medium">
        Password
      </label>
      <input
        id="login-password"
        type="password"
        autoComplete="current-password"
        required
        maxLength={128}
        value={password}
        onChange={(event) => setPassword(event.target.value)}
        disabled={submitting}
        className="mt-2 block w-full rounded-lg border border-stone-300 p-3"
      />

      <button
        type="submit"
        disabled={submitting}
        className="mt-6 rounded-lg bg-emerald-800 px-5 py-3 font-semibold text-white hover:bg-emerald-700 disabled:cursor-not-allowed disabled:opacity-50"
      >
        {submitting ? 'Signing in...' : 'Sign in'}
      </button>

      {error && (
        <p role="alert" className="mt-4 text-red-700">
          {error}
        </p>
      )}
    </form>
  )
}

export default LoginForm