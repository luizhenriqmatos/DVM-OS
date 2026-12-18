import { useEffect, useRef, useState, type ReactNode } from 'react'
import { NavLink, useLocation } from 'react-router'
import { Aperture, LayoutDashboard, Menu, X, Clock3, PanelLeft, ChevronRight } from 'lucide-react'
import { catalog } from '../app/catalog'

function Navigation({ close }: { close?: () => void }) {
  return <>
    <div className="brand flex items-center gap-3">
      <Aperture size={32} className="text-cyan-300" />
      <span>DVM <span className="text-cyan-300">OS</span></span>
      {close && <button className="ml-auto" onClick={close} aria-label="Fechar menu"><X /></button>}
    </div>
    <nav aria-label="Principal" className="flex-1">
      <NavLink to="/" onClick={close}><LayoutDashboard />Início</NavLink>
      <p className="eyebrow">Subsistemas</p>
      {catalog.map(({ path, name, icon: Icon }) =>
        <NavLink key={path} to={path} onClick={close}><Icon />DVM {name}</NavLink>)}
    </nav>
    <div className="version">DVM OS <span>v0.1.0</span></div>
  </>
}

function Clock() {
  const [time, setTime] = useState(new Date())
  useEffect(() => {
    let timer: number
    function schedule() {
      timer = window.setTimeout(() => {
        setTime(new Date())
        schedule()
      }, 60_000 - Date.now() % 60_000)
    }
    schedule()
    return () => window.clearTimeout(timer)
  }, [])
  return <div className="ml-auto hidden items-center gap-2 sm:flex tabular-nums">
    <Clock3 size={16} />{time.toLocaleDateString('pt-BR')}
    <span className="text-slate-300">|</span>
    {time.toLocaleTimeString('pt-BR', { hour: '2-digit', minute: '2-digit' })}
  </div>
}

export function Shell({ children }: { children: ReactNode }) {
  const dialog = useRef<HTMLDialogElement>(null)
  const desktopTrigger = useRef<HTMLButtonElement>(null)
  const main = useRef<HTMLElement>(null)
  const [expanded, setExpanded] = useState(false)
  const [collapsed, setCollapsed] = useState(false)
  const { pathname } = useLocation()
  const previousPath = useRef(pathname)
  const current = catalog.find(item => item.path === pathname.toLowerCase().replace(/\/$/, ''))
  const title = current ? 'DVM ' + current.name : pathname === '/' ? 'Início' : 'Página não encontrada'

  useEffect(() => {
    document.title = title + ' | DVM OS'
    if (previousPath.current === pathname) return
    previousPath.current = pathname
    if (dialog.current?.open) dialog.current.close()
    main.current?.focus()
    window.scrollTo(0, 0)
  }, [pathname, title])

  useEffect(() => {
    const resize = () => {
      if (window.innerWidth >= 1024 && dialog.current?.open) {
        dialog.current.close()
        desktopTrigger.current?.focus()
      }
    }
    window.addEventListener('resize', resize)
    return () => window.removeEventListener('resize', resize)
  }, [])

  return <div className={collapsed ? 'collapsed' : ''}>
    <a href="#conteudo" className="skip">Ir ao conteúdo</a>
    <aside className="rail"><Navigation /></aside>
    <dialog ref={dialog} aria-label="Menu principal" id="mobile"
      onClose={() => setExpanded(false)}
      onClick={event => { if (event.target === dialog.current) dialog.current.close() }}>
      <div className="rail"><Navigation close={() => dialog.current?.close()} /></div>
    </dialog>
    <div className="workspace">
      <header className="flex items-center gap-3">
        <button className="lg:hidden" aria-label="Abrir menu" aria-controls="mobile"
          aria-expanded={expanded} onClick={() => { dialog.current?.showModal(); setExpanded(true) }}><Menu /></button>
        <button ref={desktopTrigger} className="hidden lg:block" aria-label="Alternar menu lateral" aria-expanded={!collapsed}
          onClick={() => setCollapsed(!collapsed)}><PanelLeft size={20} /></button>
        <span className="border-l border-slate-200 pl-4">DVM OS</span>
        <ChevronRight size={14} /><strong className="text-slate-800">{title}</strong>
        <Clock />
      </header>
      <main id="conteudo" ref={main} tabIndex={-1}>{children}</main>
    </div>
  </div>
}
