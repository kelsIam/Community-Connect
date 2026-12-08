
import { useState } from 'react'
import { apiRequest } from '../services/api'

function Dashboard({ user, token, onUserUpdate, onLogout, onExploreOrganizations }) {
  const [editing, setEditing] = useState(false)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')

  const [formData, setFormData] = useState({
    firstName: user.firstName || '',
    lastName: user.lastName || '',
    email: user.email || '',
    phone: user.phone || '',
    profilePhotoUrl: user.profilePhotoUrl || '',
  })

  function handleChange(event) {
    const { name, value } = event.target

    setFormData((previous) => ({
      ...previous,
      [name]: value,
    }))
  }

  function handleCancel() {
    setFormData({
      firstName: user.firstName || '',
      lastName: user.lastName || '',
      email: user.email || '',
      phone: user.phone || '',
      profilePhotoUrl: user.profilePhotoUrl || '',
    })

    setEditing(false)
    setError('')
    setSuccess('')
  }

  async function handleSubmit(event) {
    event.preventDefault()
    setError('')
    setSuccess('')
    setLoading(true)

    try {
      const updatedUser = await apiRequest('/api/users/me', {
        method: 'PUT',
        headers: {
          Authorization: `Bearer ${token}`,
        },
        body: JSON.stringify({
          firstName: formData.firstName.trim(),
          lastName: formData.lastName.trim(),
          email: formData.email.trim(),
          phone: formData.phone.trim() || null,
          profilePhotoUrl: formData.profilePhotoUrl.trim() || null,
        }),
      })

      onUserUpdate(updatedUser)
      setEditing(false)
      setSuccess('Your profile has been updated successfully.')
    } catch (err) {
      setError(err.message)
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="app">
      <header className="navbar">
        <a href="/" className="brand">
          <span className="brand-icon">C</span>
          <span>Community Connect</span>
        </a>

        <div className="nav-actions">
          <button
            className="button button-outline"
            onClick={onExploreOrganizations}
          >
            Explore organizations
          </button>

          <button
            className="button button-outline"
            onClick={onLogout}
          >
            Log out
          </button>
        </div>
      </header>

      <main className="dashboard-page">
        <div className="dashboard-container">
          <div className="dashboard-heading">
            <span className="eyebrow">YOUR COMMUNITY</span>
            <h1>Welcome, {user.firstName}!</h1>
            <p>
              Manage your account and stay connected with your community.
            </p>
          </div>

          {error && (
            <p className="auth-message auth-error">{error}</p>
          )}

          {success && (
            <p className="auth-message auth-success">{success}</p>
          )}

          <section className="profile-card">
            <div className="profile-card-heading">
              <h2>My profile</h2>

              {!editing && (
                <button
                  className="button button-outline"
                  onClick={() => {
                    setEditing(true)
                    setSuccess('')
                  }}
                >
                  Edit profile
                </button>
              )}
            </div>

            {editing ? (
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
                  Phone number
                  <span className="optional-label">(optional)</span>
                  <input
                    type="tel"
                    name="phone"
                    value={formData.phone}
                    onChange={handleChange}
                  />
                </label>

                <label>
                  Profile photo URL
                  <span className="optional-label">(optional)</span>
                  <input
                    type="url"
                    name="profilePhotoUrl"
                    value={formData.profilePhotoUrl}
                    onChange={handleChange}
                    placeholder="https://example.com/photo.jpg"
                  />
                </label>

                <div className="profile-form-actions">
                  <button
                    type="submit"
                    className="button button-primary"
                    disabled={loading}
                  >
                    {loading ? 'Saving...' : 'Save changes'}
                  </button>

                  <button
                    type="button"
                    className="button button-outline"
                    onClick={handleCancel}
                    disabled={loading}
                  >
                    Cancel
                  </button>
                </div>
              </form>
            ) : (
              <div className="profile-details">
                <div className="profile-identity">
                  {user.profilePhotoUrl ? (
                    <img
                      src={user.profilePhotoUrl}
                      alt={`${user.firstName}'s profile`}
                      className="profile-avatar"
                    />
                  ) : (
                    <div className="profile-avatar-placeholder">
                      {user.firstName?.charAt(0).toUpperCase()}
                    </div>
                  )}

                  <div>
                    <h3>{user.firstName} {user.lastName}</h3>
                    <p>{user.email}</p>
                  </div>
                </div>

                <div className="profile-information">
                  <div>
                    <span>Email address</span>
                    <p>{user.email}</p>
                  </div>

                  <div>
                    <span>Phone number</span>
                    <p>{user.phone || 'Not provided'}</p>
                  </div>

                  <div>
                    <span>Account status</span>
                    <p>{user.active ? 'Active' : 'Inactive'}</p>
                  </div>
                </div>
              </div>
            )}
          </section>

          <section className="dashboard-explore-card">
            <div>
              <span className="eyebrow">GET INVOLVED</span>
              <h2>Find your community.</h2>
              <p>
                Discover organizations and explore ways to make an impact.
              </p>
            </div>

            <button
              className="button button-primary"
              onClick={onExploreOrganizations}
            >
              Explore organizations
            </button>
          </section>
        </div>
      </main>

      <footer className="footer">
        <span>Community Connect</span>
        <span>Building stronger communities together.</span>
      </footer>
    </div>
  )
}

export default Dashboard


//flow
// Displays the authenticated user's actual information.
// Switches between profile display and editing.
// Sends changes to your protected backend endpoint.
// Updates the parent application's user state after a successful save.
// Allows the user to cancel edits.
// Displays backend errors and successful updates.