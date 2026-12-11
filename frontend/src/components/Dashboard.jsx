import { useCallback, useEffect, useState } from 'react'
import CreateOrganization from './CreateOrganization'
import { apiRequest } from '../services/api'

function Dashboard({ user, token, onUserUpdate, onLogout, onExploreOrganizations, onManageOrganization }) {
  const [editing, setEditing] = useState(false)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')

  //membership
  const [memberships, setMemberships] = useState([])
  const [membershipsLoading, setMembershipsLoading] = useState(true)
  const [membershipsError, setMembershipsError] = useState('')

  //orgs
  const [showCreateOrganization, setShowCreateOrganization] = useState(false)

  //invitations
  const [invitationCode, setInvitationCode] = useState('')
  const [invitationLoading, setInvitationLoading] = useState(false)
  const [invitationError, setInvitationError] = useState('')
  const [invitationSuccess, setInvitationSuccess] = useState('')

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

// Fetch memberships and their associated organizations
    //retrieves the data without changing React state
const fetchMemberships = useCallback(async () => {
  const membershipData = await apiRequest(
    `/api/memberships/user/${user.id}`,
    {
      headers: {
        Authorization: `Bearer ${token}`,
      },
    },
  )

  return Promise.all(
    membershipData.map(async (membership) => {
      const organization = await apiRequest(
        `/api/organizations/${membership.organizationId}`,
        {
          headers: {
            Authorization: `Bearer ${token}`,
          },
        },
      )

      return { ...membership, organization }
    }),
  )
}, [user.id, token])

// Update membership state when manually refreshing
    //still handles manual refreshes afer user actions
const loadMemberships = useCallback(async () => {
  try {
    const membershipList = await fetchMemberships()
    setMemberships(membershipList)
    setMembershipsError('')
  } catch (err) {
    setMembershipsError(err.message)
  } finally {
    setMembershipsLoading(false)
  }
}, [fetchMemberships])

// Load memberships when the dashboard first renders
    //handles the initial laod through promise callbacks
       //cancellation check prevents state updates if the component unmounts before the request finishes
useEffect(() => {
  let cancelled = false

  fetchMemberships()
    .then((membershipList) => {
      if (!cancelled) {
        setMemberships(membershipList)
      }
    })
    .catch((err) => {
      if (!cancelled) {
        setMembershipsError(err.message)
      }
    })
    .finally(() => {
      if (!cancelled) {
        setMembershipsLoading(false)
      }
    })

  return () => {
    cancelled = true
  }
}, [fetchMemberships])

    //uses existing {userId} endpoint
    //fetches each associated org to display name//keeps dashboard's org list tied to the logged-in user
    //prevents the effect from depending on a newly created function on every render
//     useEffect(() => {
//       loadMemberships()
//     }, [loadMemberships])

    //accept an Invite
    async function handleAcceptInvitation(event) {
      event.preventDefault()
      setInvitationError('')
      setInvitationSuccess('')
      setInvitationLoading(true)

      try {
        await apiRequest(
          `/api/invitations/accept/${encodeURIComponent(invitationCode.trim())}`,
          {
            method: 'POST',
            headers: {
              Authorization: `Bearer ${token}`,
            },
          },
        )

        setInvitationSuccess('You have successfully joined the organization.')
        setInvitationCode('')
        await loadMemberships()
      } catch (err) {
        setInvitationError(err.message)
      } finally {
        setInvitationLoading(false)
      }
    }

    //created org
    function handleOrganizationCreated(organization) {
      setShowCreateOrganization(false)
      setSuccess(`${organization.name} was created successfully.`)
      loadMemberships()
    }

    //leave an org
    async function handleLeaveOrganization(membershipId) {
      setError('')
      setSuccess('')

      try {
        await apiRequest(`/api/memberships/${membershipId}`, {
          method: 'DELETE',
          headers: {
            Authorization: `Bearer ${token}`,
          },
        })

        setSuccess('You have left the organization.')
        await loadMemberships()
      } catch (err) {
        setError(err.message)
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

{/* one place for users to see their memberships, create an org, and join an existing one */}
<section className="profile-card membership-card">
  <div className="profile-card-heading">
    <h2>My organizations</h2>
    <button
      className="button button-primary"
      onClick={() => setShowCreateOrganization(true)}
    >
      Create organization
    </button>
  </div>

  {membershipsLoading ? (
    <p className="form-description">Loading your organizations...</p>
  ) : membershipsError ? (
    <p className="auth-message auth-error">{membershipsError}</p>
  ) : memberships.length === 0 ? (
    <p className="form-description">
      You haven't joined any organizations yet. Create an organization
      or accept an invitation to get started.
    </p>
  ) : (
    <div className="membership-list">
      {memberships.map((membership) => (
        <article className="membership-item" key={membership.id}>
          <div className="membership-organization">
            {membership.organization.logoUrl ? (
              <img
                src={membership.organization.logoUrl}
                alt=""
                className="membership-logo"
              />
            ) : (
              <div className="membership-logo-placeholder">
                {membership.organization.name?.charAt(0).toUpperCase()}
              </div>
            )}

            <div>
              <h3>{membership.organization.name}</h3>
              <p>{membership.organization.email}</p>
            </div>
          </div>

          <div className="membership-meta">
            <span className="membership-role">
              {membership.role}
            </span>
            <span className="membership-status">
              {membership.status}
            </span>
          </div>
            {/* buttons for each membership card*/}
            <div className="membership-actions">
                {/*active admin only members*/}
              {membership.role === 'ADMIN' && membership.status === 'ACTIVE' ? (
                <button
                  className="button button-outline"
                  onClick={() =>
                    onManageOrganization(membership.organization, membership)
                  }
                >
                  Manage
                </button>
                   //active only members, non-admin
              ) : membership.status === 'ACTIVE' ? (
                <button
                  className="button button-outline"
                  onClick={() => handleLeaveOrganization(membership.id)}
                >
                  Leave organization
                </button>
              ) : null}
            </div>
        </article>
      ))}
    </div>
  )}
</section>

{showCreateOrganization && (
  <CreateOrganization
    token={token}
    onCreated={handleOrganizationCreated}
    onCancel={() => setShowCreateOrganization(false)}
  />
)}

<section className="profile-card invitation-card">
  <h2>Join an organization</h2>
  <p className="form-description">
    Have an invitation code? Enter it below to join an organization.
  </p>

  {invitationError && (
    <p className="auth-message auth-error">{invitationError}</p>
  )}

  {invitationSuccess && (
    <p className="auth-message auth-success">{invitationSuccess}</p>
  )}

  <form onSubmit={handleAcceptInvitation} className="auth-form">
    <label>
      Invitation code
      <input
        value={invitationCode}
        onChange={(event) => setInvitationCode(event.target.value)}
        placeholder="Enter your invitation code"
        required
      />
    </label>

    <button
      type="submit"
      className="button button-primary auth-submit"
      disabled={invitationLoading}
    >
      {invitationLoading ? 'Joining...' : 'Accept invitation'}
    </button>
  </form>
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