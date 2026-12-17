import { Orbit } from "../components/Orbit"
import { useState } from 'react'
import { Link } from 'react-router'
import { ArrowUpRight, Search } from 'lucide-react'
import { catalog } from '../app/catalog'

const normalize = (value: string) => value.normalize('NFD').replace(/\p{M}/gu, '').toLowerCase()

export function Home() {
  const [query, setQuery] = useState('')
  const matches = catalog.filter(item =>
    normalize('DVM ' + item.name + ' ' + item.label).includes(normalize(query.trim())))
  return <>
    <section className="hero">
      <Orbit />
      <p className="eyebrow">Diretoria de Videomonitoramento</p>
      <h1>Central de subsistemas</h1>
      <p>Selecione um subsistema para acessar sua área de trabalho.</p>
    </section>
    <div className="toolbar flex flex-wrap justify-between items-center gap-4">
      <h2 className="flex items-center gap-3">Subsistemas <span aria-live="polite">{matches.length}</span></h2>
      <label className="flex items-center gap-2">
        <Search size={18} />
        <input type="search" aria-label="Buscar subsistema" placeholder="Buscar subsistema..." value={query}
          onChange={event => setQuery(event.target.value)} />
      </label>
    </div>
    <div className="cards">
      {matches.map(({ path, name, label, icon: Icon, tone }) =>
        <Link className="card" to={path} key={path}>
          <span className={'tile ' + tone}><Icon size={24} /></span>
          <ArrowUpRight className="arrow" size={19} />
          <h3>DVM {name}</h3>
          <p>{label}</p>
        </Link>)}
    </div>
    {!matches.length && <p role="status">Nenhum subsistema encontrado. Tente outro termo.</p>}
  </>
}
