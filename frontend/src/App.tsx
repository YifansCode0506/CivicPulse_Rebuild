import { useCallback, useEffect, useState } from 'react'
import RegisterForm from './RegisterForm'
import LoginForm from './LoginForm'
import CreateEventForm from './CreateEventForm'
import MyEvents from './MyEvents'
import type { AuthenticatedUser, CommunityEvent } from './types'

function App() {
  const sectionTitle = 'Explore our community';
  const [currentUser, setCurrentUser] =
  useState<AuthenticatedUser | null>(null)
  const [authLoading, setAuthLoading] = useState(true)
  const [authError, setAuthError] = useState('')
  const [signingOut, setSigningOut] = useState(false)
  const [signOutError, setSignOutError] = useState('')
  const [sessionNotice, setSessionNotice] = useState('')
  const [eventsVersion, setEventsVersion] = useState(0)

  const [events, setEvents] = useState<CommunityEvent[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    let ignore = false

    async function loadEvents() {
      try {
        const response = await fetch('/api/events')

        if (!response.ok) {
          throw new Error('Failed to load events')
        }

        const data: CommunityEvent[] = await response.json()

        if (!ignore) {
          setEvents(data)
        }
      } catch {
        if (!ignore) {
          setError('Unable to load events. Please try again later.')
        }
      } finally {
        if (!ignore) {
          setLoading(false)
        }
      }
    }

    loadEvents()

    return () => {
      ignore = true
    }
  }, [])
  
  useEffect(() => {
    let ignore = false

    async function loadCurrentUser() {
      try {
        const response = await fetch('/api/auth/me', {
          credentials: 'same-origin',
          cache: 'no-store',
        })

        if (response.status === 401) {
          if (!ignore) {
            setCurrentUser(null)
          }
          return
        }

        if (!response.ok) {
          throw new Error('Failed to check session')
        }

        const user: AuthenticatedUser = await response.json()

        if (!ignore) {
          setCurrentUser(user)
        }
      } catch {
        if (!ignore) {
          setAuthError(
            'Unable to check your sign-in status. Please refresh to try again.',
          )
        }
      } finally {
        if (!ignore) {
          setAuthLoading(false)
        }
      }
    }

    loadCurrentUser()

    return () => {
      ignore = true
    }
  }, [])
  const handleSessionExpired = useCallback(() => {
    setCurrentUser(null)
    setSignOutError('')
    setSessionNotice(
      'Your session has expired. Please sign in again.',
    )
  }, [])
  async function handleSignOut() {
    if (signingOut) {
      return
    }

    setSigningOut(true)
    setSignOutError('')

    try {
      const response = await fetch('/api/auth/logout', {
        method: 'POST',
        credentials: 'same-origin',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify({}),
      })

      if (response.status !== 204) {
        throw new Error('Failed to sign out')
      }

      setCurrentUser(null)
    } catch {
      setSignOutError(
        'Unable to sign out. Please try again.',
      )
    } finally {
      setSigningOut(false)
    }
  }
  return (
    <div className="flex min-h-screen flex-col bg-stone-50 text-slate-900">
      <header className="border-b border-stone-200 bg-white">
        <div className="mx-auto flex max-w-5xl items-center justify-between gap-4 px-6 py-5">
          <a href="#" className="text-xl font-bold tracking-tight text-emerald-800">
            CivicPulse<span className="text-emerald-500">.</span>
          </a>
          <nav aria-label="Main navigation">
            <a href="#activities" className="text-sm font-medium text-slate-600 hover:text-emerald-800">
              Discover events <span aria-hidden="true">↗</span>
            </a>
          </nav>
        </div>
      </header>

      <main className="mx-auto w-full max-w-5xl flex-1 px-6 py-10 sm:py-16">
        <section aria-labelledby="welcome-title" className="rounded-3xl bg-emerald-950 px-7 py-12 text-white sm:px-12 sm:py-16">
          <p className="mb-6 text-sm font-medium tracking-widest text-emerald-200">Connect locally · Get involved</p>
          <h1 id="welcome-title" className="text-4xl font-bold leading-tight tracking-tight sm:text-5xl">
            Your community.<br />
            Your chance to make a difference.
          </h1>
          <p className="mt-6 max-w-lg text-base leading-8 text-emerald-100">
            Welcome to CivicPulse. Discover local events, meet your neighbours,
            and help make your community a better place.
          </p>
          <a href="#activities" className="mt-8 inline-flex items-center gap-6 rounded-xl bg-lime-200 px-5 py-3 font-semibold text-emerald-950 transition-colors hover:bg-lime-100">
            Browse community events <span aria-hidden="true">↓</span>
          </a>
        </section>

        <section id="activities" aria-labelledby="activities-title" className="scroll-mt-6 pt-12">
          <div className="mb-6 flex flex-wrap items-center justify-between gap-3">
            <h2 id="activities-title" className="text-2xl font-bold tracking-tight">{sectionTitle}</h2>
            <span className="rounded-full border border-stone-200 bg-white px-3 py-1 text-xs text-slate-600">Public events</span>
          </div>

          {loading && <p role="status">Loading events...</p>}
          {error && <p role="alert">{error}</p>}

          {!loading && !error && events.length === 0 && (
            <p className="rounded-2xl border border-dashed border-stone-300 bg-white p-8 text-center text-slate-500">
              No public events yet.
            </p>
          )}
          
          <div className="grid gap-4">
            {events.map((event) =>(
              <article
                key = {event.id}
                className = "rounded-2xl border border-stone-200 bg-white p-6"
              >
                <h3 className="text-lg font-semibold">{event.title}</h3>
                <p className="mt-2 text-sm text-slate-500">Sample event · Location: {event.location}
                </p>
              </article>
            ))}
          </div>
        </section>

        {authLoading ? (
          <p role="status" className="mt-12">
            Checking your sign-in status...
          </p>
        ) : authError ? (
          <p role="alert" className="mt-12 text-red-700">
            {authError}
          </p>
        ) : currentUser ? (
          <>
            <section className="mt-12 rounded-2xl border border-emerald-200 bg-emerald-50 p-6">
              <h2 className="text-2xl font-bold">
                You are signed in
              </h2>

              <p role="status" className="mt-2 text-emerald-900">
                Signed in as {currentUser.email}
              </p>

              <button
                type="button"
                onClick={handleSignOut}
                disabled={signingOut}
                className="mt-4 rounded-lg bg-emerald-800 px-5 py-3 font-semibold text-white hover:bg-emerald-700 disabled:cursor-not-allowed disabled:opacity-50"
              >
                {signingOut ? 'Signing out...' : 'Sign out'}
              </button>

              {signOutError && (
                <p role="alert" className="mt-4 text-red-700">
                  {signOutError}
                </p>
              )}
            </section>

            <CreateEventForm
              onSessionExpired={handleSessionExpired}
              onEventCreated={() => {
                setEventsVersion((previous) => previous + 1)
              }}
            />

            <MyEvents
              key={`${currentUser.id}-${eventsVersion}`}
              onSessionExpired={handleSessionExpired}
            />
          </>
        ) : (
          <>
            {sessionNotice && (
              <p role="alert" className="mt-8 text-amber-800">
                {sessionNotice}
              </p>
            )}

            <LoginForm
              onLogin={(user) => {
                setCurrentUser(user)
                setSessionNotice('')
              }}
            />

            <RegisterForm />
          </>
        )}
      </main>

      <footer className="border-t border-stone-200 px-6 py-6 text-center text-xs leading-6 text-slate-500">
        CivicPulse · Every small act of participation makes a difference.
      </footer>
    </div>
  )
}

export default App
