import { useEffect, useState } from 'react'
import { apiRequest } from '../services/api'

function OrganizationManagement({ organization, membership, token, currentUserId, onBack,}) {
  const [members, setMembers] = useState([])
  const [roleChanges, setRoleChanges] = useState({})
  const [loading, setLoading] = useState(true)
  const [savingId, setSavingId] = useState(null)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')

  //for invitation code
  const [inviteRole, setInviteRole] = useState('MEMBER')
  const [inviteCode, setInviteCode] = useState('')
  const [inviteLoading, setInviteLoading] = useState(false)

// make member-loading function stable, effect doesn't trigger React hooks lint warning
  // Load organization members when the page renders
  useEffect(() => {
    let cancelled = false

    apiRequest(
      `/api/memberships/organization/${organization.id}`,
      {
        headers: {
          Authorization: `Bearer ${token}`,
        },
      },
    )
      .then((data) => {
        if (cancelled) return

        setMembers(data)

        const initialRoles = {}
        data.forEach((member) => {
          initialRoles[member.id] = member.role
        })

        setRoleChanges(initialRoles)
      })
      .catch((err) => {
        if (!cancelled) {
          setError(err.message)
        }
      })
      .finally(() => {
        if (!cancelled) {
          setLoading(false)
        }
      })

    return () => {
      cancelled = true
    }
  }, [organization.id, token])

  async function handleRoleUpdate(memberId) {
    setError('')
    setSuccess('')
    setSavingId(memberId)

    try {
      const updatedMembership = await apiRequest(
        `/api/memberships/${memberId}/role`,
        {
          method: 'PUT',
          headers: {
            Authorization: `Bearer ${token}`,
          },
          body: JSON.stringify({
            role: roleChanges[memberId],
          }),
        },
      )

      setMembers((previous) =>
        previous.map((member) =>
          member.id === memberId ? updatedMembership : member,
        ),
      )

      setSuccess('Member role updated successfully.')
    } catch (err) {
      setError(err.message)
    } finally {
      setSavingId(null)
    }
  }

  async function handleDeactivate(memberId) {
    setError('')
    setSuccess('')
    setSavingId(memberId)

    try {
      await apiRequest(`/api/memberships/${memberId}`, {
        method: 'DELETE',
        headers: {
          Authorization: `Bearer ${token}`,
        },
      })

      setMembers((previous) =>
        previous.map((member) =>
          member.id === memberId
            ? { ...member, status: 'INACTIVE' }
            : member,
        ),
      )

      setSuccess('Membership deactivated successfully.')
    } catch (err) {
      setError(err.message)
    } finally {
      setSavingId(null)
    }
  }

    //invitation creation
    async function handleCreateInvitation() {
      setError('')
      setSuccess('')
      setInviteCode('')
      setInviteLoading(true)

      try {
        // Set expiration to seven days from now, using local time.
        const expiration = new Date()
        expiration.setDate(expiration.getDate() + 7)

        const pad = (value) => String(value).padStart(2, '0')

        const expiresAt =
          `${expiration.getFullYear()}-` +
          `${pad(expiration.getMonth() + 1)}-` +
          `${pad(expiration.getDate())}T` +
          `${pad(expiration.getHours())}:` +
          `${pad(expiration.getMinutes())}:` +
          `${pad(expiration.getSeconds())}`

        const invitation = await apiRequest('/api/invitations', {
          method: 'POST',
          headers: {
            Authorization: `Bearer ${token}`,
          },
          body: JSON.stringify({
            organizationId: organization.id,
            role: inviteRole,
            expiresAt,
          }),
        })

        setInviteCode(invitation.code)
        setSuccess('Invitation created successfully.')
      } catch (err) {
        setError(err.message)
      } finally {
        setInviteLoading(false)
      }
    }

  return (
    <main className="dashboard-page">
      <div className="dashboard-container">
        <button className="auth-back" onClick={onBack}>
          ← Back to dashboard
        </button>

        <div className="dashboard-heading">
          <span className="eyebrow">ORGANIZATION MANAGEMENT</span>
          <h1>{organization.name}</h1>
          <p>Manage your organization's members and their roles.</p>
        </div>

        <section className="profile-card organization-overview">
          <h2>Organization details</h2>
          <p>{organization.description || 'No description provided.'}</p>
          <div className="organization-overview-details">
            <span>
              <strong>Email:</strong> {organization.email}
            </span>
            {organization.websiteUrl && (
              <span>
                <strong>Website:</strong>{' '}
                <a
                  href={organization.websiteUrl}
                  target="_blank"
                  rel="noreferrer"
                >
                  {organization.websiteUrl}
                </a>
              </span>
            )}
          </div>
          <p className="admin-indicator">
            Your role: {membership.role}
          </p>
        </section>

        {/* invitation creation*/}
        <section className="profile-card organization-invite-card">
          <h2>Invite a Member</h2>

          <p className="form-description">
            Generate an invitation code to share with someone who wants
            to join your organization.
          </p>

          <div className="invite-form">
            <label htmlFor="invite-role">Membership role</label>

            <select
              id="invite-role"
              value={inviteRole}
              onChange={(event) => setInviteRole(event.target.value)}
            >
              <option value="MEMBER">Member</option>
              <option value="VOLUNTEER">Volunteer</option>
            </select>

            <p className="form-description">
              Invitation codes expire after seven days.
            </p>

            <button
              className="button button-primary"
              onClick={handleCreateInvitation}
              disabled={inviteLoading}
            >
              {inviteLoading ? 'Generating...' : 'Generate Invite Code'}
            </button>
          </div>

          {inviteCode && (
            <div className="invite-code-result">
              <h3>Your invitation code</h3>

              <div className="invite-code-display">
                <code>{inviteCode}</code>

                <button
                  className="button button-outline"
                  onClick={async () => {
                    try {
                      await navigator.clipboard.writeText(inviteCode)
                      setSuccess('Invitation code copied to clipboard.')
                    } catch {
                      setError('Unable to copy the code. Please copy it manually.')
                    }
                  }}
                >
                  Copy Code
                </button>
              </div>

              <p className="form-description">
                Share this code with the person you want to invite.
                They can enter it after logging in to join your organization.
              </p>
            </div>
          )}
        </section>

        <section className="profile-card organization-members-card">
          <div className="profile-card-heading">
            <h2>Organization members</h2>
            <span className="member-count">
              {members.length} {members.length === 1 ? 'member' : 'members'}
            </span>
          </div>

          {error && <p className="auth-message auth-error">{error}</p>}
          {success && <p className="auth-message auth-success">{success}</p>}

          {loading ? (
            <p className="form-description">Loading members...</p>
          ) : members.length === 0 ? (
            <p className="form-description">
              No memberships have been found for this organization.
            </p>
          ) : (
            <div className="organization-member-list">
              {members.map((member) => {
                const isCurrentUser = member.userId === currentUserId
                const isActive = member.status === 'ACTIVE'

                return (
                  <article className="organization-member" key={member.id}>
                    <div className="organization-member-info">
                      <div className="member-avatar">
                        {member.firstName?.charAt(0).toUpperCase()}
                      </div>

                      <div className="member-identity">
                        <h3>
                          {member.firstName} {member.lastName}
                          {isCurrentUser && (
                            <span className="you-label">You</span>
                          )}
                        </h3>
                        <p>{member.email}</p>
                        <span
                          className={`member-status ${
                            isActive ? 'status-active' : 'status-inactive'
                          }`}
                        >
                          {member.status}
                        </span>
                      </div>
                    </div>

                    <div className="member-controls">
                      {isCurrentUser ? (
                        <span className="membership-role">
                          {member.role}
                        </span>
                      ) : (
                        <>
                          <select
                            value={roleChanges[member.id] || member.role}
                            disabled={!isActive || savingId === member.id}
                            onChange={(event) =>
                              setRoleChanges((previous) => ({
                                ...previous,
                                [member.id]: event.target.value,
                              }))
                            }
                          >
                            <option value="ADMIN">Admin</option>
                            <option value="VOLUNTEER">Volunteer</option>
                            <option value="MEMBER">Member</option>
                          </select>

                          <button
                            className="button button-outline member-action"
                            disabled={
                              !isActive ||
                              savingId === member.id ||
                              roleChanges[member.id] === member.role
                            }
                            onClick={() => handleRoleUpdate(member.id)}
                          >
                            {savingId === member.id
                              ? 'Saving...'
                              : 'Save role'}
                          </button>

                          {isActive && (
                            <button
                              className="button button-danger member-action"
                              disabled={savingId === member.id}
                              onClick={() => handleDeactivate(member.id)}
                            >
                              Deactivate
                            </button>
                          )}
                        </>
                      )}
                    </div>
                  </article>
                )
              })}
            </div>
          )}
        </section>
      </div>
    </main>
  )
}

export default OrganizationManagement

// doesn't let admin deactivate or change their own membership from management screen
// helps avoid accidentally removing their own access while managing everyone else