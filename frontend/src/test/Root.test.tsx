import { it, expect, vi } from 'vitest'
import { screen } from '@testing-library/react'

vi.mock('../layout/Shell', () => ({
  Shell: () => { throw new Error('falha interna do layout') },
}))

it('protege a raiz quando a estrutura principal falha', async () => {
  document.body.innerHTML = '<div id="root"></div>'
  const log = vi.spyOn(console, 'error').mockImplementation(() => {})
  try {
    await import('../main')
    const alert = await screen.findByRole('alert')
    expect(alert.textContent).not.toContain('falha interna')
    expect(screen.getByRole('button', { name: 'Tentar novamente' })).toBeTruthy()
  } finally {
    log.mockRestore()
  }
})
