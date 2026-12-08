import { useEffect, useState } from 'react'
import { Link, useLocation, useNavigate, useParams } from 'react-router-dom'
import toast from 'react-hot-toast'
import { getRestaurants } from '../services/restaurantApi'
import { createWaiter, updateWaiter, setWaiterStatus } from '../services/waiterApi'
import {
  StoreIcon,
  PhoneIcon,
  MailIcon,
  ArrowLeftIcon,
  ChevronRightIcon,
  ShieldCheckIcon,
  BadgeCheckIcon,
} from '../components/Icons'

// Small local icons so you don't need to touch Icons.jsx
const svg = (children) => ({ className }) => (
  <svg className={className} viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
    {children}
  </svg>
)
const WaiterIcon = svg(<><circle cx="12" cy="7" r="3.5" /><path d="M5 21c0-4 3-7 7-7s7 3 7 7" /><path d="M10 14l2 3 2-3" /></>)
const LockIcon = svg(<><rect x="4" y="11" width="16" height="10" rx="2" /><path d="M8 11V7a4 4 0 0 1 8 0v4" /></>)
const EyeIcon = svg(<><path d="M2 12s3.5-7 10-7 10 7 10 7-3.5 7-10 7S2 12 2 12Z" /><circle cx="12" cy="12" r="3" /></>)
const EyeOffIcon = svg(<><path d="M3 3l18 18" /><path d="M10.6 6.1A9.8 9.8 0 0 1 12 6c6.5 0 10 6 10 6a17 17 0 0 1-3.2 3.9M6.6 6.6C3.7 8.4 2 12 2 12s3.5 7 10 7c1.6 0 3-.4 4.3-1" /></>)
const ChevronDownIcon = svg(<path d="m6 9 6 6 6-6" />)
const InfoIcon = svg(<><circle cx="12" cy="12" r="9" /><path d="M12 11v5M12 8h.01" /></>)

const EMAIL_RE = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
const PHONE_RE = /^\+?[0-9]{7,15}$/

const EMPTY_FORM = { firstName: '', lastName: '', email: '', phone: '', restaurantId: '', password: '' }

const inputBase =
  'w-full rounded-2xl border border-line/60 bg-white py-4 pl-14 pr-4 text-ink shadow-sm outline-none transition focus:border-brand focus:ring-2 focus:ring-brand/20 disabled:opacity-70'
const inputPlain =
  'w-full rounded-2xl border border-line/60 bg-white py-4 px-5 text-ink shadow-sm outline-none transition focus:border-brand focus:ring-2 focus:ring-brand/20 disabled:opacity-70'

function Label({ htmlFor, children, hint }) {
  return (
    <div className="mb-3 flex items-center justify-between gap-3">
      <label htmlFor={htmlFor} className="font-bold text-brand-dark">
        {children} <span className="text-danger">*</span>
      </label>
      <span className="hidden text-xs font-semibold text-muted sm:block">{hint}</span>
    </div>
  )
}

