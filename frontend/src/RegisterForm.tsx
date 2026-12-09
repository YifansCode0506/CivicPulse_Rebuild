import { useState } from 'react'


function RegisterForm() {
  const [email, setEmail] = useState('') // 它准备一个保存邮箱的状态，初始值是空字符串。
  const [password, setPassword] = useState('')

  return (
    <form
      aria-labelledby="register-title"
      className="mt-12 rounded-2xl border border-stone-200 bg-white p-6"
      onSubmit={(event) => event.preventDefault()}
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
      />
      <p id="password-help" className="mt-2 text-sm text-slate-500">
        Use 15–128 characters.
      </p>
    </form>
  )
}

export default RegisterForm