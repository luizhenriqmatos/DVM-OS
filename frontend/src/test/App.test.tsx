import { afterEach, expect, it, vi } from 'vitest'
import { act, cleanup, fireEvent, render, screen, within } from '@testing-library/react'
import { MemoryRouter } from 'react-router'
import { App } from '../app/routes/App'
import { Boundary } from '../components/Boundary'

function openApp(path = '/') {
  vi.spyOn(window, 'scrollTo').mockImplementation(() => {})
  render(<MemoryRouter initialEntries={[path]}><App /></MemoryRouter>)
}

afterEach(() => {
  cleanup()
  vi.restoreAllMocks()
})

it('FE01 exibe a central com onze destinos', () => {
  openApp()
  expect(screen.getByRole('heading', { name: 'Central de subsistemas' })).toBeTruthy()
  expect(within(screen.getByRole('main')).getAllByRole('link')).toHaveLength(11)
})

it.each(['Assets', 'Tickets', 'Monitor', 'Map', 'Reports', 'Network', 'Events',
  'Knowledge', 'Analytics', 'Maintenance', 'Integrations'])('FE02 abre e destaca DVM %s', async name => {
  openApp()
  const link = screen.getByRole('link', { name: 'DVM ' + name })
  expect(link.getAttribute('href')).toBe('/' + name.toLowerCase())
  fireEvent.click(link)
  await screen.findByRole('heading', { name: 'DVM ' + name })
  expect(link.getAttribute('aria-current')).toBe('page')
  fireEvent.click(screen.getByText('Voltar ao início'))
  expect(screen.getByText('Central de subsistemas')).toBeTruthy()
})

it('FE03 oferece retorno para URL desconhecida', () => {
  openApp('/inexistente')
  expect(screen.getByText('Página não encontrada', { selector: 'h1' })).toBeTruthy()
  fireEvent.click(screen.getByText('Voltar ao início'))
  expect(screen.getByRole('searchbox')).toBeTruthy()
})

it('FE04 permite recolher e reabrir o menu lateral', () => {
  openApp()
  const button = screen.getByLabelText('Alternar menu lateral')
  for (const state of ['false', 'true']) {
    fireEvent.click(button)
    expect(button.getAttribute('aria-expanded')).toBe(state)
  }
})

it('FE04 expõe o estado do diálogo móvel e fecha pela ação acessível', () => {
  openApp()
  const dialog = document.querySelector('dialog')!
  // O jsdom não implementa a camada modal nativa. Foco e Escape são verificados no Chromium.
  dialog.showModal = () => { dialog.open = true }
  dialog.close = () => { dialog.open = false; fireEvent(dialog, new Event('close')) }
  const button = screen.getByLabelText('Abrir menu')
  fireEvent.click(button)
  expect(button.getAttribute('aria-expanded')).toBe('true')
  fireEvent.click(screen.getByLabelText('Fechar menu'))
  expect(button.getAttribute('aria-expanded')).toBe('false')
})

it('FE06 filtra descrições sem acentos e informa resultado vazio', async () => {
  openApp()
  const input = screen.getByRole('searchbox')
  fireEvent.change(input, { target: { value: 'inexistente' } })
  expect(screen.getByRole('status').textContent).toContain('Nenhum')
  fireEvent.change(input, { target: { value: 'manutencao' } })
  const links = within(screen.getByRole('main')).getAllByRole('link')
  expect(links).toHaveLength(1)
  fireEvent.click(links[0])
  await screen.findByRole('heading', { name: 'DVM Maintenance' })
})

it('FE06 apresenta erro recuperável sem expor detalhes internos', () => {
  function Failure(): never { throw new Error('falha simulada') }
  vi.spyOn(console, 'error').mockImplementation(() => {})
  render(<Boundary><Failure /></Boundary>)
  expect(screen.getByRole('alert').textContent).not.toContain('falha simulada')
  expect(screen.getByRole('button', { name: 'Tentar novamente' })).toBeTruthy()
})

it('preserva o foco inicial e direciona o foco ao conteúdo ao mudar de rota', async () => {
  openApp()
  expect(document.activeElement).toBe(document.body)
  expect(screen.getByText('Ir ao conteúdo').getAttribute('href')).toBe('#conteudo')
  const link = screen.getByRole('link', { name: 'DVM Assets' })
  link.focus()
  fireEvent.click(link)
  await screen.findByRole('heading', { name: 'DVM Assets' })
  expect(document.activeElement).toBe(screen.getByRole('main'))
})

it('restaura os onze cartões ao limpar a pesquisa', () => {
  openApp()
  const input = screen.getByRole('searchbox')
  fireEvent.change(input, { target: { value: ' TÉCNICOS ' } })
  expect(within(screen.getByRole('main')).getAllByRole('link')).toHaveLength(1)
  fireEvent.change(input, { target: { value: '' } })
  expect(within(screen.getByRole('main')).getAllByRole('link')).toHaveLength(11)
})

it('atualiza o relógio na virada do minuto e cancela o temporizador', () => {
  vi.useFakeTimers()
  try {
    vi.setSystemTime(new Date(2026, 0, 1, 12, 34, 59, 500))
    openApp()
    const header = screen.getByRole('banner')
    act(() => vi.advanceTimersByTime(499))
    expect(header.textContent).toContain('12:34')
    act(() => vi.advanceTimersByTime(1))
    expect(header.textContent).toContain('12:35')
    act(() => vi.advanceTimersByTime(60_000))
    expect(header.textContent).toContain('12:36')
    cleanup()
    expect(vi.getTimerCount()).toBe(0)
  } finally {
    vi.useRealTimers()
  }
})
