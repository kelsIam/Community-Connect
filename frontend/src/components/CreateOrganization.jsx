
import { useState } from 'react'
import { apiRequest } from '../services/api'

function CreateOrganization({ token, onCreated, onCancel }) {
  const [formData, setFormData] = useState({
    name: '',
    description: '',
    email: '',
    phone: '',
    websiteUrl: '',
    logoUrl: '',
    addressLine1: '',
    addressLine2: '',
    city: '',
    state: '',
    postalCode: '',
    country: '',
  })

  const [error, setError] = useState('')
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
    setLoading(true)

    try {
      const organization = await apiRequest('/api/organizations', {
        method: 'POST',
        headers: {
          Authorization: `Bearer ${token}`,
        },
        body: JSON.stringify({
          name: formData.name.trim(),
          description: formData.description.trim() || null,
          email: formData.email.trim(),
          phone: formData.phone.trim() || null,
          websiteUrl: formData.websiteUrl.trim() || null,
          logoUrl: formData.logoUrl.trim() || null,
          addressLine1: formData.addressLine1.trim() || null,
          addressLine2: formData.addressLine2.trim() || null,
          city: formData.city.trim() || null,
          state: formData.state.trim() || null,
          postalCode: formData.postalCode.trim() || null,
          country: formData.country.trim() || null,
        }),
      })

      onCreated(organization)
    } catch (err) {
      setError(err.message)
    } finally {
      setLoading(false)
    }
  }

  return (
    <section className="profile-card organization-form-card">
      <div className="profile-card-heading">
        <h2>Create an organization</h2>
        <button
          type="button"
          className="button button-outline"
          onClick={onCancel}
        >
          Cancel
        </button>
      </div>

      <p className="form-description">
        Add your organization to Community Connect so people can discover
        and connect with your community.
      </p>

      {error && <p className="auth-message auth-error">{error}</p>}

      <form onSubmit={handleSubmit} className="auth-form">
        <label>
          Organization name *
          <input
            name="name"
            value={formData.name}
            onChange={handleChange}
            required
            maxLength={150}
          />
        </label>

        <label>
          Organization email *
          <input
            name="email"
            type="email"
            value={formData.email}
            onChange={handleChange}
            required
          />
        </label>

        <label>
          Description
          <textarea
            name="description"
            value={formData.description}
            onChange={handleChange}
            rows="4"
          />
        </label>

        <div className="auth-name-fields">
          <label>
            Phone
            <input
              name="phone"
              type="tel"
              value={formData.phone}
              onChange={handleChange}
            />
          </label>

          <label>
            Website
            <input
              name="websiteUrl"
              type="url"
              placeholder="https://"
              value={formData.websiteUrl}
              onChange={handleChange}
            />
          </label>
        </div>

        <label>
          Logo URL
          <input
            name="logoUrl"
            type="url"
            placeholder="https://"
            value={formData.logoUrl}
            onChange={handleChange}
          />
        </label>

        <label>
          Address
          <input
            name="addressLine1"
            value={formData.addressLine1}
            onChange={handleChange}
          />
        </label>

        <label>
          Address line 2
          <input
            name="addressLine2"
            value={formData.addressLine2}
            onChange={handleChange}
          />
        </label>

        <div className="auth-name-fields">
          <label>
            City
            <input
              name="city"
              value={formData.city}
              onChange={handleChange}
            />
          </label>

          <label>
            State
            <input
              name="state"
              value={formData.state}
              onChange={handleChange}
            />
          </label>
        </div>

        <div className="auth-name-fields">
          <label>
            Postal code
            <input
              name="postalCode"
              value={formData.postalCode}
              onChange={handleChange}
            />
          </label>

          <label>
            Country
            <input
              name="country"
              value={formData.country}
              onChange={handleChange}
            />
          </label>
        </div>

        <button
          type="submit"
          className="button button-primary auth-submit"
          disabled={loading}
        >
          {loading ? 'Creating organization...' : 'Create organization'}
        </button>
      </form>
    </section>
  )
}

export default CreateOrganization
