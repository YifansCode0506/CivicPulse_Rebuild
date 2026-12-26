import { useEffect, useState } from 'react'
import type { CommunityEvent } from './types'

type MyEventsProps = {
  onSessionExpired: () => void
}

function MyEvents({ onSessionExpired }: MyEventsProps) {
  const [events, setEvents] = useState<CommunityEvent[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    let ignore = false

    async function loadMyEvents() {
      try {
        const response = await fetch('/api/my-events', {
          credentials: 'same-origin',
          cache: 'no-store',
        })

        if (response.status === 401) {
          if (!ignore) {
            onSessionExpired()
          }
          return
        }

        if (!response.ok) {
          throw new Error('Failed to load personal events')
        }

        const data: CommunityEvent[] = await response.json()

        if (!ignore) {
          setEvents(data)
        }
      } catch {
        if (!ignore) {
          setError(
            'Unable to load your events. Please refresh to try again.',
          )
        }
      } finally {
        if (!ignore) {
          setLoading(false)
        }
      }
    }

    loadMyEvents()

    return () => {
      ignore = true
    }
  }, [onSessionExpired])

  return (
    <section
      aria-labelledby="my-events-title"
      className="mt-12"
    >
      <div className="mb-6 flex items-center justify-between">
        <h2
          id="my-events-title"
          className="text-2xl font-bold tracking-tight"
        >
          My Events
        </h2>

        {!loading && !error && (
          <span className="rounded-full bg-emerald-100 px-3 py-1 text-sm font-medium text-emerald-800">
            {events.length} {events.length === 1 ? 'event' : 'events'}
          </span>
        )}
      </div>

      {loading && (
        <p role="status">Loading your events...</p>
      )}

      {error && (
        <p role="alert" className="text-red-700">
          {error}
        </p>
      )}

      {!loading && !error && events.length === 0 && (
        <p className="rounded-2xl border border-dashed border-stone-300 bg-white p-8 text-center text-slate-500">
          You haven't created any events yet.
        </p>
      )}

      <div className="grid gap-4">
        {events.map((event) => (
          <article
            key={event.id}
            className="rounded-2xl border border-stone-200 bg-white p-6"
          >
            <div className="flex items-center justify-between gap-4">
              <h3 className="break-words text-lg font-semibold">
                {event.title}
              </h3>

              <span className="rounded-full bg-stone-100 px-3 py-1 text-xs text-slate-600">
                Private
              </span>
            </div>

            <p className="mt-2 break-words text-sm text-slate-500">
              Location: {event.location}
            </p>
          </article>
        ))}
      </div>
    </section>
  )
}

export default MyEvents