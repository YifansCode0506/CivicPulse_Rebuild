import { useState } from 'react'
import type { FormEvent } from 'react'

function RegisterForm() {
  const [email, setEmail] = useState('') // 它准备一个保存邮箱的状态，初始值是空字符串。
  const [password, setPassword] = useState('')
  const [submitting, setSubmitting] = useState(false)
  const [message, setMessage] = useState('')
  const [error, setError] = useState('')

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
  event.preventDefault()

  if (submitting) {
    return
  }

  setSubmitting(true)
  setMessage('')
  setError('')

  try {
    const response = await fetch('/api/auth/register', {
      method: 'POST', // 提交注册数据
      headers: { // 说明请求内容是 JSON
        'Content-Type': 'application/json',
      },
      body: JSON.stringify({ email, password }), // 把输入框中的数据转换成 JSON 文本
    })

    if (response.status === 201) { // 根据后端的 201、409、400 显示不同提示。
      setMessage('Account created successfully.')
      setEmail('')
      setPassword('')
    } else if (response.status === 409) {
      setError('Unable to register with these details.')
    } else if (response.status === 400) {
      setError('Please enter a valid email and a password of 15–128 characters.')
    } else {
      setError('Registration is unavailable. Please try again later.')
    }
  } catch {
    setError('Unable to connect. Please try again.')
  } finally { // 无论成功还是失败，都结束“正在提交”状态
    setSubmitting(false)
  }
}

  return (
    <form
      aria-labelledby="register-title"
      className="mt-12 rounded-2xl border border-stone-200 bg-white p-6"
      onSubmit={handleSubmit}
    >
      <h2 id="register-title" className="text-2xl font-bold">
        Create an account
      </h2>

      <label htmlFor="register-email" className="mt-6 block font-medium">
        Email
      </label>
      <input
        id="register-email"
        type="email"
        autoComplete="email"
        required
        maxLength={254}
        value={email}
        onChange={(event) => setEmail(event.target.value)} // 把输入框和状态连接起来
        className="mt-2 block w-full rounded-lg border border-stone-300 p-3"
        disabled={submitting}
      />

      <label htmlFor="register-password" className="mt-4 block font-medium">
        Password
      </label>
      <input
        id="register-password"
        type="password"
        autoComplete="new-password"
        required
        minLength={15}
        maxLength={128}
        aria-describedby="password-help"
        value={password}
        onChange={(event) => setPassword(event.target.value)}
        className="mt-2 block w-full rounded-lg border border-stone-300 p-3"
        disabled={submitting}
      />
      <p id="password-help" className="mt-2 text-sm text-slate-500">
        Use 15–128 characters.
      </p>

      <button
        type="submit"
        disabled={submitting}
        className="mt-6 rounded-lg bg-emerald-800 px-5 py-3 font-semibold text-white hover:bg-emerald-700 disabled:cursor-not-allowed disabled:opacity-50"
      >
        {submitting ? 'Creating account...' : 'Create account'}
      </button>

      {message && (
        <p role="status" className="mt-4 text-emerald-800">
          {message}
        </p>
      )}

      {error && (
        <p role="alert" className="mt-4 text-red-700">
          {error}
        </p>
      )}
    </form>
  )
}

export default RegisterForm