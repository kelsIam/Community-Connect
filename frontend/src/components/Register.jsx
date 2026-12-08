
import { useState } from 'react'
import { apiRequest } from '../services/api'

function Register({ onBack, onLoginRedirect }) {
  const [formData, setFormData] = useState({
    firstName: '',
    lastName: '',
    email: '',
    password: '',
    phone: '',
  })

  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')
  const [loading, setLoading] = useState(false)

  function handleChange(event) {
    const { name, value } = event.target

    setFormData((previous) => ({
      ...previous,
      [name]: value,
    }))
  }

  async function handleSubmit(event) {
    event.preventDefault()
    setError('')
    setSuccess('')
    setLoading(true)

    try {
      await apiRequest('/api/users', {
        method: 'POST',
        body: JSON.stringify({
          ...formData,
          phone: formData.phone.trim() || null,
        }),
      })

      setSuccess('Your account has been created. You can now log in.')
      setFormData({
        firstName: '',
        lastName: '',
        email: '',
        password: '',
        phone: '',
      })
    } catch (err) {
      setError(err.message)
    } finally {
      setLoading(false)
    }
  }

  return (
    <main className="auth-page">
      <section className="auth-card">
        <button className="auth-back" onClick={onBack}>
          ← Back to home
        </button>

        <span className="eyebrow">JOIN THE COMMUNITY</span>
        <h1>Create your account</h1>
        <p className="auth-description">
          Sign up to connect with organizations and get involved.
        </p>

        {error && <p className="auth-message auth-error">{error}</p>}
        {success && (
            <div className="registration-success">
            <p className="auth-message auth-success">{success}</p>
            <button className="button button-primary auth-submit"
              onClick={() => {
                onBack()
                // Parent will switch to login instead of home.
                if (onLoginRedirect) { onLoginRedirect() } }} > Go to login
            </button>
            </div>
        )}

        <form onSubmit={handleSubmit} className="auth-form">
          <div className="auth-name-fields">
            <label>
              First name
              <input
                name="firstName"
                value={formData.firstName}
                onChange={handleChange}
                required
              />
            </label>

            <label>
              Last name
              <input
                name="lastName"
                value={formData.lastName}
                onChange={handleChange}
                required
              />
            </label>
          </div>

          <label>
            Email address
            <input
              type="email"
              name="email"
              value={formData.email}
              onChange={handleChange}
              required
            />
          </label>

          <label>
            Password
            <input
              type="password"
              name="password"
              value={formData.password}
              onChange={handleChange}
              required
            />
          </label>

          <label>
            Phone number <span className="optional-label">(optional)</span>
            <input
              type="tel"
              name="phone"
              value={formData.phone}
              onChange={handleChange}
            />
          </label>

          <button
            type="submit"
            className="button button-primary auth-submit"
            disabled={loading}
          >
            {loading ? 'Creating account...' : 'Create account'}
          </button>
        </form>
      </section>
    </main>
  )
}

export default Register