// One page for "Add" (/waiters/new) and "Edit" (/waiters/:id/edit)
export default function AddWaiter() {
  const navigate = useNavigate()
  const { id } = useParams()
  const isEdit = Boolean(id)
  const waiter = useLocation().state?.waiter

  const [form, setForm] = useState(() =>
    waiter
      ? {
          firstName: waiter.firstName ?? '',
          lastName: waiter.lastName ?? '',
          email: waiter.email ?? '',
          phone: waiter.phone ?? '',
          restaurantId: String(waiter.restaurantId ?? ''),
          password: '',
        }
      : EMPTY_FORM
  )
  const [active, setActive] = useState(waiter?.active ?? true)
  const [restaurants, setRestaurants] = useState([])
  const [showPassword, setShowPassword] = useState(false)
  const [saving, setSaving] = useState(false)

  useEffect(() => {
    // Edit page opened directly (refresh) -> no data, back to the list
    if (isEdit && !waiter) {
      toast.error('Please open the waiter from the list')
      navigate('/waiters', { replace: true })
      return
    }
    getRestaurants()
      .then(setRestaurants)
      .catch((err) => toast.error(err.message || 'Could not load restaurants'))
  }, []) // eslint-disable-line react-hooks/exhaustive-deps

  if (isEdit && !waiter) return null

  const handleChange = (e) => {
    const { name, value } = e.target
    setForm((f) => ({ ...f, [name]: value }))
  }

  const validate = () => {
    if (!form.firstName.trim()) return 'First name is required'
    if (!form.lastName.trim()) return 'Last name is required'
    if (!form.email.trim()) return 'Email is required'
    if (!EMAIL_RE.test(form.email.trim())) return 'Enter a valid email address'
    if (!form.phone.trim()) return 'Phone number is required'
    if (!PHONE_RE.test(form.phone.replace(/[\s()-]/g, ''))) return 'Enter a valid phone number'
    if (!isEdit && !form.restaurantId) return 'Please select a restaurant'
    if (form.password.length < 8) return 'Password must be at least 8 characters'
    return null
  }

  const handleSubmit = async (e) => {
    e.preventDefault()
    if (saving) return
    const error = validate()
    if (error) return toast.error(error)

    const body = {
      firstName: form.firstName.trim(),
      lastName: form.lastName.trim(),
      email: form.email.trim(),
      phone: form.phone.trim(),
      password: form.password,
    }

    setSaving(true)
    try {
      if (isEdit) {
        await updateWaiter(id, body)
        toast.success('Waiter updated successfully')
      } else {
        await createWaiter(form.restaurantId, body)
        toast.success('Waiter registered successfully')
      }
      navigate('/waiters')
    } catch (err) {
      toast.error(err.message || 'Could not save the waiter')
    } finally {
      setSaving(false)
    }
  }

  // Edit page only: activate / deactivate
  const toggleStatus = async () => {
    setSaving(true)
    try {
      await setWaiterStatus(id, !active)
      setActive(!active)
      toast.success(active ? 'Waiter deactivated' : 'Waiter activated')
    } catch (err) {
      toast.error(err.message || 'Could not change status')
    } finally {
      setSaving(false)
    }
  }

  const title = isEdit ? 'Edit Waiter' : 'Add New Waiter'

  return (
    <div>
      {/* Breadcrumb */}
      <nav className="flex items-center gap-2 text-sm font-semibold text-brand">
        <WaiterIcon className="h-4 w-4" />
        <Link to="/waiters" className="hover:underline">Waiters</Link>
        <ChevronRightIcon className="h-3.5 w-3.5 text-muted" />
        <span>{title}</span>
      </nav>

      {/* Header */}
      <div className="mt-3 flex flex-wrap items-start justify-between gap-4">
        <div>
          <div className="flex flex-wrap items-center gap-4">
            <h1 className="text-4xl font-extrabold tracking-tight text-ink">{title}</h1>
            {isEdit ? (
              <>
                <span className="text-lg font-bold text-brand-dark">ID: WTR-{id}</span>
                <span
                  className={`flex items-center gap-2 rounded-full px-3 py-1 text-sm font-bold ${
                    active ? 'bg-mint/60 text-brand' : 'bg-sand text-muted'
                  }`}
                >
                  <span className={`h-2 w-2 rounded-full ${active ? 'bg-brand' : 'bg-muted'}`} />
                  Status: {active ? 'Active' : 'Inactive'}
                </span>
              </>
            ) : (
              <span className="rounded-full bg-mint/60 px-3 py-1 text-xs font-bold text-brand">Step 1 of 1</span>
            )}
          </div>
          <p className="mt-2 text-muted">
            {isEdit
              ? 'Update waiter profile, contact details and login password.'
              : 'Assign credentials and a restaurant for new floor staff.'}
          </p>
        </div>

        <Link
          to="/waiters"
          className="btn-shadow flex items-center gap-2 rounded-xl bg-brand px-5 py-3 font-bold text-white transition hover:bg-brand-dark"
        >
          <ArrowLeftIcon className="h-5 w-5" />
          Back to Directory
        </Link>
      </div>

      <form onSubmit={handleSubmit} noValidate className="mt-8">
        <div className="rounded-[2rem] bg-white px-6 py-8 sm:px-12 sm:py-10">
          <div className="space-y-8">
            <div className="grid gap-8 md:grid-cols-2">
              <div>
                <Label htmlFor="firstName" hint="Legal first name">First Name</Label>
                <input id="firstName" name="firstName" value={form.firstName} onChange={handleChange} disabled={saving} placeholder="e.g., Sara" className={inputPlain} />
              </div>
              <div>
                <Label htmlFor="lastName" hint="Legal surname">Last Name</Label>
                <input id="lastName" name="lastName" value={form.lastName} onChange={handleChange} disabled={saving} placeholder="e.g., Khan" className={inputPlain} />
              </div>
            </div>

            <div className="grid gap-8 md:grid-cols-2">
              <div>
                <Label htmlFor="email" hint={isEdit ? 'Cannot be changed' : 'Login email'}>Email</Label>
                <div className="relative">
                  <MailIcon className="absolute left-5 top-1/2 h-5 w-5 -translate-y-1/2 text-brand-dark" />
                  <input id="email" name="email" type="email" value={form.email} onChange={handleChange} disabled={saving || isEdit} placeholder="e.g., sara.khan@dineflow.io" className={inputBase} />
                </div>
              </div>
              <div>
                <Label htmlFor="phone" hint="Direct mobile">Phone Number</Label>
                <div className="relative">
                  <PhoneIcon className="absolute left-5 top-1/2 h-5 w-5 -translate-y-1/2 text-brand-dark" />
                  <input id="phone" name="phone" type="tel" value={form.phone} onChange={handleChange} disabled={saving} placeholder="e.g., +44 7700 900123" className={inputBase} />
                </div>
              </div>
            </div>

            <div>
              <Label htmlFor="restaurantId" hint={isEdit ? 'Cannot be changed' : 'Schema: restaurant'}>Assigned Restaurant</Label>
              <div className="relative">
                <StoreIcon className="absolute left-5 top-1/2 h-5 w-5 -translate-y-1/2 text-brand-dark" />
                <select id="restaurantId" name="restaurantId" value={form.restaurantId} onChange={handleChange} disabled={saving || isEdit} className={`${inputBase} appearance-none pr-12`}>
                  <option value="">Select a restaurant</option>
                  {restaurants.map((r) => (
                    <option key={r.id} value={r.id}>{r.name}</option>
                  ))}
                </select>
                <ChevronDownIcon className="pointer-events-none absolute right-5 top-1/2 h-4 w-4 -translate-y-1/2 text-muted" />
              </div>
            </div>

            <div className="grid items-center gap-8 md:grid-cols-[1.2fr_1fr]">
              <div>
                <Label htmlFor="password" hint="Min. 8 chars">{isEdit ? 'Password' : 'Temporary Password'}</Label>
                <div className="relative">
                  <LockIcon className="absolute left-5 top-1/2 h-5 w-5 -translate-y-1/2 text-brand-dark" />
                  <input
                    id="password"
                    name="password"
                    type={showPassword ? 'text' : 'password'}
                    value={form.password}
                    onChange={handleChange}
                    disabled={saving}
                    placeholder={isEdit ? 'Enter a password' : 'Enter temporary password'}
                    autoComplete="new-password"
                    className={`${inputBase} pr-14`}
                  />
                  <button
                    type="button"
                    onClick={() => setShowPassword((v) => !v)}
                    aria-label={showPassword ? 'Hide password' : 'Show password'}
                    className="absolute right-5 top-1/2 -translate-y-1/2 text-brand-dark"
                  >
                    {showPassword ? <EyeOffIcon className="h-5 w-5" /> : <EyeIcon className="h-5 w-5" />}
                  </button>
                </div>
              </div>
              <div className="flex items-start gap-3 text-sm text-muted md:pt-8">
                <InfoIcon className="mt-0.5 h-5 w-5 shrink-0 text-brand-dark" />
                <p>
                  Must be at least 8 characters.
                  {isEdit && ' The current API needs a password on every save; entering one resets the waiter’s password.'}
                </p>
              </div>
            </div>
          </div>

          {/* Action bar */}
          <div className="mt-12 flex flex-wrap items-center justify-between gap-4 border-t border-line pt-6">
            <p className="flex items-center gap-3 text-sm text-muted">
              <ShieldCheckIcon className="h-5 w-5 shrink-0 text-brand" />
              {isEdit ? 'Changes take effect immediately.' : 'The waiter can log in with this email and password.'}
            </p>
            <div className="flex flex-wrap items-center gap-3">
              {isEdit && (
                <button
                  type="button"
                  onClick={toggleStatus}
                  disabled={saving}
                  className={`px-3 py-3.5 font-bold transition hover:opacity-80 disabled:opacity-60 ${active ? 'text-danger' : 'text-brand'}`}
                >
                  {active ? 'Deactivate Waiter' : 'Activate Waiter'}
                </button>
              )}
              <Link to="/waiters" className="rounded-xl border border-line bg-white px-8 py-3.5 font-bold text-ink transition hover:border-brand">
                Cancel
              </Link>
              <button
                type="submit"
                disabled={saving}
                className="btn-shadow flex items-center gap-2 rounded-xl bg-brand px-8 py-3.5 font-bold text-white transition hover:bg-brand-dark active:scale-[0.99] disabled:cursor-not-allowed disabled:opacity-60"
              >
                {saving ? (
                  <>
                    <span className="h-5 w-5 animate-spin rounded-full border-2 border-white/40 border-t-white" />
                    Saving…
                  </>
                ) : (
                  <>
                    <BadgeCheckIcon className="h-5 w-5" />
                    {isEdit ? 'Save Changes' : 'Save & Register Waiter'}
                  </>
                )}
              </button>
            </div>
          </div>
        </div>
      </form>
    </div>
  )
}
