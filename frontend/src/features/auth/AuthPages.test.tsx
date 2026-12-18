import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { describe, expect, it, vi } from 'vitest'
import { LoginForm, RegistrationForm } from './AuthPages'

describe('authentication forms', () => {
  it('submits the entered credentials', async () => {
    const user = userEvent.setup()
    const onSubmit = vi.fn().mockResolvedValue(undefined)
    render(<LoginForm onSubmit={onSubmit} />)

    await user.type(screen.getByLabelText('Email address'), 'dev@example.com')
    await user.type(screen.getByLabelText('Password'), 'CorrectPassword123')
    await user.click(screen.getByRole('button', { name: 'Sign in' }))

    expect(onSubmit).toHaveBeenCalledWith('dev@example.com', 'CorrectPassword123')
  })

  it('does not submit registration when password confirmation differs', async () => {
    const user = userEvent.setup()
    const onSubmit = vi.fn().mockResolvedValue(undefined)
    render(<RegistrationForm onSubmit={onSubmit} />)

    await user.type(screen.getByLabelText('Full name'), 'Ada Lovelace')
    await user.type(screen.getByLabelText('Email address'), 'ada@example.com')
    await user.type(screen.getAllByLabelText(/Password/, { selector: 'input' })[0], 'SecurePassword123')
    await user.type(screen.getByLabelText('Confirm password'), 'DifferentPassword123')
    await user.click(screen.getByRole('button', { name: 'Create account' }))

    expect(await screen.findByRole('alert')).toHaveTextContent('Password confirmation does not match.')
    expect(onSubmit).not.toHaveBeenCalled()
  })

  it('shows an authentication error returned by the server', async () => {
    const user = userEvent.setup()
    const onSubmit = vi.fn().mockRejectedValue({ response: { data: { message: 'Email or password is incorrect' } } })
    render(<LoginForm onSubmit={onSubmit} />)
    await user.type(screen.getByLabelText('Email address'), 'dev@example.com')
    await user.type(screen.getByLabelText('Password'), 'WrongPassword123')
    await user.click(screen.getByRole('button', { name: 'Sign in' }))
    expect(await screen.findByRole('alert')).toHaveTextContent('Email or password is incorrect')
  })
})
