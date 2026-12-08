import {useEffect, useState} from 'react'
import {apiRequest} from '../services/api'

function Organizations({isLoggedIn, onDashboard, onBack}) {
    //useStates for allOrgs, selectedOrg, loading, error
    const [organizations, setOrganizations] = useState([])
     const [selectedOrganization, setSelectedOrganization] = useState(null)
     const [loading, setLoading] = useState(true)
     const [detailLoading, setDetailLoading] = useState(false)
     const [error, setError] = useState('')

     //loading all allOrgs
     useEffect(() => {
        async function loadOrganizations() {
            try {
                const data = await apiRequest('/api/organizations')
                setOrganizations(data)
            } catch (err) {
                setError(err.message)
            } finally {
                setLoading(false)
            }
        }
    loadOrganizations()
    }, [])

    //loading selectedOrg
    async function handleSelectOrganization(id) {
        setError('')
        setDetailLoading(true)
        try {
            const data = await apiRequest(`/api/organizations/${id}`)
            setSelectedOrganization(data)
        } catch (err) {
            setError(err.message)
        } finally {
            setDetailLoading(false)
        }
    }

    //org address
    function getOrganizationLocation(org){
        return [
            org.city,
            org.state,
            org.country,
            ].filter(Boolean).join(',')
    }

    //going back from selectedOrg to directory
    function handleBackToDirectory(){
        setSelectedOrganization(null)
        setError('')
    }

    //selectedOrg detail view
    if(selectedOrganization){
        const org = selectedOrganization
        const location = getOrganizationLocation(org)
        return (
            <main className="organizations-page">
                <div className="organizations-container">
                    <button className="auth-back" onClick={handleBackToDirectory} > ← Back to organizations </button>
                    {isLoggedIn && (
                        <button className="button button-outline" onClick={onDashboard} > My dashboard </button>
                    )}
                    <section className="organization-detail"> {org.logoUrl && (
                        <img className="organization-detail-logo" src={org.logoUrl} alt={`${org.name} logo`}/> )}
                        <span className="eyebrow">COMMUNITY ORGANIZATION</span>
                        <h1>{org.name}</h1>
                        <p className="organization-description">
                            {org.description || 'No description available yet.'} </p>
                        {location && (
                        <div className="organization-detail-section">
                            <h3>Location</h3>
                            <p>{[ org.addressLine1, org.addressLine2, location, org.postalCode, ]
                                .filter(Boolean).join(', ')} </p>
                        </div> )}
                        <div className="organization-detail-section">
                            <h3>Contact information</h3>
                            {org.email && (
                            <p> Email: <a href={`mailto:${org.email}`}>{org.email}</a> </p> )}
                            {org.phone && (
                            <p> Phone: <a href={`tel:${org.phone}`}>{org.phone}</a> </p> )}
                            {org.websiteUrl && (
                            <p> Website:{' '}   <a href={org.websiteUrl} target="_blank"
                                rel="noopener noreferrer" > Visit organization website </a> </p> )}
                        </div>
                    </section>
                </div>
            </main>
        )
    }

    //organization directory view
    return (
        <main className="organizations-page">
            <div className="organizations-container">
                <button className="auth-back" onClick={onBack}> ← Back to home </button>
                {isLoggedIn && (
                    <button className="button button-outline" onClick={onDashboard} > My dashboard </button>
                )}
                <div className="organizations-heading">
                    <span className="eyebrow">FIND YOUR COMMUNITY</span>
                    <h1>Explore organizations</h1>
                    <p> Discover organizations doing meaningful work and find opportunities to get involved. </p>
                </div>
                {error && (
                <p className="auth-message auth-error">{error}</p> )}
                {loading && (
                <p className="organizations-status"> Loading organizations... </p> )}
                {!loading && !error && organizations.length === 0 && (
                <div className="organizations-empty">
                    <h2>No organizations yet</h2>
                    <p> Check back soon as our community grows. </p>
                </div> )}
                {!loading && organizations.length > 0 && (
                <div className="organizations-grid">
                    {organizations.map((org) => (
                    <article className="organization-card" key={org.id}>
                        {org.logoUrl ? (
                        <img className="organization-logo" src={org.logoUrl} alt={`${org.name} logo`} /> ) : (
                        <div className="organization-logo-placeholder"> {org.name?.charAt(0).toUpperCase() || 'C'} </div> )}
                        <div className="organization-card-content">
                            <h2>{org.name}</h2>
                            <p> {org.description || 'Learn more about this organization.'} </p>
                            {getOrganizationLocation(org) && (
                            <span className="organization-location"> {getOrganizationLocation(org)} </span> )}
                            <button className="button button-outline organization-view-button"
                                onClick={() => handleSelectOrganization(org.id)}
                                disabled={detailLoading} > {detailLoading ? 'Loading...' : 'View organization'} </button>
                        </div>
                    </article> ))}
                </div> )}
                {detailLoading && (
                    <p className="organizations-status"> Loading organization details... </p> )}
            </div>
        </main>
    )
}
export default Organizations

//flow: