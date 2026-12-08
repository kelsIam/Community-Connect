import {useState} from 'react'
import {apiRequest} from '../services/api'

function Login({onLogin, onBack}) {
    const[formData, setFormData] = useState({
        email: '',
        password: ''
    })
    //error, success, loading
    const [error, setError] = useState('')
    const [loading, setLoading] = useState(false)

    //handleChange function
    function handleChange(event){
        const{name, value} = event.target
        setFormData((previous) => ({...previous, [name]: value,}))
    }

    //handleSubmit, async, try and catch, finally block for errors
    async function handleSubmit(event) {
        event.preventDefault()
        setError('')
        setLoading(true)

        try {
          // Authenticate the user and receive their JWT.
          const loginData = await apiRequest('/api/users/login', {
            method: 'POST',
            body: JSON.stringify(formData),
          })

          if (!loginData.token) {
            throw new Error('Login succeeded, but no authentication token was returned.')
          }

          // Use the JWT to retrieve the authenticated user's profile.
          const profile = await apiRequest('/api/users/me', {
            headers: {
              Authorization: `Bearer ${loginData.token}`,
            },
          })

          // Send the token and profile back to App.
          onLogin(loginData.token, profile)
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

            <span className="eyebrow">WELCOME BACK</span>
            <h1>Log in</h1>
            <p className="auth-description">
              Log in to access your Community Connect account.
            </p>

            {error && <p className="auth-message auth-error">{error}</p>}

            <form onSubmit={handleSubmit} className="auth-form">
              <label>
                Email address
                <input
                  type="email"
                  name="email"
                  value={formData.email}
                  onChange={handleChange}
                  autoComplete="email"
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
                  autoComplete="current-password"
                  required
                />
              </label>

              <button
                type="submit"
                className="button button-primary auth-submit"
                disabled={loading}
              >
                {loading ? 'Logging in...' : 'Log in'}
              </button>
            </form>
          </section>
        </main>
      )
}
export default Login

//flow:
// React sends their email and password to Spring Boot.
// Spring Boot checks their credentials and returns a JWT.
// React sends that JWT to /api/users/me.
// Spring Boot validates the JWT and returns the user's profile.
// React stores the token and profile in application state.