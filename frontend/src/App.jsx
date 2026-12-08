import './App.css'
import { useState } from 'react'
import Register from './components/Register.jsx'
import Login from './components/Login.jsx'
import Organizations from './components/Organizations.jsx'
import Dashboard from './components/Dashboard.jsx'
import OrganizationManagement from './components/OrganizationManagement.jsx'

function App() {
//connecting form to landing page -- view state and conditional rendering
    const [view, setView] = useState('home')
    const[auth, setAuth] = useState(null)
    const [managedOrganization, setManagedOrganization] = useState(null)

    //login
    function handleLogin(token, user){
        setAuth({token, user})
        setView('dashboard')
    }

    //logout
    function handleLogout(){
        setAuth(null)
        setView('home')
    }

    if (view === 'register') {
        return (
            <Register
                onBack={() => setView('home')}
                onLoginRedirect={() => setView('login')}
            />
        )
    }

    if (view === 'login'){
        return (
            <Login onLogin={handleLogin} onBack = {() => setView('home')} />
        )
    }

    //org directory
    if (view === 'organizations') {
        return (
            <Organizations
                onBack={() => setView('home')}
                onDashboard={() => setView('dashboard')}
                isLoggedIn={Boolean(auth)}
            />
        )
    }

    //dashboard
    if (view === 'dashboard') {
        return (
            <Dashboard
                user={auth.user}
                token={auth.token}
                onUserUpdate={(updatedUser) => {setAuth((previous) => ({...previous, user: updatedUser,}))}}
                onLogout={handleLogout}
                onExploreOrganizations={() => setView('organizations')}
                onManageOrganization={(organization, membership) => {
                    setManagedOrganization({organization, membership})
                    setView('manageOrganization')}}
            />
        )
    }

    //org management view
    if (view === 'manageOrganization' && managedOrganization) {
        return (
            <OrganizationManagement
                organization={managedOrganization.organization}
                membership={managedOrganization.membership}
                token={auth.token}
                currentUserId={auth.user.id}
                onBack={() => setView('dashboard')}
            />
        )
    }

  return (
      <div className="app">
          <header className="navbar">
              <a href="/" className="brand">
              <span className="brand-icon">C</span>
              <span>Community Connect</span>
              </a>

        <nav className="nav-links">
          <a href="#organizations" onClick={(event) => { event.preventDefault(), setView('organizations') }} >
            Explore Organizations
          </a>
          <a href="#about">About</a>
        </nav>

        <div className="nav-actions">
          <button className="button button-outline" onClick={() => setView('login')}>Log in</button>
          <button className="button button-primary" onClick={() => setView('register')}>Sign up</button>
        </div>
      </header>

      <main>
        <section className="hero-section">
          <div className="hero-content">
            <span className="eyebrow">STRONGER COMMUNITIES START HERE</span>

            <h1>
              Find your people.
              <br />
              Make a difference.
            </h1>

            <p>
              Connect with local organizations, discover meaningful
              opportunities, and find your place in a community that cares.
            </p>

            <div className="hero-actions">
              <button className="button button-primary button-large"  onClick={() => setView('organizations')}>
                Explore organizations
              </button>
              <button className="button button-outline button-large" onClick={() => setView('register')}>
                Create an account
              </button>
            </div>
          </div>

          <div className="hero-visual">
            <div className="visual-card visual-main">
              <span className="visual-symbol">✳</span>
              <h2>Small actions.</h2>
              <h2>Stronger communities.</h2>
              <p>There's a place for everyone.</p>
            </div>

            <div className="visual-card visual-note">
              <span>♥</span>
              <p>Belonging begins with connection.</p>
            </div>
          </div>
        </section>

        <section className="features-section" id="about">
          <div className="section-heading">
            <span className="eyebrow">HOW IT WORKS</span>
            <h2>Connection makes change possible.</h2>
            <p>
              Discover ways to get involved and build relationships
              with organizations doing meaningful work.
            </p>
          </div>

          <div className="feature-grid">
            <article className="feature-card" id="organizations">
              <span className="feature-icon">⌕</span>
              <h3>Discover organizations</h3>
              <p>
                Explore community organizations and find causes
                that matter to you.
              </p>
            </article>

            <article className="feature-card">
              <span className="feature-icon">♡</span>
              <h3>Find your community</h3>
              <p>
                Connect with people and organizations that
                share your interests.
              </p>
            </article>

            <article className="feature-card">
              <span className="feature-icon">✳</span>
              <h3>Make an impact</h3>
              <p>
                Get involved, contribute your skills, and
                support meaningful work.
              </p>
            </article>
          </div>
        </section>
      </main>

      <footer className="footer">
        <span>Community Connect</span>
        <span>Building stronger communities together.</span>
      </footer>
    </div>
  )
}

export default App
