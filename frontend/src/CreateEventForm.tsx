import { useState } from 'react'
import type { FormEvent } from 'react'

type CreateEventFormProps = {
  onSessionExpired: () => void
  onEventCreated: () => void
}

function CreateEventForm({
  onSessionExpired,
  onEventCreated,
}: CreateEventFormProps) {
  const [title, setTitle] = useState('')
  const [location, setLocation] = useState('')
  const [submitting, setSubmitting] = useState(false)
  const [message, setMessage] = useState('')
  const [error, setError] = useState('')

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()

    if (submitting) {
      return
    }

    setMessage('')
    setError('')

    if (!title.trim() || !location.trim()) {
      setError('Please enter an event title and location.')
      return
    }

    setSubmitting(true)

    try {
      const response = await fetch('/api/my-events', {
        method: 'POST',
        credentials: 'same-origin',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify({
          title: title.trim(),
          location: location.trim(),
        }),
      })

      if (response.status === 201) {
        setMessage('Event created successfully.')
        setTitle('')
        setLocation('')
        onEventCreated()
      } else if (response.status === 401) {
        onSessionExpired()
      } else if (response.status === 400) {
        setError('Please check your event details.')
      } else {
        setError('Unable to create event. Please try again later.')
      }
    } catch {
      setError('Unable to connect. Please try again.')
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <form
      aria-labelledby="create-event-title"
      className="mt-8 rounded-2xl border border-stone-200 bg-white p-6"
      onSubmit={handleSubmit}
    >
      <h2
        id="create-event-title"
        className="text-2xl font-bold"
      >
        Create an event
      </h2>

      <p className="mt-2 text-sm text-slate-500">
        Your events are private and only visible to you.
      </p>

      <label
        htmlFor="event-title"
        className="mt-6 block font-medium"
      >
        Event title
      </label>

      <input
        id="event-title"
        type="text"
        placeholder="e.g. Community BBQ"
        required
        maxLength={100}
        value={title}
        onChange={(event) => setTitle(event.target.value)}
        disabled={submitting}
        className="mt-2 block w-full rounded-lg border border-stone-300 p-3"
      />

      <p className="mt-2 text-sm text-slate-500">
        {title.length}/100 characters
      </p>

      <label
        htmlFor="event-location"
        className="mt-4 block font-medium"
      >
        Location
      </label>

      <input
        id="event-location"
        type="text"
        placeholder="e.g. Adelaide Park"
        required
        maxLength={200}
        value={location}
        onChange={(event) => setLocation(event.target.value)}
        disabled={submitting}
        className="mt-2 block w-full rounded-lg border border-stone-300 p-3"
      />

      <p className="mt-2 text-sm text-slate-500">
        {location.length}/200 characters
      </p>

      <button
        type="submit"
        disabled={submitting}
        className="mt-6 rounded-lg bg-emerald-800 px-5 py-3 font-semibold text-white hover:bg-emerald-700 disabled:cursor-not-allowed disabled:opacity-50"
      >
        {submitting ? 'Creating event...' : 'Create event'}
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

export default CreateEventForm